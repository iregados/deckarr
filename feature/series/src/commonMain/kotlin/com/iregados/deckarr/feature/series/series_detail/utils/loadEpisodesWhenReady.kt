package com.iregados.deckarr.feature.series.series_detail.utils

import com.iregados.deckarr.api.common.ApiResult
import com.iregados.deckarr.api.sonarr.dto.Episode
import com.iregados.deckarr.core.domain.SonarrRepository
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

private const val EPISODES_LOAD_ATTEMPTS = 5
private val EPISODES_LOAD_RETRY_DELAY = 500.milliseconds

internal suspend fun SonarrRepository.loadEpisodesWhenReady(
    sonarrId: Long
): ApiResult<List<Episode>> {
    var result = getEpisodesBySonarrId(sonarrId)
    var attempt = 1
    while (result is ApiResult.Success && result.data.isEmpty()) {
        if (attempt >= EPISODES_LOAD_ATTEMPTS) break
        delay(EPISODES_LOAD_RETRY_DELAY)
        result = getEpisodesBySonarrId(sonarrId)
        attempt++
    }
    return result
}
