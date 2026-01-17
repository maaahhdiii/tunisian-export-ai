package tn.isg.economics.ai;

import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import tn.isg.economics.annotation.AIService;
import tn.isg.economics.model.ExportData;
import tn.isg.economics.model.PricePrediction;
import tn.isg.economics.model.ModelMetrics;
import tn.isg.economics.service.PredictionService;
import tn.isg.economics.exception.ModelException;
import tn.isg.economics.exception.PredictionException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Abstract base class for all AI prediction models.
 * Provides common functionality for model management and prediction.
 * Demonstrates inheritance and abstract methods in Java.
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
@Slf4j
@AIService(provider = "Base", version = "1.0", modelType = "Abstract")
public abstract class BaseAIModel implements PredictionService {

    @Getter
    protected String modelName;
    
    @Getter
    protected boolean isLoaded = false;
    
    @Getter
    @Setter
    protected double defaultConfidence = 0.75;
    
    protected final AtomicLong predictionCount = new AtomicLong(0);
    protected final AtomicLong successCount = new AtomicLong(0);
    protected final AtomicLong failureCount = new AtomicLong(0);
    
    protected ModelMetrics lastMetrics;
    protected LocalDateTime modelLoadedAt;

    /**
     * Constructs a base AI model with the given name.
     *
     * @param modelName Name identifier for the model
     */
    protected BaseAIModel(String modelName) {
        this.modelName = modelName;
        log.info("Initializing AI model: {}", modelName);
    }

    /**
     * Loads the AI model into memory.
     * Subclasses must implement this to load their specific model format.
     *
     * @throws ModelException if model loading fails
     */
    public abstract void loadModel() throws ModelException;

    /**
     * Unloads the AI model from memory.
     * Subclasses must implement this to properly release resources.
     */
    public abstract void unloadModel();

    /**
     * Performs the actual prediction using the loaded model.
     * Subclasses must implement the specific prediction logic.
     *
     * @param input Export data to predict on
     * @return Predicted price value
     * @throws PredictionException if prediction fails
     */
    protected abstract double performPrediction(ExportData input) throws PredictionException;

    /**
     * Calculates confidence for a prediction.
     * Can be overridden by subclasses for model-specific confidence calculation.
     *
     * @param input Export data
     * @param predictedPrice Predicted price
     * @return Confidence score between 0 and 1
     */
    protected double calculateConfidence(ExportData input, double predictedPrice) {
        // Base implementation - subclasses can override for better confidence estimation
        double marketRisk = input.indicator().getRiskLevel() / 100.0;
        double qualityBonus = input.quality() * 0.05;
        return Math.min(1.0, Math.max(0.0, defaultConfidence - marketRisk * 0.2 + qualityBonus));
    }

    /**
     * Validates input data before prediction.
     *
     * @param input Export data to validate
     * @throws IllegalArgumentException if input is invalid
     * @throws IllegalStateException if model is not loaded
     */
    protected void validateInput(ExportData input) {
        if (input == null) {
            throw new IllegalArgumentException("Input cannot be null");
        }
        if (!isLoaded) {
            throw new IllegalStateException("Model not loaded. Call loadModel() first.");
        }
    }

    /**
     * Generates a unique prediction ID.
     *
     * @return UUID string
     */
    protected String generatePredictionId() {
        return UUID.randomUUID().toString();
    }

    @Override
    public PricePrediction predictPrice(ExportData input) throws PredictionException {
        validateInput(input);
        predictionCount.incrementAndGet();
        
        try {
            log.debug("Predicting price for {} to {}", 
                input.productType().getFrenchName(), 
                input.destinationCountry().getDisplayName());
            
            double predictedPrice = performPrediction(input);
            double confidence = calculateConfidence(input, predictedPrice);
            
            // Calculate confidence intervals (±10% by default)
            double lowerBound = predictedPrice * 0.9;
            double upperBound = predictedPrice * 1.1;
            
            PricePrediction prediction = new PricePrediction(
                generatePredictionId(),
                LocalDate.now().plusDays(30),
                input.productType(),
                input.destinationCountry(),
                predictedPrice,
                confidence,
                lowerBound,
                upperBound,
                modelName,
                confidence > 0.5 
                    ? tn.isg.economics.model.PredictionStatus.COMPLETED 
                    : tn.isg.economics.model.PredictionStatus.LOW_CONFIDENCE,
                LocalDateTime.now()
            );
            
            successCount.incrementAndGet();
            log.info("Prediction complete: {} TND/ton with {}% confidence", 
                String.format("%.2f", predictedPrice), 
                String.format("%.1f", confidence * 100));
            
            return prediction;
            
        } catch (Exception e) {
            failureCount.incrementAndGet();
            log.error("Prediction failed for {}: {}", input.productType(), e.getMessage());
            throw new PredictionException("Prediction failed: " + e.getMessage(), e);
        }
    }

    @Override
    public List<PricePrediction> predictBatch(List<ExportData> inputs) throws PredictionException {
        if (inputs == null || inputs.isEmpty()) {
            return new ArrayList<>();
        }
        
        log.info("Processing batch prediction for {} items", inputs.size());
        List<PricePrediction> results = new ArrayList<>(inputs.size());
        
        for (ExportData input : inputs) {
            try {
                results.add(predictPrice(input));
            } catch (PredictionException e) {
                log.warn("Batch item failed, adding failed prediction: {}", e.getMessage());
                results.add(PricePrediction.failed(
                    generatePredictionId(), 
                    input.productType(),
                    input.destinationCountry(),
                    modelName
                ));
            }
        }
        
        return results;
    }

    @Override
    public PricePrediction predictForDate(ExportData input, LocalDate targetDate) 
            throws PredictionException {
        validateInput(input);
        
        // Calculate days until target
        long daysAhead = java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), targetDate);
        
        // Get base prediction
        double basePrediction = performPrediction(input);
        
        // Apply time decay to confidence (further dates = less confidence)
        double timeDecay = Math.max(0.5, 1.0 - (daysAhead / 365.0) * 0.3);
        double confidence = calculateConfidence(input, basePrediction) * timeDecay;
        
        // Adjust price for seasonal trends
        tn.isg.economics.model.Season targetSeason = 
            tn.isg.economics.model.Season.fromMonth(targetDate.getMonth());
        double adjustedPrice = targetSeason.adjustPrice(basePrediction);
        
        return new PricePrediction(
            generatePredictionId(),
            targetDate,
            input.productType(),
            input.destinationCountry(),
            adjustedPrice,
            confidence,
            adjustedPrice * 0.85,
            adjustedPrice * 1.15,
            modelName,
            confidence > 0.5 
                ? tn.isg.economics.model.PredictionStatus.COMPLETED 
                : tn.isg.economics.model.PredictionStatus.LOW_CONFIDENCE,
            LocalDateTime.now()
        );
    }

    @Override
    public double getModelAccuracy() {
        if (predictionCount.get() == 0) {
            return 0.0;
        }
        return (double) successCount.get() / predictionCount.get() * 100;
    }

    @Override
    public ModelMetrics getModelMetrics() {
        if (lastMetrics == null) {
            // Return default metrics if none calculated
            return new ModelMetrics(
                modelName, 50.0, 2500.0, 50.0, 5.0, 0.75, 0, LocalDateTime.now()
            );
        }
        return lastMetrics;
    }

    @Override
    public boolean isModelLoaded() {
        return isLoaded;
    }

    /**
     * Gets the total number of predictions made.
     *
     * @return Prediction count
     */
    public long getPredictionCount() {
        return predictionCount.get();
    }

    /**
     * Gets the success rate of predictions.
     *
     * @return Success rate as percentage
     */
    public double getSuccessRate() {
        long total = predictionCount.get();
        if (total == 0) return 0.0;
        return (double) successCount.get() / total * 100;
    }

    /**
     * Gets the time since model was loaded.
     *
     * @return Duration string or "Not loaded"
     */
    public String getUptime() {
        if (modelLoadedAt == null) {
            return "Not loaded";
        }
        java.time.Duration duration = java.time.Duration.between(modelLoadedAt, LocalDateTime.now());
        return String.format("%d hours, %d minutes", 
            duration.toHours(), duration.toMinutesPart());
    }

    /**
     * Resets prediction counters.
     */
    public void resetCounters() {
        predictionCount.set(0);
        successCount.set(0);
        failureCount.set(0);
        log.info("Prediction counters reset for model: {}", modelName);
    }
}

