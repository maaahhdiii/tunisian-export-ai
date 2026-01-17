package tn.isg.economics.repository;

import lombok.extern.slf4j.Slf4j;
import tn.isg.economics.model.PricePrediction;
import tn.isg.economics.model.ProductType;
import tn.isg.economics.model.PredictionStatus;
import tn.isg.economics.exception.DataAccessException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * In-memory implementation of PredictionRepository.
 * Stores predictions with indexed access for common queries.
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
@Slf4j
public class InMemoryPredictionRepository implements PredictionRepository {

    private final Map<String, PricePrediction> dataStore = new ConcurrentHashMap<>();
    
    // Indexes for faster lookups
    private final Map<ProductType, Set<String>> productIndex = new ConcurrentHashMap<>();
    private final Map<PredictionStatus, Set<String>> statusIndex = new ConcurrentHashMap<>();
    private final TreeMap<LocalDateTime, Set<String>> timestampIndex = new TreeMap<>();

    /**
     * Constructs an empty prediction repository.
     */
    public InMemoryPredictionRepository() {
        // Initialize indexes
        for (ProductType type : ProductType.values()) {
            productIndex.put(type, ConcurrentHashMap.newKeySet());
        }
        for (PredictionStatus status : PredictionStatus.values()) {
            statusIndex.put(status, ConcurrentHashMap.newKeySet());
        }
        log.info("InMemoryPredictionRepository initialized");
    }

    @Override
    public Optional<PricePrediction> findById(String id) throws DataAccessException {
        try {
            return Optional.ofNullable(dataStore.get(id));
        } catch (Exception e) {
            throw new DataAccessException("Failed to find prediction by ID", e);
        }
    }

    @Override
    public List<PricePrediction> findAll() throws DataAccessException {
        try {
            return new ArrayList<>(dataStore.values());
        } catch (Exception e) {
            throw new DataAccessException("Failed to retrieve all predictions", e);
        }
    }

    @Override
    public List<PricePrediction> findByProductType(ProductType productType) 
            throws DataAccessException {
        try {
            Set<String> ids = productIndex.getOrDefault(productType, Set.of());
            return ids.stream()
                .map(dataStore::get)
                .filter(Objects::nonNull)
                .toList();
        } catch (Exception e) {
            throw new DataAccessException("Failed to find by product type", e);
        }
    }

    @Override
    public List<PricePrediction> findByStatus(PredictionStatus status) throws DataAccessException {
        try {
            Set<String> ids = statusIndex.getOrDefault(status, Set.of());
            return ids.stream()
                .map(dataStore::get)
                .filter(Objects::nonNull)
                .toList();
        } catch (Exception e) {
            throw new DataAccessException("Failed to find by status", e);
        }
    }

    @Override
    public List<PricePrediction> findByGeneratedAtAfter(LocalDateTime timestamp) 
            throws DataAccessException {
        try {
            synchronized (timestampIndex) {
                NavigableMap<LocalDateTime, Set<String>> subMap = 
                    timestampIndex.tailMap(timestamp, false);
                
                return subMap.values().stream()
                    .flatMap(Set::stream)
                    .map(dataStore::get)
                    .filter(Objects::nonNull)
                    .toList();
            }
        } catch (Exception e) {
            throw new DataAccessException("Failed to find by timestamp", e);
        }
    }

    @Override
    public List<PricePrediction> findByPredictionDateRange(LocalDate startDate, LocalDate endDate) 
            throws DataAccessException {
        try {
            return dataStore.values().stream()
                .filter(p -> !p.predictionDate().isBefore(startDate) && 
                             !p.predictionDate().isAfter(endDate))
                .toList();
        } catch (Exception e) {
            throw new DataAccessException("Failed to find by date range", e);
        }
    }

    @Override
    public List<PricePrediction> findByConfidenceGreaterThan(double minConfidence) 
            throws DataAccessException {
        try {
            return dataStore.values().stream()
                .filter(p -> p.confidence() > minConfidence)
                .sorted(Comparator.comparing(PricePrediction::confidence).reversed())
                .toList();
        } catch (Exception e) {
            throw new DataAccessException("Failed to find by confidence", e);
        }
    }

    @Override
    public PricePrediction save(PricePrediction prediction) throws DataAccessException {
        try {
            String id = prediction.id();
            
            // Remove from old indexes if updating
            PricePrediction existing = dataStore.get(id);
            if (existing != null) {
                removeFromIndexes(existing);
            }
            
            // Save to store
            dataStore.put(id, prediction);
            
            // Update indexes
            addToIndexes(prediction);
            
            log.debug("Saved prediction: {}", id);
            return prediction;
            
        } catch (Exception e) {
            throw new DataAccessException("Failed to save prediction", e);
        }
    }

    @Override
    public List<PricePrediction> saveAll(List<PricePrediction> predictions) 
            throws DataAccessException {
        try {
            List<PricePrediction> saved = new ArrayList<>();
            for (PricePrediction prediction : predictions) {
                saved.add(save(prediction));
            }
            log.info("Saved {} predictions", saved.size());
            return saved;
        } catch (Exception e) {
            throw new DataAccessException("Failed to save batch of predictions", e);
        }
    }

    @Override
    public void deleteById(String id) throws DataAccessException {
        try {
            PricePrediction existing = dataStore.remove(id);
            if (existing != null) {
                removeFromIndexes(existing);
                log.debug("Deleted prediction: {}", id);
            }
        } catch (Exception e) {
            throw new DataAccessException("Failed to delete prediction", e);
        }
    }

    @Override
    public int deleteOlderThan(LocalDateTime olderThan) throws DataAccessException {
        try {
            List<String> idsToDelete;
            
            synchronized (timestampIndex) {
                NavigableMap<LocalDateTime, Set<String>> oldEntries = 
                    timestampIndex.headMap(olderThan, false);
                
                idsToDelete = oldEntries.values().stream()
                    .flatMap(Set::stream)
                    .toList();
            }
            
            for (String id : idsToDelete) {
                deleteById(id);
            }
            
            log.info("Deleted {} old predictions", idsToDelete.size());
            return idsToDelete.size();
            
        } catch (Exception e) {
            throw new DataAccessException("Failed to delete old predictions", e);
        }
    }

    @Override
    public long countByStatus(PredictionStatus status) throws DataAccessException {
        try {
            return statusIndex.getOrDefault(status, Set.of()).size();
        } catch (Exception e) {
            throw new DataAccessException("Failed to count by status", e);
        }
    }

    @Override
    public double getAverageConfidenceByProductType(ProductType productType) 
            throws DataAccessException {
        try {
            List<PricePrediction> predictions = findByProductType(productType);
            
            return predictions.stream()
                .mapToDouble(PricePrediction::confidence)
                .average()
                .orElse(0.0);
        } catch (Exception e) {
            throw new DataAccessException("Failed to calculate average confidence", e);
        }
    }

    @Override
    public Optional<PricePrediction> findLatestByProductType(ProductType productType) 
            throws DataAccessException {
        try {
            return findByProductType(productType).stream()
                .max(Comparator.comparing(PricePrediction::generatedAt));
        } catch (Exception e) {
            throw new DataAccessException("Failed to find latest prediction", e);
        }
    }

    /**
     * Adds prediction to all indexes.
     */
    private void addToIndexes(PricePrediction prediction) {
        productIndex.get(prediction.productType()).add(prediction.id());
        statusIndex.get(prediction.status()).add(prediction.id());
        
        synchronized (timestampIndex) {
            timestampIndex.computeIfAbsent(prediction.generatedAt(), k -> ConcurrentHashMap.newKeySet())
                .add(prediction.id());
        }
    }

    /**
     * Removes prediction from all indexes.
     */
    private void removeFromIndexes(PricePrediction prediction) {
        productIndex.get(prediction.productType()).remove(prediction.id());
        statusIndex.get(prediction.status()).remove(prediction.id());
        
        synchronized (timestampIndex) {
            Set<String> timestampSet = timestampIndex.get(prediction.generatedAt());
            if (timestampSet != null) {
                timestampSet.remove(prediction.id());
                if (timestampSet.isEmpty()) {
                    timestampIndex.remove(prediction.generatedAt());
                }
            }
        }
    }

    /**
     * Clears all data from the repository.
     */
    public void clear() {
        dataStore.clear();
        productIndex.values().forEach(Set::clear);
        statusIndex.values().forEach(Set::clear);
        synchronized (timestampIndex) {
            timestampIndex.clear();
        }
        log.info("Prediction repository cleared");
    }

    /**
     * Gets summary statistics for all predictions.
     *
     * @return Map of statistic name to value
     */
    public Map<String, Object> getSummaryStatistics() {
        Map<String, Object> stats = new LinkedHashMap<>();
        
        stats.put("totalCount", dataStore.size());
        
        // Count by status
        Map<PredictionStatus, Long> statusCounts = dataStore.values().stream()
            .collect(Collectors.groupingBy(PricePrediction::status, Collectors.counting()));
        stats.put("byStatus", statusCounts);
        
        // Count by product
        Map<ProductType, Long> productCounts = dataStore.values().stream()
            .collect(Collectors.groupingBy(PricePrediction::productType, Collectors.counting()));
        stats.put("byProduct", productCounts);
        
        // Confidence stats
        DoubleSummaryStatistics confidenceStats = dataStore.values().stream()
            .mapToDouble(PricePrediction::confidence)
            .summaryStatistics();
        stats.put("avgConfidence", confidenceStats.getAverage());
        stats.put("minConfidence", confidenceStats.getMin());
        stats.put("maxConfidence", confidenceStats.getMax());
        
        return stats;
    }
}

