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

Build with Maven and JDK 17 or newer. Tests target Java 17. The published
JAR targets Java 11 APIs and bytecode. No wrapper or
minimum Maven version is declared. Initial builds need Maven repository
access or a populated local cache.

- Run `mvn test` for the test phase or `mvn verify` to include packaging.
  Use `mvn -Dtest=I18nTest test` for localization or
  `mvn -Dtest=StreamUtilsTest test` for iterator streaming.
  Both use JUnit Jupiter 6. Localization fixtures live under `src/test/resources`.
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

## Bundles in named modules

The public `I18n()` constructor keeps standard lookup from Simplicity. Use it
for classpath bundles or resources already accessible to that lookup.
`ResourceBundle.getBundle` checks the caller's access. Selecting the target
module alone cannot grant access to its closed packages.

For properties owned by a named module, create the callback in that module.
With the usual `requires eu.ideya.simplicity;`, the resource package can
stay closed and unexported.

```java
import eu.ideya.simplicity.I18n;
import java.util.ResourceBundle;

final class ApplicationText extends I18n {
    ApplicationText() {
        super(ResourceBundle::getBundle);
        setLabelsBundle("example.internal.Labels");
    }
}
```

To name the owner explicitly, replace the super call with
`super((name, locale) -> ResourceBundle.getBundle(name, locale, ApplicationText.class.getModule()));`

Existing overrides of `getBundle(String, Locale)` still take precedence.
During a locale switch, use the override's `locale` argument for lookup.
`getCurrentLocale()` returns the previous locale until all lookups succeed.
If a lookup throws, the previous translations and formatting remain in use.
You can retry the switch after fixing the lookup failure.

Replace a simple local override with the constructor call or retain a custom
override and delegate selected names to `super.getBundle`. For several
owners, route names to lookup operations provided by each owner. A callback
cannot grant access to another module's closed resources.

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

## Packaged bundle checks

After packaging, run the standalone checks from the repository root with
both JDK homes. The script uses each compiler with each runtime on the
classpath and module path. It generates two copies of the same consumer
template with distinct packages and a driver that exercises both owners.

```sh
sh integration/bundles/verify.sh target/simplicity-0.1.0-SNAPSHOT.jar "$JDK11_HOME" "$JDK17_HOME"
```
