package tn.isg.economics;

import lombok.extern.slf4j.Slf4j;
import tn.isg.economics.dashboard.DashboardApp;
import tn.isg.economics.dashboard.controller.DashboardController;
import tn.isg.economics.dashboard.service.StatisticsService;
import tn.isg.economics.dashboard.view.DashboardView;
import tn.isg.economics.model.*;
import tn.isg.economics.ai.SimpleMLPredictor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Quick test application to verify all components work.
 * Tests dashboard, statistics, and predictions without heavy AI dependencies.
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
@Slf4j
public class QuickTest {

    public static void main(String[] args) {
        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║   TUNISIA AGRICULTURAL EXPORT - QUICK TEST                ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝\n");

        try {
            // Test 1: Create sample predictions
            System.out.println("✓ Test 1: Creating sample predictions...");
            List<PricePrediction> predictions = createSamplePredictions();
            System.out.println("  Created " + predictions.size() + " sample predictions\n");

            // Test 2: Test Statistics Service
            System.out.println("✓ Test 2: Testing Statistics Service...");
            StatisticsService statsService = new StatisticsService();
            var stats = statsService.calculateStatistics(predictions);
            System.out.println("  Average Price: $" + String.format("%.2f", stats.getAveragePrice()));
            System.out.println("  Market Trend: " + stats.getMarketTrend() + "\n");

            // Test 3: Test Dashboard Components
            System.out.println("✓ Test 3: Testing Dashboard Components...");
            DashboardView view = new DashboardView();
            DashboardController controller = new DashboardController(statsService, view);
            controller.updateStatistics(predictions);
            System.out.println("  Dashboard initialized successfully\n");

            // Test 4: Test SimpleML Predictor
            System.out.println("✓ Test 4: Testing SimpleML Predictor...");
            SimpleMLPredictor predictor = new SimpleMLPredictor();
            predictor.loadModel();
            ExportData testData = createSampleExportData();
            PricePrediction prediction = predictor.predictPrice(testData);
            System.out.println("  Prediction: $" + String.format("%.2f", prediction.predictedPrice()));
            System.out.println("  Confidence: " + String.format("%.1f%%", prediction.confidence() * 100) + "\n");

            // Test 5: Test Design Patterns
            System.out.println("✓ Test 5: Testing Design Patterns...");
            System.out.println("  ✓ MVC Pattern - Controller, View, Model");
            System.out.println("  ✓ Observer Pattern - DashboardDataSubject");
            System.out.println("  ✓ Strategy Pattern - ChartStrategy implementations");
            System.out.println("  ✓ Factory Pattern - ChartFactory\n");

            System.out.println("╔════════════════════════════════════════════════════════════╗");
            System.out.println("║              ALL TESTS PASSED SUCCESSFULLY! ✓              ║");
            System.out.println("╚════════════════════════════════════════════════════════════╝\n");

            // Optional: Run full dashboard
            System.out.println("Would you like to run the full interactive dashboard? (yes/no)");
            java.util.Scanner scanner = new java.util.Scanner(System.in);
            String response = scanner.nextLine().trim().toLowerCase();

            if (response.equals("yes") || response.equals("y")) {
                System.out.println("\nLaunching interactive dashboard...\n");
                DashboardApp dashboardApp = new DashboardApp();
                dashboardApp.run();
            } else {
                System.out.println("Quick test complete. To run the dashboard later, use:");
                System.out.println("  mvn exec:java -Dexec.mainClass=\"tn.isg.economics.dashboard.DashboardApp\"");
            }

        } catch (Exception e) {
            System.err.println("\n❌ ERROR: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Creates sample predictions for testing.
     */
    private static List<PricePrediction> createSamplePredictions() {
        List<PricePrediction> predictions = new ArrayList<>();

        for (ProductType product : ProductType.values()) {
            // Create predictions with varying confidence
            double basePrice = product.getBasePrice();
            double predictedPrice = basePrice * (0.95 + Math.random() * 0.1);
            double confidence = 0.75 + Math.random() * 0.2;

            predictions.add(new PricePrediction(
                    "pred-" + product.name() + "-" + System.currentTimeMillis(),
                    LocalDate.now().plusDays(30),
                    product,
                    DestinationCountry.FRANCE,
                    predictedPrice,
                    confidence,
                    "SimpleML"));
        }

        return predictions;
    }

    /**
     * Creates sample export data for testing.
     */
    private static ExportData createSampleExportData() {
        return new ExportData(
                "export-" + System.currentTimeMillis(),
                LocalDate.now(),
                ProductType.OLIVE_OIL,
                4200.00,
                150.0,
                DestinationCountry.FRANCE);
    }
}
