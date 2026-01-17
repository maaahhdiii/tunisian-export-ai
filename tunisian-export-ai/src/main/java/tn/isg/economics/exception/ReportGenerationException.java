package tn.isg.economics.exception;

import tn.isg.economics.model.MarketReport;

/**
 * Exception thrown when LLM report generation fails.
 * Contains context about the failed report request.
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
public class ReportGenerationException extends EconomicIntelligenceException {

    private final MarketReport.ReportType reportType;
    private final ReportFailureReason reason;

    /**
     * Enumeration of report generation failure reasons.
     */
    public enum ReportFailureReason {
        LLM_UNAVAILABLE("LLM service is not available"),
        API_RATE_LIMIT("API rate limit exceeded"),
        INVALID_PROMPT("Prompt template is invalid"),
        EMPTY_DATA("No prediction data to analyze"),
        GENERATION_ERROR("Error during text generation"),
        EXPORT_FAILED("Failed to export report to file");

        private final String description;

        ReportFailureReason(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * Constructs a report generation exception with message.
     * @param message Error message
     */
    public ReportGenerationException(String message) {
        super(message);
        this.reportType = null;
        this.reason = ReportFailureReason.GENERATION_ERROR;
    }

    /**
     * Constructs a report generation exception with message and cause.
     * @param message Error message
     * @param cause Root cause
     */
    public ReportGenerationException(String message, Throwable cause) {
        super(message, cause);
        this.reportType = null;
        this.reason = ReportFailureReason.GENERATION_ERROR;
    }

    /**
     * Constructs a fully detailed report generation exception.
     * @param message Error message
     * @param cause Root cause
     * @param reportType Type of report being generated
     * @param reason Failure reason
     */
    public ReportGenerationException(String message, Throwable cause,
                                      MarketReport.ReportType reportType, 
                                      ReportFailureReason reason) {
        super(message, cause, "REPORT-001", ErrorSeverity.MEDIUM);
        this.reportType = reportType;
        this.reason = reason;
    }

    /**
     * Gets the report type.
     * @return ReportType or null
     */
    public MarketReport.ReportType getReportType() {
        return reportType;
    }

    /**
     * Gets the failure reason.
     * @return ReportFailureReason enum value
     */
    public ReportFailureReason getReason() {
        return reason;
    }

    /**
     * Creates an LLM unavailable exception.
     * @param reportType Type of report being generated
     * @return ReportGenerationException instance
     */
    public static ReportGenerationException llmUnavailable(MarketReport.ReportType reportType) {
        return new ReportGenerationException(
            "LLM service is not available for " + reportType.getEnglishName(),
            null,
            reportType,
            ReportFailureReason.LLM_UNAVAILABLE
        );
    }

    /**
     * Creates a rate limit exception.
     * @param retryAfterSeconds Seconds to wait before retry
     * @return ReportGenerationException instance
     */
    public static ReportGenerationException rateLimitExceeded(long retryAfterSeconds) {
        return new ReportGenerationException(
            "API rate limit exceeded. Retry after " + retryAfterSeconds + " seconds",
            null,
            null,
            ReportFailureReason.API_RATE_LIMIT
        );
    }

    /**
     * Creates an empty data exception.
     * @param reportType Type of report being generated
     * @return ReportGenerationException instance
     */
    public static ReportGenerationException emptyData(MarketReport.ReportType reportType) {
        return new ReportGenerationException(
            "No prediction data available for " + reportType.getEnglishName(),
            null,
            reportType,
            ReportFailureReason.EMPTY_DATA
        );
    }

    @Override
    public String toLogFormat() {
        String type = reportType != null ? reportType.getEnglishName() : "N/A";
        return String.format("[%s] [%s] Report: %s, Reason: %s - %s",
            getErrorCode(), getSeverity().name(), type, 
            reason.getDescription(), getMessage());
    }
}

