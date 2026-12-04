package grocery.eval;

import java.time.Duration;
import java.util.Collection;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.TimeUnit;

import com.fasterxml.jackson.databind.JsonNode;
import grocery.agent.ClaudeClient;
import grocery.agent.GrocerySession;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.StatusCode;
import io.opentelemetry.exporter.otlp.http.trace.OtlpHttpSpanExporter;
import io.opentelemetry.sdk.common.CompletableResultCode;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import io.opentelemetry.sdk.trace.data.SpanData;
import io.opentelemetry.sdk.trace.export.BatchSpanProcessor;
import io.opentelemetry.sdk.trace.export.SpanExporter;

/** Owns the authenticated exporter for a single runner Input. */
final class EvalTrace implements AutoCloseable {
    private static final String AUTHORIZATION = "Authorization=";
    private final CheckedExporter exporter;
    private final SdkTracerProvider provider;

    private EvalTrace(CheckedExporter exporter) {
        this.exporter = exporter;
        provider = exporter == null ? null : SdkTracerProvider.builder()
            .addSpanProcessor(BatchSpanProcessor.builder(exporter)
                .setExporterTimeout(Duration.ofSeconds(3))
                .build())
            .build();
    }

    static EvalTrace fromSettings(JsonNode settings) {
        String endpoint = settings.path("OTEL_EXPORTER_OTLP_TRACES_ENDPOINT").asText();
        String protocol = settings.path("OTEL_EXPORTER_OTLP_TRACES_PROTOCOL").asText();
        String headers = settings.path("OTEL_EXPORTER_OTLP_TRACES_HEADERS").asText();
        if (protocol.equals("http/protobuf") && headers.startsWith(AUTHORIZATION + "Bearer ")) {
            try {
                return new EvalTrace(new CheckedExporter(OtlpHttpSpanExporter.builder()
                    .setEndpoint(endpoint)
                    .addHeader("Authorization", headers.substring(AUTHORIZATION.length()))
                    .setTimeout(Duration.ofSeconds(3))
                    .build()));
            } catch (RuntimeException error) {
                System.err.println("Trace exporter could not be initialized.");
            }
        }
        return new EvalTrace(null);
    }

    String answer(GrocerySession session, String input) throws Exception {
        if (provider == null) {
            return session.answer(input);
        }
        var tracer = provider.get("grocery.kuma");
        Span span = tracer.spanBuilder("grocery.input").startSpan();
        try (var scope = span.makeCurrent();
             var observations = ClaudeClient.observeWith(tracer).makeCurrent()) {
            return session.answer(input);
        } catch (Exception error) {
            span.setStatus(StatusCode.ERROR);
            throw error;
        } finally {
            span.end();
        }
    }

    boolean delivered() {
        return provider != null
            && provider.forceFlush().join(4, TimeUnit.SECONDS).isSuccess()
            && !exporter.exports.isEmpty()
            && CompletableResultCode.ofAll(exporter.exports).join(4, TimeUnit.SECONDS).isSuccess();
    }

    @Override
    public void close() {
        if (provider != null) {
            provider.shutdown().join(4, TimeUnit.SECONDS);
        }
    }

    private static final class CheckedExporter implements SpanExporter {
        private final SpanExporter delegate;
        private final Queue<CompletableResultCode> exports = new ConcurrentLinkedQueue<>();

        CheckedExporter(SpanExporter delegate) {
            this.delegate = delegate;
        }

        @Override
        public CompletableResultCode export(Collection<SpanData> spans) {
            CompletableResultCode result = delegate.export(spans);
            exports.add(result);
            return result;
        }

        @Override
        public CompletableResultCode flush() {
            return delegate.flush();
        }

        @Override
        public CompletableResultCode shutdown() {
            return delegate.shutdown();
        }
    }
}
