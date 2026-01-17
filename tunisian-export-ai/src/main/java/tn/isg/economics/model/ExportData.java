package tn.isg.economics.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Immutable record representing Tunisian agricultural export data.
 * Contains all relevant information about an export transaction.
 * 
 * @param id Unique identifier for the export record
 * @param date Date of the export transaction
 * @param productType Type of agricultural product
 * @param pricePerTon Price per ton in TND (Tunisian Dinar)
 * @param volume Volume exported in tons
 * @param destinationCountry Target export destination
 * @param indicator Current market indicator
 * @param exchangeRate Exchange rate at time of export (TND to EUR)
 * @param quality Quality grade (1-5, where 5 is premium)
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
public record ExportData(
    String id,
    LocalDate date,
    ProductType productType,
    double pricePerTon,
    double volume,
    DestinationCountry destinationCountry,
    MarketIndicator indicator,
    double exchangeRate,
    int quality
) {
    /**
     * Compact constructor with validation.
     */
    public ExportData {
        Objects.requireNonNull(id, "ID cannot be null");
        Objects.requireNonNull(date, "Date cannot be null");
        Objects.requireNonNull(productType, "Product type cannot be null");
        Objects.requireNonNull(destinationCountry, "Destination country cannot be null");
        Objects.requireNonNull(indicator, "Market indicator cannot be null");
        
        if (pricePerTon < 0) {
            throw new IllegalArgumentException("Price cannot be negative: " + pricePerTon);
        }
        if (volume < 0) {
            throw new IllegalArgumentException("Volume cannot be negative: " + volume);
        }
        if (exchangeRate <= 0) {
            throw new IllegalArgumentException("Exchange rate must be positive: " + exchangeRate);
        }
        if (quality < 1 || quality > 5) {
            throw new IllegalArgumentException("Quality must be between 1 and 5: " + quality);
        }
    }

    /**
     * Simplified constructor with default values.
     */
    public ExportData(String id, LocalDate date, ProductType productType, 
                      double pricePerTon, double volume, DestinationCountry destinationCountry) {
        this(id, date, productType, pricePerTon, volume, destinationCountry, 
             MarketIndicator.STABLE, 3.3, 3);
    }

    /**
     * Calculates the total value of this export transaction.
     * @return Total value in TND
     */
    public double getTotalValue() {
        return pricePerTon * volume;
    }

    /**
     * Calculates the total value in EUR.
     * @return Total value in EUR
     */
    public double getTotalValueEUR() {
        return getTotalValue() / exchangeRate;
    }

    /**
     * Gets the season when this export occurred.
     * @return The Season enum value
     */
    public Season getSeason() {
        return Season.fromMonth(date.getMonth());
    }

    /**
     * Calculates a quality-adjusted price.
     * @return Price adjusted for quality grade
     */
    public double getQualityAdjustedPrice() {
        double qualityMultiplier = 0.8 + (quality * 0.1); // Range: 0.9 to 1.3
        return pricePerTon * qualityMultiplier;
    }

    /**
     * Checks if this export is considered high-value.
     * @return true if total value exceeds 100,000 TND
     */
    public boolean isHighValueExport() {
        return getTotalValue() > 100_000;
    }

    /**
     * Gets year of export.
     * @return Export year
     */
    public int getYear() {
        return date.getYear();
    }

    /**
     * Gets month of export.
     * @return Export month (1-12)
     */
    public int getMonth() {
        return date.getMonthValue();
    }

    /**
     * Converts export data to a feature array for ML models.
     * @return Array of numeric features
     */
    public double[] toFeatureArray() {
        return new double[] {
            productType.ordinal(),
            pricePerTon,
            volume,
            destinationCountry.ordinal(),
            indicator.getCode(),
            exchangeRate,
            quality,
            date.getMonthValue(),
            date.getDayOfYear(),
            getSeason().ordinal()
        };
    }
}

