val kotlin_version: String by project
val logback_version: String by project

plugins {
    kotlin("jvm")
    id("io.ktor.plugin")
}

application {
    mainClass = "com.example.ApplicationKt"
}

tasks.run {
    environment(
        "OTEL_EXPORTER_OTLP_ENDPOINT" to "http://localhost:4318",
        "OTEL_TRACES_EXPORTER" to "otlp",
        "OTEL_EXPORTER_OTLP_PROTOCOL" to "http/protobuf"
    )
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation("io.ktor:ktor-server-core-jvm")
    implementation("io.ktor:ktor-server-netty")
    implementation("ch.qos.logback:logback-classic:$logback_version")
    implementation("io.ktor:ktor-server-core")
    testImplementation("io.ktor:ktor-server-test-host")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit:$kotlin_version")
    implementation("io.ktor:ktor-client-core")
    implementation("io.ktor:ktor-client-cio")
    implementation("io.opentelemetry:opentelemetry-sdk-extension-autoconfigure:1.60.1")
    implementation("io.opentelemetry.semconv:opentelemetry-semconv:1.40.0")
    implementation("io.opentelemetry:opentelemetry-exporter-otlp:1.60.1")
    implementation("io.opentelemetry:opentelemetry-extension-kotlin:1.60.1")
    implementation("io.opentelemetry.instrumentation:opentelemetry-ktor-3.0:2.25.0-alpha")
}
