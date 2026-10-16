# Design Patterns GoF - Java

![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.8%2B-C71A36?logo=apachemaven&logoColor=white)
![JUnit 5](https://img.shields.io/badge/JUnit-5.11.4-25A162?logo=junit5&logoColor=white)
![Design Patterns](https://img.shields.io/badge/Design%20Patterns-GoF-175e96)

A focused study of four GoF design patterns through UML models, plus a complete Java image
processing framework that combines Strategy, Adapter and Template Method. The framework is
closed for modification and open for extension: filters and compression algorithms are added as
new classes and loaded at runtime, without changing the framework or the client application.

## Exercise 1 - Design Patterns Modeling

The four situations are modeled as standalone UML class diagrams. Each rendered diagram is
available in `docs/diagrams`.

### 1.1 Composite - Geometric figures

`Figure` is the common component, while `GroupeFigures` implements the same contract and
aggregates children. A group and a leaf are therefore handled uniformly, and groups can contain
other groups recursively.

![Composite figure](docs/diagrams/ex1_01_composite_figure.png)

### 1.2 Template Method + Factory Method - Plugin

`Plugin` fixes the algorithm skeleton in `executer()` and leaves `partie1()` and `partie2()` to
subclasses. `PluginFactoryImpl` centralizes creation, so the client obtains a `Plugin` through
the factory contract without knowing which concrete implementation is instantiated.

![Template Method and Factory Method plugin](docs/diagrams/ex1_02_template_factory_plugin.png)

### 1.3 Decorator - Composant

`Decorateur` implements `Composant` and wraps another `Composant`. Concrete decorators add
behavior before or after delegating `traitement()`, so responsibilities can be attached
dynamically without modifying `ComposantConcret`.

![Decorator composant](docs/diagrams/ex1_03_decorator_composant.png)

### 1.4 Observer - Joueur

`Joueur` is the subject: it stores its observers and notifies them whenever `score` changes.
`Couloir`, `Camera` and `Gardien` implement `Observateur`, which keeps the player loosely
coupled to the components that react to score updates.

![Observer joueur](docs/diagrams/ex1_04_observer_joueur.png)

## Exercise 2 - Image Processing Framework

An image is represented as an `int[]` of pixels. `ImageFramework` exposes the two required
operations, `filter(int[])` and `compresser(int[])`, and delegates each one to a replaceable
collaborator.

| Pattern | Participants | Responsibility |
| --- | --- | --- |
| Strategy | `IFilter`, `FiltreStandard`, `FiltreContraste` | Encapsulate interchangeable filtering algorithms and switch them at runtime with `setFilter(...)`. |
| Adapter | `FilterAdapter`, `ImplNonStandard` | Adapt the legacy `appliquerFiltre(String, int[])` API to the `IFilter` contract. |
| Template Method | `CompressionTemplate`, `CompressionRapide`, `CompressionHaute` | Fix the compression skeleton in a `final` method and delegate `etape1` and `etape2` to subclasses. |

The Open/Closed Principle is satisfied on both axes. Adding a filter means implementing
`IFilter`; adding a compression means extending `CompressionTemplate`. In both cases no existing
framework class is modified. The console client goes one step further: it accepts a class name,
loads it with `Class.forName(...).getDeclaredConstructor().newInstance()` and injects the new
strategy into the running framework.

![Image framework](docs/diagrams/ex2_framework_image.png)

### Project structure

```text
src/main/java/io/github/hichambenhsine/imageframework
├── app
│   ├── Application.java          # interactive runtime client
│   └── ClassInstantiator.java    # Class.forName loading and type checks
├── compression
│   ├── CompressionTemplate.java  # final algorithm skeleton
│   ├── CompressionRapide.java
│   └── CompressionHaute.java
├── filter
│   ├── IFilter.java              # Strategy contract
│   ├── FiltreStandard.java
│   ├── FiltreContraste.java
│   ├── ImplNonStandard.java      # legacy API
│   └── FilterAdapter.java        # Adapter to IFilter
└── framework
    └── ImageFramework.java       # facade with replaceable collaborators
```

The JUnit 5 suite in `src/test/java` covers runtime strategy swapping, adapter delegation,
the fixed compression skeleton, concrete algorithms, dynamic class loading, and failure cases
such as unknown classes, wrong types, missing no-arg constructors and null data.

### Build and test

```bash
mvn clean test
```

### Run the interactive application

```bash
mvn exec:java
```

Available commands:

```text
filter <class>    switch the IFilter strategy
compress <class>  switch the CompressionTemplate implementation
run               filter and compress the sample image
sample            display the sample pixel array
help              display the command reference
quit              exit the application
```

Simple names are resolved in the pattern package, so `filter FiltreContraste` and
`compress CompressionHaute` work directly. Fully qualified class names are also accepted.

### Test result

```text
Tests run: 36, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```
