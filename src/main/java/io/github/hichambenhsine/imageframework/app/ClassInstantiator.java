package io.github.hichambenhsine.imageframework.app;

/**
 * Creates pattern participants from class names supplied at runtime. Simple names are resolved in
 * the package of the expected contract, while fully qualified names are loaded as-is.
 */
public final class ClassInstantiator {

    private ClassInstantiator() {
    }

    /**
     * Instantiates a class by name and checks that it implements the expected contract.
     *
     * @param className    simple or fully qualified class name
     * @param expectedType contract the created instance must satisfy
     * @param <T>          contract type
     * @return a new instance created through its no-arg constructor
     * @throws IllegalArgumentException when the name is blank, unknown, not instantiable or of the
     *                                  wrong type
     */
    public static <T> T instantiate(String className, Class<T> expectedType) {
        if (expectedType == null) {
            throw new IllegalArgumentException("expectedType must not be null");
        }
        if (className == null || className.isBlank()) {
            throw new IllegalArgumentException("className must not be blank");
        }

        String resolvedName = resolveClassName(className.trim(), expectedType);
        Class<?> type;
        try {
            type = Class.forName(resolvedName);
        } catch (ClassNotFoundException exception) {
            throw new IllegalArgumentException("Unknown class: " + className, exception);
        }

        Object instance;
        try {
            instance = type.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException exception) {
            throw new IllegalArgumentException("Cannot instantiate class: " + resolvedName, exception);
        }

        if (!expectedType.isInstance(instance)) {
            throw new IllegalArgumentException(
                    resolvedName + " is not a " + expectedType.getSimpleName());
        }
        return expectedType.cast(instance);
    }

    static String resolveClassName(String className, Class<?> expectedType) {
        if (className.contains(".")) {
            return className;
        }
        String candidate = expectedType.getPackageName() + "." + className;
        try {
            return Class.forName(candidate).getName();
        } catch (ClassNotFoundException ignored) {
            return className;
        }
    }
}
