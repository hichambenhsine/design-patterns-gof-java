package io.github.hichambenhsine.imageframework.filter;

import java.util.Locale;

/**
 * Legacy image filter library. Its API cannot implement {@link IFilter} directly because it
 * requires a filter name and exposes a different method signature.
 */
public class ImplNonStandard {

    /**
     * Applies one of the legacy named filters.
     *
     * @param filterName legacy filter name ({@code inversion} or {@code seuil})
     * @param data       pixel values, never {@code null}
     * @return a new filtered pixel array
     */
    public int[] appliquerFiltre(String filterName, int[] data) {
        if (data == null) {
            throw new IllegalArgumentException("data must not be null");
        }
        if (filterName == null || filterName.isBlank()) {
            throw new IllegalArgumentException("filterName must not be blank");
        }
        String normalized = filterName.trim().toLowerCase(Locale.ROOT);
        return switch (normalized) {
            case "inversion" -> inversion(data);
            case "seuil" -> seuil(data);
            default -> throw new IllegalArgumentException("Unknown legacy filter: " + filterName);
        };
    }

    private static int[] inversion(int[] data) {
        int[] result = new int[data.length];
        for (int i = 0; i < data.length; i++) {
            result[i] = 255 - clamp(data[i]);
        }
        return result;
    }

    private static int[] seuil(int[] data) {
        int[] result = new int[data.length];
        for (int i = 0; i < data.length; i++) {
            result[i] = clamp(data[i]) >= 128 ? 255 : 0;
        }
        return result;
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(255, value));
    }
}
