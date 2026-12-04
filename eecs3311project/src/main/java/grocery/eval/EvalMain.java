package grocery.eval;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.function.Supplier;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import grocery.agent.GrocerySession;

/** Application adaptation of the course template's persistent JSON-line entry point. */
public final class EvalMain {
    private EvalMain() {}

    public static void main() {
        PrintWriter out = new PrintWriter(System.out, true, StandardCharsets.UTF_8);
        System.setOut(System.err);
        int status = run(new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8)),
            out, System.err, GrocerySession::new);
        if (status != 0) {
            System.exit(status);
        }
    }

    static int run(BufferedReader reader, PrintWriter out, PrintStream diagnostics,
                   Supplier<GrocerySession> sessions) {
        ObjectMapper mapper = new ObjectMapper().enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);
        try (BufferedReader in = reader; GrocerySession session = sessions.get()) {
            String line;
            while ((line = in.readLine()) != null) {
                JsonNode request = mapper.readTree(line);
                String id = requireText(request, "id");
                String input = requireText(request, "input");
                JsonNode settings = request.path("otlp");
                if (!settings.isObject()) {
                    throw new IllegalArgumentException("Expected an OTLP settings object");
                }

                String answer;
                boolean exported;
                try (EvalTrace trace = EvalTrace.fromSettings(settings)) {
                    answer = trace.answer(session, input);
                    exported = trace.delivered();
                }

                out.println(mapper.writeValueAsString(mapper.createObjectNode()
                    .put("id", id)
                    .put("output", answer)
                    .put("telemetry_export_ok", exported)));
                if (out.checkError()) {
                    throw new IllegalStateException("Response pipe closed");
                }
            }
        } catch (Exception error) {
            diagnostics.println("Grocery evaluation failed (" + error.getClass().getSimpleName() + ").");
            return 1;
        }
        return 0;
    }

    private static String requireText(JsonNode request, String field) {
        if (request == null || !request.path(field).isTextual()) {
            throw new IllegalArgumentException("Expected text field: " + field);
        }
        return request.get(field).textValue();
    }
}
