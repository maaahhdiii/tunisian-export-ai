package tn.isg.economics.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Immutable record representing a price prediction result from an AI model.
 * Contains the predicted price, confidence metrics, and model metadata.
 * 
 * @param id Unique identifier for the prediction
 * @param predictionDate Target date for the prediction
 * @param productType Type of product being predicted
 * @param destinationCountry Target market for the prediction
 * @param predictedPrice Predicted price per ton in TND
 * @param confidence Confidence score (0.0 to 1.0)
 * @param lowerBound Lower bound of confidence interval
 * @param upperBound Upper bound of confidence interval
 * @param modelName Name of the model used for prediction
 * @param status Current status of the prediction
 * @param generatedAt Timestamp when prediction was generated
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
public record PricePrediction(
    String id,
    LocalDate predictionDate,
    ProductType productType,
    DestinationCountry destinationCountry,
    double predictedPrice,
    double confidence,
    double lowerBound,
    double upperBound,
    String modelName,
    PredictionStatus status,
    LocalDateTime generatedAt
) {
    /**
     * Compact constructor with validation.
     */
    public PricePrediction {
        Objects.requireNonNull(id, "ID cannot be null");
        Objects.requireNonNull(predictionDate, "Prediction date cannot be null");
        Objects.requireNonNull(productType, "Product type cannot be null");
        Objects.requireNonNull(modelName, "Model name cannot be null");
        Objects.requireNonNull(status, "Status cannot be null");
        
        if (confidence < 0 || confidence > 1) {
            throw new IllegalArgumentException("Confidence must be between 0 and 1: " + confidence);
        }
        if (predictedPrice < 0 && status == PredictionStatus.COMPLETED) {
            throw new IllegalArgumentException("Predicted price cannot be negative for completed predictions");
        }
        if (lowerBound > upperBound) {
            throw new IllegalArgumentException("Lower bound cannot exceed upper bound");
        }
    }

    /**
     * Simplified constructor for successful predictions.
     */
    public PricePrediction(String id, LocalDate predictionDate, ProductType productType,
                           DestinationCountry destinationCountry, double predictedPrice,
                           double confidence, String modelName) {
        this(id, predictionDate, productType, destinationCountry, predictedPrice, confidence,
             predictedPrice * 0.9, predictedPrice * 1.1, modelName, 
             PredictionStatus.COMPLETED, LocalDateTime.now());
    }

    /**
     * Creates a failed prediction result.
     */
    public static PricePrediction failed(String id, ProductType productType, 
                                         DestinationCountry country, String modelName) {
        return new PricePrediction(
            id, LocalDate.now(), productType, country, 0.0, 0.0,
            0.0, 0.0, modelName, PredictionStatus.FAILED, LocalDateTime.now()
        );
    }

    /**
     * Creates a low confidence prediction.
     */
    public static PricePrediction lowConfidence(String id, LocalDate date, ProductType productType,
                                                DestinationCountry country, double price, 
                                                double confidence, String modelName) {
        return new PricePrediction(
            id, date, productType, country, price, confidence,
            price * 0.8, price * 1.2, modelName, PredictionStatus.LOW_CONFIDENCE, LocalDateTime.now()
        );
    }

    /**
     * Checks if this prediction is reliable (high confidence and successful).
     * @return true if confidence > 0.7 and status is successful
     */
    public boolean isReliable() {
        return confidence > 0.7 && status.isSuccessful();
    }

    /**
     * Gets the confidence interval range.
     * @return Range between upper and lower bounds
     */
    public double getConfidenceIntervalRange() {
        return upperBound - lowerBound;
    }

    /**
     * Gets the confidence as a percentage.
     * @return Confidence percentage (0-100)
     */
    public double getConfidencePercentage() {
        return confidence * 100;
    }

    /**
     * Calculates the prediction accuracy against an actual price.
     * @param actualPrice The actual observed price
     * @return Accuracy percentage (0-100)
     */
    public double calculateAccuracy(double actualPrice) {
        if (actualPrice == 0) return 0;
        double error = Math.abs(predictedPrice - actualPrice) / actualPrice;
        return Math.max(0, (1 - error) * 100);
    }

    /**
     * Checks if the actual price falls within the confidence interval.
     * @param actualPrice The actual observed price
     * @return true if actual price is within bounds
     */
    public boolean isWithinConfidenceInterval(double actualPrice) {
        return actualPrice >= lowerBound && actualPrice <= upperBound;
    }

    /**
     * Gets the expected revenue for a given volume.
     * @param volumeInTons Volume to export
     * @return Expected revenue in TND
     */
    public double getExpectedRevenue(double volumeInTons) {
        return predictedPrice * volumeInTons;
    }

    /**
     * Compares two predictions by confidence.
     * @param other Another prediction
     * @return Comparison result
     */
    public int compareByConfidence(PricePrediction other) {
        return Double.compare(this.confidence, other.confidence);
    }
}

