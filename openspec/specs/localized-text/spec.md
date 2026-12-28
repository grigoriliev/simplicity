# Localized text

## Purpose

Let a UI or library select localized text independently for buttons, labels,
menus, errors, messages and log messages, with optional argument formatting.

## Requirements

### Requirement: Locale selection
Each instance SHALL default to US English on first locale access unless a
locale was explicitly selected. A successful language and country change
SHALL refresh every configured category for that locale. If any lookup throws, the instance SHALL retain its previous locale, formatting and bundles across all six categories.

#### Scenario: First access
- **WHEN** a caller reads the locale on a fresh instance
- **THEN** the result is en_US

#### Scenario: Switch languages
- **GIVEN** labels and menus each have US English and German translations
- **WHEN** the caller selects de and DE
- **THEN** subsequent lookups in both categories return the German translations

#### Scenario: Late failure and retry
- **GIVEN** all six categories serve en_US and messages include `Total {0,number}`
- **WHEN** a de_DE switch resolves five categories and log lookup throws
- **THEN** the locale remains en_US, all six categories retain their original text and formatting 1.5 yields `Total 1.5`
- **AND** retrying after resolution recovers selects de_DE, refreshes all six categories and yields `Total 1,5`

### Requirement: Independent text sources
Each category SHALL accept a bundle base name independently and resolve it
on assignment. Assigning null SHALL clear that category. Default resolution
SHALL follow Java resource bundle fallback rules. If assignment throws, the instance SHALL retain the previous locale and every category's prior base name and bundle, including any unconfigured state.

#### Scenario: Shared key
- **GIVEN** labels map save to Save and messages map save to Saved
- **WHEN** the caller requests save from each category
- **THEN** labels return Save and messages return Saved

#### Scenario: No resolvable bundle
- **WHEN** the caller assigns a base name with no matching or fallback bundle
- **THEN** the assignment throws MissingResourceException

#### Scenario: Missing key
- **WHEN** the requested key is absent from the category and its fallback chain
- **THEN** lookup throws MissingResourceException

#### Scenario: Cleared source
- **GIVEN** the caller has cleared labels by assigning null
- **WHEN** the caller requests a label by key
- **THEN** lookup throws NullPointerException

#### Scenario: Rejected replacement
- **GIVEN** labels use a working English and German source
- **WHEN** assignment of a replacement throws
- **THEN** the original English label remains available
- **AND** switching to de_DE resolves the original name and returns the German label

#### Scenario: Failed first assignment
- **WHEN** the second en_US lookup during the first labels assignment on a fresh instance throws
- **THEN** the locale reads en_US and label lookup throws NullPointerException
- **AND** a later locale switch skips labels until a successful assignment

### Requirement: Literal and formatted text
Key-only lookup SHALL return the stored string unchanged. Lookup with
arguments SHALL interpret the retrieved string as a Java MessageFormat
pattern using the instance locale.

#### Scenario: Number formatting
- **GIVEN** the selected locale is de_DE and the stored value is `DE {0,number}`
- **WHEN** the caller looks up the key first without arguments and then with the number 1.5
- **THEN** the results are `DE {0,number}` and `DE 1,5` respectively

#### Scenario: Malformed pattern
- **GIVEN** a key maps to a lone opening brace
- **WHEN** the caller supplies a formatting argument
- **THEN** formatting throws IllegalArgumentException

### Requirement: Instance bundle resolver
I18n SHALL offer subclasses a protected constructor accepting a BiFunction<String, Locale, ResourceBundle>. The default protected lookup SHALL use the same supplied resolver throughout the instance lifetime, passing the requested base name and target locale and propagating unchecked exceptions unchanged. During refresh the protected lookup SHALL receive the requested locale while getCurrentLocale() reports the previously committed locale.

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

#### Scenario: Override observes a pending switch
- **GIVEN** the selected locale is en_US
- **WHEN** an override reads the locale while resolving labels for de_DE
- **THEN** its locale argument is de_DE and the getter returns en_US
- **AND** after successful refresh the getter returns de_DE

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
