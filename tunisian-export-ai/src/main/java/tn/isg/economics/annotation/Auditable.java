package tn.isg.economics.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to mark methods or classes that should be audited.
 * Used for tracking predictions and report generation for logging and analytics.
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface Auditable {
    /**
     * Action being audited (e.g., "PREDICTION", "REPORT_GENERATION").
     * @return Action name
     */
    String action() default "UNKNOWN";

    /**
     * Category for grouping audit entries.
     * @return Category name
     */
    String category() default "GENERAL";

    /**
     * Whether to log input parameters.
     * @return true to log inputs
     */
    boolean logInputs() default true;

    /**
     * Whether to log output results.
     * @return true to log outputs
     */
    boolean logOutputs() default true;

    /**
     * Whether to measure and log execution time.
     * @return true to log timing
     */
    boolean measureTime() default true;
}

