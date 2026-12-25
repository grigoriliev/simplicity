# simplicity
Basic Java utils and helper classes

Simplicity is a small Java library for applications and libraries. It ships
as a single Maven JAR (`eu.ideya:simplicity:0.1.0-SNAPSHOT`). Use
`I18n` with your own resource bundles for UI text and formatted messages.
Use `StreamUtils.stream(iterator)` to process the remaining elements of an
iterator in encounter order. There is no application entry point.

See [architecture and history](ARCHITECTURE.md) for API boundaries and
limitations. See the [localized text](openspec/specs/localized-text/spec.md)
and [iterator streaming](openspec/specs/iterator-streaming/spec.md) specifications
for expected behavior.

## Build and try it

Use Maven and a JDK with a compiler. The POM targets Java 11 source and
bytecode. Maven 3.9.9 on Java 21 was used for onboarding. No wrapper or
minimum Maven version is declared. Initial builds need Maven repository
access or a populated local cache.

- Run `mvn test` for the test phase or `mvn verify` to include packaging.
  Use `mvn -Dtest=I18nTest test` for localization or
  `mvn -Dtest=StreamUtilsTest test` for iterator streaming.
  Both use JUnit 4. Localization fixtures live under `src/test/resources`.
  They require no external services.
- Run `mvn install` for local use by another Maven project. Named modules
  declare `requires eu.ideya.simplicity;`.
- After verification, try this in a POSIX shell with JShell on PATH.

```sh
jshell --class-path target/simplicity-0.1.0-SNAPSHOT.jar <<'JAVA'
import eu.ideya.simplicity.I18n;
import eu.ideya.simplicity.util.StreamUtils;
System.out.println(new I18n().getCurrentLocale()); // en_US
StreamUtils.stream(java.util.List.of("b", "a").iterator()).forEachOrdered(System.out::println);
/exit
JAVA
```

## Publishing

The [POM](pom.xml) records a historical deploy command under
`sonatype-repo`, separate from site publication. Verify the release version,
destination, credentials and signing procedure with the maintainer before
deploying. No working release procedure has been confirmed.

## Changing behavior

Read [AGENTS.md](AGENTS.md) for the shared OpenSpec workflow. The project
includes Codex skills. Install the CLI separately following the
[installation guide](https://openspec.dev/docs/installation). With compatible
Node and npm, `npx --yes @fission-ai/openspec@2.4.2 validate --all --strict`
runs the onboarding version without adding a Java build dependency.

## Commit messages

Use [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/)
for new commits. Write a short, imperative summary in the form
`type(scope): description`. The scope names the affected area. If no scope
fits, omit the parentheses, as in `chore: clean up project files`.

| Change | Example |
| --- | --- |
| New feature | `feat(i18n): add locale fallback support` |
| Bug fix | `fix(stream): preserve iterator encounter order` |
| Documentation | `docs(readme): document Maven setup` |
| Tests | `test(i18n): cover missing resource bundles` |
| Refactoring | `refactor(i18n): simplify bundle lookup` |
| Build or dependencies | `build(maven): update compiler plugin` |
| Maintenance | `chore(openspec): archive completed change` |
