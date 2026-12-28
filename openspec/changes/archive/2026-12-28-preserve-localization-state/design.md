# Design

## Context

See proposal.md for the failure cases. I18n currently stores the locale before refresh and each name before assignment. Lazy default selection therefore resolves a first assignment twice, a behavior explicitly tested by I18nTest. Commit 4aa248c retained these semantics when adding the resolver.

## Goals / Non-Goals

**Goals**

Keep all potentially throwing calls ahead of field updates. Preserve Java 11 linkage, both constructors and protected dispatch.

**Non-Goals**

The guarantee covers instance fields during single-threaded use. It excludes reentrant writes, changes to mutable bundles and resolver side effects.

## Decisions

- Build the candidate locale locally. Resolve configured names via getBundle in buttons, labels, menus, errors, messages and logs order, passing the candidate explicitly. Keep six local results with null for cleared categories. Once all calls return, assign the locale and results without further callbacks. Local references avoid rollback failures and the complexity of a replacement state object. Existing fields suffice without module or dependency changes.
- For each non-null assignment, capture whether default initialization is pending before reading the locale. Allow normal lazy en_US selection with no pending name installed. When initialization was pending, perform the tested preliminary lookup and discard its result. Resolve once more for assignment, then store the name and final bundle together. An initialized instance needs only the assignment lookup. A failed first assignment leaves the observable default en_US as before. Clearing directly removes both fields without lookup or initialization.
- Let exceptions propagate directly. Re-resolving previous names could itself fail. Accept successful fallback results and continue formatting with the committed locale.

## Risks / Trade-offs

- Overrides that read getCurrentLocale() during refresh will see the previous locale. Document migration to the explicit argument and test both values. Temporarily exposing the target would let callbacks format old text with the pending locale.
- Preserving duplicate initial lookup costs one callback. Retain the tested call count and exercise failure on either call.
- Sequential field writes offer no concurrent visibility guarantee. Keep the existing warning about shared mutable instances.
