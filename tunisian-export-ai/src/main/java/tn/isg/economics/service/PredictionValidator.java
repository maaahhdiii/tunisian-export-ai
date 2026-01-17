package tn.isg.economics.service;

import tn.isg.economics.model.PricePrediction;

import java.util.function.Predicate;

/**
 * Functional interface for validating price predictions.
 * Used to filter predictions based on quality and reliability criteria.
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
@FunctionalInterface
public interface PredictionValidator extends Predicate<PricePrediction> {

    /**
     * Creates a validator for minimum confidence threshold.
     *
     * @param minConfidence Minimum required confidence (0.0-1.0)
     * @return Validator for confidence threshold
     */
    static PredictionValidator minConfidence(double minConfidence) {
        return prediction -> prediction.confidence() >= minConfidence;
    }

    /**
     * Creates a validator for successful predictions only.
     *
     * @return Validator for successful status
     */
    static PredictionValidator successfulOnly() {
        return prediction -> prediction.status().isSuccessful();
    }

    /**
     * Creates a validator for reliable predictions.
     *
     * @return Validator for reliable predictions (high confidence + successful)
     */
    static PredictionValidator reliable() {
        return PricePrediction::isReliable;
    }

    /**
     * Creates a validator for narrow confidence intervals.
     *
     * @param maxRange Maximum allowed confidence interval range
     * @return Validator for narrow intervals
     */
    static PredictionValidator narrowInterval(double maxRange) {
        return prediction -> prediction.getConfidenceIntervalRange() <= maxRange;
    }

    /**
     * Creates a validator for positive price predictions.
     *
     * @return Validator for positive prices
     */
    static PredictionValidator positivePrice() {
        return prediction -> prediction.predictedPrice() > 0;
    }

    /**
     * Creates a combined validator with standard quality checks.
     *
     * @return Validator with all standard checks
     */
    static PredictionValidator standard() {
        return successfulOnly()
            .and(minConfidence(0.5))
            .and(positivePrice());
    }

    /**
     * Creates a strict validator for high-quality predictions.
     *
     * @return Validator with strict quality requirements
     */
    static PredictionValidator strict() {
        return successfulOnly()
            .and(minConfidence(0.8))
            .and(positivePrice())
            .and(narrowInterval(1000));
    }

    /**
     * Combines this validator with another using AND logic.
     *
     * @param other Other validator
     * @return Combined validator
     */
    default PredictionValidator and(PredictionValidator other) {
        return prediction -> test(prediction) && other.test(prediction);
    }

    /**
     * Combines this validator with another using OR logic.
     *
     * @param other Other validator
     * @return Combined validator
     */
    default PredictionValidator or(PredictionValidator other) {
        return prediction -> test(prediction) || other.test(prediction);
    }
}

