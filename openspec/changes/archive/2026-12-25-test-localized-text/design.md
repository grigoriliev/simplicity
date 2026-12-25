## Context

The project targets Java 11 and has no test framework.

## Goals / Non-Goals

Cover the eight existing scenarios without changing localization or module exports.

## Decisions

Use test-scoped JUnit 4.13.2 for assertThrows and compatibility with the
existing Maven Surefire 2.17 default. This avoids a plugin change for Jupiter.
Use real resource bundles with explicit US and German translations and fresh
instances. Keep JVM defaults untouched and verify both literal and formatted text.

## Risks / Trade-offs

JUnit 4 is an older API. Check test discovery with Maven and repeat under
a different default locale to detect accidental fallback.
