# Tasks

## 1. Maven tooling

- [x] 1.1 Align the POM and architecture notes with stable Maven Central versions and review the diff.
- [x] 1.2 Run Maven verify, check both suites and bytecode, exercise the packaged module and record plugin checks or gaps.

## Verification

The default compiler rejected release 11. Maven 3.9.9 on JDK 25 passed clean verify (16 tests), Enforcer help, Javadoc packaging and site generation. Site warned about its implicit report plugin version. Offline verify also passed. Library classes use major version 55 and tests use 61. A separate named module compiled with --release 11 ran on JDK 25 without JUnit and confirmed Locale.US and iterator order. No Java 11 runtime was available.
