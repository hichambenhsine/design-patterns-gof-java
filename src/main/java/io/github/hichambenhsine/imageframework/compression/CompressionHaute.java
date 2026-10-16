package io.github.hichambenhsine.imageframework.compression;

/**
 * High-ratio compression: quantizes values on a 64-step scale, then keeps every fourth pixel.
 */
public class CompressionHaute extends CompressionTemplate {

    private static final int QUANTUM = 64;
    private static final int SAMPLING_STEP = 4;

    @Override
    protected int[] etape1(int[] data) {
        int[] quantized = new int[data.length];
        for (int i = 0; i < data.length; i++) {
            quantized[i] = (clamp(data[i]) / QUANTUM) * QUANTUM;
        }
        return quantized;
    }

    @Override
    protected int[] etape2(int[] data) {
        int[] sampled = new int[(data.length + SAMPLING_STEP - 1) / SAMPLING_STEP];
        for (int i = 0; i < sampled.length; i++) {
            sampled[i] = data[i * SAMPLING_STEP];
        }
        return sampled;
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(255, value));
    }
}
