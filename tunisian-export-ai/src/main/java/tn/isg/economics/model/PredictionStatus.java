package tn.isg.economics.model;

/**
 * Enumeration representing the status of a price prediction operation.
 * Tracks the lifecycle and outcome of prediction requests.
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
public enum PredictionStatus {
    PENDING("Pending", "Prediction is queued for processing"),
    IN_PROGRESS("In Progress", "Prediction is currently being computed"),
    COMPLETED("Completed", "Prediction completed successfully"),
    FAILED("Failed", "Prediction failed due to an error"),
    LOW_CONFIDENCE("Low Confidence", "Prediction completed but with low confidence score"),
    CACHED("Cached", "Prediction retrieved from cache"),
    TIMEOUT("Timeout", "Prediction timed out before completion");

    private final String displayName;
    private final String description;

    PredictionStatus(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Checks if this status represents a successful outcome.
     * @return true if prediction was successful
     */
    public boolean isSuccessful() {
        return this == COMPLETED || this == CACHED;
    }

    /**
     * Checks if this status indicates the prediction is still in progress.
     * @return true if prediction is ongoing
     */
    public boolean isInProgress() {
        return this == PENDING || this == IN_PROGRESS;
    }

    /**
     * Checks if this status requires attention or action.
     * @return true if status needs attention
     */
    public boolean requiresAttention() {
        return this == FAILED || this == LOW_CONFIDENCE || this == TIMEOUT;
    }
}

