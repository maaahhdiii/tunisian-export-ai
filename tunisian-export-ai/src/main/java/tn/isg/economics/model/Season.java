package tn.isg.economics.model;

import java.time.Month;

/**
 * Enumeration representing agricultural seasons in Tunisia.
 * Used for seasonal price adjustments and harvest timing.
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
public enum Season {
    SPRING("Spring", "Printemps", new Month[]{Month.MARCH, Month.APRIL, Month.MAY}, 0.95),
    SUMMER("Summer", "Été", new Month[]{Month.JUNE, Month.JULY, Month.AUGUST}, 1.10),
    AUTUMN("Autumn", "Automne", new Month[]{Month.SEPTEMBER, Month.OCTOBER, Month.NOVEMBER}, 1.05),
    WINTER("Winter", "Hiver", new Month[]{Month.DECEMBER, Month.JANUARY, Month.FEBRUARY}, 0.90);

    private final String englishName;
    private final String frenchName;
    private final Month[] months;
    private final double priceAdjustmentFactor;

    Season(String englishName, String frenchName, Month[] months, double priceAdjustmentFactor) {
        this.englishName = englishName;
        this.frenchName = frenchName;
        this.months = months;
        this.priceAdjustmentFactor = priceAdjustmentFactor;
    }

    public String getEnglishName() {
        return englishName;
    }

    public String getFrenchName() {
        return frenchName;
    }

    public Month[] getMonths() {
        return months.clone();
    }

    public double getPriceAdjustmentFactor() {
        return priceAdjustmentFactor;
    }

    /**
     * Determines the season for a given month.
     *
     * @param month The month to check
     * @return The corresponding Season
     */
    public static Season fromMonth(Month month) {
        for (Season season : values()) {
            for (Month m : season.months) {
                if (m == month) {
                    return season;
                }
            }
        }
        return WINTER; // Default fallback
    }

    /**
     * Checks if this season is peak export season.
     * @return true if this is a high-demand season
     */
    public boolean isPeakSeason() {
        return this == SUMMER || this == AUTUMN;
    }

    /**
     * Gets the seasonal price adjustment for a product.
     *
     * @param basePrice The base price
     * @return Adjusted price for this season
     */
    public double adjustPrice(double basePrice) {
        return basePrice * priceAdjustmentFactor;
    }
}

