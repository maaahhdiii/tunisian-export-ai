package tn.isg.economics.exception;

/**
 * Base exception class for all Economic Intelligence System exceptions.
 * Provides common functionality for exception handling across the application.
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
public class EconomicIntelligenceException extends Exception {
    
    private final String errorCode;
    private final ErrorSeverity severity;

    /**
     * Enumeration of error severity levels.
     */
    public enum ErrorSeverity {
        LOW("Low severity - informational"),
        MEDIUM("Medium severity - degraded functionality"),
        HIGH("High severity - major feature unavailable"),
        CRITICAL("Critical - system failure");

        private final String description;

        ErrorSeverity(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * Constructs an exception with a message.
     * @param message Error message
     */
    public EconomicIntelligenceException(String message) {
        super(message);
        this.errorCode = "EI-000";
        this.severity = ErrorSeverity.MEDIUM;
    }

    /**
     * Constructs an exception with message and cause.
     * @param message Error message
     * @param cause Root cause
     */
    public EconomicIntelligenceException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = "EI-000";
        this.severity = ErrorSeverity.MEDIUM;
    }

    /**
     * Constructs an exception with full details.
     * @param message Error message
     * @param cause Root cause
     * @param errorCode Specific error code
     * @param severity Error severity level
     */
    public EconomicIntelligenceException(String message, Throwable cause, 
                                          String errorCode, ErrorSeverity severity) {
        super(message, cause);
        this.errorCode = errorCode;
        this.severity = severity;
    }

    /**
     * Gets the error code.
     * @return Error code string
     */
    public String getErrorCode() {
        return errorCode;
    }

    /**
     * Gets the severity level.
     * @return Severity enum value
     */
    public ErrorSeverity getSeverity() {
        return severity;
    }

    /**
     * Formats the exception for logging.
     * @return Formatted string
     */
    public String toLogFormat() {
        return String.format("[%s] [%s] %s", errorCode, severity.name(), getMessage());
    }

    /**
     * Checks if this is a critical error.
     * @return true if critical severity
     */
    public boolean isCritical() {
        return severity == ErrorSeverity.CRITICAL;
    }
}

