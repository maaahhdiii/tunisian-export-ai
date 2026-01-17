package tn.isg.economics.dashboard.controller;

import lombok.extern.slf4j.Slf4j;
import tn.isg.economics.dashboard.model.DashboardDataSubject;
import tn.isg.economics.dashboard.model.DashboardStatistics;
import tn.isg.economics.dashboard.service.StatisticsService;
import tn.isg.economics.dashboard.view.DashboardView;
import tn.isg.economics.model.PricePrediction;
import tn.isg.economics.model.ProductType;

import java.util.List;
import java.util.function.Predicate;

/**
 * Dashboard controller implementing MVC pattern.
 * Coordinates between model, view, and services.
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
@Slf4j
public class DashboardController {

    private final StatisticsService statisticsService;
    private final DashboardView view;
    private final DashboardDataSubject dataSubject;

    /**
     * Constructs a dashboard controller.
     *
     * @param statisticsService Statistics calculation service
     * @param view              Dashboard view
     */
    public DashboardController(StatisticsService statisticsService, DashboardView view) {
        this.statisticsService = statisticsService;
        this.view = view;
        this.dataSubject = new DashboardDataSubject();

        // Register view as observer
        dataSubject.attach(view);

        log.info("Dashboard controller initialized with MVC pattern");
    }

    /**
     * Updates statistics and notifies observers.
     *
     * @param predictions List of predictions
     */
    public void updateStatistics(List<PricePrediction> predictions) {
        log.debug("Updating dashboard statistics with {} predictions", predictions.size());

        DashboardStatistics stats = statisticsService.calculateStatistics(predictions);

        // Update model and notify observers (Observer pattern)
        dataSubject.setStatistics(stats);
    }

    /**
     * Applies a filter and updates statistics.
     *
     * @param filter      Prediction filter
     * @param predictions All predictions
     */
    public void applyFilter(Predicate<PricePrediction> filter, List<PricePrediction> predictions) {
        log.debug("Applying filter to predictions");

        DashboardStatistics filteredStats = statisticsService.calculateFilteredStatistics(predictions, filter);

        dataSubject.setStatistics(filteredStats);
    }

    /**
     * Filters by product type.
     *
     * @param productType Product to filter by
     * @param predictions All predictions
     */
    public void filterByProduct(ProductType productType, List<PricePrediction> predictions) {
        applyFilter(p -> p.productType() == productType, predictions);
    }

    /**
     * Filters by confidence threshold.
     *
     * @param minConfidence Minimum confidence (0-1)
     * @param predictions   All predictions
     */
    public void filterByConfidence(double minConfidence, List<PricePrediction> predictions) {
        applyFilter(p -> p.confidence() >= minConfidence, predictions);
    }

    /**
     * Clears all filters and shows all data.
     *
     * @param predictions All predictions
     */
    public void clearFilters(List<PricePrediction> predictions) {
        updateStatistics(predictions);
    }

    /**
     * Exports data to file.
     *
     * @param predictions Predictions to export
     * @param format      Export format ("CSV", "JSON")
     * @return true if export successful
     */
    public boolean exportData(List<PricePrediction> predictions, String format) {
        log.info("Exporting {} predictions in {} format", predictions.size(), format);

        // This would implement actual export logic
        // For now, just log the operation
        view.showMessage("Export functionality: Would export " + predictions.size() +
                " predictions to " + format);

        return true;
    }

    /**
     * Generates and displays a report.
     *
     * @param predictions Predictions for report
     * @param reportType  Type of report to generate
     */
    public void generateReport(List<PricePrediction> predictions, String reportType) {
        log.info("Generating {} report for {} predictions", reportType, predictions.size());

        view.showMessage("Report generation: Creating " + reportType + " report...");

        // This would integrate with LLM service for actual report generation
        // For dashboard purposes, show the statistics
        view.displayStatistics(dataSubject.getStatistics());
    }

    /**
     * Gets the current statistics.
     *
     * @return Current dashboard statistics
     */
    public DashboardStatistics getCurrentStatistics() {
        return dataSubject.getStatistics();
    }
}
