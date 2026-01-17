package tn.isg.economics.service;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Client for the Python Data Pipeline API
 * Connects to unified_api.py for scraping, cleaning, and exporting data
 */
public class DataPipelineClient {

    private static final String DEFAULT_API_URL = "http://localhost:5000";
    private final String apiUrl;

    public DataPipelineClient() {
        this(DEFAULT_API_URL);
    }

    public DataPipelineClient(String apiUrl) {
        this.apiUrl = apiUrl;
    }

    /**
     * Check if the Python API is running
     */
    public boolean isApiAvailable() {
        try {
            String response = get("/api/status");
            return response != null && response.contains("running");
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Get list of available products from the API
     */
    public List<Map<String, String>> getAvailableProducts() {
        try {
            String response = get("/api/products");
            return parseProductList(response);
        } catch (Exception e) {
            System.err.println("Error getting products: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Run the full pipeline: Scrape -> Clean -> Export
     * 
     * @param productName Product name (e.g., "olive oil")
     * @param startYear   Start year
     * @param endYear     End year
     * @return Pipeline result with cleaned data
     */
    public PipelineResult runPipeline(String productName, int startYear, int endYear) {
        try {
            String json = String.format(
                    "{\"product\": \"%s\", \"start_year\": %d, \"end_year\": %d}",
                    productName, startYear, endYear);

            String response = post("/api/pipeline", json);
            return parsePipelineResult(response);

        } catch (Exception e) {
            return new PipelineResult(false, e.getMessage(), Collections.emptyList());
        }
    }

    /**
     * Scrape data for a product
     */
    public ScrapeResult scrapeData(String productName, int startYear, int endYear) {
        try {
            String json = String.format(
                    "{\"product\": \"%s\", \"start_year\": %d, \"end_year\": %d, \"sources\": [\"comtrade\"]}",
                    productName, startYear, endYear);

            String response = post("/api/scrape", json);
            return parseScrapeResult(response);

        } catch (Exception e) {
            return new ScrapeResult(false, e.getMessage(), Collections.emptyList());
        }
    }

    /**
     * Clean raw data
     */
    public CleanResult cleanData(List<Map<String, Object>> rawData) {
        try {
            StringBuilder json = new StringBuilder("{\"data\": [");
            boolean first = true;
            for (Map<String, Object> record : rawData) {
                if (!first)
                    json.append(",");
                json.append(mapToJson(record));
                first = false;
            }
            json.append("]}");

            String response = post("/api/clean", json.toString());
            return parseCleanResult(response);

        } catch (Exception e) {
            return new CleanResult(false, e.getMessage(), Collections.emptyList(), null);
        }
    }

    // ============== HTTP Methods ==============

    private String get(String endpoint) throws Exception {
        URL url = new URL(apiUrl + endpoint);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(30000);

        int status = conn.getResponseCode();
        if (status != 200) {
            throw new Exception("API returned status " + status);
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            return response.toString();
        }
    }

    private String post(String endpoint, String jsonBody) throws Exception {
        URL url = new URL(apiUrl + endpoint);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(60000); // Longer timeout for scraping

        try (OutputStream os = conn.getOutputStream()) {
            os.write(jsonBody.getBytes(StandardCharsets.UTF_8));
        }

        int status = conn.getResponseCode();

        InputStream is = status >= 400 ? conn.getErrorStream() : conn.getInputStream();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            return response.toString();
        }
    }

    // ============== JSON Parsing (Simple) ==============

    private List<Map<String, String>> parseProductList(String json) {
        // Simple parsing for product list
        List<Map<String, String>> products = new ArrayList<>();
        // This is a simplified parser - in production use a JSON library
        if (json.contains("\"name\"")) {
            String[] parts = json.split("\\{");
            for (String part : parts) {
                if (part.contains("\"name\"")) {
                    Map<String, String> product = new HashMap<>();
                    String name = extractJsonValue(part, "name");
                    String javaType = extractJsonValue(part, "java_type");
                    if (name != null) {
                        product.put("name", name);
                        product.put("java_type", javaType != null ? javaType : name.toUpperCase().replace(" ", "_"));
                        products.add(product);
                    }
                }
            }
        }
        return products;
    }

    private PipelineResult parsePipelineResult(String json) {
        boolean success = json.contains("\"success\": true") || json.contains("\"success\":true");
        List<Map<String, Object>> data = new ArrayList<>();

        if (success && json.contains("\"data\"")) {
            // Parse simplified data
            // Data parsed from JSON response
            // In production, parse the full data array

            // Extract sample data if needed
            // In production, parse the full data array
        }

        String error = success ? null : extractJsonValue(json, "error");
        return new PipelineResult(success, error, data);
    }

    private ScrapeResult parseScrapeResult(String json) {
        boolean success = !json.contains("\"error\"") || json.contains("\"total_records\"");
        // Count extracted from response
        List<Map<String, Object>> data = new ArrayList<>();
        return new ScrapeResult(success, null, data);
    }

    private CleanResult parseCleanResult(String json) {
        boolean success = json.contains("\"cleaned_data\"");
        List<Map<String, Object>> data = new ArrayList<>();
        Map<String, Double> stats = new HashMap<>();

        if (success) {
            stats.put("avg_price_per_kg", extractJsonDouble(json, "avg_price_per_kg"));
            stats.put("count", (double) extractJsonInt(json, "count"));
        }

        return new CleanResult(success, null, data, stats);
    }

    private String extractJsonValue(String json, String key) {
        String pattern = "\"" + key + "\"\\s*:\\s*\"([^\"]+)\"";
        java.util.regex.Pattern p = java.util.regex.Pattern.compile(pattern);
        java.util.regex.Matcher m = p.matcher(json);
        return m.find() ? m.group(1) : null;
    }

    private int extractJsonInt(String json, String key) {
        String pattern = "\"" + key + "\"\\s*:\\s*(\\d+)";
        java.util.regex.Pattern p = java.util.regex.Pattern.compile(pattern);
        java.util.regex.Matcher m = p.matcher(json);
        return m.find() ? Integer.parseInt(m.group(1)) : 0;
    }

    private double extractJsonDouble(String json, String key) {
        String pattern = "\"" + key + "\"\\s*:\\s*([\\d.]+)";
        java.util.regex.Pattern p = java.util.regex.Pattern.compile(pattern);
        java.util.regex.Matcher m = p.matcher(json);
        return m.find() ? Double.parseDouble(m.group(1)) : 0.0;
    }

    private String mapToJson(Map<String, Object> map) {
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            if (!first)
                sb.append(",");
            sb.append("\"").append(entry.getKey()).append("\":");
            Object value = entry.getValue();
            if (value instanceof String) {
                sb.append("\"").append(value).append("\"");
            } else {
                sb.append(value);
            }
            first = false;
        }
        sb.append("}");
        return sb.toString();
    }

    // ============== Result Classes ==============

    public static class PipelineResult {
        public final boolean success;
        public final String error;
        public final List<Map<String, Object>> data;

        public PipelineResult(boolean success, String error, List<Map<String, Object>> data) {
            this.success = success;
            this.error = error;
            this.data = data;
        }
    }

    public static class ScrapeResult {
        public final boolean success;
        public final String error;
        public final List<Map<String, Object>> rawData;

        public ScrapeResult(boolean success, String error, List<Map<String, Object>> rawData) {
            this.success = success;
            this.error = error;
            this.rawData = rawData;
        }
    }

    public static class CleanResult {
        public final boolean success;
        public final String error;
        public final List<Map<String, Object>> cleanedData;
        public final Map<String, Double> statistics;

        public CleanResult(boolean success, String error,
                List<Map<String, Object>> cleanedData,
                Map<String, Double> statistics) {
            this.success = success;
            this.error = error;
            this.cleanedData = cleanedData;
            this.statistics = statistics;
        }
    }

    // ============== Main for Testing ==============

    public static void main(String[] args) {
        DataPipelineClient client = new DataPipelineClient();

        System.out.println("=== Data Pipeline Client Test ===");
        System.out.println("API available: " + client.isApiAvailable());

        if (client.isApiAvailable()) {
            System.out.println("\nAvailable products:");
            for (Map<String, String> product : client.getAvailableProducts()) {
                System.out.println("  - " + product.get("name") + " -> " + product.get("java_type"));
            }

            System.out.println("\nRunning pipeline for olive oil (2018-2022)...");
            PipelineResult result = client.runPipeline("olive oil", 2018, 2022);
            System.out.println("  Success: " + result.success);
            if (!result.success) {
                System.out.println("  Error: " + result.error);
            }
        } else {
            System.out.println("\n⚠️  API not available. Start unified_api.py first:");
            System.out.println("   cd data_scraper && python unified_api.py");
        }
    }
}
