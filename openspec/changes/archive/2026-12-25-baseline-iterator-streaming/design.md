## Context

StreamUtils.stream wraps an iterator with an ordered unknown-size spliterator.

## Goals / Non-Goals

Protect existing sequential behavior. Parallel splitting and concurrent access
are outside this baseline.

## Decisions

Use Java 11 APIs and existing JUnit 4. Exercise public stream operations with
list iterators and small test doubles for failure, deferred access and closure.
Avoid assertions about concrete JDK classes or internal buffering strategies.

## Risks / Trade-offs

Changing to eager copying could drain a caller's source. Check the original
iterator after short-circuiting. Preserve existing module exports and dependencies.
