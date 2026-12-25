# Tasks

## 1. Preserve existing callers

- [x] 1.1 Before editing production code, package the baseline and compile Java 11 fixtures for direct construction, implicit and explicit super(), overriding and delegating lookup. Record baseline outputs and javap -protected descriptors for comparison.
- [x] 1.2 Add characterization tests for lazy first assignment, explicit locale before assignment, override dispatch and reload order. Run mvn -Dtest=I18nTest test against the baseline.

## 2. Add the resolver

- [x] 2.1 Add the protected BiFunction constructor and final resolver, preserving public construction and virtual lookup. Document both constructors, the class and hook in Javadoc. Verify immediate null rejection, no eager invocation and override precedence with and without super delegation.
- [x] 2.2 Exercise all six categories with distinct sources and shared keys. Assert name and locale arguments, clearing, reload, exception identity on assignment and refresh, literal and formatted text and malformed patterns with mvn -Dtest=I18nTest test.
- [x] 2.3 Update README and ARCHITECTURE.md with default ownership, caller sensitivity, local method reference, explicit lambda, migration and multiple-owner limits. Compile both examples against the packaged JAR.
- [x] 2.4 Compare protected and public descriptors, module exports and dependencies with the baseline. Verify only the constructor was added and run the unchanged legacy binaries against the new JAR on Java 11 and 17.

## 3. Verify packaged consumers

- [x] 3.1 Add standalone repeatable fixtures and document launch commands. Inspect two modular consumer JARs for distinct closed properties packages, root and language variants and only the normal Simplicity requirement beyond java.base.
- [x] 3.2 Compile fixtures with javac 11 and 17 using --release 11. Run each output on Java 11 and 17 on both classpath and module path. In fresh JVMs compare default lookup, direct owner overrides with implicit and explicit targets, method reference and both local lambda forms. Expect all to pass on classpath and only default lookup to fail for closed packages. Use no access flags.
- [x] 3.3 Check initial en_US and de_DE reload, language, root and JVM-default fallback, missing bundles and keys and number formatting. Control and restore the default locale. Run both owners together in one JVM and verify changing one leaves the other's shared key and locale intact.
- [x] 3.4 In a disposable copy of ../lingua-bg/lingua-bg-core add only the import and super call from design.md. Package with the unchanged descriptor and verify singleton initialization, errors, labels, messages and root fallback after locale change in both launch modes on both runtimes. Leave the downstream checkout untouched.

## 4. Integration review

- [x] 4.1 Run mvn verify on JDK 17. Confirm all eight original localization scenarios, eight iterator scenarios and new tests pass, production bytecode remains Java 11 and JUnit remains test-only.
- [x] 4.2 Review the delta against results, record matrix outcomes and any gaps, and run openspec validate --all --strict.

## Verification results

- Zulu 17.0.21.1 offline Maven verification passed 13 localization and 8 iterator tests. JUnit remains test-scoped. The packaged I18n class has major version 55.
- Compared protected and public descriptors and the module descriptor against the baseline. Only the protected BiFunction constructor was added. Five unchanged Java 11 callers returned Save and Speichern on both runtimes. Both README forms compiled with release 11.
- Zulu 11.0.33.1 and 17.0.21.1 each compiled the standalone fixtures for release 11. Both outputs passed on both runtimes in both launch modes (56 JVM launches). Only default lookup failed as expected for closed named packages. All owner-local forms passed, including fallback, formatting, missing resources and independent locale state.
- A disposable Core build passed singleton initialization and root fallback checks on both runtimes and paths with only the import and super call added. Errors and labels returned expected strings. MessagesBundle contains no entries, so successful loading and a missing-key exception verified messages. The downstream checkout stayed clean.
