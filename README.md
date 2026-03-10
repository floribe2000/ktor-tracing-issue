# Ktor tracing issue repro project

Small repro to demonstrate the ktor otel tracing issue.

## Prerequisites

Prepare some OTEL endpoint, e.g. https://github.com/CtrlSpice/otel-desktop-viewer and set the required environment variables in the [gradle config](./server/build.gradle.kts)

## How to demonstrate

Run the server with **development mode off**.
Development mode will somehow solve this problem and I don't understand why.

1. Run the server through gradle or via IDE: `./gradlew :server:run`
2. Start an opentelemetry collector as configured before
3. Go to http://localhost:8080/test-with-client (or http://localhost:8080/test-with-context)
4. Reload the page a few times (on Windows, the issue is visible after the first reload, on macOS it seems to take more reloads)
5. Inspect the traces in your collector

The collector will show one (or in case of macOS potentially multiple) root spans for the requested route.
One of them will have multiple child spans even though it should have at most one.

See the attached image for an example:
![example.png](example.png)
