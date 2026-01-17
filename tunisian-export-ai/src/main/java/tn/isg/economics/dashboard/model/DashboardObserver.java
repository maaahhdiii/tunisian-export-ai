package tn.isg.economics.dashboard.model;

/**
 * Observer interface for dashboard updates.
 * Part of the Observer design pattern implementation.
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
public interface DashboardObserver {

    /**
     * Called when the dashboard data is updated.
     *
     * @param statistics Updated dashboard statistics
     */
    void update(DashboardStatistics statistics);
}
