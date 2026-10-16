package io.github.hichambenhsine.imageframework.filter;

/**
 * Strategy contract for image filters. Implementations are interchangeable at runtime.
 */
@FunctionalInterface
public interface IFilter {

    /**
     * Applies the filter to the supplied pixel data.
     *
     * @param data pixel values, never {@code null}
     * @return a new filtered pixel array
     */
    int[] filter(int[] data);
}
