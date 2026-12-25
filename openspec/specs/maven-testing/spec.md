# maven-testing Specification

## Purpose

Ensure Maven runs both regression suites while keeping JUnit out of consumer dependencies.

## Requirements

### Requirement: Jupiter test execution

Maven SHALL run both regression suites with Jupiter on Java 17 and keep JUnit test-scoped.

#### Scenario: Regression discovery

- **WHEN** a contributor runs `mvn verify`
- **THEN** Jupiter executes all eight localized text and eight iterator streaming scenarios

#### Scenario: Library consumption

- **WHEN** a consumer adds Simplicity as a Maven dependency
- **THEN** Simplicity contributes no JUnit artifacts to the consumer runtime classpath

### Requirement: Java 11 library compatibility

The build SHALL compile production classes against the Java 11 API and emit Java 11 bytecode.

#### Scenario: Java 11 consumer

- **WHEN** a Java 11 application loads the packaged module and calls both exported helpers
- **THEN** it can read the default locale and stream an iterator without JUnit on its module path
