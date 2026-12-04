package grocery.agent;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.opentelemetry.api.trace.SpanKind;
import io.opentelemetry.api.trace.StatusCode;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Context;
import io.opentelemetry.context.ContextKey;



public class ClaudeClient implements LLMClient, AutoCloseable {

    private static final String API_URL = "https://api.anthropic.com/v1/messages";
    private static final ContextKey<Tracer> TRACER = ContextKey.named("grocery.claude.tracer");

    public static Context observeWith(Tracer tracer) {
        return Context.current().with(TRACER, tracer);
    }

    private final HttpClient client;
    private final ObjectMapper mapper;
    private final String apiKey;
    private final String model;

    public ClaudeClient(){
        this.apiKey = System.getenv("ANTHROPIC_API_KEY");

        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalArgumentException("ANTHROPIC_API_KEY is not configured");
        }

        String configuredModel = System.getenv("ANTHROPIC_MODEL");

        this.model = configuredModel == null || configuredModel.isBlank() ? "claude-haiku-5-5" : configuredModel;

        this.client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();

        this.mapper = new ObjectMapper();
    }

    @Override
    public String ask(String prompt) throws Exception {


        JsonNode payload = mapper.createObjectNode()
            .put("model", model)
            .put("max_tokens", 3000)
            .set("messages", mapper.createArrayNode().add(
                mapper.createObjectNode()
                    .put("role", "user")
                    .put("content", prompt)
            ));

        JsonNode result = send(payload, Duration.ofSeconds(60), false);

        if (result.path("stop_reason")
                .asText().equals("max_tokens")) {
            throw new IllegalStateException(
                "Claude response was truncated"
            );
        }

        JsonNode content = result.path("content");

        if (!content.isArray()) {
            throw new IllegalStateException(
                "Invalid Claude API response"
            );
        }

        StringBuilder answer = new StringBuilder();

        for (JsonNode block : content) {
            if ("text".equals(block.path("type").asText())) {
                answer.append(block.path("text").asText());
            }
        }

        if (answer.isEmpty()) {
            throw new IllegalStateException(
                "Claude returned no text"
            );
        }

        

        return answer.toString();
    }


    public JsonNode searchWeb(String prompt) throws Exception {

        // 1. Create request JSON
        ObjectNode payload = mapper.createObjectNode();

        payload.put("model", model);
        payload.put("max_tokens", 5000);

        payload.set("messages",
            mapper.createArrayNode().add(
                mapper.createObjectNode()
                    .put("role", "user")
                    .put("content", prompt)
            )
        );

        // 2. Enable Claude web search
        ObjectNode webSearchTool = mapper.createObjectNode();

        webSearchTool.put("type", "web_search_20250305");
        webSearchTool.put("name", "web_search");
        webSearchTool.put("max_uses", 3);

        payload.set(
            "tools",
            mapper.createArrayNode().add(webSearchTool)
        );

        JsonNode result = send(payload, Duration.ofSeconds(120), true);

        String stopReason = result.path("stop_reason").asText();

        if ("max_tokens".equals(stopReason)) {
            throw new IllegalStateException(
                "Claude web search response was truncated"
            );
        }

        if ("pause_turn".equals(stopReason)) {
            throw new IllegalStateException(
                "Claude web search paused before completion"
            );
        }

        return result;
    }

    @Override
    public void close() {
        client.close();
    }

    private JsonNode send(JsonNode payload, Duration timeout, boolean webSearch) throws Exception {
        Tracer tracer = Context.current().get(TRACER);
        if (tracer == null) {
            return sendRequest(payload, timeout);
        }

        var span = tracer.spanBuilder("chat " + model)
            .setSpanKind(SpanKind.CLIENT)
            .setAttribute("gen_ai.operation.name", "chat")
            .setAttribute("gen_ai.provider.name", "anthropic")
            .setAttribute("gen_ai.request.model", model)
            .setAttribute("grocery.web_search.enabled", webSearch)
            .startSpan();
        try (var scope = span.makeCurrent()) {
            JsonNode result = sendRequest(payload, timeout);
            JsonNode usage = result.path("usage");
            if (usage.path("input_tokens").isIntegralNumber()) {
                span.setAttribute("gen_ai.usage.input_tokens", usage.get("input_tokens").longValue());
            }
            if (usage.path("output_tokens").isIntegralNumber()) {
                span.setAttribute("gen_ai.usage.output_tokens", usage.get("output_tokens").longValue());
            }
            if (webSearch) {
                observeSearchResults(tracer, result.path("content"));
            }
            return result;
        } catch (Exception error) {
            span.setStatus(StatusCode.ERROR);
            span.setAttribute("error.type", error.getClass().getSimpleName());
            throw error;
        } finally {
            span.end();
        }
    }

    private JsonNode sendRequest(JsonNode payload, Duration timeout) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(API_URL))
            .timeout(timeout)
            .header("Content-Type", "application/json")
            .header("x-api-key", apiKey)
            .header("anthropic-version", "2023-06-01")
            .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(payload)))
            .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IllegalStateException("Claude API request failed (HTTP " + response.statusCode() + ")");
        }
        return mapper.readTree(response.body());
    }

    private static void observeSearchResults(Tracer tracer, JsonNode blocks) {
        for (JsonNode block : blocks) {
            if (!"web_search_tool_result".equals(block.path("type").asText())) {
                continue;
            }
            // This marks receipt of a provider result; provider-side timing is unavailable.
            var observation = tracer.spanBuilder("observe web_search result")
                .setAttribute("gen_ai.operation.name", "execute_tool")
                .setAttribute("gen_ai.tool.name", "web_search")
                .startSpan();
            JsonNode content = block.path("content");
            if (content.isArray()) {
                observation.setAttribute("grocery.web_search.result_count", content.size());
            } else if ("web_search_tool_result_error".equals(content.path("type").asText())) {
                observation.setStatus(StatusCode.ERROR);
            }
            observation.end();
        }
    }
}
