package grocery.agent;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class GrocerySessionTest {
    private final SessionFixture fixture = new SessionFixture();

    @Test
    void acceptsPositiveDecimalBudgetAcrossInputs() throws Exception {
        try (var session = fixture.session()) {
            assertEquals("Budget for future plans set to CAD 0.01.", session.answer(" BuDgEt= 0.01 "));
            assertTrue(session.answer("Plan oats").contains("Plan budget: CAD 0.01."));
            assertEquals(0.01, fixture.requests.getFirst().budget());
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "0", "-1", "abc", "NaN", "Infinity", "1e309"})
    void rejectsInvalidBudgetAndRetainsLastValidValue(String value) throws Exception {
        try (var session = fixture.session()) {
            session.answer("budget=40");
            assertEquals("Use budget= followed by a positive CAD amount.", session.answer("budget=" + value));
            assertTrue(fixture.requests.isEmpty());
            session.answer("Plan oats");
            assertEquals(40, fixture.requests.getFirst().budget());
        }
    }

    @Test
    void cachesPlanAndAlternativesAndPassesPreviousContextToPlanner() throws Exception {
        try (var session = fixture.session()) {
            var plan = session.answer("Plan breakfast with oats");
            assertTrue(plan.contains("Estimated total: CAD 8.50. Plan budget: CAD 50.00."));
            session.answer("budget=25");
            assertEquals(plan, session.answer("show plan"));
            assertTrue(session.answer("show alternatives").contains("https://example.test/oats"));
            assertEquals(1, fixture.requests.size());
            session.answer("Revise that breakfast");
            var revision = fixture.requests.getLast();
            assertEquals(25, revision.budget());
            assertTrue(revision.prompt().contains("Previous shopper goal: Plan breakfast with oats"));
            assertTrue(revision.prompt().contains("Previous selected items: [2 x Oats]"));
            assertTrue(revision.prompt().contains("Current shopper goal: Revise that breakfast"));
        }
    }

    @Test
    void aFreshCaseStartsWithDefaultBudgetAndNoPreviousState() throws Exception {
        try (var first = fixture.session(); var second = fixture.session()) {
            first.answer("budget=20");
            first.answer("prefer store=Metro");
            first.answer("Plan breakfast");
            assertEquals("No plan has been generated.", second.answer("show plan"));
            assertEquals("There are no cached listings for the current plan.", second.answer("show alternatives"));
            second.answer("Plan dinner");
            var request = fixture.requests.getLast();
            assertEquals(50, request.budget());
            assertTrue(request.prompt().contains("Preferred stores: []"));
            assertTrue(request.prompt().contains("Previous selected items: []"));
            assertFalse(request.prompt().contains("Plan breakfast"));
        }
    }

    @Test
    void blankInputAndUninitializedViewsNeverInvokePlanner() throws Exception {
        try (var session = fixture.session()) {
            assertEquals("Enter a grocery shopping goal.", session.answer(" \t\n "));
            assertEquals("No plan has been generated.", session.answer(" SHOW PLAN "));
            assertEquals("There are no cached listings for the current plan.", session.answer("show alternatives"));
            assertTrue(fixture.requests.isEmpty());
        }
    }

    @Test
    void trimsAndDeduplicatesStorePreferencesAndRejectsBlankNames() throws Exception {
        try (var session = fixture.session()) {
            assertEquals("Enter a store name after prefer store=.", session.answer("prefer store= "));
            assertEquals("Store preference recorded for later plans: Metro", session.answer(" PREFER STORE= Metro "));
            session.answer("prefer store=Metro");
            session.answer("prefer store=Longo’s");
            assertTrue(fixture.requests.isEmpty());
            session.answer("Plan oats");
            var prompt = fixture.requests.getFirst().prompt();
            assertTrue(prompt.contains("Metro"));
            assertTrue(prompt.contains("Longo’s"));
            assertEquals(prompt.indexOf("Metro"), prompt.lastIndexOf("Metro"));
        }
    }

    @Test
    void providerFailureLeavesLastSuccessfulPlanAndContextIntact() throws Exception {
        try (var session = fixture.session()) {
            var plan = session.answer("Plan breakfast");
            assertThrows(IllegalStateException.class, () -> session.answer("fail provider"));
            assertEquals(plan, session.answer("show plan"));
            assertTrue(session.answer("show alternatives").contains("https://example.test/oats"));
            session.answer("Try a revision");
            assertTrue(fixture.requests.getLast().prompt().contains("Previous shopper goal: Plan breakfast"));
        }
    }
}
