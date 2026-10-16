package io.github.hichambenhsine.imageframework.framework;

import io.github.hichambenhsine.imageframework.compression.CompressionHaute;
import io.github.hichambenhsine.imageframework.compression.CompressionRapide;
import io.github.hichambenhsine.imageframework.filter.FiltreContraste;
import io.github.hichambenhsine.imageframework.filter.FiltreStandard;
import io.github.hichambenhsine.imageframework.filter.IFilter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ImageFrameworkTest {

    @Test
    @DisplayName("default framework uses the standard filter and the fast compression")
    void defaultCollaborators() {
        ImageFramework framework = new ImageFramework();

        assertInstanceOf(FiltreStandard.class, framework.getFilter());
        assertInstanceOf(CompressionRapide.class, framework.getCompression());
    }

    @Test
    @DisplayName("filter delegates to the configured strategy")
    void filterDelegatesToStrategy() {
        IFilter inversion = data -> Arrays.stream(data).map(value -> 255 - value).toArray();
        ImageFramework framework = new ImageFramework(inversion, new CompressionRapide());

        assertArrayEquals(new int[]{255, 155, 0}, framework.filter(new int[]{0, 100, 255}));
    }

    @Test
    @DisplayName("filter strategy can be swapped at runtime")
    void filterCanBeSwappedAtRuntime() {
        ImageFramework framework = new ImageFramework();
        int[] data = {100, 150};

        assertArrayEquals(new int[]{100, 150}, framework.filter(data));

        framework.setFilter(new FiltreContraste());

        assertArrayEquals(new int[]{72, 172}, framework.filter(data));
    }

    @Test
    @DisplayName("compression template can be swapped at runtime")
    void compressionCanBeSwappedAtRuntime() {
        ImageFramework framework = new ImageFramework();
        int[] data = {0, 63, 64, 127, 128, 255, 7, 9};

        assertArrayEquals(new int[]{0, 64, 128, 0}, framework.compresser(data));

        framework.setCompression(new CompressionHaute());

        assertArrayEquals(new int[]{0, 128}, framework.compresser(data));
    }

    @Test
    @DisplayName("filter and compression return independent arrays")
    void resultsAreIndependentArrays() {
        int[] data = {10, 20, 30, 300};
        ImageFramework framework = new ImageFramework();

        int[] filtered = framework.filter(data);
        int[] compressed = framework.compresser(data);

        assertNotSame(data, filtered);
        assertNotSame(data, compressed);
        assertArrayEquals(new int[]{10, 20, 30, 300}, data);
    }

    @Test
    @DisplayName("null pixel data is rejected by both operations")
    void nullDataIsRejected() {
        ImageFramework framework = new ImageFramework();

        assertThrows(IllegalArgumentException.class, () -> framework.filter(null));
        assertThrows(IllegalArgumentException.class, () -> framework.compresser(null));
    }

    @Test
    @DisplayName("null collaborators are rejected")
    void nullCollaboratorsAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new ImageFramework(null, new CompressionRapide()));
        assertThrows(IllegalArgumentException.class,
                () -> new ImageFramework(new FiltreStandard(), null));

        ImageFramework framework = new ImageFramework();
        assertThrows(IllegalArgumentException.class, () -> framework.setFilter(null));
        assertThrows(IllegalArgumentException.class, () -> framework.setCompression(null));
    }
}
