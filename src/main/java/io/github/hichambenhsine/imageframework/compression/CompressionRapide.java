package io.github.hichambenhsine.imageframework.compression;

/**
 * Fast compression: keeps every second pixel, then quantizes values on a 16-step scale.
 */
public class CompressionRapide extends CompressionTemplate {

    private static final int QUANTUM = 16;

    @Override
    protected int[] etape1(int[] data) {
        int[] sampled = new int[(data.length + 1) / 2];
        for (int i = 0; i < sampled.length; i++) {
            sampled[i] = data[i * 2];
        }
        return sampled;
    }

    @Override
    protected int[] etape2(int[] data) {
        int[] quantized = new int[data.length];
        for (int i = 0; i < data.length; i++) {
            quantized[i] = (clamp(data[i]) / QUANTUM) * QUANTUM;
        }
        return quantized;
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(255, value));
    }
}
