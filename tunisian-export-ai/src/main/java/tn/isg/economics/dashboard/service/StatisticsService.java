package tn.isg.economics.dashboard.service;

import lombok.extern.slf4j.Slf4j;
import tn.isg.economics.dashboard.model.DashboardStatistics;
import tn.isg.economics.model.ExportData;
import tn.isg.economics.model.PricePrediction;
import tn.isg.economics.model.ProductType;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Statistics service for dashboard.
 * Calculates various statistics from export data and predictions.
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
@Slf4j
public class StatisticsService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM");

    /**
     * Calculates comprehensive statistics from predictions.
     *
     * @param predictions List of price predictions
     * @return Dashboard statistics
     */
    public DashboardStatistics calculateStatistics(List<PricePrediction> predictions) {
        return calculateFilteredStatistics(predictions, p -> true);
    }

    /**
     * Calculates filtered statistics.
     *
     * @param predictions List of predictions
     * @param filter      Filter predicate
     * @return Filtered statistics
     */
    public DashboardStatistics calculateFilteredStatistics(
            List<PricePrediction> predictions,
            Predicate<PricePrediction> filter) {

        List<PricePrediction> filtered = predictions.stream()
                .filter(filter)
                .collect(Collectors.toList());

        if (filtered.isEmpty()) {
            return createEmptyStatistics();
        }

        // Calculate basic statistics
        DoubleSummaryStatistics priceStats = filtered.stream()
                .mapToDouble(PricePrediction::predictedPrice)
                .summaryStatistics();

        double avgConfidence = filtered.stream()
                .mapToDouble(PricePrediction::confidence)
                .average()
                .orElse(0.0);

        // Calculate standard deviation
        double mean = priceStats.getAverage();
        double variance = filtered.stream()
                .mapToDouble(p -> Math.pow(p.predictedPrice() - mean, 2))
                .average()
                .orElse(0.0);
        double stdDev = Math.sqrt(variance);

        // Build product distribution
        Map<String, Double> productDist = calculateProductDistribution(filtered);

        // Build product average prices
        Map<ProductType, Double> productAvgPrices = calculateProductAveragePrices(filtered);

        // Build time series data
        Map<String, Double> timeSeries = calculateTimeSeriesData(filtered);

        // Calculate market trend
        String trend = calculateMarketTrend(filtered);
        double trendPercentage = calculateTrendPercentage(filtered);

        return DashboardStatistics.builder()
                .averagePrice(priceStats.getAverage())
                .minPrice(priceStats.getMin())
                .maxPrice(priceStats.getMax())
                .standardDeviation(stdDev)
                .averageConfidence(avgConfidence)
                .totalPredictions(filtered.size())
                .totalRecords(predictions.size())
                .productDistribution(productDist)
                .productAveragePrices(productAvgPrices)
                .timeSeriesData(timeSeries)
                .marketTrend(trend)
                .trendPercentage(trendPercentage)
                .lastUpdated(LocalDateTime.now())
                .build();
    }

    /**
     * Calculates product distribution percentages.
     */
    private Map<String, Double> calculateProductDistribution(List<PricePrediction> predictions) {
        Map<ProductType, Long> counts = predictions.stream()
                .collect(Collectors.groupingBy(
                        PricePrediction::productType,
                        Collectors.counting()));

        long total = predictions.size();
        Map<String, Double> distribution = new LinkedHashMap<>();

        for (Map.Entry<ProductType, Long> entry : counts.entrySet()) {
            double percentage = (entry.getValue() * 100.0) / total;
            distribution.put(entry.getKey().getFrenchName(), percentage);
        }

        return distribution;
    }

    /**
     * Calculates average prices per product.
     */
    private Map<ProductType, Double> calculateProductAveragePrices(List<PricePrediction> predictions) {
        return predictions.stream()
                .collect(Collectors.groupingBy(
                        PricePrediction::productType,
                        Collectors.averagingDouble(PricePrediction::predictedPrice)));
    }

    /**
     * Calculates time series data (monthly averages).
     */
    private Map<String, Double> calculateTimeSeriesData(List<PricePrediction> predictions) {
        Map<String, List<Double>> groupedByMonth = predictions.stream()
                .collect(Collectors.groupingBy(
                        p -> p.predictionDate().format(DATE_FORMAT),
                        Collectors.mapping(PricePrediction::predictedPrice, Collectors.toList())));

        Map<String, Double> timeSeries = new TreeMap<>();
        for (Map.Entry<String, List<Double>> entry : groupedByMonth.entrySet()) {
            double avg = entry.getValue().stream()
                    .mapToDouble(Double::doubleValue)
                    .average()
                    .orElse(0.0);
            timeSeries.put(entry.getKey(), avg);
        }

        return timeSeries;
    }

    /**
     * Calculates overall market trend.
     */
    private String calculateMarketTrend(List<PricePrediction> predictions) {
        if (predictions.size() < 2) {
            return "STABLE";
        }

        // Sort by date and compare first half to second half
        List<PricePrediction> sorted = predictions.stream()
                .sorted(Comparator.comparing(PricePrediction::predictionDate))
                .collect(Collectors.toList());

        int mid = sorted.size() / 2;
        double firstHalfAvg = sorted.subList(0, mid).stream()
                .mapToDouble(PricePrediction::predictedPrice)
                .average()
                .orElse(0.0);

        double secondHalfAvg = sorted.subList(mid, sorted.size()).stream()
                .mapToDouble(PricePrediction::predictedPrice)
                .average()
                .orElse(0.0);

        double change = ((secondHalfAvg - firstHalfAvg) / firstHalfAvg) * 100;

        if (change > 2.0)
            return "RISING";
        if (change < -2.0)
            return "FALLING";
        return "STABLE";
    }

    /**
     * Calculates trend percentage.
     */
    private double calculateTrendPercentage(List<PricePrediction> predictions) {
        if (predictions.size() < 2) {
            return 0.0;
        }

        List<PricePrediction> sorted = predictions.stream()
                .sorted(Comparator.comparing(PricePrediction::predictionDate))
                .collect(Collectors.toList());

        int mid = sorted.size() / 2;
        double firstHalfAvg = sorted.subList(0, mid).stream()
                .mapToDouble(PricePrediction::predictedPrice)
                .average()
                .orElse(0.0);

        double secondHalfAvg = sorted.subList(mid, sorted.size()).stream()
                .mapToDouble(PricePrediction::predictedPrice)
                .average()
                .orElse(0.0);

        return ((secondHalfAvg - firstHalfAvg) / firstHalfAvg) * 100;
    }

    /**
     * Creates empty statistics object.
     */
    private DashboardStatistics createEmptyStatistics() {
        return DashboardStatistics.builder()
                .averagePrice(0.0)
                .minPrice(0.0)
                .maxPrice(0.0)
                .standardDeviation(0.0)
                .averageConfidence(0.0)
                .totalPredictions(0)
                .totalRecords(0)
                .productDistribution(new HashMap<>())
                .productAveragePrices(new EnumMap<>(ProductType.class))
                .timeSeriesData(new HashMap<>())
                .marketTrend("STABLE")
                .trendPercentage(0.0)
                .lastUpdated(LocalDateTime.now())
                .build();
    }

    /**
     * Gets time series data for a specific grouping.
     *
     * @param predictions List of predictions
     * @param groupingKey Grouping key (e.g., "month", "week")
     * @return Time series data
     */
    public Map<String, Double> getTimeSeriesData(
            List<PricePrediction> predictions,
            String groupingKey) {

        // For simplicity, always group by month
        return calculateTimeSeriesData(predictions);
    }
}
