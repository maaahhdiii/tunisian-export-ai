package tn.isg.economics.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Represents a dynamically created product that can be added at runtime.
 * Unlike ProductType enum, custom products can be created, modified, and deleted.
 */
public class CustomProduct {
    
    private final String id;
    private String name;
    private String frenchName;
    private String code;
    private double basePrice;
    private String emoji;
    private boolean hasDataset;
    private boolean modelTrained;
    private LocalDateTime createdAt;
    private LocalDateTime lastTrainedAt;
    private int datasetRecords;
    private Double predictedPrice;
    private Double accuracy;
    
    // Dataset storage
    private List<CustomExportRecord> dataset = new ArrayList<>();
    
    public CustomProduct(String name, String frenchName, String code, double basePrice, String emoji) {
        this.id = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.name = name.toUpperCase().replace(" ", "_");
        this.frenchName = frenchName;
        this.code = code;
        this.basePrice = basePrice;
        this.emoji = emoji != null ? emoji : "📦";
        this.hasDataset = false;
        this.modelTrained = false;
        this.createdAt = LocalDateTime.now();
        this.datasetRecords = 0;
    }
    
    // Getters and Setters
    public String getId() { return id; }
    public String getName() { return name; }
    public String getFrenchName() { return frenchName; }
    public String getCode() { return code; }
    public double getBasePrice() { return basePrice; }
    public String getEmoji() { return emoji; }
    public boolean hasDataset() { return hasDataset; }
    public boolean isModelTrained() { return modelTrained; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getLastTrainedAt() { return lastTrainedAt; }
    public int getDatasetRecords() { return datasetRecords; }
    public Double getPredictedPrice() { return predictedPrice; }
    public Double getAccuracy() { return accuracy; }
    public List<CustomExportRecord> getDataset() { return dataset; }
    
    public void setName(String name) { this.name = name.toUpperCase().replace(" ", "_"); }
    public void setFrenchName(String frenchName) { this.frenchName = frenchName; }
    public void setCode(String code) { this.code = code; }
    public void setBasePrice(double basePrice) { this.basePrice = basePrice; }
    public void setEmoji(String emoji) { this.emoji = emoji; }
    public void setHasDataset(boolean hasDataset) { this.hasDataset = hasDataset; }
    public void setModelTrained(boolean modelTrained) { this.modelTrained = modelTrained; }
    public void setLastTrainedAt(LocalDateTime lastTrainedAt) { this.lastTrainedAt = lastTrainedAt; }
    public void setDatasetRecords(int datasetRecords) { this.datasetRecords = datasetRecords; }
    public void setPredictedPrice(Double predictedPrice) { this.predictedPrice = predictedPrice; }
    public void setAccuracy(Double accuracy) { this.accuracy = accuracy; }
    
    public void addDataRecord(CustomExportRecord record) {
        this.dataset.add(record);
        this.datasetRecords = this.dataset.size();
        this.hasDataset = true;
    }
    
    public void clearDataset() {
        this.dataset.clear();
        this.datasetRecords = 0;
        this.hasDataset = false;
        this.modelTrained = false;
        this.predictedPrice = null;
        this.accuracy = null;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CustomProduct that = (CustomProduct) o;
        return Objects.equals(id, that.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    /**
     * Record for storing custom export data
     */
    public static class CustomExportRecord {
        private final String date;
        private final double price;
        private final double volume;
        private final String destination;
        private final String indicator;
        
        public CustomExportRecord(String date, double price, double volume, String destination, String indicator) {
            this.date = date;
            this.price = price;
            this.volume = volume;
            this.destination = destination;
            this.indicator = indicator != null ? indicator : "STABLE";
        }
        
        public String getDate() { return date; }
        public double getPrice() { return price; }
        public double getVolume() { return volume; }
        public String getDestination() { return destination; }
        public String getIndicator() { return indicator; }
    }
}


