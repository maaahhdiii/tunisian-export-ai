package tn.isg.economics.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Immutable record representing performance metrics for an AI/ML model.
 * Includes standard regression metrics for price prediction evaluation.
 * 
 * @param modelName Name of the model being evaluated
 * @param mae Mean Absolute Error
 * @param mse Mean Squared Error
 * @param rmse Root Mean Squared Error
 * @param mape Mean Absolute Percentage Error
 * @param rSquared R-squared (coefficient of determination)
 * @param sampleSize Number of samples used for evaluation
 * @param evaluationTime Timestamp of evaluation
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
public record ModelMetrics(
    String modelName,
    double mae,
    double mse,
    double rmse,
    double mape,
    double rSquared,
    int sampleSize,
    LocalDateTime evaluationTime
) {
    /**
     * Compact constructor with validation.
     */
    public ModelMetrics {
        Objects.requireNonNull(modelName, "Model name cannot be null");
        
        if (mae < 0) {
            throw new IllegalArgumentException("MAE cannot be negative");
        }
        if (mse < 0) {
            throw new IllegalArgumentException("MSE cannot be negative");
        }
        if (rmse < 0) {
            throw new IllegalArgumentException("RMSE cannot be negative");
        }
        if (mape < 0) {
            throw new IllegalArgumentException("MAPE cannot be negative");
        }
        if (sampleSize < 0) {
            throw new IllegalArgumentException("Sample size cannot be negative");
        }
    }

    /**
     * Creates metrics from actual and predicted values arrays.
     *
     * @param modelName Name of the model
     * @param actual Array of actual values
     * @param predicted Array of predicted values
     * @return ModelMetrics instance
     */
    public static ModelMetrics calculate(String modelName, double[] actual, double[] predicted) {
        if (actual.length != predicted.length) {
            throw new IllegalArgumentException("Arrays must have same length");
        }
        if (actual.length == 0) {
            throw new IllegalArgumentException("Arrays cannot be empty");
        }

        int n = actual.length;
        double sumAbsError = 0;
        double sumSquaredError = 0;
        double sumPercentageError = 0;
        double sumActual = 0;
        double sumSquaredTotal = 0;

        // Calculate mean of actual values
        for (double v : actual) {
            sumActual += v;
        }
        double meanActual = sumActual / n;

        // Calculate metrics
        for (int i = 0; i < n; i++) {
            double error = actual[i] - predicted[i];
            sumAbsError += Math.abs(error);
            sumSquaredError += error * error;
            
            if (actual[i] != 0) {
                sumPercentageError += Math.abs(error / actual[i]);
            }
            
            sumSquaredTotal += (actual[i] - meanActual) * (actual[i] - meanActual);
        }

        double mae = sumAbsError / n;
        double mse = sumSquaredError / n;
        double rmse = Math.sqrt(mse);
        double mape = (sumPercentageError / n) * 100;
        double rSquared = 1 - (sumSquaredError / sumSquaredTotal);

        return new ModelMetrics(modelName, mae, mse, rmse, mape, rSquared, n, LocalDateTime.now());
    }

    /**
     * Checks if the model performance is acceptable.
     * @return true if MAPE < 15% and R² > 0.7
     */
    public boolean isAcceptable() {
        return mape < 15.0 && rSquared > 0.7;
    }

    /**
     * Checks if the model performance is excellent.
     * @return true if MAPE < 5% and R² > 0.9
     */
    public boolean isExcellent() {
        return mape < 5.0 && rSquared > 0.9;
    }

    /**
     * Gets a performance grade based on metrics.
     * @return Letter grade (A, B, C, D, F)
     */
    public String getPerformanceGrade() {
        if (mape < 5 && rSquared > 0.95) return "A";
        if (mape < 10 && rSquared > 0.85) return "B";
        if (mape < 15 && rSquared > 0.70) return "C";
        if (mape < 25 && rSquared > 0.50) return "D";
        return "F";
    }

    /**
     * Formats metrics as a summary string.
     * @return Formatted summary
     */
    public String toSummary() {
        return String.format(
            "Model: %s | MAE: %.2f | RMSE: %.2f | MAPE: %.2f%% | R²: %.4f | Grade: %s",
            modelName, mae, rmse, mape, rSquared, getPerformanceGrade()
        );
    }

    /**
     * Compares this model's performance to another.
     * @param other Another ModelMetrics instance
     * @return Positive if this is better, negative if other is better
     */
    public int compareTo(ModelMetrics other) {
        // Lower MAPE and higher R² is better
        double thisScore = rSquared - (mape / 100);
        double otherScore = other.rSquared - (other.mape / 100);
        return Double.compare(thisScore, otherScore);
    }
}

