package com.iregados.deckarr.core.di

import org.koin.core.qualifier.named

object KoinQualifiers {
    val AppScope = named("AppScope")
    val RadarrApiProvider = named("RadarrApiProvider")
    val SonarrApiProvider = named("SonarrApiProvider")
    val BazarrApiProvider = named("BazarrApiProvider")
    val TorrentClientProvider = named("TorrentClientProvider")
}
