package grocery.agent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import grocery.adapter.CachedWebStoreAdapter;
import grocery.model.ShoppingItem;
import grocery.model.ShoppingPlan;
import grocery.model.WebProductListing;

public final class SessionFixture {
    public final List<ShoppingRequest> requests = new ArrayList<>();
    public static final String FAILURE_DETAIL = "private provider response fixture";

    public GrocerySession session() {
        return new GrocerySession(request -> {
            requests.add(request);
            if (request.prompt().endsWith("fail provider\n")) {
                throw new IllegalStateException(FAILURE_DETAIL);
            }
            var listing = new WebProductListing("Rolled Oats", "Fixture Brand", "Breakfast",
                "Fixture Store", 4.25, 500, "g", "https://example.test/oats");
            var candidates = Map.of("Oats", List.of(listing));
            var item = new ShoppingItem("Oats", "Breakfast", 2);
            item.setProduct(new CachedWebStoreAdapter(candidates).search("Oats").getFirst());
            var plan = new ShoppingPlan("Fixture plan", request.budget());
            plan.addItem(item);
            return new WebPlanResult(plan, List.of(listing), List.of(), List.of(), candidates, true);
        });
    }
}
