package com.example

import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.request.get
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.opentelemetry.api.OpenTelemetry
import io.opentelemetry.context.Context
import io.opentelemetry.instrumentation.ktor.v3_0.KtorClientTelemetry
import io.opentelemetry.instrumentation.ktor.v3_0.KtorServerTelemetry
import io.opentelemetry.sdk.autoconfigure.AutoConfiguredOpenTelemetrySdk
import io.opentelemetry.semconv.ServiceAttributes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.time.Duration.Companion.milliseconds

fun Application.configureMonitoring() {
    val openTelemetry = getOpenTelemetry()
    val client = HttpClient(CIO) {
        install(KtorClientTelemetry) {
            setOpenTelemetry(openTelemetry)
        }
    }

    install(KtorServerTelemetry) {
        setOpenTelemetry(openTelemetry)
    }
    routing {
        get("/test-plain") {
            log.info("plain call - {}", Context.current())
            call.respondText("Hello World!")
        }

        get("/test-with-context") {
            log.info("context call - {}", Context.current())
            withContext(Dispatchers.IO) {
                val span = openTelemetry.getTracer("test").spanBuilder("test with context").startSpan()
                span.makeCurrent().use {
                    delay(50.milliseconds)
                }
                span.end()
                log.info("context after - {}", Context.current())
            }
            call.respondText("Hello World!")
        }

        get("/test-with-client") {
            log.info("client call - {}", Context.current())
            client.get("https://www.floribe2000.com/")
            log.info("client after - {}", Context.current())
            call.respondText("Hello World!")
        }

        post("/post") {
            val postData = call.receiveText()
            call.respondText("Received: $postData")
        }
    }
}

private fun getOpenTelemetry(): OpenTelemetry {
    return AutoConfiguredOpenTelemetrySdk.builder().addResourceCustomizer { oldResource, _ ->
        oldResource.toBuilder()
            .putAll(oldResource.attributes)
            .put(ServiceAttributes.SERVICE_NAME, "opentelemetry-ktor-sample-server")
            .build()
    }.build().openTelemetrySdk
}
