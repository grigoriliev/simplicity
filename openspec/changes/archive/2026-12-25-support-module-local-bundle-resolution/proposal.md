# Proposal

## Why

Named modules such as Lingua-BG Core encounter MissingResourceException when Simplicity looks up their encapsulated properties. Each consumer can override the protected hook today, but a constructor would let consumers select local lookup with one method reference.

## What Changes

- Add protected `I18n(BiFunction<String, Locale, ResourceBundle> bundleResolver)` for subclasses. Reject null immediately and retain the resolver for the instance lifetime.
- Preserve the public no-argument constructor, protected lookup overrides and existing locale, fallback, formatting and failure behavior across all six categories.
- Document resource ownership and verify packaged consumers on Java 11 and 17 on both the classpath and module path.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `localized-text` gains configurable lookup, compatibility guarantees for existing subclasses and scenarios for independent named modules with closed resource packages.

## Impact

Changes cover I18n, its Javadoc, localization tests, standalone consumer fixtures, README and architecture notes. Keep the existing Maven lifecycle, module descriptor, dependencies and Java targets. Lingua-BG serves only as a disposable downstream check. Exclude automatic owner detection, new public types, access workarounds and changes to locale failure recovery.
