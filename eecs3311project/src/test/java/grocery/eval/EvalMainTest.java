package grocery.eval;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.sun.net.httpserver.HttpServer;
import grocery.agent.SessionFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class EvalMainTest {
    private final ObjectMapper mapper = new ObjectMapper();
    private final SessionFixture fixture = new SessionFixture();

    @Test
    void readsMultipleInputsAndPreservesExactIdsAndOneSession() throws Exception {
        var result = run(request("0é", "budget=40", noSettings()),
            request("001", "Plan oats", noSettings()),
            request("case/3", "show plan", noSettings()));
        assertEquals(0, result.status());
        assertEquals(1, result.sessionsCreated());
        var responses = responses(result);
        assertEquals(List.of("0é", "001", "case/3"),
            responses.stream().map(row -> row.get("id").textValue()).toList());
        assertEquals(1, fixture.requests.size());
        assertEquals(40, fixture.requests.getFirst().budget());
        assertTrue(responses.get(1).get("output").textValue().contains("Rolled Oats"));
        assertEquals(responses.get(1).get("output"), responses.get(2).get("output"));
        assertEquals("", result.diagnostics());
    }

    @Test
    void emptyOtlpSettingsReturnActualOutputWithFalseExportStatus() throws Exception {
        var response = responses(run(request("1", "show plan", noSettings()))).getFirst();
        assertEquals("No plan has been generated.", response.get("output").textValue());
        assertEquals(mapper.getNodeFactory().booleanNode(false), response.get("telemetry_export_ok"));
    }

    @ParameterizedTest
    @ValueSource(ints = {200, 400})
    void exportFlagFollowsCollectorResponseAndAnswerIsPreserved(int httpStatus) throws Exception {
        var deliveries = new AtomicInteger();
        var collector = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        collector.createContext("/v1/traces", exchange -> {
            try (exchange) {
                if (exchange.getRequestBody().readAllBytes().length > 0) {
                    deliveries.incrementAndGet();
                }
                exchange.getResponseHeaders().set("Content-Type", "application/x-protobuf");
                exchange.sendResponseHeaders(httpStatus, -1);
            }
        });
        collector.start();
        try {
            var settings = noSettings()
                .put("OTEL_EXPORTER_OTLP_TRACES_ENDPOINT",
                    "http://127.0.0.1:" + collector.getAddress().getPort() + "/v1/traces")
                .put("OTEL_EXPORTER_OTLP_TRACES_PROTOCOL", "http/protobuf")
                .put("OTEL_EXPORTER_OTLP_TRACES_HEADERS", "Authorization=Bearer local-fixture");
            var result = run(request("1", "show plan", settings));
            assertEquals(0, result.status());
            var response = responses(result).getFirst();
            assertTrue(deliveries.get() >= 1);
            assertEquals("No plan has been generated.", response.get("output").textValue());
            assertEquals(mapper.getNodeFactory().booleanNode(httpStatus == 200),
                response.get("telemetry_export_ok"));
        } finally {
            collector.stop(0);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "{",
        "{\"input\":\"show plan\",\"otlp\":{}}",
        "{\"id\":1,\"input\":\"show plan\",\"otlp\":{}}",
        "{\"id\":\"1\",\"input\":null,\"otlp\":{}}",
        "{\"id\":\"1\",\"input\":\"show plan\",\"otlp\":[]}",
        "{\"id\":\"1\",\"input\":\"show plan\",\"otlp\":{}} {}"
    })
    void rejectsMalformedProtocolWithoutWritingAResponse(String line) {
        var result = run(line);
        assertEquals(1, result.status());
        assertEquals("", result.output());
        assertTrue(result.diagnostics().contains("Grocery evaluation failed"));
        assertTrue(fixture.requests.isEmpty());
    }

    @Test
    void fatalProviderFailureKeepsPriorResponseAndSanitizesDiagnostics() throws Exception {
        var result = run(request("1", "show plan", noSettings()),
            request("2", "fail provider", noSettings()),
            request("3", "Plan oats", noSettings()));
        assertEquals(1, result.status());
        var responses = responses(result);
        assertEquals(1, responses.size());
        assertEquals("1", responses.getFirst().get("id").textValue());
        assertEquals(1, fixture.requests.size());
        assertTrue(result.diagnostics().contains("Grocery evaluation failed (IllegalStateException)"));
        assertFalse(result.diagnostics().contains(SessionFixture.FAILURE_DETAIL));
        assertTrue(result.diagnostics().contains("Stage: answer generation / telemetry; input number: 2."));
        assertTrue(result.diagnostics().contains("Application location: grocery."));
        assertFalse(result.diagnostics().contains("Bearer"));
        assertFalse(result.output().contains(SessionFixture.FAILURE_DETAIL));
    }

    private ObjectNode noSettings() {
        return mapper.createObjectNode();
    }

    private String request(String id, String input, ObjectNode settings) throws Exception {
        var request = mapper.createObjectNode().put("id", id).put("input", input);
        request.set("otlp", settings);
        return mapper.writeValueAsString(request);
    }

    private RunResult run(String... lines) {
        var out = new StringWriter();
        var errors = new ByteArrayOutputStream();
        var sessions = new AtomicInteger();
        try (var diagnostics = new PrintStream(errors, true, StandardCharsets.UTF_8)) {
            int status = EvalMain.run(new BufferedReader(new StringReader(String.join("\n", lines) + "\n")),
                new PrintWriter(out, true), diagnostics, () -> {
                    sessions.incrementAndGet();
                    return fixture.session();
                });
            return new RunResult(status, sessions.get(), out.toString(), errors.toString(StandardCharsets.UTF_8));
        }
    }

    private List<JsonNode> responses(RunResult result) throws Exception {
        var lines = result.output().lines().toList();
        var responses = new java.util.ArrayList<JsonNode>();
        for (String line : lines) {
            responses.add(mapper.readTree(line));
        }
        return responses;
    }

    private record RunResult(int status, int sessionsCreated, String output, String diagnostics) {}
}
