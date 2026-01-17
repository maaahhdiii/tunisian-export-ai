package tn.isg.economics.data;

import lombok.extern.slf4j.Slf4j;
import tn.isg.economics.exception.DataAccessException;
import tn.isg.economics.model.DestinationCountry;
import tn.isg.economics.model.ExportData;
import tn.isg.economics.model.MarketIndicator;
import tn.isg.economics.model.ProductType;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * CSV Data Loader for Tunisian Agricultural Export Data.
 * Parses the dataset and converts it to ExportData records for AI processing.
 */
@Slf4j
public class CsvDataLoader {
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    // Country name mappings for flexible parsing
    private static final Map<String, DestinationCountry> COUNTRY_MAPPINGS = new HashMap<>();
    
    static {
        COUNTRY_MAPPINGS.put("FRANCE", DestinationCountry.FRANCE);
        COUNTRY_MAPPINGS.put("GERMANY", DestinationCountry.GERMANY);
        COUNTRY_MAPPINGS.put("SPAIN", DestinationCountry.SPAIN);
        COUNTRY_MAPPINGS.put("ITALY", DestinationCountry.ITALY);
        COUNTRY_MAPPINGS.put("UK", DestinationCountry.UK);
        COUNTRY_MAPPINGS.put("USA", DestinationCountry.USA);
        COUNTRY_MAPPINGS.put("CANADA", DestinationCountry.CANADA);
        COUNTRY_MAPPINGS.put("UAE", DestinationCountry.UAE);
        COUNTRY_MAPPINGS.put("NETHERLANDS", DestinationCountry.NETHERLANDS);
        COUNTRY_MAPPINGS.put("LIBYA", DestinationCountry.LIBYA);
        COUNTRY_MAPPINGS.put("ALGERIA", DestinationCountry.ALGERIA);
        COUNTRY_MAPPINGS.put("MOROCCO", DestinationCountry.MOROCCO);
    }
    
    /**
     * Load export data from a CSV file path.
     *
     * @param filePath Path to the CSV file
     * @return List of ExportData records
     * @throws DataAccessException if file cannot be read or parsed
     */
    public List<ExportData> loadFromFile(String filePath) throws DataAccessException {
        log.info("Loading export data from file: {}", filePath);
        
        try {
            Path path = Path.of(filePath);
            if (!Files.exists(path)) {
                throw new DataAccessException("File not found: " + filePath);
            }
            
            List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
            return parseLines(lines);
            
        } catch (IOException e) {
            log.error("Failed to read CSV file: {}", filePath, e);
            throw new DataAccessException("Failed to read CSV file: " + filePath, e);
        }
    }
    
    /**
     * Load export data from classpath resource.
     *
     * @param resourcePath Resource path (e.g., "/data/tunisia_exports.csv")
     * @return List of ExportData records
     * @throws DataAccessException if resource cannot be read or parsed
     */
    public List<ExportData> loadFromResource(String resourcePath) throws DataAccessException {
        log.info("Loading export data from resource: {}", resourcePath);
        
        try (InputStream is = getClass().getResourceAsStream(resourcePath)) {
            if (is == null) {
                throw new DataAccessException("Resource not found: " + resourcePath);
            }
            
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                List<String> lines = reader.lines().collect(Collectors.toList());
                return parseLines(lines);
            }
            
        } catch (IOException e) {
            log.error("Failed to read resource: {}", resourcePath, e);
            throw new DataAccessException("Failed to read resource: " + resourcePath, e);
        }
    }
    
    /**
     * Parse CSV lines into ExportData records.
     */
    private List<ExportData> parseLines(List<String> lines) throws DataAccessException {
        List<ExportData> exportDataList = new ArrayList<>();
        
        if (lines.isEmpty()) {
            log.warn("CSV file is empty");
            return exportDataList;
        }
        
        // Skip header line
        boolean headerSkipped = false;
        int lineNumber = 0;
        int successCount = 0;
        int errorCount = 0;
        
        for (String line : lines) {
            lineNumber++;
            
            // Skip empty lines
            if (line == null || line.trim().isEmpty()) {
                continue;
            }
            
            // Skip header
            if (!headerSkipped) {
                if (line.toLowerCase().contains("date") && line.toLowerCase().contains("product")) {
                    headerSkipped = true;
                    continue;
                }
            }
            
            try {
                ExportData data = parseLine(line, lineNumber);
                if (data != null) {
                    exportDataList.add(data);
                    successCount++;
                }
            } catch (Exception e) {
                errorCount++;
                log.debug("Failed to parse line {}: {} - Error: {}", lineNumber, line, e.getMessage());
            }
        }
        
        log.info("Loaded {} records successfully, {} errors", successCount, errorCount);
        return exportDataList;
    }
    
    /**
     * Parse a single CSV line into ExportData.
     * Expected format: date,product_type,price_per_ton,volume_tons,destination_country,market_indicator
     */
    private ExportData parseLine(String line, int lineNumber) {
        String[] parts = line.split(",");
        
        if (parts.length < 6) {
            log.trace("Line {} has insufficient columns: {}", lineNumber, parts.length);
            return null;
        }
        
        try {
            // Parse date
            LocalDate date = LocalDate.parse(parts[0].trim(), DATE_FORMATTER);
            
            // Parse product type
            ProductType productType = parseProductType(parts[1].trim());
            if (productType == null) {
                log.trace("Unknown product type on line {}: {}", lineNumber, parts[1]);
                return null;
            }
            
            // Parse price per ton
            double pricePerTon = Double.parseDouble(parts[2].trim());
            
            // Parse volume
            double volume = Double.parseDouble(parts[3].trim());
            
            // Parse destination country
            DestinationCountry country = parseCountry(parts[4].trim());
            if (country == null) {
                log.trace("Unknown country on line {}: {}", lineNumber, parts[4]);
                return null;
            }
            
            // Parse market indicator
            MarketIndicator indicator = parseMarketIndicator(parts[5].trim());
            if (indicator == null) {
                indicator = MarketIndicator.STABLE; // Default
            }
            
            String id = "EXP-" + lineNumber;
            return new ExportData(id, date, productType, pricePerTon, volume, country, indicator, 3.3, 3);
            
        } catch (Exception e) {
            log.trace("Parse error on line {}: {}", lineNumber, e.getMessage());
            return null;
        }
    }
    
    /**
     * Parse product type from string.
     */
    private ProductType parseProductType(String value) {
        try {
            return ProductType.valueOf(value.toUpperCase().replace(" ", "_"));
        } catch (IllegalArgumentException e) {
            // Try alternative mappings
            return switch (value.toLowerCase()) {
                case "olive oil", "oliveoil", "olive_oil" -> ProductType.OLIVE_OIL;
                case "dates", "date" -> ProductType.DATES;
                case "citrus fruits", "citrus_fruits", "citrus" -> ProductType.CITRUS_FRUITS;
                case "wheat" -> ProductType.WHEAT;
                case "tomatoes", "tomato" -> ProductType.TOMATOES;
                case "peppers", "pepper" -> ProductType.PEPPERS;
                default -> null;
            };
        }
    }
    
    /**
     * Parse destination country from string.
     */
    private DestinationCountry parseCountry(String value) {
        DestinationCountry country = COUNTRY_MAPPINGS.get(value.toUpperCase());
        if (country != null) {
            return country;
        }
        
        try {
            return DestinationCountry.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
    
    /**
     * Parse market indicator from string.
     */
    private MarketIndicator parseMarketIndicator(String value) {
        try {
            return MarketIndicator.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            return switch (value.toLowerCase()) {
                case "stable", "normal" -> MarketIndicator.STABLE;
                case "volatile", "unstable" -> MarketIndicator.VOLATILE;
                case "rising", "up", "increasing" -> MarketIndicator.RISING;
                case "falling", "down", "decreasing" -> MarketIndicator.FALLING;
                case "unpredictable", "unknown" -> MarketIndicator.UNPREDICTABLE;
                default -> null;
            };
        }
    }
    
    /**
     * Get export data grouped by product type.
     */
    public Map<ProductType, List<ExportData>> groupByProduct(List<ExportData> data) {
        return data.stream()
                .collect(Collectors.groupingBy(ExportData::productType, 
                        () -> new EnumMap<>(ProductType.class),
                        Collectors.toList()));
    }
    
    /**
     * Get export data grouped by country.
     */
    public Map<DestinationCountry, List<ExportData>> groupByCountry(List<ExportData> data) {
        return data.stream()
                .collect(Collectors.groupingBy(ExportData::destinationCountry,
                        () -> new EnumMap<>(DestinationCountry.class),
                        Collectors.toList()));
    }
    
    /**
     * Filter data by date range.
     */
    public List<ExportData> filterByDateRange(List<ExportData> data, LocalDate startDate, LocalDate endDate) {
        return data.stream()
                .filter(d -> !d.date().isBefore(startDate) && !d.date().isAfter(endDate))
                .sorted(Comparator.comparing(ExportData::date))
                .collect(Collectors.toList());
    }
    
    /**
     * Filter data by product type.
     */
    public List<ExportData> filterByProduct(List<ExportData> data, ProductType productType) {
        return data.stream()
                .filter(d -> d.productType() == productType)
                .sorted(Comparator.comparing(ExportData::date))
                .collect(Collectors.toList());
    }
    
    /**
     * Get unique dates from the dataset.
     */
    public List<LocalDate> getUniqueDates(List<ExportData> data) {
        return data.stream()
                .map(ExportData::date)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }
    
    /**
     * Get price time series for a specific product.
     */
    public double[] getPriceTimeSeries(List<ExportData> data, ProductType productType) {
        return data.stream()
                .filter(d -> d.productType() == productType)
                .sorted(Comparator.comparing(ExportData::date))
                .mapToDouble(ExportData::pricePerTon)
                .toArray();
    }
    
    /**
     * Get dataset statistics.
     */
    public DatasetStatistics getStatistics(List<ExportData> data) {
        if (data.isEmpty()) {
            return new DatasetStatistics(0, null, null, Map.of(), Map.of(), 0, 0, 0);
        }
        
        LocalDate minDate = data.stream().map(ExportData::date).min(LocalDate::compareTo).orElse(null);
        LocalDate maxDate = data.stream().map(ExportData::date).max(LocalDate::compareTo).orElse(null);
        
        Map<ProductType, Long> productCounts = data.stream()
                .collect(Collectors.groupingBy(ExportData::productType, Collectors.counting()));
        
        Map<DestinationCountry, Long> countryCounts = data.stream()
                .collect(Collectors.groupingBy(ExportData::destinationCountry, Collectors.counting()));
        
        double avgPrice = data.stream().mapToDouble(ExportData::pricePerTon).average().orElse(0);
        double minPrice = data.stream().mapToDouble(ExportData::pricePerTon).min().orElse(0);
        double maxPrice = data.stream().mapToDouble(ExportData::pricePerTon).max().orElse(0);
        
        return new DatasetStatistics(
                data.size(), minDate, maxDate,
                productCounts, countryCounts,
                avgPrice, minPrice, maxPrice
        );
    }
    
    /**
     * Record for dataset statistics.
     */
    public record DatasetStatistics(
            int totalRecords,
            LocalDate startDate,
            LocalDate endDate,
            Map<ProductType, Long> recordsByProduct,
            Map<DestinationCountry, Long> recordsByCountry,
            double averagePrice,
            double minPrice,
            double maxPrice
    ) {
        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append("=== Dataset Statistics ===\n");
            sb.append(String.format("Total Records: %d\n", totalRecords));
            sb.append(String.format("Date Range: %s to %s\n", startDate, endDate));
            sb.append(String.format("Price Range: %.2f - %.2f (Avg: %.2f)\n", minPrice, maxPrice, averagePrice));
            sb.append("\nRecords by Product:\n");
            recordsByProduct.forEach((k, v) -> sb.append(String.format("  %s: %d\n", k, v)));
            sb.append("\nRecords by Country:\n");
            recordsByCountry.forEach((k, v) -> sb.append(String.format("  %s: %d\n", k, v)));
            return sb.toString();
        }
    }
}

