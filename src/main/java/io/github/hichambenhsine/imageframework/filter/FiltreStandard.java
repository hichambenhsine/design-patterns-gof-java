package io.github.hichambenhsine.imageframework.filter;

/**
 * Baseline filter that clamps every pixel into the supported {@code 0..255} range.
 */
public class FiltreStandard implements IFilter {

    @Override
    public int[] filter(int[] data) {
        if (data == null) {
            throw new IllegalArgumentException("data must not be null");
        }
        int[] result = new int[data.length];
        for (int i = 0; i < data.length; i++) {
            result[i] = clamp(data[i]);
        }
        return result;
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(255, value));
    }
}
