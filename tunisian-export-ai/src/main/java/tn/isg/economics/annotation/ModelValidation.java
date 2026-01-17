package tn.isg.economics.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to mark methods that require model validation before execution.
 * Used to ensure prediction methods meet minimum confidence thresholds.
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ModelValidation {
    /**
     * Minimum confidence threshold required for predictions.
     * @return Minimum confidence value (0.0 to 1.0)
     */
    double minConfidence() default 0.5;

    /**
     * Description of the validation requirement.
     * @return Validation description
     */
    String description() default "";

    /**
     * Whether to throw an exception if validation fails.
     * @return true to throw exception on failure
     */
    boolean failOnLowConfidence() default false;

    /**
     * Maximum acceptable error rate for the model.
     * @return Maximum error rate (0.0 to 1.0)
     */
    double maxErrorRate() default 0.2;
}

