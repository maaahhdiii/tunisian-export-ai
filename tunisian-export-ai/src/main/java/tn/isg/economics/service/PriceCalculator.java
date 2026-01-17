package tn.isg.economics.service;

import tn.isg.economics.model.ExportData;
import tn.isg.economics.model.ProductType;
import tn.isg.economics.model.Season;

/**
 * Functional interface for calculating prices based on various factors.
 * Used for applying adjustments and transformations to base prices.
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
@FunctionalInterface
public interface PriceCalculator {

    /**
     * Calculates an adjusted price.
     *
     * @param basePrice The base price
     * @param exportData The export data for context
     * @return Calculated price
     */
    double calculate(double basePrice, ExportData exportData);

    /**
     * Chains this calculator with another.
     *
     * @param after Calculator to apply after
     * @return Combined calculator
     */
    default PriceCalculator andThen(PriceCalculator after) {
        return (basePrice, data) -> after.calculate(calculate(basePrice, data), data);
    }

    /**
     * Creates a seasonal adjustment calculator.
     *
     * @return Calculator that applies seasonal factors
     */
    static PriceCalculator seasonalAdjustment() {
        return (basePrice, data) -> {
            Season season = data.getSeason();
            return basePrice * season.getPriceAdjustmentFactor();
        };
    }

    /**
     * Creates a quality adjustment calculator.
     *
     * @return Calculator that applies quality factors
     */
    static PriceCalculator qualityAdjustment() {
        return (basePrice, data) -> {
            double qualityMultiplier = 0.8 + (data.quality() * 0.1);
            return basePrice * qualityMultiplier;
        };
    }

    /**
     * Creates a destination market adjustment calculator.
     *
     * @return Calculator that applies market-specific factors
     */
    static PriceCalculator marketAdjustment() {
        return (basePrice, data) -> 
            basePrice * data.destinationCountry().getPriceMultiplier();
    }

    /**
     * Creates a volume discount calculator.
     *
     * @param discountThreshold Volume threshold for discount
     * @param discountRate Discount rate (e.g., 0.05 for 5%)
     * @return Calculator that applies volume discounts
     */
    static PriceCalculator volumeDiscount(double discountThreshold, double discountRate) {
        return (basePrice, data) -> {
            if (data.volume() >= discountThreshold) {
                return basePrice * (1 - discountRate);
            }
            return basePrice;
        };
    }

    /**
     * Creates a combined calculator with all standard adjustments.
     *
     * @return Calculator with seasonal, quality, and market adjustments
     */
    static PriceCalculator combined() {
        return seasonalAdjustment()
            .andThen(qualityAdjustment())
            .andThen(marketAdjustment());
    }

    /**
     * Creates an identity calculator (no adjustment).
     *
     * @return Calculator that returns base price unchanged
     */
    static PriceCalculator identity() {
        return (basePrice, data) -> basePrice;
    }
}

