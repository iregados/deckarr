package com.iregados.deckarr.api.bazarr.dto

import io.ktor.http.URLProtocol

data class BazarrApiConfig(
    val protocol: URLProtocol,
    val host: String,
    val apiKey: String,
)
