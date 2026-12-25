# Design

## Context

All six setters and locale refresh already dispatch through the protected hook introduced in e439004. Public API probes on Zulu 11 and 17 confirmed that even an explicit Core target failed from Simplicity until the resource package was opened to it. Direct Core calls, consumer method references and local lambdas succeeded with closed packages. Those probes exercised a callback boundary. The actual constructor still needs integration testing.

## Goals / Non-Goals

Keep resource access under each owner's control and preserve the existing virtual dispatch path. Leave caching and fallback to ResourceBundle when using the standard lookup. Exclude custom properties loaders, reflection, JDK internals, automatic module discovery, synchronization and changes to failure recovery.

## Decisions

- Add only the protected BiFunction constructor described in the proposal. The existing override works but repeats a method in every consumer. BiFunction in java.base supports the same syntax as a dedicated resolver without a new exported type or competing functional overloads. Document argument order, non-null result and exceptions in Javadoc.
- Store a private final reference validated with Objects.requireNonNull. The public constructor selects a Simplicity-local lambda calling the existing two-argument factory. Avoid invoking callbacks or overridable methods during construction. Only the default hook calls apply. Existing overrides can delegate via super or replace lookup entirely.
- Keep setters, refresh order and formatting intact. First assignment can trigger two lookups because storing the name precedes lazy en_US initialization. Locale assignment precedes refresh, so failures can still leave mixed state. Preserve exception identity and avoid retries, wrapping or rollback.
- Consumers create the callback in the owner module. Passing a Module or Class alone cannot change the caller of a caller-sensitive factory. For multiple owners, route by base name to operations supplied by each owner through accessible APIs. Simplicity grants no additional access and makes no fallback guarantees for arbitrary custom policies.

## Risks / Trade-offs

- Compiler and runtime differences or cached successes could hide caller mistakes. Compile independent modular JARs with both javac 11 and 17 using --release 11. Run each output on both runtimes in both launch modes. Isolate lookup variants in fresh JVMs and separately run two owners together.
- Maven tests alone could place resources in the same module as lookup. Keep repeatable standalone fixtures outside the library and its test module. Require only eu.ideya.simplicity in each consumer descriptor and verify the packaged resource packages are closed. Keep cross-JDK checks independent of Maven so contributors can still build with one JDK 17 installation.
- A final callback can capture mutable state. Document that I18n remains mutable and makes no new thread-safety guarantees.

## Migration Plan

Existing binaries require no edits. Deploy the new library before recompiling adopters. In Lingua-BG Core import java.util.ResourceBundle and insert `super(ResourceBundle::getBundle);` before the existing three registrations. An explicit alternative is `super((name, locale) -> ResourceBundle.getBundle(name, locale, I18n.class.getModule()));` where I18n is Core's class. Keep custom overrides where needed. Before downgrading the library, recompile adopters with the original constructor and a direct owner-local override.
