package tn.isg.economics.dashboard.util;

/**
 * Factory for creating chart strategies.
 * Implements the Factory design pattern.
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
public class ChartFactory {

    /**
     * Chart types supported by the factory.
     */
    public enum ChartType {
        BAR,
        LINE,
        PIE
    }

    /**
     * Creates a chart strategy based on the specified type.
     *
     * @param type Chart type
     * @return Chart strategy instance
     * @throws IllegalArgumentException if type is not supported
     */
    public static ChartStrategy createChart(ChartType type) {
        return switch (type) {
            case BAR -> new BarChartStrategy();
            case LINE -> new LineChartStrategy();
            case PIE -> new PieChartStrategy();
        };
    }

    /**
     * Creates a chart strategy from string type name.
     *
     * @param typeName Type name (case-insensitive)
     * @return Chart strategy instance
     */
    public static ChartStrategy createChart(String typeName) {
        try {
            ChartType type = ChartType.valueOf(typeName.toUpperCase());
            return createChart(type);
        } catch (IllegalArgumentException e) {
            // Default to bar chart
            return new BarChartStrategy();
        }
    }
}
