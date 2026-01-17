package tn.isg.economics.model;

/**
 * Enumeration representing market condition indicators for agricultural exports.
 * Used to classify market trends and volatility levels.
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
public enum MarketIndicator {
    STABLE("Stable", 0, "Market conditions are steady with minimal fluctuation"),
    VOLATILE("Volatile", 1, "High price variability and uncertain conditions"),
    RISING("Rising", 2, "Upward price trend with positive momentum"),
    FALLING("Falling", 3, "Downward price trend with negative pressure"),
    UNPREDICTABLE("Unpredictable", 4, "Market conditions cannot be reliably forecast");

    private final String displayName;
    private final int code;
    private final String description;

    /**
     * Constructs a MarketIndicator with display properties.
     *
     * @param displayName Human-readable name
     * @param code Numeric code for ML models
     * @param description Detailed description
     */
    MarketIndicator(String displayName, int code, String description) {
        this.displayName = displayName;
        this.code = code;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Determines if this indicator suggests favorable export conditions.
     * @return true if conditions are favorable for export
     */
    public boolean isFavorableForExport() {
        return this == STABLE || this == RISING;
    }

    /**
     * Gets a risk level associated with this indicator.
     * @return Risk level from 0 (low) to 100 (high)
     */
    public int getRiskLevel() {
        return switch (this) {
            case STABLE -> 10;
            case RISING -> 20;
            case FALLING -> 60;
            case VOLATILE -> 80;
            case UNPREDICTABLE -> 95;
        };
    }

    /**
     * Creates a MarketIndicator from a numeric code.
     *
     * @param code Numeric code
     * @return Corresponding MarketIndicator
     */
    public static MarketIndicator fromCode(int code) {
        for (MarketIndicator indicator : values()) {
            if (indicator.code == code) {
                return indicator;
            }
        }
        return UNPREDICTABLE;
    }
}

