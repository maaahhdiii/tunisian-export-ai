package tn.isg.economics.dashboard.util;

import java.util.Map;

/**
 * Strategy interface for different chart rendering strategies.
 * Part of the Strategy design pattern implementation.
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
@FunctionalInterface
public interface ChartStrategy {

    /**
     * Renders a chart in console/text format.
     *
     * @param data   Chart data (label -> value)
     * @param width  Chart width in characters
     * @param height Chart height in lines
     * @return Rendered chart as string
     */
    String renderChart(Map<String, Double> data, int width, int height);
}
