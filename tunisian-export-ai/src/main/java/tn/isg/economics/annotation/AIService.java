package tn.isg.economics.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to mark classes as AI service providers.
 * Contains metadata about the AI/ML library and version used.
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface AIService {
    /**
     * Name of the AI/ML provider (e.g., "DJL", "ONNX", "TensorFlow").
     * @return Provider name
     */
    String provider();

    /**
     * Version of the AI library.
     * @return Version string
     */
    String version() default "1.0";

    /**
     * Type of AI model (e.g., "LSTM", "Transformer", "Linear").
     * @return Model type
     */
    String modelType() default "Unknown";

    /**
     * Whether this service supports batch predictions.
     * @return true if batch processing is supported
     */
    boolean supportsBatch() default true;

    /**
     * Maximum batch size for predictions.
     * @return Maximum batch size
     */
    int maxBatchSize() default 100;
}

