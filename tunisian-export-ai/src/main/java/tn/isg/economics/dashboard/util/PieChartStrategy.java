package tn.isg.economics.dashboard.util;

import java.util.Map;

/**
 * Pie chart rendering strategy (console-based).
 * Concrete implementation of ChartStrategy.
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
public class PieChartStrategy implements ChartStrategy {

    @Override
    public String renderChart(Map<String, Double> data, int width, int height) {
        if (data == null || data.isEmpty()) {
            return "No data to display";
        }

        StringBuilder chart = new StringBuilder();

        // Calculate total
        double total = data.values().stream()
                .mapToDouble(Double::doubleValue)
                .sum();

        if (total == 0) {
            return "No data to display (total is 0)";
        }

        chart.append("╔════════════════════════════════════════════════════════╗\n");
        chart.append("║                    PIE CHART                           ║\n");
        chart.append("╠════════════════════════════════════════════════════════╣\n");

        // Render each segment
        for (Map.Entry<String, Double> entry : data.entrySet()) {
            String label = entry.getKey();
            double value = entry.getValue();
            double percentage = (value / total) * 100.0;
            int barLength = (int) (percentage / 2); // Scale for display

            chart.append(String.format("║ %-20s ", label));
            chart.append("█".repeat(Math.max(0, Math.min(barLength, 20))));
            chart.append(String.format(" %5.1f%% ", percentage));
            chart.append("║\n");
        }

        chart.append("╚════════════════════════════════════════════════════════╝\n");
        chart.append(String.format("Total: %.2f\n", total));

        return chart.toString();
    }
}
