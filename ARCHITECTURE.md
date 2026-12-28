# Simplicity architecture and history

History through Git revision `0f0570d`. VERIFIED refers to checked source,
configuration or build output. DOCUMENTED identifies stated intent.
HISTORICAL refers to commits. INFERRED identifies interpretation and
UNKNOWN marks open questions.

## Library boundary

**DOCUMENTED** — The README and POM describe basic Java helpers. The
[I18n Javadoc](src/main/java/eu/ideya/simplicity/I18n.java) specifically
targets UI applications and libraries.

**VERIFIED** — [module-info.java](src/main/java/module-info.java) defines
one open JPMS module. Both packages are exported and the built JAR requires
only java.base. Consumers call either helper directly. Neither depends on
the other. The public types and methods and the protected lookup hook are
the source and binary compatibility surface. Private fields are implementation
details even though the open module permits deep reflection.

**VERIFIED** — The [POM](pom.xml) declares only a test dependency on JUnit.
The production tree contains no bundled translations, service providers, annotation
processors, generated sources, native code or integration layer. There is
no container, persistence, serialization, network or logging infrastructure.
Log messages are text returned to the caller. No external service or
platform-specific runtime setup appears in the implementation.

### Localized text

**VERIFIED** — In [I18n](src/main/java/eu/ideya/simplicity/I18n.java),
the caller owns a mutable instance. Each of six categories stores a base
name and a resolved bundle. A non-null assignment resolves immediately
and stores the name and bundle only on success. Failed replacement leaves
the previous name available for refresh. Failed initial assignment leaves
the category unconfigured. Passing null clears both fields without lookup.
The first locale read selects en_US through the same setter used for
explicit changes. Configuring a bundle before that first read retains
two protected lookups for compatibility. Only the second result is stored.
Subclasses can override `getBundle(String, Locale)`. The hook delegates to a final
per-instance BiFunction. Public construction keeps the caller-sensitive
ResourceBundle lookup in Simplicity, including JVM default locale fallback.
The protected constructor lets subclasses supply ResourceBundle::getBundle
or an explicit module-local lambda (see [examples](README.md#bundles-in-named-modules)).
Specifying a target module from Simplicity alone cannot access closed
properties. Each owner must supply its own accessible lookup operation.
Custom resolvers control fallback and may capture mutable state. Existing
overrides can retain their policy or call super to use the chosen resolver.

Plain getters return the stored string. The varargs overload treats its
first parameter as a **key**, then applies the retrieved pattern to a fresh
MessageFormat set to the current locale. A fallback translation can thus
be formatted with a different locale from that of the translation.
Unchecked lookup and formatting exceptions propagate. See the
[behavior scenarios](openspec/specs/localized-text/spec.md).

### Iterator streaming

**VERIFIED** — [StreamUtils](src/main/java/eu/ideya/simplicity/util/StreamUtils.java)
is a final static utility with a private constructor. Its generic adapter
wraps the supplied iterator as ordered and of unknown size. The returned
stream starts sequential and traverses remaining elements lazily, preserving
duplicates. It makes no copy and registers no close handler. Keep ownership
of any underlying resource with the caller and avoid interleaving direct
iteration with stream consumption.

## What changed and why it matters

**HISTORICAL** — All three commits reachable across local and remote-tracking
refs were examined. The checkout is complete, with main and origin/main,
no tags and no submodules. Git records two author labels, Grigor Iliev
(one commit) and grigoriliev (two). Short subjects provide no issue links
or detailed rationale.

- **2024-12-21** — `d740127` established the README and Apache license.
  `e439004` added the Maven JAR, Java 11 settings, open module and I18n.
  The protected hook, six categories and overloads were present from the
  beginning. There is no earlier in-repository implementation to compare.
- **2026-01-22** — `0f0570d` added StreamUtils and exported its package
  in the same commit. The original API and POM stayed intact. The module
  descriptor is the only tracked file touched twice. That change expanded
  the API. There is too little churn to identify recurring defect hotspots.

**INFERRED** — The coordinated export suggests the adapter was intended
for external callers. Both additions favor independent JDK helpers.
No commit establishes a permanent ban on dependencies or explains why the
module is open. No removals, reversals, deprecations of project methods,
version transitions or abandoned approaches appear in this history.
Recheck with `git log --all --stat` and `git show 0f0570d`.

## Constraints and open questions

- **VERIFIED, locale refresh** — Each lookup receives the requested locale.
  The getter still reports the previous locale during refresh. Only after
  every lookup succeeds does I18n commit the locale and all six bundles.
  Lookup exceptions propagate unchanged. The guarantee covers single-threaded
  use without reentrant writes and excludes resolver side effects.
  Fields are unsynchronized. Avoid concurrent mutation.
- **VERIFIED, coverage** — [I18nTest](src/test/java/eu/ideya/simplicity/I18nTest.java)
  covers localized text scenarios including failed switches and assignments.
  [StreamUtilsTest](src/test/java/eu/ideya/simplicity/util/StreamUtilsTest.java)
  covers the eight [iterator streaming scenarios](openspec/specs/iterator-streaming/spec.md).
  Additional tests cover subclass dispatch and resolver behavior. There is
  no CI, coverage gate or static analysis configuration.
- **VERIFIED, build** — UTF-8, production release 11, test release 17, Compiler 3.16.0,
  Enforcer 3.7.0 without bound rules, Javadoc 3.12.0 and Site 3.22.0.
  Surefire 3.7.0 runs JUnit Jupiter 6 on JDK 17 or newer. Java 21 warns
  about deprecated API use in I18n. The Javadoc overview path is absent,
  the SCM URL references master, and the publishing profile lists s01 OSSRH
  endpoints. Default lifecycle plugin versions depend on Maven. Reproducible
  output and remote publication have not been established.
- **UNKNOWN** — Which JDKs are supported in production and CI? Do downstream
  subclasses rely on lookup order or reflective access? What release
  channel and compatibility or semantic versioning policy apply?
  The unchanged snapshot version cannot answer these.
