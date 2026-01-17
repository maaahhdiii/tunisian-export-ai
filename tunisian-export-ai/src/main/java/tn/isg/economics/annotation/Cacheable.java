package tn.isg.economics.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to mark methods whose results should be cached.
 * Used for expensive AI predictions that can be reused.
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Cacheable {
    /**
     * Cache key prefix.
     * @return Key prefix
     */
    String key() default "";

    /**
     * Time-to-live in seconds.
     * @return TTL in seconds
     */
    int ttlSeconds() default 3600;

    /**
     * Maximum cache size.
     * @return Max entries
     */
    int maxSize() default 1000;

    /**
     * Whether to refresh cache asynchronously.
     * @return true for async refresh
     */
    boolean asyncRefresh() default false;
}

