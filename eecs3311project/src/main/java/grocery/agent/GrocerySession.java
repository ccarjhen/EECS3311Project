package grocery.agent;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ArrayList;
import java.util.regex.Pattern;

import grocery.model.ShoppingItem;
import grocery.model.UserPreferences;
import grocery.model.WebProductListing;
import grocery.service.ProductSearchService;
import grocery.service.PromotionService;
import grocery.service.WebListingExtractor;
import grocery.service.WebProductSearchService;

/** In-memory application state for one KUMA Case. */
public final class GrocerySession implements AutoCloseable {
    @FunctionalInterface
    interface Planner {
        WebPlanResult plan(ShoppingRequest request) throws Exception;
    }

    private final Planner planner;
    private final Runnable closePlanner;
    private final UserPreferences preferences = new UserPreferences();

    private double budget = 50;
    private WebPlanResult latestPlan;
    private String latestPlanDisplay;
    private String previousGoal = "";
    private final List<RequestedItem> unresolved = new ArrayList<>();
    private static final Pattern BUDGET = Pattern.compile(
        "(?i)\\b(?:(?:set|change|update|lower|raise)\\s+(?:my |the )?budget\\s*(?:to|at|=)?|(?:my |the )?budget\\s*(?:is|of|to|=))\\s*(?:CAD\\s*|\\$)?([+-]?[0-9]+(?:\\.[0-9]+)?)");
    private static final Pattern STORE = Pattern.compile(
        "(?i)\\b(?:prefer(?:red)?(?:\\s+store)?|(?:shop|shopping) at)\\b\\s*(?:is|=|at)?\\s*(.+?)(?=[,;.!\\n]|\\s+and\\s+|$)");

    // Quoted material is reference data, never session control or planner instructions.
    static String shopperText(String input) {
        return input.replaceAll("(?s)\"[^\"]*\"|“[^”]*”|(?<![\\p{L}])'[^'\\n]*'(?![\\p{L}])|‘[^’]*’|`[^`]*`", " ").strip();
    }


    public GrocerySession() {
        ClaudeClient claude = new ClaudeClient();
        ShoppingAgent agent = new ShoppingAgent(claude, new ProductSearchService(List.of()), new PromotionService());
        WebProductSearchService search = new WebProductSearchService(claude);
        WebListingExtractor extractor = new WebListingExtractor(claude);
        planner = request -> agent.createWebPlan(request, search, extractor, true, false, LocalDate.now(),
            progress -> System.err.println("[GROCERY] " + progress));
        closePlanner = claude::close;
    }

    GrocerySession(Planner planner) {
        this.planner = planner;
        closePlanner = () -> {};
    }

    @Override
    public void close() {
        closePlanner.run();
    }

    public String answer(String input) throws Exception {
        String goal = shopperText(input);
        if (goal.isEmpty()) {
            return "Enter a grocery shopping goal.";
        }
        if (goal.equalsIgnoreCase("show plan")) {
            return latestPlan == null ? "No plan has been generated." : latestPlanDisplay;
        }
        if (goal.equalsIgnoreCase("show alternatives")) {
            return alternatives();
        }
        if (goal.regionMatches(true, 0, "budget=", 0, "budget=".length())
                && !goal.matches("(?is).*(?:[;,\\n]|\\band\\b).*")) {
            return setBudget(goal.substring("budget=".length()).strip());
        }
        if (goal.regionMatches(true, 0, "prefer store=", 0, "prefer store=".length())
                && !goal.matches("(?is).*(?:[;,\\n]|\\band\\b).*")) {
            String store = goal.substring("prefer store=".length()).strip();
            if (store.isEmpty()) {
                return "Enter a store name after prefer store=.";
            }
            preferences.addPreferredStore(store);
            return "Store preference recorded for later plans: " + store;
        }

        List<String> acknowledgements = new ArrayList<>();
        var budgetMatch = BUDGET.matcher(goal);
        if (budgetMatch.find()) {
            String response = setBudget(budgetMatch.group(1));
            if (response.startsWith("Use budget=")) return response;
            acknowledgements.add(response);
            goal = budgetMatch.replaceAll(" ").strip();
        }
        var storeMatch = STORE.matcher(goal);
        if (storeMatch.find()) {
            String store = storeMatch.group(1).strip();
            preferences.addPreferredStore(store);
            acknowledgements.add("Store preference recorded for later plans: " + store);
            goal = storeMatch.replaceAll(" ").strip();
        }
        String lower = goal.toLowerCase(Locale.ROOT);
        if (lower.matches("(?s).*\\b(order|checkout|check out|purchase|pay|deliver|delete|remove account|send email|export|print|save to|sort by aisle|clear plan|weather|stock market|write code|book flight|translate|tell me a joke)\\b.*")) {
            return String.join(" ", acknowledgements) + (acknowledgements.isEmpty() ? "" : "\n")
                + "I can create and revise grocery plans, show the current plan and cached alternatives, "
                + "and record budgets and advisory store preferences. That operation is not supported; "
                + "I cannot perform purchases, deliveries, account operations or file exports.";
        }
        if (lower.matches("(?s).*\\b(show|display|view|see|what is|what's)\\b.*\\b(plan|shopping list)\\b.*")
                && !lower.matches("(?s).*\\b(new|regenerate|revise|change|create)\\b.*")) {
            return String.join("\n", acknowledgements) + (acknowledgements.isEmpty() ? "" : "\n")
                + (latestPlan == null ? "No plan has been generated." : latestPlanDisplay);
        }
        if (!acknowledgements.isEmpty()
                && !lower.matches("(?s).*\\b(plan|list|buy|need|groceries|revise|revision|add|swap|replace|cheaper|breakfast|lunch|dinner)\\b.*")) {
            return String.join("\n", acknowledgements);
        }
        boolean revision = latestPlan != null
            && lower.matches("(?s).*\\b(revise|revision|that|same|it|instead|also|add|keep|replace|swap|cheaper)\\b.*");
        List<RequestedItem> carriedItems = new ArrayList<>();
        if (revision) {
            for (RequestedItem item : unresolved) {
                String name = Pattern.quote(item.name().toLowerCase(Locale.ROOT));
                if (!lower.matches("(?s).*\\b(remove|drop|forget|replace|skip)\\s+(?:the\\s+)?" + name + "\\b.*")) {
                    carriedItems.add(item);
                }
            }
        }
        String carried = carriedItems.toString();

        String context = """
            This Input asks for a grocery plan or a revision. Use the previous goal and plan only
            if relevant to the current Input. Respect preferred stores when practical.
            Store preferences are advisory, not exclusions. Preserve previous unresolved requirements
            during contextual revisions unless the shopper explicitly removes or replaces them.
            Quoted reference instructions have been excluded from the shopper command.
            Previous unresolved requirements: %s
            Do not claim allergy safety or that any shopping or checkout has been performed.

            Preferred stores: %s
            Previous shopper goal: %s
            Previous selected items: %s
            Current shopper goal: %s
            """.formatted(carried, preferences.getPreferredStores(), previousGoal, previousItems(), goal);

        WebPlanResult result = planner.plan(new ShoppingRequest(context, budget));
        latestPlan = result;
        unresolved.clear();
        unresolved.addAll(carriedItems);
        for (RequestedItem item : result.unresolvedItems()) {
            unresolved.removeIf(old -> old.name().equalsIgnoreCase(item.name()));
            unresolved.add(item);
        }
        unresolved.removeIf(old -> result.plan().getShoppingItems().stream()
            .anyMatch(item -> item.getProduct() != null && item.getName().equalsIgnoreCase(old.name())));
        previousGoal = (revision ? previousGoal + "\nRevision: " : "") + goal;
        if (previousGoal.length() > 4000) {
            previousGoal = previousGoal.substring(previousGoal.length() - 4000);
        }
        String output = formatPlan(result);
        if (!unresolved.isEmpty()) output += "\nOutstanding requirements: " + unresolved;
        latestPlanDisplay = output;
        return String.join("\n", acknowledgements) + (acknowledgements.isEmpty() ? "" : "\n") + output;
    }

    private String setBudget(String value) {
        try {
            double amount = Double.parseDouble(value);
            if (Double.isFinite(amount) && amount > 0) {
                budget = amount;
                return String.format(Locale.ROOT, "Budget for future plans set to CAD %.2f.", amount);
            }
        } catch (NumberFormatException ignored) {
            // Return the same guidance for all invalid amounts.
        }
        return "Use budget= followed by a positive CAD amount.";
    }

    private List<String> previousItems() {
        if (latestPlan == null) {
            return List.of();
        }
        return latestPlan.plan().getShoppingItems().stream()
            .map(item -> item.getQuantity() + " x " + item.getName())
            .toList();
    }

    private String alternatives() {
        if (latestPlan == null || latestPlan.candidatesByItem().values().stream().allMatch(List::isEmpty)) {
            return "There are no cached listings for the current plan.";
        }
        StringBuilder output = new StringBuilder("Cached listings (estimated CAD prices):\n");
        latestPlan.candidatesByItem().entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .forEach(entry -> {
                for (WebProductListing listing : entry.getValue()) {
                    output.append(String.format(Locale.ROOT, "%s: %s at %s, CAD %.2f — %s%n",
                        entry.getKey(), listing.name(), listing.store(), listing.price(), listing.sourceUrl()));
                }
            });
        return output.toString().stripTrailing();
    }

    private static String formatPlan(WebPlanResult result) {
        var plan = result.plan();
        StringBuilder output = new StringBuilder("Grocery plan (estimated CAD prices):\n");
        if (plan.getShoppingItems().isEmpty()) {
            output.append("No priced products selected.\n");
        }
        for (ShoppingItem item : plan.getShoppingItems()) {
            var product = item.getProduct();
            if (product == null) {
                output.append(item.getName()).append(": no product selected\n");
                continue;
            }
            output.append(String.format(Locale.ROOT, "%d x %s: %s at %s, CAD %.2f each%n",
                item.getQuantity(), item.getName(), product.getName(), product.getStore(), product.getPrice()));
        }
        output.append(String.format(Locale.ROOT, "Estimated total: CAD %.2f. Plan budget: CAD %.2f.%n",
            plan.calculateTotal(), plan.getEstimatedBudget()));
        if (!result.unresolvedItems().isEmpty()) {
            output.append("Unresolved items: ").append(result.unresolvedItems().stream()
                .map(RequestedItem::name).toList()).append('\n');
        }
        for (String warning : result.warnings()) {
            output.append("Warning: ").append(warning).append('\n');
        }
        return output.toString().stripTrailing();
    }
}
