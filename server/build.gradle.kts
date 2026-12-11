plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.ktor)
    application
}

group = "smk.adzikro.yodavoli"
version = "1.0.0"
application {
    mainClass = "smk.adzikro.yodavoli.server.ApplicationKt"
}

dependencies {
    api(project(":core"))
    implementation(libs.kotlinx.datetime)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.logback)
    testImplementation(libs.kotlin.testJunit)

    // Ktor Server
    implementation(libs.ktor.server.core)
    implementation(libs.ktor.server.netty)
    implementation(libs.ktor.server.content.negotiation)
    implementation(libs.ktor.serialization.kotlinx.json)
    implementation(libs.ktor.server.auth)
    implementation(libs.ktor.server.auth.jwt)
    implementation(libs.ktor.server.cors)
    implementation(libs.ktor.server.status.pages)
    implementation(libs.ktor.server.call.logging)

    // Exposed ORM
    implementation(libs.exposed.core)
    implementation(libs.exposed.dao)
    implementation(libs.exposed.jdbc)
    implementation(libs.exposed.java.time)

    // Database
    implementation(libs.h2)                // development
    implementation(libs.postgresql)     // production
    implementation(libs.hikari)

    // Auth
    implementation(libs.java.jwt)
    implementation(libs.jbcrypt)

    // Logging
    implementation(libs.logback.classic)
    implementation(libs.slf4j.api)

    // Coroutines & Serialization (biasanya sudah transitif dari core, tapi aman ditambahkan)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.datetime)

    // Test
    testImplementation(libs.junit)
    testImplementation(libs.ktor.serverTestHost)
}
tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    compilerOptions {
        freeCompilerArgs.add("-Xjsr305=strict")
    }
}