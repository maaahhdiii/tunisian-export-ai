package tn.isg.economics.service;

import tn.isg.economics.model.ExportData;
import tn.isg.economics.model.PricePrediction;
import tn.isg.economics.model.ModelMetrics;
import tn.isg.economics.exception.PredictionException;

import java.time.LocalDate;
import java.util.List;

/**
 * Interface defining the contract for price prediction services.
 * Implementations can use different AI/ML backends (DJL, ONNX, TensorFlow).
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
public interface PredictionService {

    /**
     * Predicts the price for a single export data point.
     *
     * @param input Export data to base prediction on
     * @return PricePrediction result
     * @throws PredictionException if prediction fails
     */
    PricePrediction predictPrice(ExportData input) throws PredictionException;

    /**
     * Predicts prices for a batch of export data points.
     *
     * @param inputs List of export data points
     * @return List of PricePrediction results
     * @throws PredictionException if batch prediction fails
     */
    List<PricePrediction> predictBatch(List<ExportData> inputs) throws PredictionException;

    /**
     * Predicts the price for a specific date in the future.
     *
     * @param input Current export data
     * @param targetDate Future date to predict for
     * @return PricePrediction for the target date
     * @throws PredictionException if prediction fails
     */
    PricePrediction predictForDate(ExportData input, LocalDate targetDate) throws PredictionException;

    /**
     * Gets the current accuracy metrics for the model.
     *
     * @return Model accuracy as a percentage (0-100)
     */
    double getModelAccuracy();

    /**
     * Gets detailed performance metrics for the model.
     *
     * @return ModelMetrics instance with MAE, RMSE, etc.
     */
    ModelMetrics getModelMetrics();

    /**
     * Checks if the prediction model is loaded and ready.
     *
     * @return true if model is ready for predictions
     */
    boolean isModelLoaded();

    /**
     * Gets the name of the underlying model.
     *
     * @return Model name string
     */
    String getModelName();

    /**
     * Warms up the model with sample data (optional).
     * Can improve initial prediction latency.
     *
     * @param warmupData Sample data for warming up
     */
    default void warmUp(List<ExportData> warmupData) {
        // Default no-op implementation
    }

    /**
     * Reloads the model with updated weights or configuration.
     *
     * @throws PredictionException if reload fails
     */
    default void reloadModel() throws PredictionException {
        // Default no-op implementation
    }
}

