# Grocery agent local preflight

Use JDK 25, Maven, and Docker. From the repository root:

```bash
mvn -f eecs3311project/pom.xml clean package
cp eecs3311project/target/Agent.jar course-demo/my-agent.jar
cd course-demo
mkdir -p results
docker build -t java-agent-eval:course .
```

If your build network uses a trusted TLS proxy, pass the host's CA bundle as a
build secret. For example, on Debian or Ubuntu:

```bash
docker build --secret id=pip_ca,src=/etc/ssl/certs/ca-certificates.crt \
  -t java-agent-eval:course .
```

Export `ANTHROPIC_API_KEY` privately in your shell. Optionally export
`ANTHROPIC_MODEL` for a model that supports Anthropic web search.
Run from `course-demo/`:

```bash
export PREFLIGHT_INPUTS='["budget=40","Plan a grocery list for oatmeal with bananas for two people.","show plan","show alternatives"]'
docker run --rm \
  -e ANTHROPIC_API_KEY -e ANTHROPIC_MODEL -e PREFLIGHT_INPUTS \
  --mount "type=bind,source=$PWD/results,target=/results" \
  java-agent-eval:course python preflight.py
```

The local preflight skips hosted KUMA generation and judging. Live Anthropic
calls may incur provider charges. The calculator mock and exact calculator
answers do not apply. Verify that the generated plan uses the new budget and
that the views return the plan and cached listings from the same process.
Preflight execution PASS confirms responses were accepted by the runner.
Inspect saved outputs and capture notes for plan quality and evidence coverage.

To assess the 120-second per-Input limit, repeat separate preflights with a short
request, a typical list and a request for ten distinct items. Keep each Input
list small and compare successful outputs and timeout errors. Measure each
`JavaSession.ask()` around the Input write and response read in a local timing
harness if per-Input durations are needed. Use the model and network conditions
intended for evaluation.
