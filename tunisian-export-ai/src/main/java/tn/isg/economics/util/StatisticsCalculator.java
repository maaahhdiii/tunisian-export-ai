package tn.isg.economics.util;

import tn.isg.economics.model.*;

import java.util.*;
import java.util.function.ToDoubleFunction;
import java.util.stream.Collectors;

/**
 * Utility class for statistical calculations on export and prediction data.
 * Provides methods for descriptive statistics, aggregations, and analysis.
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
public class StatisticsCalculator {

    /**
     * Calculates comprehensive statistics for a list of numeric values.
     *
     * @param values List of values
     * @return DescriptiveStatistics record
     */
    public static DescriptiveStatistics calculateStatistics(List<Double> values) {
        if (values == null || values.isEmpty()) {
            return new DescriptiveStatistics(0, 0, 0, 0, 0, 0, 0, 0);
        }
        
        DoubleSummaryStatistics stats = values.stream()
            .mapToDouble(Double::doubleValue)
            .summaryStatistics();
        
        double mean = stats.getAverage();
        
        // Calculate variance and standard deviation
        double variance = values.stream()
            .mapToDouble(v -> Math.pow(v - mean, 2))
            .average()
            .orElse(0);
        double stdDev = Math.sqrt(variance);
        
        // Calculate median
        List<Double> sorted = values.stream().sorted().toList();
        double median;
        int size = sorted.size();
        if (size % 2 == 0) {
            median = (sorted.get(size / 2 - 1) + sorted.get(size / 2)) / 2;
        } else {
            median = sorted.get(size / 2);
        }
        
        return new DescriptiveStatistics(
            stats.getCount(),
            mean,
            median,
            stats.getMin(),
            stats.getMax(),
            stdDev,
            variance,
            stats.getSum()
        );
    }

    /**
     * Calculates price statistics by product type.
     *
     * @param exports List of export data
     * @return Map of product type to statistics
     */
    public static Map<ProductType, DescriptiveStatistics> priceStatsByProduct(
            List<ExportData> exports) {
        return exports.stream()
            .collect(Collectors.groupingBy(
                ExportData::productType,
                Collectors.collectingAndThen(
                    Collectors.mapping(ExportData::pricePerTon, Collectors.toList()),
                    StatisticsCalculator::calculateStatistics
                )
            ));
    }

    /**
     * Calculates total export value by destination country.
     *
     * @param exports List of export data
     * @return Map of country to total value
     */
    public static Map<DestinationCountry, Double> totalValueByCountry(List<ExportData> exports) {
        return exports.stream()
            .collect(Collectors.groupingBy(
                ExportData::destinationCountry,
                Collectors.summingDouble(ExportData::getTotalValue)
            ));
    }

    /**
     * Calculates average confidence by product type.
     *
     * @param predictions List of predictions
     * @return Map of product type to average confidence
     */
    public static Map<ProductType, Double> avgConfidenceByProduct(
            List<PricePrediction> predictions) {
        return predictions.stream()
            .collect(Collectors.groupingBy(
                PricePrediction::productType,
                Collectors.averagingDouble(PricePrediction::confidence)
            ));
    }

    /**
     * Calculates the correlation coefficient between two sets of values.
     *
     * @param x First set of values
     * @param y Second set of values
     * @return Pearson correlation coefficient
     */
    public static double calculateCorrelation(List<Double> x, List<Double> y) {
        if (x.size() != y.size() || x.isEmpty()) {
            return 0;
        }
        
        int n = x.size();
        double sumX = x.stream().mapToDouble(Double::doubleValue).sum();
        double sumY = y.stream().mapToDouble(Double::doubleValue).sum();
        double sumXY = 0;
        double sumX2 = 0;
        double sumY2 = 0;
        
        for (int i = 0; i < n; i++) {
            sumXY += x.get(i) * y.get(i);
            sumX2 += x.get(i) * x.get(i);
            sumY2 += y.get(i) * y.get(i);
        }
        
        double numerator = n * sumXY - sumX * sumY;
        double denominator = Math.sqrt((n * sumX2 - sumX * sumX) * (n * sumY2 - sumY * sumY));
        
        return denominator == 0 ? 0 : numerator / denominator;
    }

    /**
     * Calculates moving average for a list of values.
     *
     * @param values List of values
     * @param windowSize Moving average window size
     * @return List of moving averages
     */
    public static List<Double> calculateMovingAverage(List<Double> values, int windowSize) {
        if (values.size() < windowSize) {
            return new ArrayList<>();
        }
        
        List<Double> movingAverages = new ArrayList<>();
        double sum = 0;
        
        // Initialize first window
        for (int i = 0; i < windowSize; i++) {
            sum += values.get(i);
        }
        movingAverages.add(sum / windowSize);
        
        // Slide window
        for (int i = windowSize; i < values.size(); i++) {
            sum = sum - values.get(i - windowSize) + values.get(i);
            movingAverages.add(sum / windowSize);
        }
        
        return movingAverages;
    }

    /**
     * Calculates percentile value.
     *
     * @param values List of values
     * @param percentile Percentile (0-100)
     * @return Percentile value
     */
    public static double calculatePercentile(List<Double> values, double percentile) {
        if (values.isEmpty()) return 0;
        
        List<Double> sorted = values.stream().sorted().toList();
        int index = (int) Math.ceil(percentile / 100.0 * sorted.size()) - 1;
        index = Math.max(0, Math.min(index, sorted.size() - 1));
        
        return sorted.get(index);
    }

    /**
     * Groups exports by season and calculates average price.
     *
     * @param exports List of export data
     * @return Map of season to average price
     */
    public static Map<Season, Double> avgPriceBySeason(List<ExportData> exports) {
        return exports.stream()
            .collect(Collectors.groupingBy(
                ExportData::getSeason,
                Collectors.averagingDouble(ExportData::pricePerTon)
            ));
    }

    /**
     * Calculates year-over-year growth rate.
     *
     * @param currentValue Current period value
     * @param previousValue Previous period value
     * @return Growth rate as percentage
     */
    public static double calculateGrowthRate(double currentValue, double previousValue) {
        if (previousValue == 0) return 0;
        return ((currentValue - previousValue) / previousValue) * 100;
    }

    /**
     * Aggregates export data by month.
     *
     * @param exports List of export data
     * @return Map of year-month to aggregated values
     */
    public static Map<String, MonthlyAggregate> aggregateByMonth(List<ExportData> exports) {
        Map<String, List<ExportData>> grouped = exports.stream()
            .collect(Collectors.groupingBy(
                e -> e.date().getYear() + "-" + String.format("%02d", e.date().getMonthValue())
            ));
        
        Map<String, MonthlyAggregate> result = new TreeMap<>();
        
        for (Map.Entry<String, List<ExportData>> entry : grouped.entrySet()) {
            List<ExportData> monthData = entry.getValue();
            
            double totalVolume = monthData.stream().mapToDouble(ExportData::volume).sum();
            double totalValue = monthData.stream().mapToDouble(ExportData::getTotalValue).sum();
            double avgPrice = monthData.stream().mapToDouble(ExportData::pricePerTon).average().orElse(0);
            
            result.put(entry.getKey(), new MonthlyAggregate(
                entry.getKey(),
                monthData.size(),
                totalVolume,
                totalValue,
                avgPrice
            ));
        }
        
        return result;
    }

    /**
     * Extracts a numeric property from objects for statistics.
     *
     * @param items List of items
     * @param extractor Function to extract numeric value
     * @param <T> Type of items
     * @return List of extracted values
     */
    public static <T> List<Double> extractValues(List<T> items, ToDoubleFunction<T> extractor) {
        return items.stream()
            .mapToDouble(extractor)
            .boxed()
            .toList();
    }

    /**
     * Record for descriptive statistics.
     */
    public record DescriptiveStatistics(
        long count,
        double mean,
        double median,
        double min,
        double max,
        double stdDev,
        double variance,
        double sum
    ) {
        public String toFormattedString() {
            return String.format(
                "Count: %d, Mean: %.2f, Median: %.2f, Min: %.2f, Max: %.2f, StdDev: %.2f",
                count, mean, median, min, max, stdDev
            );
        }
    }

    /**
     * Record for monthly aggregate data.
     */
    public record MonthlyAggregate(
        String yearMonth,
        int transactionCount,
        double totalVolume,
        double totalValue,
        double averagePrice
    ) {
        public String toFormattedString() {
            return String.format(
                "%s: %d transactions, %.2f tons, %.2f TND total, %.2f TND/ton avg",
                yearMonth, transactionCount, totalVolume, totalValue, averagePrice
            );
        }
    }
}

