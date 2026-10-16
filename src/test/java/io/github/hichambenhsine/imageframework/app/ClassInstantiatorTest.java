package io.github.hichambenhsine.imageframework.app;

import io.github.hichambenhsine.imageframework.compression.CompressionHaute;
import io.github.hichambenhsine.imageframework.compression.CompressionRapide;
import io.github.hichambenhsine.imageframework.compression.CompressionTemplate;
import io.github.hichambenhsine.imageframework.filter.FilterAdapter;
import io.github.hichambenhsine.imageframework.filter.FiltreContraste;
import io.github.hichambenhsine.imageframework.filter.FiltreStandard;
import io.github.hichambenhsine.imageframework.filter.IFilter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClassInstantiatorTest {

    @Test
    @DisplayName("simple filter names resolve in the filter package")
    void simpleFilterNameIsResolved() {
        IFilter filter = ClassInstantiator.instantiate("FiltreContraste", IFilter.class);

        assertInstanceOf(FiltreContraste.class, filter);
    }

    @Test
    @DisplayName("simple compression names resolve in the compression package")
    void simpleCompressionNameIsResolved() {
        CompressionTemplate compression =
                ClassInstantiator.instantiate("CompressionHaute", CompressionTemplate.class);

        assertInstanceOf(CompressionHaute.class, compression);
    }

    @Test
    @DisplayName("fully qualified names are loaded directly")
    void fullyQualifiedNameIsLoaded() {
        IFilter filter = ClassInstantiator.instantiate(
                "io.github.hichambenhsine.imageframework.filter.FiltreStandard", IFilter.class);

        assertInstanceOf(FiltreStandard.class, filter);
    }

    @Test
    @DisplayName("adapter is instantiable through its no-arg constructor")
    void adapterIsDynamicallyInstantiable() {
        IFilter filter = ClassInstantiator.instantiate("FilterAdapter", IFilter.class);

        assertInstanceOf(FilterAdapter.class, filter);
        assertEquals(FilterAdapter.DEFAULT_FILTER_NAME, ((FilterAdapter) filter).getFilterName());
    }

    @Test
    @DisplayName("dynamic instantiation returns a fresh instance each time")
    void eachCallCreatesANewInstance() {
        IFilter first = ClassInstantiator.instantiate("FiltreStandard", IFilter.class);
        IFilter second = ClassInstantiator.instantiate("FiltreStandard", IFilter.class);

        assertNotSame(first, second);
    }

    @Test
    @DisplayName("unknown classes are reported")
    void unknownClassIsReported() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> ClassInstantiator.instantiate("ClasseInexistante", IFilter.class));

        assertTrue(exception.getMessage().contains("Unknown class"));
    }

    @Test
    @DisplayName("classes of the wrong type are rejected")
    void wrongTypeIsRejected() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> ClassInstantiator.instantiate(
                        "io.github.hichambenhsine.imageframework.compression.CompressionRapide",
                        IFilter.class));

        assertTrue(exception.getMessage().contains("is not a IFilter"));
    }

    @Test
    @DisplayName("classes without a no-arg constructor are rejected")
    void classWithoutNoArgConstructorIsRejected() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> ClassInstantiator.instantiate(
                        NoDefaultConstructor.class.getName(), NoDefaultConstructor.class));

        assertTrue(exception.getMessage().contains("Cannot instantiate"));
    }

    @Test
    @DisplayName("blank, null and missing contract inputs are rejected")
    void invalidConfigurationIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> ClassInstantiator.instantiate(" ", IFilter.class));
        assertThrows(IllegalArgumentException.class,
                () -> ClassInstantiator.instantiate(null, IFilter.class));
        assertThrows(IllegalArgumentException.class,
                () -> ClassInstantiator.instantiate("FiltreStandard", null));
    }

    @Test
    @DisplayName("compression classes load through the same mechanism")
    void compressionClassIsDynamicallyLoaded() {
        CompressionTemplate compression =
                ClassInstantiator.instantiate("CompressionRapide", CompressionTemplate.class);

        assertInstanceOf(CompressionRapide.class, compression);
    }

    public static final class NoDefaultConstructor {

        public NoDefaultConstructor(String value) {
        }
    }
}
