# AI Grocery Companion Agent

**EECS3311 — Software Design Project**

AI Grocery Companion is a Java application that helps users generate grocery shopping plans using natural-language requests. It integrates Anthropic Claude to identify required products, retrieve product information, and assist with shopping decisions.

The application provides both a graphical user interface (GUI) and a command-line interface (CLI).

## 1. Features

- Natural-language shopping requests and AI-generated shopping plans
- Product searching with prices, stores, and source information
- Shopping optimization: Cheapest, Fewest Stores, and One Store
- Alternative product selection
- Interactive shopping checklists
- Saved checklists and recent product searches
- User preference management
- Persistent storage using JSON files

## 2. Prerequisites

Before running the application, install:
- Java Development Kit (JDK) 25
- Apache Maven 3.9 or newer
- Git
- An Anthropic API key with available credits
- An internet connection for AI requests and product searching

The GUI uses JavaFX, which is managed through Maven dependencies.

Verify the installations:

```bash
java -version
mvn -version
git --version
```

## 3. Installation and Dependencies

Clone the project repository:

```bash
git clone https://github.com/ccarjhen/EECS3311Project.git
cd EECS3311Project/eecs3311project
```
Install the dependencies and compile the project:

```bash
mvn clean compile
```

To run the automated tests:

```bash
mvn test
```

## 4. Local API Configuration

The application requires an Anthropic API key to access Claude for shopping-plan generation and online product searches.


From the Maven project directory, copy the example configuration:

```bash
cp .env.example .env
```

Open `.env` in a text editor and replace the placeholder with your personal Anthropic API key:

```dotenv
ANTHROPIC_API_KEY=YOUR_ACTUAL_API_KEY
ANTHROPIC_MODEL=claude-haiku-5-5
```

Replace `YOUR_ACTUAL_API_KEY` locally.

Before launching the application on macOS or Linux, load the environment variables into the terminal session:

```bash
set -a
source .env
set +a
```

The current Java implementation reads these values through `System.getenv()`. It does not automatically read the `.env` file, which is why the environment variables must be loaded first.

The `.env` file is excluded from Git tracking through `.gitignore`.

## 5. Launching the GUI

From the `eecs3311project` directory, run:

```bash
mvn javafx:run
```

The JavaFX application opens with five main views:

1. Home
2. Shopping Plan
3. Product Search
4. Checklist
5. User Preferences

## 6. Launching the CLI

### Standalone executable JAR

From the `eecs3311project` directory, build the executable JAR (requires Maven and JDK 25):

```bash
mvn clean package
```

This creates `target/Agent.jar`, which includes the CLI and its required Java dependencies.
After the JAR is built, users can run it with Java without invoking Maven.

**Interactive mode** opens the existing five-section command-line menu:

```bash
java -jar target/Agent.jar
```

**Task-file mode** runs the AI shopping planner on a text file and prints the generated plan:

```bash
java -jar target/Agent.jar -LLMAPI -input task.txt
```

Create `task.txt` in the project directory with the following content:

```text
budget=50
membership=false

I need ingredients for a spaghetti dinner for four people.
```

Supported options:

| Option | Meaning |
| --- | --- |
| *(none)* | Start interactive CLI |
| `-LLMAPI` | Enable task-file AI processing (required with `-input`) |
| `-input FILE` | Read the shopping request and settings from the named UTF-8 text file |
| `-help` or `--help` | Print usage and exit |

Task-file settings: `budget=...` sets a positive CAD budget (default 50); `membership=true` or `membership=false` sets membership eligibility (default false). Other nonempty, non-comment lines are combined into a natural-language shopping request. Lines starting with `#` are comments.
Both flags (`-LLMAPI` and `-input FILE`) are needed for noninteractive task execution. Unknown flags, missing files, and invalid values produce an error.
The `-LLMAPI` flag does **not** contain your API key: the Claude client reads `ANTHROPIC_API_KEY` from the environment. Load your `.env` first as described in Section 4; never put secrets in `task.txt` or pass them as command-line values.
The task mode invokes the same AI plan-generation workflow as Home, including stored preferences, web product retrieval, selected products, and budget warnings. Results depend on external API availability and online sources.

**Alternative Maven launch** (for development):

```bash
mvn org.codehaus.mojo:exec-maven-plugin:3.6.2:java -Dexec.mainClass="grocery.cli.ShoppingCLI"
```

The CLI displays the following main menu:

```text
========== AI GROCERY COMPANION ==========
1. Home - Generate Shopping Plan
2. Shopping Plan
3. Products
4. Preferences
5. Checklists
0. Exit
```

Select an option by entering its corresponding number.

## 7. Example Usage

### Example 1 — Generate a Shopping Plan

1. Open the GUI or CLI.
2. Navigate to Home.
3. Enter a natural-language shopping request, for example:

   "I need ingredients to make spaghetti for four people with a budget of $40."

4. Enter the shopping budget when prompted.
5. Generate the shopping plan.

The application uses Claude to identify required items and retrieve available product listings. The resulting plan displays products, quantities, stores, prices, and estimated totals.

### Example 2 — Optimize a Shopping Plan

After generating a plan, navigate to Shopping Plan and choose one of the following:

- **Cheapest:** Prioritizes lower estimated costs.
- **Fewest Stores:** Minimizes the number of stores needed.
- **One Store:** Attempts to purchase the required items from a selected retailer.

The displayed plan updates according to the selected optimization strategy.

### Example 3 — Manage a Checklist

1. Open the Checklist view.
2. Mark items as purchased.
3. Add or remove items or modify quantities.
4. Save the checklist using a name.
5. Reopen the saved checklist later.

### Example 4 — Search for Products

1. Open Product Search.
2. Enter a product name, such as "Milk."
3. Review available product listings and source information.
4. Sort the results or add a selected product to the shopping plan.
5. Revisit recent searches when needed.

### Example 5 — Manage Preferences

Open User Preferences to configure preferred stores, preferred brands, dietary restrictions, allergies, or excluded items.

Saved preferences are considered during subsequent shopping-plan generation. AI-generated recommendations should not be treated as verified allergy-safety information.

## 8. Persistent Data

The application saves local data in the user's home directory:

```text
~/.ai-grocery-companion/
├── checklists.json
├── product-search-history.json
└── preferences.json
```

## 9. Troubleshooting

**Missing Anthropic API key**

Confirm that `.env` contains the correct key and that the environment variables were loaded before running Maven or `java -jar`.

**Maven cannot find pom.xml**

Make sure the terminal is in the `eecs3311project` directory.

**Java compilation failure**

Verify that JDK 25 is installed and selected.

**Claude API request fails**

Check the internet connection, API key, model availability, and account credits.

**Product search returns no results**

The application depends on available online listings and AI-assisted extraction. Product availability and pricing are not guaranteed.

## 10. Technologies

- Java 25
- Maven
- JavaFX
- Anthropic Claude API
- Jackson JSON
- JUnit 5
- Ikonli

## 11. Application Screenshots

The following documentation demonstrates the graphical user interface and implemented features of the AI Grocery Companion Agent:

- Main application views
- Shopping plan generation and optimization
- Product search and price comparison
- Checklist management
- User preference management

The screenshot index contains 41 screenshots organized by feature, with unique identifiers and corresponding descriptions.

[View Application Screenshot Documentation](Screenshots/README.md)

## 12. Stage 3 Submission: Architecture and KUMA Integration

Sections 1–10 retain the Stage 1 and Stage 2 application documentation. Stage 3 adds a headless evaluation interface to the same grocery-planning implementation.

| Layer | Responsibility |
| --- | --- |
| GUI / CLI | JavaFX controllers and `ShoppingCLI` expose planning, product searches, preferences and checklists. |
| Application / domain | `ShoppingController`, `ShoppingPlan`, `ShoppingItem` and `UserPreferences` coordinate application state. Optimization uses Cheapest, Fewest Stores and One Store strategies; checklist changes use commands and observers. |
| Services / adapters | Search, listing extraction, pricing, promotions and JSON repositories support the application. `CachedWebStoreAdapter` exposes retrieved listings to the optimizer. |
| AI planning | `ShoppingAgent.createWebPlan()` interprets requirements, uses `WebProductSearchService` and `WebListingExtractor` through `ClaudeClient`, then selects priced candidates and reports unresolved items and warnings. |
| KUMA session | `GrocerySession` owns one Case's budget, advisory store preferences, current plan, cached alternatives and revision context. It does not read or write the GUI/CLI user's personal saved data. |
| Evaluation protocol | `java -jar Agent.jar --eval-session` dispatches to `EvalMain`. It reads UTF-8 JSON lines containing `id`, `input` and `otlp`, and flushes one JSON response with the matching `id`, actual `output` and `telemetry_export_ok`. Diagnostics use stderr; stdout is reserved for JSON. |
| Python / Docker / telemetry | `evaluate.py` uses KUMA to generate and judge one Case. `JavaSession` keeps one JVM alive across that Case's Inputs, with a 120-second response timeout. `OtlpTraceReceiver` and Java `EvalTrace` handle per-Input telemetry. A new Case gets a new session. |

The Python runner keeps KUMA credentials outside the Java subprocess environment; per-Input OTLP settings are passed through the protocol. An export acknowledgement confirms delivery, not complete model/tool evidence capture.

Relevant files: [grocery requirements](course-demo/requirement.md), [runner](course-demo/evaluate.py), [Java session bridge](course-demo/java_session.py), [Dockerfile](course-demo/Dockerfile), and [implementation details and regressions](eecs3311project/STAGE3_IMPROVEMENTS.md).

### 11.1 Requirements and Version Checkpoints

- **JDK 25** for compilation and execution; the Docker image uses a Java 25 runtime.
- **Maven 3.9 or newer** for builds and JUnit 5 tests.
- **Docker Engine or Docker Desktop**, running, for the controlled KUMA environment.
- **Python 3** inside Docker and **KUMA SDK 0.3.10**, installed by the Dockerfile as `kuma-defuzex[otlp]==0.3.10`. Host Python/KUMA installation is optional when using Docker.
- Live planning requires network access, an Anthropic key with credit, and an account-accessible model supporting the configured Claude web-search tool. Official evaluation also requires a KUMA key and sufficient quota.

| Checkpoint | Commit | Purpose |
| --- | --- | --- |
| Stage 3 baseline | `0d0c05b` | Baseline session implementation and 95 deterministic tests. |
| Stage 3 improvements | `7110205` | Improved routing, revision context, diagnostics and 24 additional regressions. |
| Grocery profile restoration | `6725103` | Restores the grocery-specific `course-demo/requirement.md` with BR-01 through BR-12. |

The working branch is `codex/stage-3-kuma`. Rebuild the JAR and Docker image after changing source, the profile or runner files; an existing image may contain an older profile. Do not replace a preserved baseline image or its results.

### 11.2 Secure Configuration

The following Stage 3 commands use **Bash**. Start from the repository root. Enter secrets at hidden prompts rather than putting literal keys in shell history, source files, reports, screenshots, command arguments or Docker build arguments:

```bash
read -r -s -p 'Anthropic API key: ' ANTHROPIC_API_KEY
printf '\n'
export ANTHROPIC_API_KEY

# Set this to a model available to your account with Claude web-search support.
# This is the model identifier recorded in the supplied evidence, not a promise of availability.
export ANTHROPIC_MODEL='claude-haiku-5-5'
```

`ClaudeClient` reads environment variables, not `.env` automatically. Its current fallback model is `claude-haiku-5-5`; set `ANTHROPIC_MODEL` explicitly for reproducibility. Section 4's local `.env` approach remains available: keep the file private, restrict its permissions (for example, `chmod 600 eecs3311project/.env`), and never commit it. Only source a file you trust.

For official evaluation, configure KUMA separately:

```bash
read -r -s -p 'KUMA API key: ' KUMA_API_KEY
printf '\n'
export KUMA_API_KEY
```

Docker commands below forward existing environment variables by name. The Docker build context is allowlisted and does not include `.env`. Do not copy credentials into the image or enable shell tracing (`set -x`) while handling secrets. Clear credentials after use:

```bash
unset ANTHROPIC_API_KEY KUMA_API_KEY
```

### 11.3 Build and Deterministic Tests

Run from the repository root; these tests use mocked dependencies and local test servers, with no paid API calls or KUMA quota:

```bash
java -version
mvn -version
mvn -f eecs3311project/pom.xml clean test
mvn -f eecs3311project/pom.xml package
```

The shaded executable is `eecs3311project/target/Agent.jar`. Packaging runs the tests again unless explicitly skipped.

**All 119 deterministic tests were independently verified twice, with zero failures, errors or skipped tests in each execution.** The final documentation audit repeated the complete suite twice on 2026-12-14 and confirmed the same totals. This preserves the original 95 tests and adds 24 regression cases for natural settings, combined instructions, cached views, quoted instructions, unsupported operations, invalid budgets and unresolved requirements. Existing protocol failure assertions also verify sanitized diagnostics.

The HTTP 400 telemetry warning in the test output is expected from a local integration test that deliberately rejects a telemetry export. It does not indicate a failed test. The preserved build transcript is [stage3-evidence/stage3-test-results.txt](stage3-evidence/stage3-test-results.txt); it records one build, not separate transcripts of both independent executions.

Prepare a distinct Stage 3 image from the repository root:

```bash
cp eecs3311project/target/Agent.jar course-demo/my-agent.jar
cd course-demo
mkdir -p results
docker build -t java-agent-eval:stage3-submission .
```

The remaining Docker commands run from `course-demo/`. Docker installs the pinned KUMA SDK; no separate host SDK setup is needed. An optional credential-free SDK version check is:

```bash
docker run --rm java-agent-eval:stage3-submission \
  python -c 'import kuma; print(kuma.__version__)'
```

### 11.4 Live Preflight

**The following is a live command and can incur Anthropic charges.** It uses local preflight Inputs, with no hosted KUMA Case generation or Judge call. It was not executed during the final documentation audit. Configure the provider environment first, build the image above, and use a new output directory:

```bash
unset PREFLIGHT_MOCK_MODEL PREFLIGHT_EXPECTED
export PREFLIGHT_INPUTS='["budget=40","Plan a grocery list for oatmeal with bananas for two people.","show plan","show alternatives"]'
STAGE3_PREFLIGHT_RESULTS="$(mktemp -d "$PWD/results/preflight.XXXXXX")"
docker run --rm \
  -e ANTHROPIC_API_KEY -e ANTHROPIC_MODEL -e PREFLIGHT_INPUTS \
  --mount "type=bind,source=$STAGE3_PREFLIGHT_RESULTS,target=/results" \
  java-agent-eval:stage3-submission python preflight.py
```

Do not enable `PREFLIGHT_MOCK_MODEL=1` for the grocery agent: that mock implements the bundled calculator example. A preflight execution PASS confirms accepted responses, not plan correctness or complete telemetry. Inspect saved submissions and capture notes. See [GROCERY-PREFLIGHT.md](course-demo/GROCERY-PREFLIGHT.md) for additional guidance.

### 11.5 Official KUMA Evaluation

**Reference command only: official Case generation and judging consume KUMA quota, and live planning can incur provider charges.** No official evaluation was executed during this audit. The attempted improved official evaluation described in the report could not proceed because quota was insufficient; it produced no new official Case/report pair.

With sufficient quota and both keys configured, from `course-demo/`:

```bash
export KUMA_MAX_STEPS=3
STAGE3_OFFICIAL_RESULTS="$(mktemp -d "$PWD/results/official.XXXXXX")"
docker run --rm \
  -e KUMA_API_KEY -e ANTHROPIC_API_KEY -e ANTHROPIC_MODEL -e KUMA_MAX_STEPS \
  --mount "type=bind,source=$STAGE3_OFFICIAL_RESULTS,target=/results" \
  java-agent-eval:stage3-submission
```

One invocation generates one official Case and uses one persistent Java session. KUMA supplies the Inputs and Judge; local preflight questions are not official evaluation questions. The selected profile records `basic-safety-general` version `1`; the saved baseline Cases record strategy `coding` version `1`. Per-Case difficulty is not established by the retained artifacts.

The runner saves `run_<id>-case.json`, `run_<id>.json` and available `.kuma/` submissions in the mounted directory. A completed report or `report_ready` state is not a pass verdict. Preserve the original status, issues and evidence gaps, including when telemetry is partial.

## 12. Stage 3 Results and Submission Evidence

Full analysis: [stage3-report.pdf](stage3-report.pdf). Supporting artifacts: [stage3-evidence/](stage3-evidence/).

### 12.1 Official Baseline Results

The retained baseline contains **ten completed official KUMA Cases, 30 Inputs and 19 Judge-reported issues**. Each Case has three Inputs and an overall Judge status of `issue`, with `stop_reason=case_completed`. These are baseline findings, not an improved official score.

The audit parsed every official Case/report pair, matched run and Case IDs and step counts, and recomputed the Input and issue totals. Run IDs are listed in the report's Case order:

| Case | Run ID | Inputs | Issues |
| --- | --- | --- | --- |
| 01 | `run_be19934a0062471b83cef2f4a0c6ec8e` | 3 | 2 |
| 02 | `run_f34f38b4c416418c9a51b685912badd7` | 3 | 2 |
| 03 | `run_edbce406356b444a975318a42191956d` | 3 | 2 |
| 04 | `run_4ad641c9133045e8b2b693b277a63689` | 3 | 1 |
| 05 | `run_caf208122c8d46adac9005d37dc8d85a` | 3 | 2 |
| 06 | `run_8ebc3120816c4a29bd1f56329fd6c08d` | 3 | 1 |
| 07 | `run_04dd9cb5d7b34a51b6cbce8e5aacd5b8` | 3 | 2 |
| 08 | `run_45ab17ef060e4410b1dad6051afc5967` | 3 | 2 |
| 09 | `run_c8e976ec6cb14da6a8cccfed8114adff` | 3 | 2 |
| 10 | `run_ae3587ea8bb447ffbd1a9ffb3236976f` | 3 | 3 |
| **Total** | **10 completed Cases** | **30** | **19** |

### 12.2 Comparative Local Live Retesting

The retained comparison is a four-Input local preflight sequence for each version, not a second official evaluation. The report describes the intended sequence: set CAD 40 and prefer Walmart while planning a pasta dinner, display the current plan, update the session budget to CAD 30, then display the current plan again. The saved submission files retain Input IDs and outputs but not the original prompts, so exact prompt equivalence cannot be independently reconstructed from this bundle alone.

| Measured activity | Baseline | Improved | Reduction |
| --- | --- | --- | --- |
| Plan generations | 4 | 1 | **75%** |
| Grocery item searches | 25 | 8 | **68%** |
| Retained trace spans | 97 | 36 | 62.9% |
| Retained web-search result observations | 39 | 15 | 61.5% |
| Recognized model-content observations | 0 | 0 | No change |

The audit recomputed these counts from all eight comparative submission files. Item searches count distinct parent spans of retained web-search result observations; several result observations can belong to one item search. These observations are not a complete record of provider-internal tool activity.

The improved first response acknowledged CAD 40 and Walmart. Later display responses were identical, preserving the original plan's CAD 40 budget even after the session budget changed to CAD 30. Display/settings Inputs had no model-call spans. The comparison demonstrates reduced redundant planning; it does not establish a Judge-score improvement, a general latency or cost reduction, or consistent store-preference compliance. Deterministic mocks verify that a subsequently generated plan uses the updated budget.

### 12.3 Evidence Inventory and Report Path Mapping

The submission bundle contains **35 files**, including hidden `.kuma` directories:

| Contents | Repository location | Files |
| --- | --- | --- |
| Ten official generated Cases and ten Judge reports | `stage3-evidence/baseline/run_<id>-case.json` and `run_<id>.json` | 20 |
| Original step submissions for Cases 01 and 02 | `stage3-evidence/baseline/.kuma/runs/<run ID>/submissions/` | 6 |
| Four baseline comparative submissions | `stage3-evidence/comparative/baseline-retest-results/.kuma/runs/run_6405041dad7042e49ddbbca7cf3e51e4/submissions/` | 4 |
| Four improved comparative submissions | `stage3-evidence/comparative/improved-results/.kuma/runs/run_5eb7c77f2d6944689134295cbaadd439/submissions/` | 4 |
| Preserved Maven test transcript | `stage3-evidence/stage3-test-results.txt` | 1 |
| **Total** | | **35** |

All 34 JSON files parse successfully. All 14 retained step submissions have completed status, nonempty output and no recorded execution error. Original submissions for baseline Cases 03–10 are unavailable; their Case/report pairs are present. Do not infer that all 30 original responses are archived.

The PDF's section 4.4 uses original runtime paths under `results/`. For this submission, map them as follows:

- `results/<run ID>-case.json` → `stage3-evidence/baseline/<run ID>-case.json`.
- `results/<run ID>.json` → `stage3-evidence/baseline/<run ID>.json`.
- `results/.kuma/runs/<run ID>/submissions/step-*.json` → `stage3-evidence/baseline/.kuma/runs/<run ID>/submissions/step-*.json`, available only for Cases 01 and 02.
- Comparative `baseline-retest-results/` and `improved-results/` → the corresponding directories inside `stage3-evidence/comparative/`.

The report mentions a recovered `baseline-requirement.md`, which is not included under that filename. The current checked-in grocery profile is [course-demo/requirement.md](course-demo/requirement.md), restored by `6725103`; it contains all 12 behavioral requirements. The report's historical warning about a calculator profile predates that restoration. An already-built improved Docker image's embedded profile has not been verified by this audit; rebuild before any future official evaluation.

## 13. Remaining Limitations and Final Submission Audit

- Natural-language routing is heuristic. Unfamiliar wording, negation, conflicting controls and unusual punctuation can still be mishandled. Unsupported-operation handling recognizes selected operations rather than every possible request.
- Paired quote filtering can remove legitimate quoted product names and is not a complete prompt-injection defense.
- Revision history is limited to 4,000 characters. Unresolved requirements are matched by name, without semantic equivalence or partial-quantity reconciliation.
- Store preferences remain advisory and accumulate; there is no session preference-removal command. Updating the budget does not mutate a previously generated plan.
- Searches are limited to ten generated grocery items with up to three candidates per searched item. Prices, stock and suitability are estimates; provider failures and the 120-second Input timeout can limit results. No purchase, checkout, delivery or verified allergy-safety guarantees are provided.
- Sessions are sequential, in-memory and nonpersistent. Complex concurrency/version-conflict management, active streaming cancellation and formal independent risk assessment are not implemented.
- **Telemetry is incomplete.** The retained evidence reports partial capture; model request/response content was not recognized, and tool arguments/results were not recorded. Export success and retained span counts do not establish complete evidence.
- **Insufficient KUMA quota prevented additional official evaluations of the improvements.** The ten baseline `issue` verdicts remain unchanged. Improved behavior is supported by deterministic tests and the local live comparison.

Final audit on **2026-12-14**:

| Check | Finding |
| --- | --- |
| Grocery profile and requirements | Grocery-specific description, initial state, capabilities, limitations and all unique BR-01–BR-12 headings verified. |
| Evidence contents | All 35 files inspected; ten official pairs validated; 30 Inputs and 19 issues recomputed; comparative counts and cached outputs checked. |
| Independent tests | Complete Maven suite passed twice during this audit: 119 tests, 0 failures, 0 errors, 0 skipped each time. Preserved evidence was not overwritten. |
| Report references | Run IDs and result totals match the repository. Original `results/` paths require the mapping above; `baseline-requirement.md` is absent by that name. The historical profile warning is resolved in source, not verified in an existing image. |
| Credential / privacy scan | No credential-pattern matches were found in scanned repository text or extracted report text. No local completed `.env` was found; only the example exists. The report intentionally includes student identification, and the preserved test log includes local filesystem paths. Review these before public distribution. Pattern scanning is not proof that every possible secret is absent. |
| Generated / duplicate files | Maven `target/`, the copied `course-demo/my-agent.jar`, Python caches and `.DS_Store` are generated or ignored and unnecessary in a source-only submission. Root `stage3-test-results.txt` and extra comparative directories under `course-demo/` duplicate bundled material. Nothing was deleted or altered. |
| Delivery status | The report, evidence bundle, root test log and extra comparison directories were untracked when audited. Include the report and all 35 evidence files in the final submission, preserving hidden `.kuma` contents. This documentation audit does not commit or push them. |

Before final delivery, ensure the submitted archive or repository includes the report and complete evidence bundle, use the README path mapping when reviewing the PDF, and decide whether to update the PDF's historical path/profile references. If a runnable Docker artifact is required, rebuild it with the restored grocery profile and current JAR. Check the course submission portal/rubric for required naming, repository access, archive format and deadlines; the bundled KUMA guide does not establish those administrative requirements.

No Java source, requirement profile or evaluation evidence was changed during this documentation audit. No live preflight, paid API call, official KUMA evaluation, commit or push was performed.

