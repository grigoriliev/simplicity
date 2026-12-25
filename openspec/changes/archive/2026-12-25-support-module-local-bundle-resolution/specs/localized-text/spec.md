## ADDED Requirements

### Requirement: Instance bundle resolver
I18n SHALL offer subclasses a protected constructor accepting a BiFunction<String, Locale, ResourceBundle>. The default protected lookup SHALL use the same supplied resolver throughout the instance lifetime, passing the configured base name and current locale and propagating unchecked exceptions unchanged.

#### Scenario: Null resolver
- **WHEN** a subclass passes null as its resolver
- **THEN** construction immediately throws NullPointerException

#### Scenario: Assignment and refresh
- **WHEN** a subclass configures buttons, labels, menus, errors, messages and logs with distinct names before selecting de_DE
- **THEN** each assignment resolves its name immediately for en_US and each configured name resolves again for de_DE
- **AND** each getter uses its corresponding refreshed bundle

#### Scenario: Clear a category
- **WHEN** a caller clears labels with null and changes locale
- **THEN** clearing makes no resolver call and refresh skips labels

#### Scenario: Resolver failure
- **WHEN** the resolver throws a MissingResourceException during assignment or locale refresh
- **THEN** the caller receives the same exception instance

### Requirement: Encapsulated consumer resources
On Java 11 and 17, named consumers SHALL be able to resolve their own properties with a consumer-created ResourceBundle::getBundle or equivalent local lambda without opening or exporting resource packages, adding read edges or supplying JVM access flags.

#### Scenario: Independent owners
- **GIVEN** two named consumers in one JVM with distinct closed resource packages and different values for a shared key
- **WHEN** both configure local method references and one changes locale
- **THEN** each returns its own translation in its own selected locale

#### Scenario: Local fallback and formatting
- **GIVEN** a consumer lambda targeting its own module and a root-only pattern of `Total {0,number}`
- **WHEN** the consumer formats 1.5 with de_DE selected
- **THEN** it receives `Total 1,5` and an absent key still throws MissingResourceException

### Requirement: Existing lookup compatibility
I18n SHALL preserve all existing public and protected signatures, visibility and binary linkage. The public no-argument constructor SHALL retain Simplicity’s lookup context. Assignment and refresh SHALL honor protected getBundle(String, Locale) overrides with either constructor.

#### Scenario: Legacy classpath consumer
- **WHEN** an existing binary uses the public no-argument constructor with accessible classpath bundles
- **THEN** lookup and Java fallback continue to work without recompilation

#### Scenario: Default ownership remains unchanged
- **WHEN** a subclass using the inherited default lookup assigns a bundle available only in its own closed named module
- **THEN** assignment throws MissingResourceException

#### Scenario: Override precedence
- **WHEN** a subclass overrides lookup on assignment and refresh
- **THEN** its result takes precedence and delegating to the superclass invokes the constructor-selected policy
