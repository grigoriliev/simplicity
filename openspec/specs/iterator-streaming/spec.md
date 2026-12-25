# Iterator streaming

## Purpose

Allow Java callers to process the remaining elements of an iterator as a stream while retaining ownership of the source.

## Requirements

### Requirement: Stream creation
StreamUtils.stream SHALL reject a null iterator immediately. For a valid
iterator it SHALL return a sequential, ordered stream with no known exact
size and SHALL defer source traversal until elements are requested.

#### Scenario: Null iterator
- **WHEN** a caller passes null instead of an iterator
- **THEN** the call throws NullPointerException before returning a stream

#### Scenario: Initial stream characteristics
- **WHEN** a caller adapts a list iterator
- **THEN** the stream is sequential and its spliterator reports ORDERED and no exact size

#### Scenario: Deferred traversal
- **WHEN** a caller creates a stream without traversing it
- **THEN** the adapter has neither queried availability nor requested an element

### Requirement: Remaining elements
Sequential traversal SHALL consume the supplied iterator from its current
position in encounter order, preserving duplicates and null elements.

#### Scenario: Partially consumed input
- **GIVEN** the first element of [a, b, null, b, c] has already been consumed
- **WHEN** the caller collects the stream into a list
- **THEN** the result is [b, null, b, c] and the iterator is exhausted

#### Scenario: Empty input
- **WHEN** the caller counts elements from an empty iterator
- **THEN** the count is zero

#### Scenario: Short-circuit traversal
- **GIVEN** an iterator over [a, b]
- **WHEN** the caller requests the first element of the sequential stream
- **THEN** the result is a and the next element available from the iterator is b

### Requirement: Source failures and ownership
The adapter SHALL propagate iterator failures during traversal and SHALL
leave closing an AutoCloseable iterator to its owner.

#### Scenario: Iterator fails
- **WHEN** an iterator throws a runtime exception while supplying an element
- **THEN** the stream traversal propagates the same exception

#### Scenario: Caller owns the source
- **WHEN** a caller closes the stream backed by a closeable iterator
- **THEN** the iterator remains open
