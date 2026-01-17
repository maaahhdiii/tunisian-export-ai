package tn.isg.economics.dashboard.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tn.isg.economics.model.ProductType;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Dashboard statistics data model.
 * Contains aggregated statistics for the dashboard display.
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatistics {

    // Overall statistics
    private double averagePrice;
    private double minPrice;
    private double maxPrice;
    private double standardDeviation;
    private double averageConfidence;
    private int totalPredictions;
    private int totalRecords;

    // Product-wise distribution (Product name -> percentage)
    private Map<String, Double> productDistribution;

    // Country-wise distribution (Country -> count)
    private Map<String, Integer> countryDistribution;

    // Product-specific statistics (Product -> average price)
    private Map<ProductType, Double> productAveragePrices;

    // Time series data (Date -> average price)
    private Map<String, Double> timeSeriesData;

    // Model performance metrics
    private Map<String, Double> modelMetrics;

    // Last update timestamp
    private LocalDateTime lastUpdated;

    // Market trend indicator
    private String marketTrend; // "RISING", "STABLE", "FALLING"
    private double trendPercentage;
}
