package smk.adzikro.yodavoli.core.data.remote

import io.ktor.client.engine.HttpClientEngineFactory

/**
 * Menyediakan HttpClientEngineFactory sesuai platform.
 * - Android  → OkHttp
 * - iOS      → Darwin
 * - JVM/Desktop → CIO
 * - JS       → Js
 */
expect fun createHttpClientEngine(): HttpClientEngineFactory<*>