# Tasks

## 1. Locale refresh

- [x] 1.1 Extend I18nTest with a resolver that fails on logs after five successful lookups. Confirm the baseline fails assertions for retained translations, locale and number formatting. Check exception identity and successful retry.
- [x] 1.2 Stage the target locale and all six bundles before committing. Run `mvn -Dtest=I18nTest test` including an override that observes the old getter value and new argument, category order and fallback formatting.
- [x] 1.3 Update refresh and hook Javadoc, README subclass guidance and ARCHITECTURE.md. Check their description of callback timing against the override test.

## 2. Bundle assignments

- [x] 2.1 Test failed replacements across all six setters. Verify original text immediately and original names on the next successful switch. Cover failure on each lazy initial lookup, skipped refresh of unconfigured categories and subsequent successful assignment.
- [x] 2.2 Resolve before storing names and bundles in all setters. Run `mvn -Dtest=I18nTest test` and verify unchanged exceptions, initial lookup counts, null clearing and recovery.
- [x] 2.3 Update setter Javadoc and ARCHITECTURE.md. Check that the documented failure guarantees match both replacement and first assignment tests and remove the resolved open question.

## 3. Integration

- [x] 3.1 Run `mvn verify` and the README packaged consumer checks with Java 11 and 17. Record results and any unavailable environments.
- [x] 3.2 Review the delta against regression coverage and run `openspec validate --all --strict`. Record any remaining gaps.

## Verification

- The default Maven runtime lacked Java 17 compilation support. With Zulu 17, `mvn verify` passed all 25 tests including 17 localization tests.
- The packaged consumer script passed on the classpath and module path for all four Java 11 and 17 compiler/runtime combinations.
- Regression tests cover late failure and retry, rejected replacements, both initial lookup failures and override visibility. Strict validation passed all four items. No known coverage gaps remain for the delta.
