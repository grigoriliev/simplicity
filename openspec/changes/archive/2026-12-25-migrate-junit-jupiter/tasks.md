# Tasks

## 1. Migration

- [x] 1.1 Replace JUnit 4 with Jupiter 6, set release 11 and testRelease 17, and pin Surefire in pom.xml.
- [x] 1.2 Migrate both suites without changing assertions or fixtures and update README.md.

## 2. Verification

- [x] 2.1 On JDK 17 run both focused Maven commands and mvn verify, confirming eight passing tests per suite.
- [x] 2.2 Check runtime dependencies and module exports, run a Java 11 module consumer against the JAR and validate all OpenSpec changes strictly.
