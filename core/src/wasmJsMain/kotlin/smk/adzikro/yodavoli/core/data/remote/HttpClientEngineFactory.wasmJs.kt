package smk.adzikro.yodavoli.core.data.remote

import io.ktor.client.engine.HttpClientEngineFactory
import io.ktor.client.engine.js.Js

actual fun createHttpClientEngine(): HttpClientEngineFactory<*> = Js