package smk.adzikro.yodavoli.core.data.remote

import io.ktor.client.engine.HttpClientEngineFactory
import io.ktor.client.engine.cio.CIO

actual fun createHttpClientEngine(): HttpClientEngineFactory<*> = CIO