package tn.isg.economics.dashboard.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Observable subject for dashboard data updates.
 * Implements the Observer pattern for real-time dashboard updates.
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
public class DashboardDataSubject {

    private final List<DashboardObserver> observers = new ArrayList<>();
    private DashboardStatistics currentStatistics;

    /**
     * Registers an observer to receive updates.
     *
     * @param observer The observer to register
     */
    public void attach(DashboardObserver observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    /**
     * Unregisters an observer.
     *
     * @param observer The observer to remove
     */
    public void detach(DashboardObserver observer) {
        observers.remove(observer);
    }

    /**
     * Notifies all observers of a data update.
     */
    public void notifyObservers() {
        for (DashboardObserver observer : observers) {
            observer.update(currentStatistics);
        }
    }

    /**
     * Updates the statistics and notifies observers.
     *
     * @param statistics New statistics
     */
    public void setStatistics(DashboardStatistics statistics) {
        this.currentStatistics = statistics;
        notifyObservers();
    }

    /**
     * Gets the current statistics.
     *
     * @return Current statistics
     */
    public DashboardStatistics getStatistics() {
        return currentStatistics;
    }
}
