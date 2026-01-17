package tn.isg.economics.ai;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import lombok.extern.slf4j.Slf4j;
import tn.isg.economics.exception.ReportGenerationException;
import tn.isg.economics.model.MarketReport;
import tn.isg.economics.model.PricePrediction;
import tn.isg.economics.service.ReportGenerator;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * LLM (Large Language Model) Report Service using LangChain4j.
 * Generates intelligent market analysis reports using AI language models.
 * Supports both local models (Ollama) and cloud models (OpenAI).
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
@Slf4j
public class LLMReportService implements ReportGenerator {

    private ChatLanguageModel chatModel;
    private final boolean useLocalModel;
    private String currentLanguage = "en";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * Constructs an LLM report service.
     *
     * @param useLocalModel If true, uses Ollama (local). If false, uses OpenAI
     *                      (cloud).
     */
    public LLMReportService(boolean useLocalModel) {
        this.useLocalModel = useLocalModel;
        initializeModel();
    }

    /**
     * Initializes the language model.
     */
    private void initializeModel() {
        try {
            if (useLocalModel) {
                log.info("Initializing Ollama local LLM...");
                chatModel = OllamaChatModel.builder()
                        .baseUrl("http://localhost:11434")
                        .modelName("llama2")
                        .temperature(0.7)
                        .build();
                log.info("Ollama model initialized successfully");
            } else {
                log.info("Initializing OpenAI LLM...");
                String apiKey = System.getenv("OPENAI_API_KEY");

                if (apiKey == null || apiKey.isEmpty()) {
                    log.warn("OPENAI_API_KEY not found in environment variables");
                    log.warn("Falling back to mock report generation");
                    chatModel = null;
                } else {
                    chatModel = OpenAiChatModel.builder()
                            .apiKey(apiKey)
                            .modelName("gpt-3.5-turbo")
                            .temperature(0.7)
                            .build();
                    log.info("OpenAI model initialized successfully");
                }
            }
        } catch (Exception e) {
            log.error("Failed to initialize LLM: {}. Falling back to mock reports.", e.getMessage());
            chatModel = null;
        }
    }

    @Override
    public MarketReport generateMarketReport(List<PricePrediction> predictions) throws ReportGenerationException {
        String content = generateReportContent(predictions, "market_analysis");
        return new MarketReport(
                java.util.UUID.randomUUID().toString(),
                "Market Intelligence Report",
                "Comprehensive market analysis of Tunisian agricultural exports",
                content,
                predictions,
                LocalDateTime.now(),
                getModelName(),
                currentLanguage,
                MarketReport.ReportType.MARKET_INTELLIGENCE);
    }

    @Override
    public MarketReport generateSummaryReport(List<PricePrediction> predictions) throws ReportGenerationException {
        String content = generateReportContent(predictions, "executive_summary");
        return new MarketReport(
                java.util.UUID.randomUUID().toString(),
                "Executive Summary",
                "Executive summary of market predictions",
                content,
                predictions,
                LocalDateTime.now(),
                getModelName(),
                currentLanguage,
                MarketReport.ReportType.DAILY_SUMMARY);
    }

    @Override
    public MarketReport generateRiskAssessment(List<PricePrediction> predictions) throws ReportGenerationException {
        String content = generateReportContent(predictions, "risk_assessment");
        return new MarketReport(
                java.util.UUID.randomUUID().toString(),
                "Risk Assessment Report",
                "Comprehensive risk analysis",
                content,
                predictions,
                LocalDateTime.now(),
                getModelName(),
                currentLanguage,
                MarketReport.ReportType.RISK_ASSESSMENT);
    }

    @Override
    public MarketReport generateStrategicRecommendations(List<PricePrediction> predictions)
            throws ReportGenerationException {
        String content = generateReportContent(predictions, "strategic_recommendations");
        return new MarketReport(
                java.util.UUID.randomUUID().toString(),
                "Strategic Recommendations",
                "Strategic insights for agricultural exports",
                content,
                predictions,
                LocalDateTime.now(),
                getModelName(),
                currentLanguage,
                MarketReport.ReportType.STRATEGIC_RECOMMENDATION);
    }

    @Override
    public MarketReport generateCustomReport(List<PricePrediction> predictions, String customPrompt,
            MarketReport.ReportType reportType) throws ReportGenerationException {
        String content = generateCustomContent(predictions, customPrompt);
        return new MarketReport(
                java.util.UUID.randomUUID().toString(),
                "Custom Report",
                customPrompt.length() > 100 ? customPrompt.substring(0, 100) + "..." : customPrompt,
                content,
                predictions,
                LocalDateTime.now(),
                getModelName(),
                currentLanguage,
                reportType);
    }

    @Override
    public boolean isAvailable() {
        return chatModel != null;
    }

    @Override
    public String getModelName() {
        if (chatModel == null) {
            return "Mock Report Generator";
        }
        return useLocalModel ? "Ollama (llama2)" : "OpenAI (gpt-3.5-turbo)";
    }

    @Override
    public void setLanguage(String languageCode) {
        this.currentLanguage = languageCode;
        log.info("Report language set to: {}", languageCode);
    }

    @Override
    public String getLanguage() {
        return currentLanguage;
    }

    /**
     * Generates report content based on type.
     */
    private String generateReportContent(List<PricePrediction> predictions, String reportType) {
        if (predictions == null || predictions.isEmpty()) {
            return "No prediction data available for report generation.";
        }

        String dataSummary = buildDataSummary(predictions);
        String prompt = buildPrompt(reportType, dataSummary);

        if (chatModel == null) {
            return generateMockReport(reportType, predictions);
        }

        try {
            log.info("Generating {} report using LLM...", reportType);
            String response = chatModel.generate(prompt);
            log.info("Report generated successfully ({} characters)", response.length());
            return response;
        } catch (Exception e) {
            log.error("LLM generation failed: {}", e.getMessage());
            return generateMockReport(reportType, predictions);
        }
    }

    /**
     * Generates custom content with user prompt.
     */
    private String generateCustomContent(List<PricePrediction> predictions, String customPrompt) {
        if (chatModel == null) {
            return "Custom Report (Mock)\n\n" + customPrompt + "\n\n" + buildDataSummary(predictions);
        }

        try {
            String dataSummary = buildDataSummary(predictions);
            String fullPrompt = customPrompt + "\n\nData:\n" + dataSummary;
            return chatModel.generate(fullPrompt);
        } catch (Exception e) {
            log.error("Custom report generation failed: {}", e.getMessage());
            return "Error generating custom report: " + e.getMessage();
        }
    }

    /**
     * Builds prompt based on report type.
     */
    private String buildPrompt(String reportType, String dataSummary) {
        return switch (reportType) {
            case "market_analysis" -> String.format(
                    "You are an agricultural market analyst for Tunisia. " +
                            "Analyze these price predictions and provide comprehensive market intelligence:\n\n%s\n\n" +
                            "Include: market trends, product insights, strategic recommendations, risks, and opportunities.",
                    dataSummary);
            case "executive_summary" -> String.format(
                    "Generate a concise executive summary (3-4 sentences) of these Tunisian agricultural " +
                            "export predictions:\n\n%s",
                    dataSummary);
            case "risk_assessment" -> String.format(
                    "Conduct a risk assessment for these Tunisian agricultural export predictions:\n\n%s\n\n" +
                            "Identify: market risks, price volatility, supply chain risks, and mitigation strategies.",
                    dataSummary);
            case "strategic_recommendations" -> String.format(
                    "Provide strategic recommendations for Tunisian agricultural exporters based on:\n\n%s\n\n" +
                            "Focus on: optimal timing, target markets, pricing strategies, and competitive advantages.",
                    dataSummary);
            default -> "Analyze this agricultural export data: " + dataSummary;
        };
    }

    /**
     * Builds a data summary string from predictions.
     */
    private String buildDataSummary(List<PricePrediction> predictions) {
        return predictions.stream()
                .limit(10) // Limit to prevent token overflow
                .map(p -> String.format(
                        "• Product: %s | Price: $%.2f/ton | Confidence: %.1f%% | Date: %s | Status: %s",
                        p.productType().getFrenchName(),
                        p.predictedPrice(),
                        p.confidence() * 100,

                        p.predictionDate().format(DATE_FORMAT),
                        p.status()))
                .collect(Collectors.joining("\n"));
    }

    /**
     * Generates a mock report when LLM is not available.
     */
    private String generateMockReport(String reportType, List<PricePrediction> predictions) {
        StringBuilder report = new StringBuilder();

        report.append("=== MOCK ").append(reportType.toUpperCase().replace("_", " ")).append(" ===\n\n");
        report.append("Note: LLM not configured. For AI-generated reports:\n");
        report.append("1. Install Ollama (https://ollama.ai/) and run 'ollama pull llama2'\n");
        report.append("2. Or set OPENAI_API_KEY environment variable\n\n");

        // Add basic statistics
        double avgPrice = predictions.stream().mapToDouble(PricePrediction::predictedPrice).average().orElse(0);
        double avgConfidence = predictions.stream().mapToDouble(PricePrediction::confidence).average().orElse(0);

        report.append("ANALYSIS SUMMARY:\n");
        report.append(String.format("• Total Predictions: %d\n", predictions.size()));
        report.append(String.format("• Average Price: $%.2f/ton\n", avgPrice));
        report.append(String.format("• Average Confidence: %.1f%%\n\n", avgConfidence * 100));

        report.append("PREDICTIONS:\n");
        predictions.forEach(p -> report.append(String.format(
                "%-20s: $%.2f (%.1f%% confidence)\n",
                p.productType().getFrenchName(),
                p.predictedPrice(),
                p.confidence() * 100)));

        return report.toString();
    }
}
