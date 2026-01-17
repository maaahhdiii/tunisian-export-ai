package tn.isg.economics.repository;

import tn.isg.economics.model.ExportData;
import tn.isg.economics.model.ProductType;
import tn.isg.economics.model.DestinationCountry;
import tn.isg.economics.exception.DataAccessException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Interface for accessing export data storage.
 * Defines data access operations for ExportData entities.
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
public interface ExportDataRepository {

    /**
     * Finds an export record by its ID.
     *
     * @param id Export record ID
     * @return Optional containing the export data if found
     * @throws DataAccessException if data access fails
     */
    Optional<ExportData> findById(String id) throws DataAccessException;

    /**
     * Retrieves all export records.
     *
     * @return List of all export data
     * @throws DataAccessException if data access fails
     */
    List<ExportData> findAll() throws DataAccessException;

    /**
     * Finds exports by product type.
     *
     * @param productType Product type to filter by
     * @return List of matching export data
     * @throws DataAccessException if data access fails
     */
    List<ExportData> findByProductType(ProductType productType) throws DataAccessException;

    /**
     * Finds exports by destination country.
     *
     * @param country Destination country to filter by
     * @return List of matching export data
     * @throws DataAccessException if data access fails
     */
    List<ExportData> findByDestinationCountry(DestinationCountry country) 
        throws DataAccessException;

    /**
     * Finds exports within a date range.
     *
     * @param startDate Start date (inclusive)
     * @param endDate End date (inclusive)
     * @return List of matching export data
     * @throws DataAccessException if data access fails
     */
    List<ExportData> findByDateRange(LocalDate startDate, LocalDate endDate) 
        throws DataAccessException;

    /**
     * Finds exports by product type and date range.
     *
     * @param productType Product type
     * @param startDate Start date
     * @param endDate End date
     * @return List of matching export data
     * @throws DataAccessException if data access fails
     */
    List<ExportData> findByProductTypeAndDateRange(ProductType productType, 
                                                    LocalDate startDate, 
                                                    LocalDate endDate) 
        throws DataAccessException;

    /**
     * Saves an export record.
     *
     * @param exportData Export data to save
     * @return Saved export data with generated ID if applicable
     * @throws DataAccessException if save fails
     */
    ExportData save(ExportData exportData) throws DataAccessException;

    /**
     * Saves multiple export records.
     *
     * @param exportDataList List of export data to save
     * @return List of saved export data
     * @throws DataAccessException if save fails
     */
    List<ExportData> saveAll(List<ExportData> exportDataList) throws DataAccessException;

    /**
     * Deletes an export record by ID.
     *
     * @param id Export record ID
     * @throws DataAccessException if delete fails
     */
    void deleteById(String id) throws DataAccessException;

    /**
     * Counts total export records.
     *
     * @return Total count
     * @throws DataAccessException if count fails
     */
    long count() throws DataAccessException;

    /**
     * Checks if an export record exists.
     *
     * @param id Export record ID
     * @return true if exists
     * @throws DataAccessException if check fails
     */
    boolean existsById(String id) throws DataAccessException;

    /**
     * Gets the latest export data for each product type.
     *
     * @return List of latest exports per product
     * @throws DataAccessException if query fails
     */
    List<ExportData> findLatestByProductType() throws DataAccessException;

    /**
     * Gets aggregated statistics by product type.
     *
     * @param productType Product type
     * @return Map of statistic name to value
     * @throws DataAccessException if aggregation fails
     */
    java.util.Map<String, Double> getStatisticsByProductType(ProductType productType) 
        throws DataAccessException;
}

