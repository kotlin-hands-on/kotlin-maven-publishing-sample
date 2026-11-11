# Kotlin Maven Publishing Sample

Tutorial: TBD

Configuration guide: [Maven](maven.md) | [Steps from initial to complete](steps.md)

A sample project that shows how to publish Kotlin libraries to Maven Central via Sonatype OSSRH, with Dokka documentation generation. The sample includes POM metadata, artifact signing, and sources/javadoc JAR creation.

## Getting started

### Prerequisites

- Java 17 or higher
- GPG for signing (optional for building the sample; required for publishing to Maven Central)

### Build and test

```bash
cd initial  # or cd complete
./mvnw verify
```

### Generate documentation

From `complete/`:

```bash
cd complete
./mvnw dokka:dokka
```

View the HTML documentation in `target/dokka/`.

### Package with sources and javadoc

From `complete/`:

```bash
cd complete
./mvnw package
```

Produces three JARs in `target/`: the library JAR, sources JAR, and javadoc JAR.

## Project structure

This repository has two versions of the same project:

```
kotlin-maven-publishing-sample/
├── initial/                  # Working Kotlin library (not configured for publishing)
│   ├── pom.xml
│   └── src/
│       ├── main/kotlin/      # StringUtils: capitalize, reverse, isPalindrome
│       └── test/kotlin/      # Full test coverage
│
└── complete/                 # Same library, configured for Maven Central
    ├── pom.xml               # Publishing plugins, POM metadata, GPG signing
    └── src/                  # Same code as initial/
```

### Application code

Both `initial/` and `complete/` contain a StringUtils library with three utility functions:

- **`capitalize(input: String)`**: first character uppercase, rest lowercase.
- **`reverse(input: String)`**: reversed string.
- **`isPalindrome(input: String)`**: checks if a string is a palindrome.

## Technologies

- **Java**: 17
- **Kotlin**: 2.4.21
- **Dokka**: 2.0.0
- **JUnit**: 6.1.3
- **Maven**: 3.9.16 (with the Maven Wrapper)
- **Publishing**: Sonatype OSSRH, maven-gpg-plugin 3.2.7
