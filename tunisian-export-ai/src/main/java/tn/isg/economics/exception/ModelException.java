package tn.isg.economics.exception;

/**
 * Exception thrown when AI/ML model operations fail.
 * Covers model loading, initialization, and inference errors.
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
public class ModelException extends EconomicIntelligenceException {

    private final String modelName;
    private final ModelOperation operation;

    /**
     * Enumeration of model operations that can fail.
     */
    public enum ModelOperation {
        LOAD("Model loading"),
        INITIALIZE("Model initialization"),
        INFERENCE("Model inference"),
        UNLOAD("Model unloading"),
        VALIDATE("Model validation"),
        TRAIN("Model training");

        private final String description;

        ModelOperation(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * Constructs a model exception with message.
     * @param message Error message
     */
    public ModelException(String message) {
        super(message);
        this.modelName = "Unknown";
        this.operation = ModelOperation.INFERENCE;
    }

    /**
     * Constructs a model exception with message and cause.
     * @param message Error message
     * @param cause Root cause
     */
    public ModelException(String message, Throwable cause) {
        super(message, cause);
        this.modelName = "Unknown";
        this.operation = ModelOperation.INFERENCE;
    }

    /**
     * Constructs a fully detailed model exception.
     * @param message Error message
     * @param cause Root cause
     * @param modelName Name of the model
     * @param operation Operation that failed
     */
    public ModelException(String message, Throwable cause, 
                          String modelName, ModelOperation operation) {
        super(message, cause, "MODEL-001", ErrorSeverity.HIGH);
        this.modelName = modelName;
        this.operation = operation;
    }

    /**
     * Gets the model name.
     * @return Model name
     */
    public String getModelName() {
        return modelName;
    }

    /**
     * Gets the failed operation.
     * @return ModelOperation enum value
     */
    public ModelOperation getOperation() {
        return operation;
    }

    /**
     * Creates a load exception.
     * @param modelName Name of the model
     * @param cause Root cause
     * @return ModelException instance
     */
    public static ModelException loadFailed(String modelName, Throwable cause) {
        return new ModelException(
            "Failed to load model: " + modelName,
            cause,
            modelName,
            ModelOperation.LOAD
        );
    }

    /**
     * Creates an inference exception.
     * @param modelName Name of the model
     * @param cause Root cause
     * @return ModelException instance
     */
    public static ModelException inferenceFailed(String modelName, Throwable cause) {
        return new ModelException(
            "Inference failed for model: " + modelName,
            cause,
            modelName,
            ModelOperation.INFERENCE
        );
    }

    @Override
    public String toLogFormat() {
        return String.format("[%s] [%s] Model: %s, Operation: %s - %s",
            getErrorCode(), getSeverity().name(), modelName, 
            operation.getDescription(), getMessage());
    }
}

