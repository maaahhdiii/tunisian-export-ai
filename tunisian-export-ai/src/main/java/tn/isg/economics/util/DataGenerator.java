package tn.isg.economics.util;

import lombok.extern.slf4j.Slf4j;
import tn.isg.economics.model.*;

import java.time.LocalDate;
import java.util.*;

/**
 * Utility class for generating synthetic export data for testing and demonstration.
 * Creates realistic Tunisian agricultural export data patterns.
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
@Slf4j
public class DataGenerator {

    private final Random random;
    private int idCounter = 0;

    /**
     * Constructs a data generator with a random seed.
     */
    public DataGenerator() {
        this.random = new Random();
    }

    /**
     * Constructs a data generator with a specific seed for reproducibility.
     *
     * @param seed Random seed
     */
    public DataGenerator(long seed) {
        this.random = new Random(seed);
    }

    /**
     * Generates a list of synthetic export data records.
     *
     * @param count Number of records to generate
     * @return List of ExportData records
     */
    public List<ExportData> generateExportData(int count) {
        return generateExportData(count, LocalDate.now().minusYears(2), LocalDate.now());
    }

    /**
     * Generates export data within a date range.
     *
     * @param count Number of records
     * @param startDate Start date
     * @param endDate End date
     * @return List of ExportData records
     */
    public List<ExportData> generateExportData(int count, LocalDate startDate, LocalDate endDate) {
        List<ExportData> data = new ArrayList<>(count);
        
        long daysBetween = java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate);
        
        for (int i = 0; i < count; i++) {
            // Random date within range
            LocalDate date = startDate.plusDays(random.nextLong(daysBetween + 1));
            
            // Random product type with weighted probability (olive oil and dates more common)
            ProductType productType = selectWeightedProductType();
            
            // Random destination country with weighted probability (EU more common)
            DestinationCountry country = selectWeightedCountry();
            
            // Generate price based on product base price with variations
            double pricePerTon = generatePrice(productType, date, country);
            
            // Generate volume (between 10 and 500 tons typically)
            double volume = 10 + random.nextDouble() * 490;
            
            // Random quality (1-5)
            int quality = 1 + random.nextInt(5);
            
            // Exchange rate (TND to EUR, typically around 3.0-3.5)
            double exchangeRate = 3.0 + random.nextDouble() * 0.5;
            
            // Market indicator based on price trend
            MarketIndicator indicator = determineIndicator(pricePerTon, productType);
            
            ExportData export = new ExportData(
                generateId(),
                date,
                productType,
                pricePerTon,
                volume,
                country,
                indicator,
                exchangeRate,
                quality
            );
            
            data.add(export);
        }
        
        // Sort by date
        data.sort(Comparator.comparing(ExportData::date));
        
        log.info("Generated {} synthetic export records", data.size());
        return data;
    }

    /**
     * Generates export data for a specific product type.
     *
     * @param productType Target product type
     * @param count Number of records
     * @return List of ExportData records
     */
    public List<ExportData> generateForProduct(ProductType productType, int count) {
        List<ExportData> data = new ArrayList<>(count);
        LocalDate startDate = LocalDate.now().minusYears(1);
        long daysBetween = 365;
        
        for (int i = 0; i < count; i++) {
            LocalDate date = startDate.plusDays(random.nextLong(daysBetween + 1));
            DestinationCountry country = selectWeightedCountry();
            double pricePerTon = generatePrice(productType, date, country);
            double volume = 10 + random.nextDouble() * 490;
            int quality = 1 + random.nextInt(5);
            double exchangeRate = 3.0 + random.nextDouble() * 0.5;
            MarketIndicator indicator = determineIndicator(pricePerTon, productType);
            
            data.add(new ExportData(
                generateId(), date, productType, pricePerTon, volume,
                country, indicator, exchangeRate, quality
            ));
        }
        
        return data;
    }

    /**
     * Selects a product type with realistic distribution.
     */
    private ProductType selectWeightedProductType() {
        double r = random.nextDouble();
        
        // Olive oil is Tunisia's main export
        if (r < 0.35) return ProductType.OLIVE_OIL;
        if (r < 0.55) return ProductType.DATES;
        if (r < 0.70) return ProductType.CITRUS_FRUITS;
        if (r < 0.80) return ProductType.TOMATOES;
        if (r < 0.88) return ProductType.PEPPERS;
        if (r < 0.93) return ProductType.ALMONDS;
        if (r < 0.96) return ProductType.FIGS;
        if (r < 0.98) return ProductType.POMEGRANATES;
        if (r < 0.99) return ProductType.PISTACHIOS;
        return ProductType.WHEAT;
    }

    /**
     * Selects a destination country with realistic distribution.
     */
    private DestinationCountry selectWeightedCountry() {
        double r = random.nextDouble();
        
        // EU countries are primary export destinations
        if (r < 0.20) return DestinationCountry.FRANCE;
        if (r < 0.35) return DestinationCountry.ITALY;
        if (r < 0.45) return DestinationCountry.SPAIN;
        if (r < 0.55) return DestinationCountry.GERMANY;
        if (r < 0.62) return DestinationCountry.LIBYA;
        if (r < 0.68) return DestinationCountry.ALGERIA;
        if (r < 0.73) return DestinationCountry.USA;
        if (r < 0.78) return DestinationCountry.UAE;
        if (r < 0.82) return DestinationCountry.SAUDI_ARABIA;
        if (r < 0.86) return DestinationCountry.UK;
        if (r < 0.89) return DestinationCountry.NETHERLANDS;
        if (r < 0.92) return DestinationCountry.BELGIUM;
        if (r < 0.95) return DestinationCountry.MOROCCO;
        if (r < 0.97) return DestinationCountry.JAPAN;
        return DestinationCountry.values()[random.nextInt(DestinationCountry.values().length)];
    }

    /**
     * Generates a realistic price based on various factors.
     */
    private double generatePrice(ProductType productType, LocalDate date, DestinationCountry country) {
        double basePrice = productType.getBasePrice();
        
        // Seasonal adjustment
        Season season = Season.fromMonth(date.getMonth());
        double seasonalFactor = season.getPriceAdjustmentFactor();
        
        // Destination premium
        double destinationFactor = country.getPriceMultiplier();
        
        // Random market fluctuation (±15%)
        double marketNoise = 0.85 + random.nextDouble() * 0.30;
        
        // Year-over-year trend (slight increase)
        int yearsFromBase = date.getYear() - 2020;
        double trendFactor = 1.0 + (yearsFromBase * 0.02);
        
        return basePrice * seasonalFactor * destinationFactor * marketNoise * trendFactor;
    }

    /**
     * Determines market indicator based on price relative to base.
     */
    private MarketIndicator determineIndicator(double price, ProductType productType) {
        double ratio = price / productType.getBasePrice();
        
        if (ratio > 1.2) return MarketIndicator.RISING;
        if (ratio > 1.05) return MarketIndicator.STABLE;
        if (ratio > 0.9) return MarketIndicator.VOLATILE;
        if (ratio > 0.75) return MarketIndicator.FALLING;
        return MarketIndicator.UNPREDICTABLE;
    }

    /**
     * Generates a unique ID.
     */
    private String generateId() {
        return String.format("EXP-%06d-%d", ++idCounter, System.currentTimeMillis() % 10000);
    }

    /**
     * Generates sample predictions from export data.
     *
     * @param exports Export data to base predictions on
     * @return List of predictions
     */
    public List<PricePrediction> generatePredictions(List<ExportData> exports) {
        List<PricePrediction> predictions = new ArrayList<>();
        
        for (ExportData export : exports) {
            // Generate prediction with some noise
            double predictedPrice = export.pricePerTon() * (0.9 + random.nextDouble() * 0.2);
            double confidence = 0.5 + random.nextDouble() * 0.4;
            
            PredictionStatus status = confidence > 0.7 
                ? PredictionStatus.COMPLETED 
                : PredictionStatus.LOW_CONFIDENCE;
            
            predictions.add(new PricePrediction(
                UUID.randomUUID().toString(),
                export.date().plusDays(30),
                export.productType(),
                export.destinationCountry(),
                predictedPrice,
                confidence,
                predictedPrice * 0.9,
                predictedPrice * 1.1,
                "DataGenerator",
                status,
                java.time.LocalDateTime.now()
            ));
        }
        
        return predictions;
    }

    /**
     * Generates a time series of prices for a single product.
     *
     * @param productType Product type
     * @param days Number of days
     * @return Map of date to price
     */
    public Map<LocalDate, Double> generatePriceTimeSeries(ProductType productType, int days) {
        Map<LocalDate, Double> series = new TreeMap<>();
        LocalDate startDate = LocalDate.now().minusDays(days);
        
        double currentPrice = productType.getBasePrice();
        
        for (int i = 0; i < days; i++) {
            LocalDate date = startDate.plusDays(i);
            
            // Random walk with seasonal influence
            Season season = Season.fromMonth(date.getMonth());
            double seasonalTarget = productType.getBasePrice() * season.getPriceAdjustmentFactor();
            
            // Move price towards seasonal target with noise
            double pull = (seasonalTarget - currentPrice) * 0.1;
            double noise = (random.nextDouble() - 0.5) * currentPrice * 0.02;
            
            currentPrice = currentPrice + pull + noise;
            currentPrice = Math.max(productType.getBasePrice() * 0.5, currentPrice);
            currentPrice = Math.min(productType.getBasePrice() * 2.0, currentPrice);
            
            series.put(date, currentPrice);
        }
        
        return series;
    }
}

