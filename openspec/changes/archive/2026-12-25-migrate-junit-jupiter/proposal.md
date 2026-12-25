# Proposal

## Why

The original test setup used JUnit 4 to work with Surefire 2.17. Pinning a
Jupiter-capable runner lets contributors use modern assertions and test
annotations consistently across Maven installations.

## What Changes

Replace JUnit 4 with test-scoped Jupiter 6, pin Surefire, migrate both test
classes and update the README.

## Capabilities

### New Capabilities

- `maven-testing` covers discovery and test dependency isolation.

### Modified Capabilities

None. The localized text and iterator streaming scenarios remain unchanged.

## Impact

Building and testing require JDK 17 or newer. Compile production sources
with release 11 so consumers can continue running the JAR on Java 11.
