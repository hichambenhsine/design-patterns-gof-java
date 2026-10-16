package io.github.hichambenhsine.imageframework.app;

import io.github.hichambenhsine.imageframework.compression.CompressionTemplate;
import io.github.hichambenhsine.imageframework.filter.IFilter;
import io.github.hichambenhsine.imageframework.framework.ImageFramework;

import java.util.Arrays;
import java.util.Locale;
import java.util.Scanner;

/**
 * Interactive console client. Implementation classes are entered at runtime and created through
 * {@code Class.forName(...).getDeclaredConstructor().newInstance()}, so the application never
 * depends on their concrete types.
 */
public final class Application {

    private static final int[] SAMPLE = {
            0, 16, 32, 64, 96, 128, 160, 192, 224, 255, 300, -20
    };

    private static final String[] KNOWN_FILTERS = {
            "FiltreStandard", "FiltreContraste", "FilterAdapter"
    };

    private static final String[] KNOWN_COMPRESSIONS = {
            "CompressionRapide", "CompressionHaute"
    };

    private final Scanner scanner;
    private final ImageFramework framework;

    public Application(Scanner scanner) {
        this(scanner, new ImageFramework());
    }

    Application(Scanner scanner, ImageFramework framework) {
        if (scanner == null) {
            throw new IllegalArgumentException("scanner must not be null");
        }
        if (framework == null) {
            throw new IllegalArgumentException("framework must not be null");
        }
        this.scanner = scanner;
        this.framework = framework;
    }

    public static void main(String[] args) {
        new Application(new Scanner(System.in)).run();
    }

    /**
     * Runs the command loop until the user types {@code quit} or closes the input stream.
     */
    public void run() {
        printHelp();
        while (true) {
            System.out.print("> ");
            if (!scanner.hasNextLine()) {
                System.out.println();
                return;
            }
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                continue;
            }

            String[] parts = line.split("\\s+");
            String command = parts[0].toLowerCase(Locale.ROOT);
            try {
                switch (command) {
                    case "filter" -> switchFilter(parts);
                    case "compress" -> switchCompression(parts);
                    case "run" -> processSample();
                    case "sample" -> System.out.println("sample = " + Arrays.toString(SAMPLE));
                    case "help" -> printHelp();
                    case "quit", "exit" -> {
                        System.out.println("Goodbye.");
                        return;
                    }
                    default -> System.out.println("Unknown command. Type 'help' for available commands.");
                }
            } catch (IllegalArgumentException exception) {
                System.out.println("Error: " + exception.getMessage());
            }
        }
    }

    private void switchFilter(String[] parts) {
        if (parts.length < 2) {
            System.out.println("Usage: filter <class name>");
            return;
        }
        IFilter newFilter = ClassInstantiator.instantiate(parts[1], IFilter.class);
        framework.setFilter(newFilter);
        System.out.println("Filter switched to " + newFilter.getClass().getSimpleName());
    }

    private void switchCompression(String[] parts) {
        if (parts.length < 2) {
            System.out.println("Usage: compress <class name>");
            return;
        }
        CompressionTemplate newCompression =
                ClassInstantiator.instantiate(parts[1], CompressionTemplate.class);
        framework.setCompression(newCompression);
        System.out.println("Compression switched to " + newCompression.getClass().getSimpleName());
    }

    private void processSample() {
        int[] filtered = framework.filter(SAMPLE);
        int[] compressed = framework.compresser(SAMPLE);
        System.out.println("source     (" + SAMPLE.length + " px) = " + Arrays.toString(SAMPLE));
        System.out.println("filtered   (" + filtered.length + " px) = " + Arrays.toString(filtered)
                + "  [" + framework.getFilter().getClass().getSimpleName() + "]");
        System.out.println("compressed (" + compressed.length + " px) = " + Arrays.toString(compressed)
                + "  [" + framework.getCompression().getClass().getSimpleName() + "]");
    }

    private void printHelp() {
        System.out.println("Image Framework - dynamic console");
        System.out.println("  filter <class>    switch the IFilter strategy");
        System.out.println("  compress <class>  switch the CompressionTemplate implementation");
        System.out.println("  run               filter and compress the sample image");
        System.out.println("  sample            display the sample pixel array");
        System.out.println("  help              display this help");
        System.out.println("  quit              exit the application");
        System.out.println("Filters: " + Arrays.toString(KNOWN_FILTERS));
        System.out.println("Compressions: " + Arrays.toString(KNOWN_COMPRESSIONS));
        System.out.println("Simple names are resolved in the pattern package; full names are accepted too.");
    }
}
