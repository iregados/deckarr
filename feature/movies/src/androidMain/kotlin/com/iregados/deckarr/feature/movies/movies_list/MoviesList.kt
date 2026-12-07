package com.iregados.deckarr.feature.movies.movies_list

import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlinedfilled.Arrow_back

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import com.iregados.deckarr.api.radarr.dto.Movie
import com.iregados.deckarr.core.components.MovieCard
import com.iregados.deckarr.feature.movies.movie_detail.navigation.keys.MovieDetailKey

@Composable
fun MoviesList(
    passedMovies: List<Movie>,
    title: String,
    popMainBackStack: () -> Unit,
    navigateMainTo: (NavKey) -> Unit
) {
    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        title
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = { popMainBackStack() }
                    ) {
                        Icon(
                            MaterialSymbols.OutlinedFilled.Arrow_back,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                bottom = WindowInsets.navigationBars.asPaddingValues()
                    .calculateBottomPadding() + 16.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = passedMovies,
                key = { movie -> movie.tmdbId }
            ) { movie ->
                MovieCard(
                    modifier = Modifier
                        .height(120.dp)
                        .fillMaxWidth(),
                    movie = movie,
                    onClick = {
                        navigateMainTo(
                            MovieDetailKey(
                                movie.tmdbId
                            )
                        )
                    }
                )
            }
        }
    }
}