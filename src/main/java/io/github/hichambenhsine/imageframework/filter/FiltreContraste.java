package io.github.hichambenhsine.imageframework.filter;

/**
 * Contrast filter that stretches pixel values around the middle of the range (128).
 */
public class FiltreContraste implements IFilter {

    private static final int DEFAULT_FACTOR = 2;
    private static final int PIVOT = 128;

    private final int facteur;

    public FiltreContraste() {
        this(DEFAULT_FACTOR);
    }

    public FiltreContraste(int facteur) {
        if (facteur < 1) {
            throw new IllegalArgumentException("facteur must be greater than or equal to 1");
        }
        this.facteur = facteur;
    }

    public int getFacteur() {
        return facteur;
    }

    @Override
    public int[] filter(int[] data) {
        if (data == null) {
            throw new IllegalArgumentException("data must not be null");
        }
        int[] result = new int[data.length];
        for (int i = 0; i < data.length; i++) {
            long contrasted = PIVOT + (data[i] - (long) PIVOT) * facteur;
            result[i] = (int) Math.max(0, Math.min(255, contrasted));
        }
        return result;
    }
}
