# Proposal

## Why

A failed locale switch can leave a UI displaying mixed languages and formatting numbers in the rejected locale. A failed bundle replacement can leave a rejected name in use for future refreshes.

## What Changes

- Resolve all configured bundles before committing a locale switch. Preserve the previous locale, formatting and translations on failure.
- Commit a category's name and bundle together after successful lookup. Failed initial assignments leave that category unconfigured.
- Preserve exception identity, Java fallback, clearing and retry behavior.
- **BREAKING** for overrides that infer the requested locale from getCurrentLocale() during refresh. That getter will report the committed locale while the hook argument supplies the requested locale.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `localized-text` gains failure guarantees for locale selection and all six bundle setters, including the locale visible during refresh.

## Impact

Affects I18n callers, subclass authors, I18nTest and localization documentation. Java 11 APIs, module exports and dependencies stay unchanged. Concurrent access, reentrant writes and reversal of callback side effects are outside scope.
