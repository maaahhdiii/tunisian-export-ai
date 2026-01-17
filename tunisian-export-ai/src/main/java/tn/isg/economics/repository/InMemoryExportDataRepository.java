package tn.isg.economics.repository;

import lombok.extern.slf4j.Slf4j;
import tn.isg.economics.model.ExportData;
import tn.isg.economics.model.ProductType;
import tn.isg.economics.model.DestinationCountry;
import tn.isg.economics.exception.DataAccessException;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * In-memory implementation of ExportDataRepository.
 * Uses ConcurrentHashMap for thread-safe operations.
 * Demonstrates Java Collections Framework usage.
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
@Slf4j
public class InMemoryExportDataRepository implements ExportDataRepository {

    private final Map<String, ExportData> dataStore = new ConcurrentHashMap<>();
    
    // Indexes for faster lookups
    private final Map<ProductType, Set<String>> productIndex = new ConcurrentHashMap<>();
    private final Map<DestinationCountry, Set<String>> countryIndex = new ConcurrentHashMap<>();
    private final TreeMap<LocalDate, Set<String>> dateIndex = new TreeMap<>();

    /**
     * Constructs an empty repository.
     */
    public InMemoryExportDataRepository() {
        // Initialize indexes for all enum values
        for (ProductType type : ProductType.values()) {
            productIndex.put(type, ConcurrentHashMap.newKeySet());
        }
        for (DestinationCountry country : DestinationCountry.values()) {
            countryIndex.put(country, ConcurrentHashMap.newKeySet());
        }
        log.info("InMemoryExportDataRepository initialized");
    }

    @Override
    public Optional<ExportData> findById(String id) throws DataAccessException {
        try {
            return Optional.ofNullable(dataStore.get(id));
        } catch (Exception e) {
            throw new DataAccessException("Failed to find export data by ID", e);
        }
    }

    @Override
    public List<ExportData> findAll() throws DataAccessException {
        try {
            return new ArrayList<>(dataStore.values());
        } catch (Exception e) {
            throw new DataAccessException("Failed to retrieve all export data", e);
        }
    }

    @Override
    public List<ExportData> findByProductType(ProductType productType) throws DataAccessException {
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
    public List<ExportData> findByDestinationCountry(DestinationCountry country) 
            throws DataAccessException {
        try {
            Set<String> ids = countryIndex.getOrDefault(country, Set.of());
            return ids.stream()
                .map(dataStore::get)
                .filter(Objects::nonNull)
                .toList();
        } catch (Exception e) {
            throw new DataAccessException("Failed to find by destination country", e);
        }
    }

    @Override
    public List<ExportData> findByDateRange(LocalDate startDate, LocalDate endDate) 
            throws DataAccessException {
        try {
            synchronized (dateIndex) {
                NavigableMap<LocalDate, Set<String>> subMap = 
                    dateIndex.subMap(startDate, true, endDate, true);
                
                return subMap.values().stream()
                    .flatMap(Set::stream)
                    .map(dataStore::get)
                    .filter(Objects::nonNull)
                    .toList();
            }
        } catch (Exception e) {
            throw new DataAccessException("Failed to find by date range", e);
        }
    }

    @Override
    public List<ExportData> findByProductTypeAndDateRange(ProductType productType,
                                                           LocalDate startDate,
                                                           LocalDate endDate) 
            throws DataAccessException {
        try {
            Set<String> productIds = productIndex.getOrDefault(productType, Set.of());
            
            synchronized (dateIndex) {
                NavigableMap<LocalDate, Set<String>> subMap = 
                    dateIndex.subMap(startDate, true, endDate, true);
                
                Set<String> dateIds = subMap.values().stream()
                    .flatMap(Set::stream)
                    .collect(Collectors.toSet());
                
                // Intersection of product and date indexes
                return productIds.stream()
                    .filter(dateIds::contains)
                    .map(dataStore::get)
                    .filter(Objects::nonNull)
                    .toList();
            }
        } catch (Exception e) {
            throw new DataAccessException("Failed to find by product type and date range", e);
        }
    }

    @Override
    public ExportData save(ExportData exportData) throws DataAccessException {
        try {
            String id = exportData.id();
            
            // Remove from old indexes if updating
            ExportData existing = dataStore.get(id);
            if (existing != null) {
                removeFromIndexes(existing);
            }
            
            // Save to store
            dataStore.put(id, exportData);
            
            // Update indexes
            addToIndexes(exportData);
            
            log.debug("Saved export data: {}", id);
            return exportData;
            
        } catch (Exception e) {
            throw new DataAccessException("Failed to save export data", e);
        }
    }

    @Override
    public List<ExportData> saveAll(List<ExportData> exportDataList) throws DataAccessException {
        try {
            List<ExportData> saved = new ArrayList<>();
            for (ExportData data : exportDataList) {
                saved.add(save(data));
            }
            log.info("Saved {} export records", saved.size());
            return saved;
        } catch (Exception e) {
            throw new DataAccessException("Failed to save batch of export data", e);
        }
    }

    @Override
    public void deleteById(String id) throws DataAccessException {
        try {
            ExportData existing = dataStore.remove(id);
            if (existing != null) {
                removeFromIndexes(existing);
                log.debug("Deleted export data: {}", id);
            }
        } catch (Exception e) {
            throw new DataAccessException("Failed to delete export data", e);
        }
    }

    @Override
    public long count() throws DataAccessException {
        return dataStore.size();
    }

    @Override
    public boolean existsById(String id) throws DataAccessException {
        return dataStore.containsKey(id);
    }

    @Override
    public List<ExportData> findLatestByProductType() throws DataAccessException {
        try {
            Map<ProductType, ExportData> latest = new EnumMap<>(ProductType.class);
            
            for (ExportData data : dataStore.values()) {
                ProductType type = data.productType();
                ExportData current = latest.get(type);
                
                if (current == null || data.date().isAfter(current.date())) {
                    latest.put(type, data);
                }
            }
            
            return new ArrayList<>(latest.values());
        } catch (Exception e) {
            throw new DataAccessException("Failed to find latest by product type", e);
        }
    }

    @Override
    public Map<String, Double> getStatisticsByProductType(ProductType productType) 
            throws DataAccessException {
        try {
            List<ExportData> data = findByProductType(productType);
            
            if (data.isEmpty()) {
                return Map.of("count", 0.0);
            }
            
            DoubleSummaryStatistics priceStats = data.stream()
                .mapToDouble(ExportData::pricePerTon)
                .summaryStatistics();
            
            DoubleSummaryStatistics volumeStats = data.stream()
                .mapToDouble(ExportData::volume)
                .summaryStatistics();
            
            Map<String, Double> stats = new LinkedHashMap<>();
            stats.put("count", (double) data.size());
            stats.put("avgPrice", priceStats.getAverage());
            stats.put("minPrice", priceStats.getMin());
            stats.put("maxPrice", priceStats.getMax());
            stats.put("totalVolume", volumeStats.getSum());
            stats.put("avgVolume", volumeStats.getAverage());
            stats.put("totalValue", data.stream()
                .mapToDouble(ExportData::getTotalValue)
                .sum());
            
            return stats;
        } catch (Exception e) {
            throw new DataAccessException("Failed to calculate statistics", e);
        }
    }

    /**
     * Adds export data to all indexes.
     */
    private void addToIndexes(ExportData data) {
        productIndex.get(data.productType()).add(data.id());
        countryIndex.get(data.destinationCountry()).add(data.id());
        
        synchronized (dateIndex) {
            dateIndex.computeIfAbsent(data.date(), k -> ConcurrentHashMap.newKeySet())
                .add(data.id());
        }
    }

    /**
     * Removes export data from all indexes.
     */
    private void removeFromIndexes(ExportData data) {
        productIndex.get(data.productType()).remove(data.id());
        countryIndex.get(data.destinationCountry()).remove(data.id());
        
        synchronized (dateIndex) {
            Set<String> dateSet = dateIndex.get(data.date());
            if (dateSet != null) {
                dateSet.remove(data.id());
                if (dateSet.isEmpty()) {
                    dateIndex.remove(data.date());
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
        countryIndex.values().forEach(Set::clear);
        synchronized (dateIndex) {
            dateIndex.clear();
        }
        log.info("Repository cleared");
    }

    /**
     * Gets the count of records per product type.
     *
     * @return Map of product type to count
     */
    public Map<ProductType, Integer> countByProductType() {
        Map<ProductType, Integer> counts = new EnumMap<>(ProductType.class);
        for (ProductType type : ProductType.values()) {
            counts.put(type, productIndex.get(type).size());
        }
        return counts;
    }

    /**
     * Gets the count of records per destination country.
     *
     * @return Map of country to count
     */
    public Map<DestinationCountry, Integer> countByCountry() {
        Map<DestinationCountry, Integer> counts = new EnumMap<>(DestinationCountry.class);
        for (DestinationCountry country : DestinationCountry.values()) {
            counts.put(country, countryIndex.get(country).size());
        }
        return counts;
    }
}

