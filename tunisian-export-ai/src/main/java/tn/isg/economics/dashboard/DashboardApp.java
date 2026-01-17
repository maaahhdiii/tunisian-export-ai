package tn.isg.economics.dashboard;

import lombok.extern.slf4j.Slf4j;
import tn.isg.economics.dashboard.controller.DashboardController;
import tn.isg.economics.dashboard.service.StatisticsService;
import tn.isg.economics.dashboard.view.DashboardView;
import tn.isg.economics.data.CsvDataLoader;
import tn.isg.economics.model.ExportData;
import tn.isg.economics.model.PricePrediction;
import tn.isg.economics.model.PredictionStatus;
import tn.isg.economics.model.ProductType;
import tn.isg.economics.ai.SimpleMLPredictor;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

/**
 * Main dashboard application class.
 * Demonstrates complete MVC architecture with Observer, Strategy, and Factory
 * patterns.
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
@Slf4j
public class DashboardApp {

    private final DashboardController controller;
    private final DashboardView view;
    private final List<PricePrediction> predictions;
    private final Scanner scanner;

    /**
     * Constructs the dashboard application.
     */
    public DashboardApp() {
        log.info("Initializing Dashboard Application with MVC architecture");

        // Initialize MVC components
        StatisticsService statisticsService = new StatisticsService();
        this.view = new DashboardView();
        this.controller = new DashboardController(statisticsService, view);
        this.scanner = new Scanner(System.in);

        // Load data and generate predictions
        this.predictions = loadAndPredict();

        log.info("Dashboard initialized with {} predictions", predictions.size());
    }

    /**
     * Loads data and generates predictions.
     */
    private List<PricePrediction> loadAndPredict() {
        // Generate mock predictions for demonstration
        return generateMockPredictions();
    }

    /**
     * Generates mock predictions for demonstration.
     */
    private List<PricePrediction> generateMockPredictions() {
        return List.of(
                new PricePrediction(
                        "pred-1",
                        LocalDate.now().plusDays(30),
                        ProductType.OLIVE_OIL,
                        tn.isg.economics.model.DestinationCountry.FRANCE,
                        4500.00,
                        0.87,
                        "SimpleML"),
                new PricePrediction(
                        "pred-2",
                        LocalDate.now().plusDays(30),
                        ProductType.DATES,
                        tn.isg.economics.model.DestinationCountry.FRANCE,
                        3200.00,
                        0.85,
                        "SimpleML"),
                new PricePrediction(
                        "pred-3",
                        LocalDate.now().plusDays(30),
                        ProductType.CITRUS_FRUITS,
                        tn.isg.economics.model.DestinationCountry.FRANCE,
                        1400.00,
                        0.82,
                        "SimpleML"));
    }

    /**
     * Runs the interactive dashboard.
     */
    public void run() {
        log.info("Starting interactive dashboard");

        // Initial display
        controller.updateStatistics(predictions);

        boolean running = true;
        while (running) {
            int choice = view.showMenu();

            switch (choice) {
                case 1 -> viewAllStatistics();
                case 2 -> filterByProduct();
                case 3 -> filterByConfidence();
                case 4 -> generateReport();
                case 5 -> exportData();
                case 6 -> clearFilters();
                case 0 -> running = false;
                default -> view.showError("Invalid option. Please try again.");
            }

            if (running && choice != 0) {
                System.out.println("\nPress Enter to continue...");
                scanner.nextLine();
            }
        }

        log.info("Dashboard session ended");
        view.showMessage("Thank you for using the Dashboard!");
    }

    /**
     * Views all statistics.
     */
    private void viewAllStatistics() {
        controller.updateStatistics(predictions);
    }

    /**
     * Filters predictions by product.
     */
    private void filterByProduct() {
        System.out.println("\nAvailable Products:");
        ProductType[] products = ProductType.values();
        for (int i = 0; i < products.length; i++) {
            System.out.printf("%d. %s\n", i + 1, products[i].getFrenchName());
        }

        System.out.print("\nSelect product (1-" + products.length + "): ");
        try {
            int choice = Integer.parseInt(scanner.nextLine());
            if (choice >= 1 && choice <= products.length) {
                ProductType selected = products[choice - 1];
                controller.filterByProduct(selected, predictions);
                view.showMessage("Filtered by product: " + selected.getFrenchName());
            } else {
                view.showError("Invalid product selection");
            }
        } catch (Exception e) {
            view.showError("Invalid input");
        }
    }

    /**
     * Filters by confidence threshold.
     */
    private void filterByConfidence() {
        System.out.print("\nEnter minimum confidence (0-100%): ");
        try {
            double confidence = Double.parseDouble(scanner.nextLine()) / 100.0;
            if (confidence >= 0 && confidence <= 1) {
                controller.filterByConfidence(confidence, predictions);
                view.showMessage(String.format("Filtered by confidence >= %.1f%%", confidence * 100));
            } else {
                view.showError("Confidence must be between 0 and 100");
            }
        } catch (Exception e) {
            view.showError("Invalid input");
        }
    }

    /**
     * Generates a report.
     */
    private void generateReport() {
        System.out.println("\nReport Types:");
        System.out.println("1. Market Summary");
        System.out.println("2. Price Analysis");
        System.out.println("3. Trend Forecast");
        System.out.print("\nSelect report type: ");

        try {
            int choice = Integer.parseInt(scanner.nextLine());
            String reportType = switch (choice) {
                case 1 -> "Market Summary";
                case 2 -> "Price Analysis";
                case 3 -> "Trend Forecast";
                default -> "Unknown";
            };

            controller.generateReport(predictions, reportType);
        } catch (Exception e) {
            view.showError("Invalid input");
        }
    }

    /**
     * Exports data.
     */
    private void exportData() {
        System.out.println("\nExport Formats:");
        System.out.println("1. CSV");
        System.out.println("2. JSON");
        System.out.print("\nSelect format: ");

        try {
            int choice = Integer.parseInt(scanner.nextLine());
            String format = choice == 1 ? "CSV" : "JSON";
            controller.exportData(predictions, format);
        } catch (Exception e) {
            view.showError("Invalid input");
        }
    }

    /**
     * Clears all filters.
     */
    private void clearFilters() {
        controller.clearFilters(predictions);
        view.showMessage("All filters cleared");
    }

    /**
     * Main entry point for dashboard application.
     *
     * @param args Command line arguments
     */
    public static void main(String[] args) {
        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║   TUNISIA AGRICULTURAL EXPORT - ANALYTICS DASHBOARD       ║");
        System.out.println("║                                                            ║");
        System.out.println("║   Demonstrating:                                           ║");
        System.out.println("║   ✓ MVC Architecture                                       ║");
        System.out.println("║   ✓ Observer Pattern (Real-time updates)                  ║");
        System.out.println("║   ✓ Strategy Pattern (Chart rendering)                    ║");
        System.out.println("║   ✓ Factory Pattern (Chart creation)                      ║");
        System.out.println("║   ✓ Interactive Data Filtering                            ║");
        System.out.println("║   ✓ Statistics Visualization                              ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝\n");

        DashboardApp app = new DashboardApp();
        app.run();
    }
}
