# Stage 3 improvements

Baseline: commit 0d0c05b on codex/stage-3-kuma. Supplied baseline evaluation:
10 completed official KUMA Cases, 30 Inputs, 19 judge-reported issues, 95
deterministic tests. Those official results have not been rerun or changed.
This report describes deterministic component regressions, not new KUMA scores.

## Changes and before/after behavior

| Improvement | Baseline behavior | Improved behavior |
| --- | --- | --- |
| Natural budget updates | “Set my budget to $30” invoked planning using the old session budget. | Recognized budget phrases update the budget without calling the planner. Invalid nonpositive amounts return guidance. Existing plan display retains its original budget. |
| Natural store preferences | “I prefer Metro” invoked planning without recording a preference. | Common preference and “shop at” phrases record a session preference for future plans. The prompt explicitly says preferences are advisory, not exclusions. |
| Combined instructions | Explicit setters consumed the entire input; other inputs were sent to the planner without updating session controls. | Budget and store clauses are extracted before a remaining planning/revision instruction; one plan uses the new settings. Comma, semicolon, newline and “and” combinations are supported. |
| Current plan display | Only exact “show plan” reused the cached result. | Common show/display/view/see requests for the current plan or shopping list return the cached display without regeneration. Explicit new/revise/create requests still reach planning. |
| Quoted instructions | Embedded instructions were passed directly to the planner. | Paired straight/curly quotes and backticks are removed before routing, state changes, context storage and planning. Unrelated quoted commands cannot change the budget or preferred store or override a legitimate display request. |
| Unsupported operations | Checkout, account deletion, exports and unrelated questions could generate a grocery plan. | Recognized unsupported operations return a capabilities explanation without calling the planner. |
| Contextual revisions | Only the immediately previous goal and selected items were supplied; unresolved requirements could disappear. | Original goal and successive contextual revisions are retained within a bounded history. Unresolved names, categories and quantities persist across revisions and appear in the cached display. Explicit removal/replacement drops carried requirements; selected priced items resolve matching names. Fresh goals start a fresh outstanding-requirements list. State is committed after planner success. |
| Sanitized diagnostics | Fatal errors exposed only an exception type. | Stderr also identifies the processing stage, input ordinal and first application code location. Exception messages, causes, request contents, IDs, headers, URLs and local paths are not logged by this handler. JSON-line stdout and failure exit behavior are preserved. |

Individual explicit budget=, prefer store=, show plan and show alternatives
commands remain supported. State remains owned by each GrocerySession. Updating
a budget does not mutate the ShoppingPlan model or cached display.

## Changed files

- src/main/java/grocery/agent/GrocerySession.java: routing, controls, cached display,
  quoted-reference exclusion and contextual unresolved requirements.
- src/main/java/grocery/eval/EvalMain.java: sanitized stage and code-location diagnostics.
- src/test/java/grocery/agent/GrocerySessionImprovementsTest.java: new mocked-planner regressions.
- src/test/java/grocery/eval/EvalMainTest.java: additional assertions on the existing
  mocked provider failure regression.
- STAGE3_IMPROVEMENTS.md: this report.

## Validation

Command: mvn -q -f eecs3311project/pom.xml test (from the repository root).

Surefire totals: **119 tests, 0 failures, 0 errors, 0 skipped**.
All 95 existing deterministic tests remain; 24 new parameterized/test cases cover:

- Three natural budget forms and preservation of a previously generated plan.
- Three natural store forms and advisory prompt semantics.
- Three combined natural/explicit command forms, each producing exactly one planner call.
- Three cached natural display forms.
- Mixed legitimate/quoted commands and four quoted-only forms.
- Five unsupported operations with no planner calls.
- Invalid natural budget validation with no planning or state loss.
- Unresolved requirements across multiple revisions, explicit removal and a fresh goal.

Existing session isolation, provider failure, explicit commands, JSON-line protocol
and loopback telemetry tests also pass. The HTTP 400 telemetry warning is expected
from an existing local collector failure test. No paid API calls or official KUMA
evaluations were executed. Baseline evidence and corrected requirement.md were
not edited by this work.

## Remaining limitations

- Language handling is a deterministic English heuristic, not a complete natural
  language parser. Unsupported-operation detection covers recognized verbs and
  topics; unfamiliar requests can still fall through to planning. Negation,
  ambiguous/multiple conflicting controls and unusual punctuation need further work.
- Quote handling deliberately excludes paired quoted text, including legitimate
  quoted product names. Unbalanced/nested quotes and unquoted malicious instructions
  are not a comprehensive prompt-injection defense.
- Store preferences accumulate and are advisory. There is no preference removal
  command or guarantee that a preferred store has suitable listings.
- Contextual revision detection uses keywords. Outstanding requirements reconcile
  by case-insensitive item name, not semantic equivalence, partial quantities or
  synonym matching. Explicit removal recognizes direct verb/name forms. History
  is bounded to 4,000 characters. The planner remains responsible for interpreting
  dietary and other contextual constraints.
- Sessions remain sequential, in-memory and nonpersistent. Complex concurrency
  management and formal risk assessment are not implemented.
- Diagnostics identify a stage and code location but deliberately omit detailed
  provider error text and causes. Planning and telemetry share a stage label.
  This change does not audit logging throughout all provider dependencies.
- Prices remain estimates; no checkout, delivery, payment or allergy-safety
  guarantees are introduced. Official judge improvement has not been measured.
