# Localized text

## Purpose

Let a UI or library select localized text independently for buttons, labels,
menus, errors, messages and log messages, with optional argument formatting.

## Requirements

### Requirement: Locale selection
Each instance SHALL default to US English on first locale access unless a
locale was explicitly selected. A successful language and country change
SHALL refresh every configured category for that locale.

#### Scenario: First access
- **WHEN** a caller reads the locale on a fresh instance
- **THEN** the result is en_US

#### Scenario: Switch languages
- **GIVEN** labels and menus each have US English and German translations
- **WHEN** the caller selects de and DE
- **THEN** subsequent lookups in both categories return the German translations

### Requirement: Independent text sources
Each category SHALL accept a bundle base name independently and resolve it
on assignment. Assigning null SHALL clear that category. Default resolution
SHALL follow Java resource bundle fallback rules.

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
