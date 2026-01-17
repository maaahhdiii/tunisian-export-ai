package tn.isg.economics.service;

import tn.isg.economics.model.ExportData;
import tn.isg.economics.model.ProductType;
import tn.isg.economics.model.DestinationCountry;
import tn.isg.economics.model.MarketIndicator;

import java.time.LocalDate;
import java.util.function.Predicate;

/**
 * Functional interface for filtering export data.
 * Extends Predicate with domain-specific factory methods.
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
@FunctionalInterface
public interface ExportFilter extends Predicate<ExportData> {

    /**
     * Creates a filter for a specific product type.
     *
     * @param productType Product type to filter by
     * @return Filter for the specified product
     */
    static ExportFilter byProduct(ProductType productType) {
        return data -> data.productType() == productType;
    }

    /**
     * Creates a filter for a specific destination country.
     *
     * @param country Country to filter by
     * @return Filter for the specified country
     */
    static ExportFilter byCountry(DestinationCountry country) {
        return data -> data.destinationCountry() == country;
    }

    /**
     * Creates a filter for EU member countries only.
     *
     * @return Filter for EU destinations
     */
    static ExportFilter euOnly() {
        return data -> data.destinationCountry().isEuMember();
    }

    /**
     * Creates a filter for a date range.
     *
     * @param startDate Start of date range (inclusive)
     * @param endDate End of date range (inclusive)
     * @return Filter for the date range
     */
    static ExportFilter byDateRange(LocalDate startDate, LocalDate endDate) {
        return data -> !data.date().isBefore(startDate) && !data.date().isAfter(endDate);
    }

    /**
     * Creates a filter for minimum price.
     *
     * @param minPrice Minimum price per ton
     * @return Filter for prices above minimum
     */
    static ExportFilter minPrice(double minPrice) {
        return data -> data.pricePerTon() >= minPrice;
    }

    /**
     * Creates a filter for maximum price.
     *
     * @param maxPrice Maximum price per ton
     * @return Filter for prices below maximum
     */
    static ExportFilter maxPrice(double maxPrice) {
        return data -> data.pricePerTon() <= maxPrice;
    }

    /**
     * Creates a filter for price range.
     *
     * @param minPrice Minimum price per ton
     * @param maxPrice Maximum price per ton
     * @return Filter for prices within range
     */
    static ExportFilter priceRange(double minPrice, double maxPrice) {
        return minPrice(minPrice).and(maxPrice(maxPrice));
    }

    /**
     * Creates a filter for minimum volume.
     *
     * @param minVolume Minimum volume in tons
     * @return Filter for volumes above minimum
     */
    static ExportFilter minVolume(double minVolume) {
        return data -> data.volume() >= minVolume;
    }

    /**
     * Creates a filter for high-value exports.
     *
     * @param threshold Value threshold
     * @return Filter for high-value exports
     */
    static ExportFilter highValue(double threshold) {
        return data -> data.getTotalValue() >= threshold;
    }

    /**
     * Creates a filter for specific market indicator.
     *
     * @param indicator Market indicator to filter by
     * @return Filter for the specified indicator
     */
    static ExportFilter byIndicator(MarketIndicator indicator) {
        return data -> data.indicator() == indicator;
    }

    /**
     * Creates a filter for favorable market conditions.
     *
     * @return Filter for favorable indicators (STABLE or RISING)
     */
    static ExportFilter favorableMarket() {
        return data -> data.indicator().isFavorableForExport();
    }

    /**
     * Creates a filter for premium quality exports.
     *
     * @param minQuality Minimum quality grade (1-5)
     * @return Filter for quality above minimum
     */
    static ExportFilter premiumQuality(int minQuality) {
        return data -> data.quality() >= minQuality;
    }

    /**
     * Creates a filter for a specific year.
     *
     * @param year Year to filter by
     * @return Filter for the specified year
     */
    static ExportFilter byYear(int year) {
        return data -> data.getYear() == year;
    }

    /**
     * Creates a filter for premium products only.
     *
     * @return Filter for premium export products
     */
    static ExportFilter premiumProducts() {
        return data -> data.productType().isPremiumExport();
    }

    /**
     * Creates a filter that accepts all data.
     *
     * @return Filter that accepts everything
     */
    static ExportFilter all() {
        return data -> true;
    }

    /**
     * Creates a filter that rejects all data.
     *
     * @return Filter that rejects everything
     */
    static ExportFilter none() {
        return data -> false;
    }

    /**
     * Combines this filter with another using AND logic.
     *
     * @param other Other filter
     * @return Combined filter
     */
    default ExportFilter and(ExportFilter other) {
        return data -> test(data) && other.test(data);
    }

    /**
     * Combines this filter with another using OR logic.
     *
     * @param other Other filter
     * @return Combined filter
     */
    default ExportFilter or(ExportFilter other) {
        return data -> test(data) || other.test(data);
    }

    /**
     * Negates this filter.
     *
     * @return Negated filter
     */
    @Override
    default ExportFilter negate() {
        return data -> !test(data);
    }
}

