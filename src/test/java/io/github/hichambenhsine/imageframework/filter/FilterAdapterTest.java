package io.github.hichambenhsine.imageframework.filter;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FilterAdapterTest {

    @Test
    @DisplayName("adapter is a strategy implementation")
    void adapterImplementsFilterContract() {
        assertInstanceOf(IFilter.class, new FilterAdapter());
    }

    @Test
    @DisplayName("default adapter delegates the inversion filter to the legacy library")
    void defaultAdapterUsesInversion() {
        FilterAdapter adapter = new FilterAdapter();

        assertEquals(FilterAdapter.DEFAULT_FILTER_NAME, adapter.getFilterName());
        assertArrayEquals(new int[]{255, 155, 0}, adapter.filter(new int[]{0, 100, 255}));
    }

    @Test
    @DisplayName("adapter can delegate another named legacy filter")
    void adapterSupportsNamedLegacyFilter() {
        FilterAdapter adapter = new FilterAdapter("seuil");

        assertArrayEquals(new int[]{0, 255}, adapter.filter(new int[]{120, 130}));
    }

    @Test
    @DisplayName("adapter forwards the filter name and data to the legacy implementation")
    void adapterForwardsArgumentsToLegacy() {
        int[] data = {1, 2, 3};
        RecordingLegacy legacy = new RecordingLegacy();
        FilterAdapter adapter = new FilterAdapter("inversion", legacy);

        assertArrayEquals(new int[]{42}, adapter.filter(data));
        assertEquals("inversion", legacy.lastFilterName);
        assertSame(data, legacy.lastData);
    }

    @Test
    @DisplayName("legacy errors are propagated through the adapter")
    void legacyErrorsArePropagated() {
        assertThrows(IllegalArgumentException.class,
                () -> new FilterAdapter("inconnu").filter(new int[]{1}));
        assertThrows(IllegalArgumentException.class,
                () -> new FilterAdapter().filter(null));
    }

    @Test
    @DisplayName("adapter rejects blank names and null collaborators")
    void adapterRejectsInvalidConfiguration() {
        assertThrows(IllegalArgumentException.class, () -> new FilterAdapter(" "));
        assertThrows(IllegalArgumentException.class, () -> new FilterAdapter(null));
        assertThrows(IllegalArgumentException.class, () -> new FilterAdapter("seuil", null));
    }

    private static final class RecordingLegacy extends ImplNonStandard {

        private String lastFilterName;
        private int[] lastData;

        @Override
        public int[] appliquerFiltre(String filterName, int[] data) {
            this.lastFilterName = filterName;
            this.lastData = data;
            return new int[]{42};
        }
    }
}
