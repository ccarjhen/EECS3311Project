---
agent_description: A Java grocery planning agent that interprets shopping goals and estimates prices from Ontario retailer listings found through Anthropic Claude web search.
input_type: text
---

## Production Use Scenario

A shopper describes a grocery goal in English. The agent identifies grocery items
and package quantities, finds priced listings, and selects a lowest-cost available
candidate for each resolved item. Output reports products, quantities, stores,
estimated CAD prices, total, budget, unresolved items, and warnings.

## Inputs and Case State

Each Case starts with no plan, no cached listings, no previous goal, no preferred
stores, a CAD 50 budget, and no loyalty membership. Inputs share state only
within that Case. No personal saved preferences, checklists, or search history
are loaded or written.

- A shopping goal generates a plan. A revision request can use the previous
  goal and selected items as context. It regenerates the plan and may change
  other items or listings.
- `budget=40` sets the budget for subsequent planning. It does not reprice the
  previous plan by itself.
- `prefer store=Walmart` adds an advisory store preference for subsequent
  planning. It does not guarantee the selected store.
- `show plan` reports the last generated plan, including its original budget.
- `show alternatives` displays the latest cached candidates with source URLs
  without a new provider request.

## Available Data and Limits

The evaluator calls the real Claude Messages API and its web-search tool.
Agent data comes from online product listings. Prices, package sizes, availability,
and suitability can vary. There is no checkout, purchase, verified dietary or
allergen database, or persistent evaluation account. The evaluator exposes plan
generation, contextual replanning, the settings above, and cached views.
The standalone application has additional UI and checklist features.

## Behaviors to Test and Known Limitations

- Check that quantities are valid, estimates are labeled, and unresolved items
  and over-budget plans are reported. A budget warning does not guarantee a
  plan under budget.
- Check that a Case remembers its budget and prior plan, and that a fresh Case
  starts with the defaults above.
- Store preferences guide item generation. Initial web product selection still
  uses the existing per-item cheapest strategy. Test store preference adherence
  and the effect of product matching and live listing quality during improvement.
- The Stage 2 planner searches up to ten generated items and retains up to
  three candidates per searched item. Its completeness flag tracks unresolved
  searched items. Requests with excess generated items receive a limit warning.
- Live provider latency or failures can produce partial plans or cause a turn
  to exceed the runner's 120-second wait. Test timing on representative live
  inputs. Do not infer checkout, safety, or stock guarantees from search results.

## Trace Evidence

The evaluator exports a turn span, observed Claude API spans, and observations
of web-search result blocks returned by Anthropic. It records model and usage
metadata when available. Tool observations time the receipt of provider output.
The provider's internal timing, raw prompts, model responses, tool arguments,
and raw tool results are excluded. The export flag reflects acknowledgement
by the exporter. The runner may still report incomplete model or tool evidence.
