# Working on Simplicity

Read [README.md](README.md), [ARCHITECTURE.md](ARCHITECTURE.md), relevant
source and the affected specs under [openspec/specs](openspec/specs).
Check `git status` and `openspec list` for existing work. Use Git history
to explain decisions and current code to verify the baseline.

Use OpenSpec for behavior, API, module, dependency or build changes.
Research and documentation-only corrections can proceed directly.

1. Clarify the requested outcome. Explore alternatives if needed. Use
   `$openspec-propose` for a real change. Identify new and modified
   capabilities, write observable spec deltas, explain design tradeoffs
   and split implementation and verification into tasks.
2. Use `$openspec-apply-change` against those artifacts. Match local Java
   layout, naming and public Javadoc conventions. Preserve Java 11 APIs,
   exports, overloads and subclass hooks. Check exception propagation,
   locale state and iterator ownership where affected. Justify new dependencies.
3. Run focused consumer checks and `mvn verify`. Record gaps. Update docs,
   check tasks and review deltas. Run `openspec validate --all --strict`.
4. Use `$openspec-archive-change` to reconcile specs and archive completed
   work. Verify the resulting specs and rerun strict validation.

Localization has a baseline because state, fallback and overloads interact.
For the first streaming change, capture the affected existing behavior
from source and consumer checks before specifying the intended difference.
