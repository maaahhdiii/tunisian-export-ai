package tn.isg.economics.repository;

import tn.isg.economics.model.PricePrediction;
import tn.isg.economics.model.ProductType;
import tn.isg.economics.model.PredictionStatus;
import tn.isg.economics.exception.DataAccessException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Interface for accessing prediction data storage.
 * Defines data access operations for PricePrediction entities.
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
public interface PredictionRepository {

    /**
     * Finds a prediction by its ID.
     *
     * @param id Prediction ID
     * @return Optional containing the prediction if found
     * @throws DataAccessException if data access fails
     */
    Optional<PricePrediction> findById(String id) throws DataAccessException;

    /**
     * Retrieves all predictions.
     *
     * @return List of all predictions
     * @throws DataAccessException if data access fails
     */
    List<PricePrediction> findAll() throws DataAccessException;

    /**
     * Finds predictions by product type.
     *
     * @param productType Product type to filter by
     * @return List of matching predictions
     * @throws DataAccessException if data access fails
     */
    List<PricePrediction> findByProductType(ProductType productType) throws DataAccessException;

    /**
     * Finds predictions by status.
     *
     * @param status Prediction status to filter by
     * @return List of matching predictions
     * @throws DataAccessException if data access fails
     */
    List<PricePrediction> findByStatus(PredictionStatus status) throws DataAccessException;

    /**
     * Finds predictions generated after a specific time.
     *
     * @param timestamp Generation timestamp threshold
     * @return List of matching predictions
     * @throws DataAccessException if data access fails
     */
    List<PricePrediction> findByGeneratedAtAfter(LocalDateTime timestamp) 
        throws DataAccessException;

    /**
     * Finds predictions for a target date range.
     *
     * @param startDate Start date (inclusive)
     * @param endDate End date (inclusive)
     * @return List of matching predictions
     * @throws DataAccessException if data access fails
     */
    List<PricePrediction> findByPredictionDateRange(LocalDate startDate, LocalDate endDate) 
        throws DataAccessException;

    /**
     * Finds high-confidence predictions.
     *
     * @param minConfidence Minimum confidence threshold
     * @return List of predictions above threshold
     * @throws DataAccessException if data access fails
     */
    List<PricePrediction> findByConfidenceGreaterThan(double minConfidence) 
        throws DataAccessException;

    /**
     * Saves a prediction.
     *
     * @param prediction Prediction to save
     * @return Saved prediction
     * @throws DataAccessException if save fails
     */
    PricePrediction save(PricePrediction prediction) throws DataAccessException;

    /**
     * Saves multiple predictions.
     *
     * @param predictions List of predictions to save
     * @return List of saved predictions
     * @throws DataAccessException if save fails
     */
    List<PricePrediction> saveAll(List<PricePrediction> predictions) throws DataAccessException;

    /**
     * Deletes a prediction by ID.
     *
     * @param id Prediction ID
     * @throws DataAccessException if delete fails
     */
    void deleteById(String id) throws DataAccessException;

    /**
     * Deletes old predictions.
     *
     * @param olderThan Delete predictions older than this
     * @return Number of deleted records
     * @throws DataAccessException if delete fails
     */
    int deleteOlderThan(LocalDateTime olderThan) throws DataAccessException;

    /**
     * Counts predictions by status.
     *
     * @param status Status to count
     * @return Count of predictions with status
     * @throws DataAccessException if count fails
     */
    long countByStatus(PredictionStatus status) throws DataAccessException;

    /**
     * Gets average confidence by product type.
     *
     * @param productType Product type
     * @return Average confidence score
     * @throws DataAccessException if calculation fails
     */
    double getAverageConfidenceByProductType(ProductType productType) throws DataAccessException;

    /**
     * Gets the most recent prediction for a product type.
     *
     * @param productType Product type
     * @return Optional containing the latest prediction
     * @throws DataAccessException if query fails
     */
    Optional<PricePrediction> findLatestByProductType(ProductType productType) 
        throws DataAccessException;
}

