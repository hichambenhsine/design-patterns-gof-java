package io.github.hichambenhsine.imageframework.framework;

import io.github.hichambenhsine.imageframework.compression.CompressionRapide;
import io.github.hichambenhsine.imageframework.compression.CompressionTemplate;
import io.github.hichambenhsine.imageframework.filter.FiltreStandard;
import io.github.hichambenhsine.imageframework.filter.IFilter;

/**
 * Facade of the image processing framework. Both collaborators are replaceable at runtime, which
 * keeps the framework closed for modification and open for extension.
 */
public class ImageFramework {

    private IFilter filter;
    private CompressionTemplate compression;

    public ImageFramework() {
        this(new FiltreStandard(), new CompressionRapide());
    }

    public ImageFramework(IFilter filter, CompressionTemplate compression) {
        setFilter(filter);
        setCompression(compression);
    }

    /**
     * Applies the current filter strategy.
     */
    public int[] filter(int[] data) {
        return filter.filter(data);
    }

    /**
     * Applies the current compression template.
     */
    public int[] compresser(int[] data) {
        return compression.compresser(data);
    }

    public void setFilter(IFilter filter) {
        if (filter == null) {
            throw new IllegalArgumentException("filter must not be null");
        }
        this.filter = filter;
    }

    public void setCompression(CompressionTemplate compression) {
        if (compression == null) {
            throw new IllegalArgumentException("compression must not be null");
        }
        this.compression = compression;
    }

    public IFilter getFilter() {
        return filter;
    }

    public CompressionTemplate getCompression() {
        return compression;
    }
}
