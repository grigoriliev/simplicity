## Why

The eight localized-text scenarios currently rely on manual verification.

## What Changes

Exercise each scenario in Maven with test-only translation bundles.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

None. The existing localized-text contract is the test oracle.

## Impact

Contributors gain automatic checks. Only test dependencies, test sources,
fixtures and documentation change. Consumers keep the same JAR API.
