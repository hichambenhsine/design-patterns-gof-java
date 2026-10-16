package io.github.hichambenhsine.imageframework.compression;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CompressionTemplateTest {

    @Test
    @DisplayName("template method is final")
    void templateMethodIsFinal() throws NoSuchMethodException {
        int modifiers = CompressionTemplate.class
                .getMethod("compresser", int[].class)
                .getModifiers();

        assertTrue(Modifier.isFinal(modifiers));
    }

    @Test
    @DisplayName("skeleton calls etape1 then etape2")
    void skeletonCallsStepsInOrder() {
        RecordingCompression compression = new RecordingCompression();

        assertArrayEquals(new int[]{6}, compression.compresser(new int[]{1, 2, 3}));
        assertEquals(List.of("etape1", "etape2"), compression.calls);
    }

    @Test
    @DisplayName("fast compression samples then quantizes")
    void fastCompressionOutputIsDeterministic() {
        assertArrayEquals(new int[]{0, 16, 48},
                new CompressionRapide().compresser(new int[]{10, 20, 30, 40, 50}));
    }

    @Test
    @DisplayName("high compression quantizes then samples")
    void highCompressionOutputIsDeterministic() {
        assertArrayEquals(new int[]{0, 128},
                new CompressionHaute().compresser(new int[]{0, 63, 64, 127, 128, 255, 7, 9}));
    }

    @Test
    @DisplayName("compression reduces or preserves the pixel count")
    void compressionDoesNotGrowData() {
        int[] data = new int[10];

        assertTrue(new CompressionRapide().compresser(data).length <= data.length);
        assertTrue(new CompressionHaute().compresser(data).length <= data.length);
    }

    @Test
    @DisplayName("empty images stay empty")
    void emptyImageStaysEmpty() {
        assertArrayEquals(new int[0], new CompressionRapide().compresser(new int[0]));
        assertArrayEquals(new int[0], new CompressionHaute().compresser(new int[0]));
    }

    @Test
    @DisplayName("null data is rejected by the fixed skeleton")
    void nullDataIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new CompressionRapide().compresser(null));
        assertThrows(IllegalArgumentException.class,
                () -> new CompressionHaute().compresser(null));
    }

    private static final class RecordingCompression extends CompressionTemplate {

        private final List<String> calls = new ArrayList<>();

        @Override
        protected int[] etape1(int[] data) {
            calls.add("etape1");
            return new int[]{data.length};
        }

        @Override
        protected int[] etape2(int[] data) {
            calls.add("etape2");
            return new int[]{data[0] * 2};
        }
    }
}
