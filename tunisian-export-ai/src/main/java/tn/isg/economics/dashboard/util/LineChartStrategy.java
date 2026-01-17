package tn.isg.economics.dashboard.util;

import java.util.Map;
import java.util.TreeMap;

/**
 * Line chart rendering strategy.
 * Concrete implementation of ChartStrategy for time-series data.
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
public class LineChartStrategy implements ChartStrategy {

    @Override
    public String renderChart(Map<String, Double> data, int width, int height) {
        if (data == null || data.isEmpty()) {
            return "No data to display";
        }

        StringBuilder chart = new StringBuilder();

        // Sort data by key (for time series)
        Map<String, Double> sortedData = new TreeMap<>(data);

        // Find min and max values for scaling
        double maxValue = sortedData.values().stream()
                .mapToDouble(Double::doubleValue)
                .max()
                .orElse(100.0);

        double minValue = sortedData.values().stream()
                .mapToDouble(Double::doubleValue)
                .min()
                .orElse(0.0);

        // Create a simple ASCII line chart
        int chartHeight = Math.min(height, 15);
        double range = maxValue - minValue;
        if (range == 0)
            range = 1;

        // Build chart from top to bottom
        for (int row = chartHeight; row >= 0; row--) {
            double threshold = minValue + (range * row / chartHeight);
            chart.append(String.format("%8.2f │", threshold));

            for (Double value : sortedData.values()) {
                if (Math.abs(value - threshold) < (range / chartHeight)) {
                    chart.append(" ● ");
                } else if (value > threshold) {
                    chart.append(" │ ");
                } else {
                    chart.append("   ");
                }
            }
            chart.append("\n");
        }

        // Add x-axis labels
        chart.append("         └");
        chart.append("───".repeat(sortedData.size()));
        chart.append("\n          ");

        for (String label : sortedData.keySet()) {
            chart.append(String.format(" %-2s", label.substring(Math.max(0, label.length() - 2))));
        }
        chart.append("\n");

        return chart.toString();
    }
}
