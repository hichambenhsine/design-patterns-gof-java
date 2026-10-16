package io.github.hichambenhsine.imageframework.filter;

/**
 * Adapter that exposes the legacy {@link ImplNonStandard} library through the {@link IFilter}
 * strategy contract. The no-arg constructor keeps the class loadable by
 * {@code Class.forName(...).getDeclaredConstructor().newInstance()}.
 */
public class FilterAdapter implements IFilter {

    public static final String DEFAULT_FILTER_NAME = "inversion";

    private final String filterName;
    private final ImplNonStandard legacy;

    public FilterAdapter() {
        this(DEFAULT_FILTER_NAME, new ImplNonStandard());
    }

    public FilterAdapter(String filterName) {
        this(filterName, new ImplNonStandard());
    }

    public FilterAdapter(String filterName, ImplNonStandard legacy) {
        if (filterName == null || filterName.isBlank()) {
            throw new IllegalArgumentException("filterName must not be blank");
        }
        if (legacy == null) {
            throw new IllegalArgumentException("legacy must not be null");
        }
        this.filterName = filterName;
        this.legacy = legacy;
    }

    public String getFilterName() {
        return filterName;
    }

    @Override
    public int[] filter(int[] data) {
        return legacy.appliquerFiltre(filterName, data);
    }
}
