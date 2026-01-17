package tn.isg.economics.dashboard.util;

import java.util.Map;

/**
 * Bar chart rendering strategy.
 * Concrete implementation of ChartStrategy.
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
public class BarChartStrategy implements ChartStrategy {

    @Override
    public String renderChart(Map<String, Double> data, int width, int height) {
        if (data == null || data.isEmpty()) {
            return "No data to display";
        }

        StringBuilder chart = new StringBuilder();

        // Find max value for scaling
        double maxValue = data.values().stream()
                .mapToDouble(Double::doubleValue)
                .max()
                .orElse(1.0);

        // Calculate bar width
        int maxLabelLength = data.keySet().stream()
                .mapToInt(String::length)
                .max()
                .orElse(10);

        int barWidth = width - maxLabelLength - 15; // Space for label + value + spacing

        // Render each bar
        for (Map.Entry<String, Double> entry : data.entrySet()) {
            String label = String.format("%-" + maxLabelLength + "s", entry.getKey());
            double value = entry.getValue();
            int barLength = (int) ((value / maxValue) * barWidth);

            chart.append(label).append(" │ ");
            chart.append("█".repeat(Math.max(0, barLength)));
            chart.append(String.format(" %.2f\n", value));
        }

        return chart.toString();
    }
}
