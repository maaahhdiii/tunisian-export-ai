package tn.isg.economics.service;

import tn.isg.economics.model.MarketReport;
import tn.isg.economics.model.PricePrediction;
import tn.isg.economics.exception.ReportGenerationException;

import java.util.List;

/**
 * Interface defining the contract for market report generation using LLM.
 * Generates various types of market intelligence reports.
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
public interface ReportGenerator {

    /**
     * Generates a comprehensive market analysis report.
     *
     * @param predictions List of price predictions to analyze
     * @return MarketReport containing the analysis
     * @throws ReportGenerationException if generation fails
     */
    MarketReport generateMarketReport(List<PricePrediction> predictions) 
        throws ReportGenerationException;

    /**
     * Generates an executive summary report.
     *
     * @param predictions List of price predictions to summarize
     * @return MarketReport with brief summary
     * @throws ReportGenerationException if generation fails
     */
    MarketReport generateSummaryReport(List<PricePrediction> predictions) 
        throws ReportGenerationException;

    /**
     * Generates a risk assessment report.
     *
     * @param predictions List of price predictions to assess
     * @return MarketReport with risk analysis
     * @throws ReportGenerationException if generation fails
     */
    MarketReport generateRiskAssessment(List<PricePrediction> predictions) 
        throws ReportGenerationException;

    /**
     * Generates a strategic recommendation report.
     *
     * @param predictions List of price predictions to base recommendations on
     * @return MarketReport with strategic recommendations
     * @throws ReportGenerationException if generation fails
     */
    MarketReport generateStrategicRecommendations(List<PricePrediction> predictions) 
        throws ReportGenerationException;

    /**
     * Generates a custom report based on a specific prompt.
     *
     * @param predictions List of price predictions
     * @param customPrompt Custom prompt for the LLM
     * @param reportType Type of report to generate
     * @return MarketReport with custom analysis
     * @throws ReportGenerationException if generation fails
     */
    MarketReport generateCustomReport(List<PricePrediction> predictions,
                                       String customPrompt,
                                       MarketReport.ReportType reportType)
        throws ReportGenerationException;

    /**
     * Checks if the LLM service is available.
     *
     * @return true if LLM is ready for generation
     */
    boolean isAvailable();

    /**
     * Gets the name of the LLM model being used.
     *
     * @return LLM model name
     */
    String getModelName();

    /**
     * Sets the language for report generation.
     *
     * @param languageCode ISO language code (e.g., "en", "fr", "ar")
     */
    void setLanguage(String languageCode);

    /**
     * Gets the current language setting.
     *
     * @return Current language code
     */
    String getLanguage();
}

