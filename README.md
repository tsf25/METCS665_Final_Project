# CS-665 Final Class Project: Physical Media Collection Manager
**Date:** December 7, 2026  
**Name:** Tiansheng Fu  
**GitHub Repository: https://github.com/tsf25/METCS665_Final_Project.git** 

---

## 1. Project Overview

This project is a Java-based **Physical Media Collection Manager** designed to organize personal collections of video games, movies, and music (such as discs, cartridges, and vinyl records).

Collectors often track optional details like format, release year, complete-in-box status, limited-edition status, and estimated value, while organizing items into nested shelves, crates, or box sets.

To keep the design clean and extensible without subclass explosion, the application combines two design patterns:

- **Builder Pattern (Uncovered Pattern):** Constructs validated, immutable `MediaItem` objects with sensible defaults.
- **Composite Pattern (Covered Pattern):** Groups individual items and nested sub-collections under one uniform `ArchiveComponent` interface.

## 2. Code Organization

The project separates responsibilities across two focused production packages:

- `edu.bu.met.cs665.archive`: Contains the Composite interface (`ArchiveComponent`), immutable leaf (`MediaItem`), fluent builder (`MediaItemBuilder`), and composite container (`MediaCollection`).
- `edu.bu.met.cs665.model`: Contains the `MediaCategory` domain enumeration (`GAME`, `MOVIE`, `MUSIC`).

## 3. Implementation

`MediaItemBuilder` handles required fields (`title`, `category`), applies defaults for optional fields, and validates all inputs before calling `MediaItem`'s package-private constructor.

Once constructed, every `MediaItem` is completely immutable because all fields are `final` and no setters are exposed.

For collection management, both `MediaItem` (Leaf) and `MediaCollection` (Composite) implement `ArchiveComponent`.

`MediaCollection` stores a list of `ArchiveComponent` children and delegates `getItemCount()`, `getTotalValue()`, `display()`, and `findByCategory()` recursively across any level of nesting.

To protect archive integrity, `MediaCollection.add()` rejects null components, ignores duplicate references, and blocks both direct and indirect cycles.

## 4. Design Patterns and Design Decisions

### Builder Pattern (Uncovered Pattern)

The Builder pattern was chosen to avoid telescoping constructors and prevent creating separate subclasses such as `GameItem`, `MovieItem`, or `MusicItem`.

Clients chain only the optional attributes they need while `MediaItemBuilder.build()` enforces fail-fast validation in a single place.

### Composite Pattern (Covered Pattern)

The Composite pattern allows client code to treat a single `MediaItem` and a nested `MediaCollection` uniformly through `ArchiveComponent`.

Adding deeper sub-collections (such as an Action Games box set inside a Games Shelf) requires zero changes to counting, valuation, display, or search logic.

## 5. Refactoring, Flexibility, and Code Simplicity

After verifying the initial implementation, a structured refactoring pass was performed to keep every production class under 100 lines while avoiding class explosion:

- **Extract Class (Single Responsibility Principle):** Extracted the nested builder out of `MediaItem` into `MediaItemBuilder` so data modeling and construction validation remain separate responsibilities.
- **Replace Conditional with Polymorphism:** Pulled `findByCategory(MediaCategory)` up into `ArchiveComponent`, removing all `instanceof` checks from `MediaCollection`.
- **Defensive Cycle Protection:** Added a recursive `createsCycle()` check in `MediaCollection.add()` to prevent indirect cycles (`A -> B -> A`) that could cause a `StackOverflowError`.

Unnecessary helper classes and extra enums were intentionally avoided so the architecture stays focused on five core types that are easy to read and maintain.

## 6. Testing

JUnit 4 is used to verify both design patterns and defensive edge cases.

The test suite, `MediaArchiveTest`, contains five unit tests confirming that:

1. `MediaItemBuilder` applies sensible defaults for minimal items and preserves all optional fields when chained.
2. `MediaItemBuilder` rejects blank titles, null categories, and negative estimated values.
3. Nested `MediaCollection` instances accurately aggregate total item counts, estimated values, and formatted tree output.
4. `MediaCollection` suppresses duplicate entries, supports removal, and blocks both direct self-addition and indirect cycles.
5. Polymorphic `findByCategory()` returns all matching items across arbitrarily nested shelves.

All five tests pass with zero Checkstyle or SpotBugs warnings.

## 7. How to Build and Run

### Requirements

- Java 25
- Apache Maven
- Eclipse IDE or another Java IDE

### Run the Tests

Open a terminal in the project root directory (where `pom.xml` is located) and run:

```bash
mvn clean test
```

### Compile the Project

To compile the source code, run:

```bash
mvn clean compile
```

### Run Static Analysis (Checkstyle and SpotBugs)

To verify Google Java Style compliance and check for static analysis defects:

```bash
mvn checkstyle:check spotbugs:check
```

## 8. UML Class Diagram

The UML class diagrams for the application—split into two focused diagrams for the Builder and Composite patterns covering the five core types (`ArchiveComponent`, `MediaItem`, `MediaCollection`, `MediaItemBuilder`, and `MediaCategory`)—are included as a PDF file in the project folder.

## 9. References

- Refactoring.Guru – Builder Pattern: https://refactoring.guru/design-patterns/builder
- Refactoring.Guru – Composite Pattern: https://refactoring.guru/design-patterns/composite
- Refactoring.Guru – Refactoring Techniques: https://refactoring.guru/refactoring/techniques
- Professor's CS-665 Project Template: https://github.com/edorsini/cs-665-project-template
- SourceMaking – Builder Design Pattern: https://sourcemaking.com/design_patterns/builder
- SourceMaking – Composite Design Pattern: https://sourcemaking.com/design_patterns/composite
- GeeksforGeeks – Composite Design Pattern in Java: https://www.geeksforgeeks.org/composite-design-pattern/