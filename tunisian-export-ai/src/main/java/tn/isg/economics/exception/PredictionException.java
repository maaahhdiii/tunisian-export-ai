package tn.isg.economics.exception;

import tn.isg.economics.model.ProductType;

/**
 * Exception thrown when price prediction operations fail.
 * Contains context about the failed prediction request.
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
public class PredictionException extends EconomicIntelligenceException {

    private final ProductType productType;
    private final PredictionFailureReason reason;

    /**
     * Enumeration of prediction failure reasons.
     */
    public enum PredictionFailureReason {
        INSUFFICIENT_DATA("Not enough historical data for prediction"),
        MODEL_NOT_LOADED("Prediction model is not loaded"),
        INVALID_INPUT("Input data is invalid or malformed"),
        TIMEOUT("Prediction request timed out"),
        LOW_CONFIDENCE("Prediction confidence below threshold"),
        INTERNAL_ERROR("Internal prediction engine error");

        private final String description;

        PredictionFailureReason(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * Constructs a prediction exception with message.
     * @param message Error message
     */
    public PredictionException(String message) {
        super(message);
        this.productType = null;
        this.reason = PredictionFailureReason.INTERNAL_ERROR;
    }

    /**
     * Constructs a prediction exception with message and cause.
     * @param message Error message
     * @param cause Root cause
     */
    public PredictionException(String message, Throwable cause) {
        super(message, cause);
        this.productType = null;
        this.reason = PredictionFailureReason.INTERNAL_ERROR;
    }

    /**
     * Constructs a fully detailed prediction exception.
     * @param message Error message
     * @param cause Root cause
     * @param productType Product being predicted
     * @param reason Failure reason
     */
    public PredictionException(String message, Throwable cause,
                               ProductType productType, PredictionFailureReason reason) {
        super(message, cause, "PRED-001", 
              reason == PredictionFailureReason.MODEL_NOT_LOADED 
                  ? ErrorSeverity.CRITICAL 
                  : ErrorSeverity.MEDIUM);
        this.productType = productType;
        this.reason = reason;
    }

    /**
     * Gets the product type.
     * @return ProductType or null
     */
    public ProductType getProductType() {
        return productType;
    }

    /**
     * Gets the failure reason.
     * @return PredictionFailureReason enum value
     */
    public PredictionFailureReason getReason() {
        return reason;
    }

    /**
     * Creates an insufficient data exception.
     * @param productType Product being predicted
     * @return PredictionException instance
     */
    public static PredictionException insufficientData(ProductType productType) {
        return new PredictionException(
            "Insufficient historical data for " + productType.getFrenchName(),
            null,
            productType,
            PredictionFailureReason.INSUFFICIENT_DATA
        );
    }

    /**
     * Creates a model not loaded exception.
     * @return PredictionException instance
     */
    public static PredictionException modelNotLoaded() {
        return new PredictionException(
            "Prediction model has not been loaded",
            null,
            null,
            PredictionFailureReason.MODEL_NOT_LOADED
        );
    }

    /**
     * Creates a timeout exception.
     * @param productType Product being predicted
     * @param timeoutMs Timeout in milliseconds
     * @return PredictionException instance
     */
    public static PredictionException timeout(ProductType productType, long timeoutMs) {
        return new PredictionException(
            "Prediction timed out after " + timeoutMs + "ms for " + productType.getFrenchName(),
            null,
            productType,
            PredictionFailureReason.TIMEOUT
        );
    }

    @Override
    public String toLogFormat() {
        String product = productType != null ? productType.getFrenchName() : "N/A";
        return String.format("[%s] [%s] Product: %s, Reason: %s - %s",
            getErrorCode(), getSeverity().name(), product, 
            reason.getDescription(), getMessage());
    }
}

