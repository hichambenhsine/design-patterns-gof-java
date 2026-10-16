package io.github.hichambenhsine.imageframework.compression;

/**
 * Template Method that fixes the compression algorithm skeleton. Subclasses only provide the
 * variable preparation and reduction steps.
 */
public abstract class CompressionTemplate {

    /**
     * Runs the compression algorithm. The skeleton is final so every implementation follows the
     * same sequence of steps.
     *
     * @param data pixel values, never {@code null}
     * @return a new compressed pixel array
     */
    public final int[] compresser(int[] data) {
        if (data == null) {
            throw new IllegalArgumentException("data must not be null");
        }
        int[] prepared = etape1(data);
        return etape2(prepared);
    }

    /**
     * Variable step: prepare or quantize the source pixels.
     */
    protected abstract int[] etape1(int[] data);

    /**
     * Variable step: reduce the prepared pixel stream.
     */
    protected abstract int[] etape2(int[] data);
}
