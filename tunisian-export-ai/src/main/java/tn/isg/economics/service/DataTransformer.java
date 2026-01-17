package tn.isg.economics.service;

import java.util.List;
import java.util.function.Function;

/**
 * Functional interface for transforming data between types.
 * Used for data preprocessing and postprocessing in the ML pipeline.
 * 
 * @param <T> Input type
 * @param <R> Output type
 * 
 * @author Tunisian Export AI System
 * @version 1.0
 */
@FunctionalInterface
public interface DataTransformer<T, R> {

    /**
     * Transforms input data to output type.
     *
     * @param input Input data
     * @return Transformed output
     */
    R transform(T input);

    /**
     * Chains this transformer with another transformer.
     *
     * @param after Transformer to apply after this one
     * @param <V> Final output type
     * @return Combined transformer
     */
    default <V> DataTransformer<T, V> andThen(DataTransformer<? super R, ? extends V> after) {
        return (T t) -> after.transform(transform(t));
    }

    /**
     * Composes this transformer with a preceding transformer.
     *
     * @param before Transformer to apply before this one
     * @param <V> Initial input type
     * @return Combined transformer
     */
    default <V> DataTransformer<V, R> compose(DataTransformer<? super V, ? extends T> before) {
        return (V v) -> transform(before.transform(v));
    }

    /**
     * Transforms a list of inputs.
     *
     * @param inputs List of inputs
     * @return List of transformed outputs
     */
    default List<R> transformAll(List<T> inputs) {
        return inputs.stream()
            .map(this::transform)
            .toList();
    }

    /**
     * Creates an identity transformer that returns input unchanged.
     *
     * @param <T> Type
     * @return Identity transformer
     */
    static <T> DataTransformer<T, T> identity() {
        return t -> t;
    }

    /**
     * Creates a transformer from a standard Function.
     *
     * @param function Standard Java function
     * @param <T> Input type
     * @param <R> Output type
     * @return DataTransformer wrapping the function
     */
    static <T, R> DataTransformer<T, R> from(Function<T, R> function) {
        return function::apply;
    }
}

