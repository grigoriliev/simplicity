# Design

## Context

The POM targets Java 11 and inherits its test runner from Maven.

## Goals / Non-Goals

Run both suites on Java 17 and preserve the Java 11 production module.

## Decisions

Use test-scoped org.junit.jupiter:junit-jupiter 6.1.3 and pin Maven Surefire
3.5.4 for JUnit Platform discovery. JUnit 6 requires Java 17.
Use compiler release 11 to restrict production APIs and bytecode, and
testRelease 17 for tests. This raises the build JDK requirement only.
Both suites use basic annotations and assertions, so migrate imports directly
and omit the Vintage engine.

## Risks / Trade-offs

A runner mismatch can silently skip tests. Compare per-suite counts with
the baseline and check both focused commands.
