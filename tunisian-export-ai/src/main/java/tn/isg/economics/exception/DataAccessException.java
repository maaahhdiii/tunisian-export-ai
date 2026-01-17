package tn.isg.economics.exception;

/**
 * Exception thrown when data access operations fail.
 * Covers database, file, and API data retrieval errors.
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
public class DataAccessException extends EconomicIntelligenceException {

    private final String dataSource;
    private final DataOperation operation;

    /**
     * Enumeration of data operations that can fail.
     */
    public enum DataOperation {
        READ("Data read operation"),
        WRITE("Data write operation"),
        UPDATE("Data update operation"),
        DELETE("Data delete operation"),
        QUERY("Data query operation"),
        CONNECT("Data source connection");

        private final String description;

        DataOperation(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * Constructs a data access exception with message.
     * @param message Error message
     */
    public DataAccessException(String message) {
        super(message);
        this.dataSource = "Unknown";
        this.operation = DataOperation.READ;
    }

    /**
     * Constructs a data access exception with message and cause.
     * @param message Error message
     * @param cause Root cause
     */
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
        this.dataSource = "Unknown";
        this.operation = DataOperation.READ;
    }

    /**
     * Constructs a fully detailed data access exception.
     * @param message Error message
     * @param cause Root cause
     * @param dataSource Name of the data source
     * @param operation Operation that failed
     */
    public DataAccessException(String message, Throwable cause,
                               String dataSource, DataOperation operation) {
        super(message, cause, "DATA-001", 
              operation == DataOperation.CONNECT 
                  ? ErrorSeverity.CRITICAL 
                  : ErrorSeverity.HIGH);
        this.dataSource = dataSource;
        this.operation = operation;
    }

    /**
     * Gets the data source name.
     * @return Data source name
     */
    public String getDataSource() {
        return dataSource;
    }

    /**
     * Gets the failed operation.
     * @return DataOperation enum value
     */
    public DataOperation getOperation() {
        return operation;
    }

    /**
     * Creates a connection failed exception.
     * @param dataSource Name of the data source
     * @param cause Root cause
     * @return DataAccessException instance
     */
    public static DataAccessException connectionFailed(String dataSource, Throwable cause) {
        return new DataAccessException(
            "Failed to connect to data source: " + dataSource,
            cause,
            dataSource,
            DataOperation.CONNECT
        );
    }

    /**
     * Creates a read failed exception.
     * @param dataSource Name of the data source
     * @param cause Root cause
     * @return DataAccessException instance
     */
    public static DataAccessException readFailed(String dataSource, Throwable cause) {
        return new DataAccessException(
            "Failed to read from data source: " + dataSource,
            cause,
            dataSource,
            DataOperation.READ
        );
    }

    @Override
    public String toLogFormat() {
        return String.format("[%s] [%s] Source: %s, Operation: %s - %s",
            getErrorCode(), getSeverity().name(), dataSource, 
            operation.getDescription(), getMessage());
    }
}

