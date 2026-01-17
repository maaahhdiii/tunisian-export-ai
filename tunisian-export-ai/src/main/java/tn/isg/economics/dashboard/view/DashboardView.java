package tn.isg.economics.dashboard.view;

import tn.isg.economics.dashboard.model.DashboardObserver;
import tn.isg.economics.dashboard.model.DashboardStatistics;
import tn.isg.economics.dashboard.util.ChartFactory;
import tn.isg.economics.dashboard.util.ChartStrategy;
import tn.isg.economics.model.ProductType;

import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * Enhanced console-based dashboard view with colors and beautiful UI.
 * Implements Observer pattern to receive updates.
 * Part of MVC architecture.
 * 
 * @author Tunisian Export AI System
 * @version 2.0 - Enhanced UI
 */
public class DashboardView implements DashboardObserver {

    // ANSI Color codes for beautiful console output
    private static final String RESET = "\u001B[0m";
    private static final String BLACK = "\u001B[30m";
    private static final String RED = "\u001B[31m";
    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String BLUE = "\u001B[34m";
    private static final String MAGENTA = "\u001B[35m";
    private static final String CYAN = "\u001B[36m";
    private static final String WHITE = "\u001B[37m";

    // Bright colors
    private static final String BRIGHT_RED = "\u001B[91m";
    private static final String BRIGHT_GREEN = "\u001B[92m";
    private static final String BRIGHT_YELLOW = "\u001B[93m";
    private static final String BRIGHT_BLUE = "\u001B[94m";
    private static final String BRIGHT_MAGENTA = "\u001B[95m";
    private static final String BRIGHT_CYAN = "\u001B[96m";
    private static final String BRIGHT_WHITE = "\u001B[97m";

    // Background colors
    private static final String BG_BLUE = "\u001B[44m";
    private static final String BG_CYAN = "\u001B[46m";
    private static final String BG_GREEN = "\u001B[42m";

    // Text styles
    private static final String BOLD = "\u001B[1m";
    private static final String UNDERLINE = "\u001B[4m";
    private static final String BLINK = "\u001B[5m";

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public void update(DashboardStatistics statistics) {
        displayStatistics(statistics);
    }

    /**
     * Displays comprehensive statistics with beautiful formatting.
     */
    public void displayStatistics(DashboardStatistics stats) {
        if (stats == null) {
            showError("No statistics available");
            return;
        }

        clearScreen();
        printAnimatedHeader();
        printOverallStatistics(stats);
        printMarketTrend(stats);
        printProductDistribution(stats);
        printProductAveragePrices(stats);
        printTimeSeriesChart(stats);
        printFooter(stats);
    }

    /**
     * Prints an animated, colorful header.
     */
    private void printAnimatedHeader() {
        System.out.println();
        // Top border with gradient effect
        System.out.println(BRIGHT_CYAN + "╔" + "═".repeat(78) + "╗" + RESET);

        // Title with gradient colors and styles
        System.out.println(BRIGHT_CYAN + "║" + RESET +
                BOLD + BG_BLUE + BRIGHT_WHITE +
                "        🌾 TUNISIA AGRICULTURAL EXPORT ANALYTICS DASHBOARD 🌾        " +
                RESET + BRIGHT_CYAN + "║" + RESET);

        System.out.println(BRIGHT_CYAN + "║" + RESET +
                BRIGHT_YELLOW + "           AI-Powered Market Intelligence & Predictions              " +
                RESET + BRIGHT_CYAN + "║" + RESET);

        // Bottom border
        System.out.println(BRIGHT_CYAN + "╚" + "═".repeat(78) + "╝" + RESET);
        System.out.println();
    }

    /**
     * Prints overall statistics with colors and icons.
     */
    private void printOverallStatistics(DashboardStatistics stats) {
        System.out.println(BOLD + BRIGHT_GREEN + "📊 OVERALL STATISTICS" + RESET);
        System.out.println(CYAN + "━".repeat(80) + RESET);

        printColoredStat("📈 Total Predictions", String.valueOf(stats.getTotalPredictions()), BRIGHT_BLUE);
        printColoredStat("📦 Total Records", String.valueOf(stats.getTotalRecords()), BRIGHT_BLUE);
        printColoredStat("💰 Average Price", String.format("$%.2f", stats.getAveragePrice()), BRIGHT_GREEN);
        printColoredStat("⬇️  Min Price", String.format("$%.2f", stats.getMinPrice()), YELLOW);
        printColoredStat("⬆️  Max Price", String.format("$%.2f", stats.getMaxPrice()), BRIGHT_YELLOW);
        printColoredStat("📊 Std Deviation", String.format("$%.2f", stats.getStandardDeviation()), MAGENTA);
        printColoredStat("🎯 Avg Confidence", String.format("%.1f%%", stats.getAverageConfidence() * 100), BRIGHT_CYAN);

        System.out.println();
    }

    /**
     * Prints a colored statistic line.
     */
    private void printColoredStat(String label, String value, String color) {
        System.out.printf("%s├─%s %-25s : %s%s%-30s%s\n",
                CYAN, RESET, label, BOLD + color, value, RESET, RESET);
    }

    /**
     * Prints market trend with visual indicators.
     */
    private void printMarketTrend(DashboardStatistics stats) {
        System.out.println(BOLD + BRIGHT_MAGENTA + "📈 MARKET TREND ANALYSIS" + RESET);
        System.out.println(MAGENTA + "━".repeat(80) + RESET);

        String trendIcon;
        String trendColor;
        String trendText;

        switch (stats.getMarketTrend()) {
            case "RISING" -> {
                trendIcon = "🚀";
                trendColor = BRIGHT_GREEN;
                trendText = "↗️  RISING (BULLISH)";
            }
            case "FALLING" -> {
                trendIcon = "📉";
                trendColor = BRIGHT_RED;
                trendText = "↘️  FALLING (BEARISH)";
            }
            default -> {
                trendIcon = "➡️";
                trendColor = BRIGHT_YELLOW;
                trendText = "➡️  STABLE (NEUTRAL)";
            }
        }

        System.out.printf("%s├─%s %s Trend Direction     : %s%s%s%-30s%s\n",
                MAGENTA, RESET, trendIcon, BOLD, trendColor, trendText, RESET, RESET);

        String percentColor = stats.getTrendPercentage() > 0 ? BRIGHT_GREEN
                : stats.getTrendPercentage() < 0 ? BRIGHT_RED : YELLOW;
        System.out.printf("%s└─%s 📊 Trend Percentage   : %s%s%+.2f%%%s\n\n",
                MAGENTA, RESET, BOLD, percentColor, stats.getTrendPercentage(), RESET);
    }

    /**
     * Prints product distribution with colored pie chart.
     */
    private void printProductDistribution(DashboardStatistics stats) {
        if (stats.getProductDistribution() == null || stats.getProductDistribution().isEmpty()) {
            return;
        }

        System.out.println(BOLD + BRIGHT_YELLOW + "🥧 PRODUCT DISTRIBUTION" + RESET);
        System.out.println(YELLOW + "━".repeat(80) + RESET);

        ChartStrategy pieChart = ChartFactory.createChart(ChartFactory.ChartType.PIE);
        String chart = pieChart.renderChart(stats.getProductDistribution(), 60, 10);

        // Colorize the chart
        String[] lines = chart.split("\n");
        for (String line : lines) {
            if (line.contains("╔") || line.contains("╚") || line.contains("║")) {
                System.out.println(YELLOW + line + RESET);
            } else if (line.contains("█")) {
                System.out.println(BRIGHT_GREEN + line + RESET);
            } else {
                System.out.println(line);
            }
        }
        System.out.println();
    }

    /**
     * Prints product average prices with colorful bars.
     */
    private void printProductAveragePrices(DashboardStatistics stats) {
        if (stats.getProductAveragePrices() == null ||
                stats.getProductAveragePrices().isEmpty()) {
            return;
        }

        System.out.println(BOLD + BRIGHT_CYAN + "💵 AVERAGE PRICES BY PRODUCT" + RESET);
        System.out.println(CYAN + "━".repeat(80) + RESET);

        Map<String, Double> priceData = new java.util.LinkedHashMap<>();
        String[] colors = { BRIGHT_RED, BRIGHT_YELLOW, BRIGHT_GREEN, BRIGHT_CYAN, BRIGHT_MAGENTA, BRIGHT_BLUE };
        int colorIndex = 0;

        for (Map.Entry<ProductType, Double> entry : stats.getProductAveragePrices().entrySet()) {
            priceData.put(entry.getKey().getFrenchName(), entry.getValue());
        }

        // Enhanced bar chart with colors
        double maxValue = priceData.values().stream().mapToDouble(Double::doubleValue).max().orElse(1.0);
        int maxLabelLength = priceData.keySet().stream().mapToInt(String::length).max().orElse(10);
        int barWidth = 50;

        for (Map.Entry<String, Double> entry : priceData.entrySet()) {
            String label = String.format("%-" + maxLabelLength + "s", entry.getKey());
            double value = entry.getValue();
            int barLength = (int) ((value / maxValue) * barWidth);

            String color = colors[colorIndex % colors.length];
            colorIndex++;

            System.out.print(CYAN + label + " │ " + RESET);
            System.out.print(BOLD + color + "█".repeat(Math.max(0, barLength)) + RESET);
            System.out.printf(" %s$%.2f%s\n", BRIGHT_WHITE, value, RESET);
        }
        System.out.println();
    }

    /**
     * Prints time series chart with enhanced visualization.
     */
    private void printTimeSeriesChart(DashboardStatistics stats) {
        if (stats.getTimeSeriesData() == null || stats.getTimeSeriesData().isEmpty()) {
            return;
        }

        System.out.println(BOLD + BRIGHT_BLUE + "📅 PRICE TREND OVER TIME" + RESET);
        System.out.println(BLUE + "━".repeat(80) + RESET);

        ChartStrategy lineChart = ChartFactory.createChart(ChartFactory.ChartType.LINE);
        String chart = lineChart.renderChart(stats.getTimeSeriesData(), 70, 12);

        // Colorize the line chart
        String[] lines = chart.split("\n");
        for (String line : lines) {
            if (line.contains("●")) {
                System.out.println(BRIGHT_GREEN + line + RESET);
            } else if (line.contains("│") || line.contains("└") || line.contains("─")) {
                System.out.println(CYAN + line + RESET);
            } else {
                System.out.println(BRIGHT_WHITE + line + RESET);
            }
        }
        System.out.println();
    }

    /**
     * Prints beautiful footer with timestamp.
     */
    private void printFooter(DashboardStatistics stats) {
        System.out.println(BRIGHT_CYAN + "━".repeat(80) + RESET);
        if (stats.getLastUpdated() != null) {
            System.out.printf("%s⏰ Last Updated: %s%s%s\n",
                    BRIGHT_YELLOW, BRIGHT_WHITE,
                    stats.getLastUpdated().format(DATE_FORMAT), RESET);
        }
        System.out.println(BRIGHT_CYAN + "━".repeat(80) + RESET);
        System.out.println();
    }

    /**
     * Displays a message with icon.
     */
    public void showMessage(String message) {
        System.out.println(BRIGHT_GREEN + "\n💬 " + message + RESET + "\n");
    }

    /**
     * Displays an error message with icon.
     */
    public void showError(String error) {
        System.err.println(BRIGHT_RED + "\n❌ ERROR: " + error + RESET + "\n");
    }

    /**
     * Shows success message.
     */
    public void showSuccess(String message) {
        System.out.println(BOLD + BRIGHT_GREEN + "\n✅ " + message + RESET + "\n");
    }

    /**
     * Shows info message.
     */
    public void showInfo(String message) {
        System.out.println(BRIGHT_CYAN + "\nℹ️  " + message + RESET + "\n");
    }

    /**
     * Clears the console screen with animation.
     */
    private void clearScreen() {
        try {
            if (System.getProperty("os.name").contains("Windows")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                System.out.print("\033[H\033[2J");
                System.out.flush();
            }
        } catch (Exception e) {
            System.out.println("\n".repeat(2));
        }
    }

    /**
     * Displays an enhanced interactive menu.
     */
    public int showMenu() {
        System.out.println();
        System.out.println(BRIGHT_MAGENTA + "╔" + "═".repeat(78) + "╗" + RESET);
        System.out.println(BRIGHT_MAGENTA + "║" + RESET +
                BOLD + BRIGHT_WHITE + "                        🎛️  DASHBOARD MENU                             " +
                RESET + BRIGHT_MAGENTA + "║" + RESET);
        System.out.println(BRIGHT_MAGENTA + "╠" + "═".repeat(78) + "╣" + RESET);

        printMenuItem("1", "📊 View All Statistics", "Display comprehensive analytics");
        printMenuItem("2", "🔍 Filter by Product", "Focus on specific agricultural products");
        printMenuItem("3", "🎯 Filter by Confidence", "Show high-confidence predictions only");
        printMenuItem("4", "📝 Generate AI Report", "LLM-powered market intelligence");
        printMenuItem("5", "💾 Export Data", "Export to CSV/JSON format");
        printMenuItem("6", "🔄 Clear Filters", "Reset to show all data");
        printMenuItem("0", "🚪 Exit Dashboard", "Return to main menu");

        System.out.println(BRIGHT_MAGENTA + "╚" + "═".repeat(78) + "╝" + RESET);
        System.out.print(BRIGHT_CYAN + "\n▶️  Select option: " + BRIGHT_WHITE);

        try {
            return Integer.parseInt(new java.util.Scanner(System.in).nextLine());
        } catch (Exception e) {
            return -1;
        }
    }

    /**
     * Prints a menu item with colors.
     */
    private void printMenuItem(String number, String title, String description) {
        System.out.printf("%s║%s %s%s%s%s %-30s %s%-35s %s%s║%s\n",
                BRIGHT_MAGENTA, RESET,
                BOLD + BRIGHT_YELLOW, number + ".", RESET,
                BRIGHT_GREEN, title,
                CYAN, description, RESET,
                BRIGHT_MAGENTA, RESET);
    }

    /**
     * Shows a loading animation.
     */
    public void showLoading(String message) {
        System.out.print(BRIGHT_YELLOW + "\n⏳ " + message);
        for (int i = 0; i < 3; i++) {
            try {
                Thread.sleep(300);
                System.out.print(".");
            } catch (InterruptedException e) {
                break;
            }
        }
        System.out.println(RESET);
    }

    /**
     * Shows a progress bar.
     */
    public void showProgress(String task, int percent) {
        int barLength = 50;
        int filled = (percent * barLength) / 100;

        System.out.print("\r" + BRIGHT_CYAN + task + ": " + RESET + "[");
        System.out.print(BRIGHT_GREEN + "█".repeat(filled) + RESET);
        System.out.print(" ".repeat(barLength - filled));
        System.out.print("] " + BRIGHT_YELLOW + percent + "%" + RESET);

        if (percent >= 100) {
            System.out.println(" " + BRIGHT_GREEN + "✓" + RESET);
        }
    }
}
