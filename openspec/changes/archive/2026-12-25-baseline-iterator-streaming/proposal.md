## Why

The iterator adapter introduced in 0f0570d has no executable regression
coverage. Callers depend on how much input is consumed and who closes it.

## What Changes

Record the current public behavior and test it through the exported API.

## Capabilities

### New Capabilities

- `iterator-streaming` documents the existing iterator adapter for the first time.

### Modified Capabilities

None.

## Impact

Tests and documentation only. No changes to runtime behavior, dependencies,
module exports or caller responsibilities.
