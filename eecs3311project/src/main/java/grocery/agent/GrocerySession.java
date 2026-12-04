package grocery.agent;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;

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
    private String previousGoal = "";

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
        String goal = input.strip();
        if (goal.isEmpty()) {
            return "Enter a grocery shopping goal.";
        }
        if (goal.equalsIgnoreCase("show plan")) {
            return latestPlan == null ? "No plan has been generated." : formatPlan(latestPlan);
        }
        if (goal.equalsIgnoreCase("show alternatives")) {
            return alternatives();
        }
        if (goal.regionMatches(true, 0, "budget=", 0, "budget=".length())) {
            return setBudget(goal.substring("budget=".length()).strip());
        }
        if (goal.regionMatches(true, 0, "prefer store=", 0, "prefer store=".length())) {
            String store = goal.substring("prefer store=".length()).strip();
            if (store.isEmpty()) {
                return "Enter a store name after prefer store=.";
            }
            preferences.addPreferredStore(store);
            return "Store preference recorded for later plans: " + store;
        }

        String context = """
            This Input asks for a grocery plan or a revision. Use the previous goal and plan only
            if relevant to the current Input. Respect preferred stores when practical.
            Do not claim allergy safety or that any shopping or checkout has been performed.

            Preferred stores: %s
            Previous shopper goal: %s
            Previous selected items: %s
            Current shopper goal: %s
            """.formatted(preferences.getPreferredStores(), previousGoal, previousItems(), goal);

        WebPlanResult result = planner.plan(new ShoppingRequest(context, budget));
        latestPlan = result;
        previousGoal = goal.substring(0, Math.min(1000, goal.length()));
        return formatPlan(result);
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
