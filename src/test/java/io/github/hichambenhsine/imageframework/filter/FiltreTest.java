package io.github.hichambenhsine.imageframework.filter;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FiltreTest {

    @Test
    @DisplayName("standard filter clamps values into the 0..255 range")
    void standardFilterClamps() {
        int[] data = {0, 300, -20, 128};

        assertArrayEquals(new int[]{0, 255, 0, 128}, new FiltreStandard().filter(data));
        assertArrayEquals(new int[]{0, 300, -20, 128}, data);
    }

    @Test
    @DisplayName("standard filter rejects null data")
    void standardFilterRejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> new FiltreStandard().filter(null));
    }

    @Test
    @DisplayName("contrast filter stretches values around the 128 pivot")
    void contrastFilterStretchesValues() {
        int[] data = {100, 150};

        assertArrayEquals(new int[]{72, 172}, new FiltreContraste().filter(data));
        assertArrayEquals(new int[]{100, 150}, data);
    }

    @Test
    @DisplayName("contrast factor is configurable")
    void contrastFactorIsConfigurable() {
        FiltreContraste filter = new FiltreContraste(3);

        assertEquals(3, filter.getFacteur());
        assertArrayEquals(new int[]{44, 194}, filter.filter(new int[]{100, 150}));
    }

    @Test
    @DisplayName("contrast filter defaults to a factor of two")
    void contrastFilterHasDefaultFactor() {
        assertEquals(2, new FiltreContraste().getFacteur());
    }

    @Test
    @DisplayName("contrast filter rejects invalid factors and null data")
    void contrastFilterRejectsInvalidInput() {
        assertThrows(IllegalArgumentException.class, () -> new FiltreContraste(0));
        assertThrows(IllegalArgumentException.class, () -> new FiltreContraste().filter(null));
    }
}
