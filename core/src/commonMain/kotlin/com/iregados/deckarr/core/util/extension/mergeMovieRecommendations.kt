package com.iregados.deckarr.core.util.extension

import com.iregados.deckarr.api.radarr.dto.Movie
import com.iregados.deckarr.api.tmdb.dto.TmdbMovie

fun List<List<TmdbMovie>>.mergeMovieRecommendations(
    existingTmdbIds: Set<Long>,
    limit: Int = 20,
): List<Movie> = flatten()
    .filter { it.id !in existingTmdbIds }
    .groupBy { it.id }
    .values
    .sortedWith(
        compareByDescending<List<TmdbMovie>> { it.size }
            .thenByDescending { it.first().voteAverage }
    )
    .take(limit)
    .map { it.first().toRadarrMovie() }
