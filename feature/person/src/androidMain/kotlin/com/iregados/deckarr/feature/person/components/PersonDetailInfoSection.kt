package com.iregados.deckarr.feature.person.components

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.iregados.deckarr.api.tmdb.dto.TmdbPerson
import com.iregados.deckarr.core.components.DeckarrButton
import com.iregados.deckarr.core.components.DeckarrButtonStyle
import com.iregados.deckarr.core.util.extension.toFormattedLocalDate
import deckarr.feature.person.generated.resources.Res
import deckarr.feature.person.generated.resources.imdb_mono
import org.jetbrains.compose.resources.vectorResource

@Composable
fun PersonDetailInfoSection(
    person: TmdbPerson,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var isBiographyExpanded by remember(person.id) { mutableStateOf(false) }
    var canExpandBiography by remember(person.id) { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (!person.imdbId.isNullOrBlank()) {
            DeckarrButton(
                modifier = Modifier
                    .width(80.dp)
                    .height(48.dp),
                style = DeckarrButtonStyle.Tonal,
                onClick = {
                    Intent(
                        Intent.ACTION_VIEW,
                        "https://www.imdb.com/name/${person.imdbId}".toUri(),
                    ).apply {
                        context.startActivity(this)
                    }
                },
            ) {
                Icon(
                    imageVector = vectorResource(Res.drawable.imdb_mono),
                    contentDescription = "IMDb",
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Born",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = person.birthday.toFormattedLocalDate(),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            if (!person.deathday.isNullOrBlank()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Died",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = person.deathday.toFormattedLocalDate(),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }

        person.placeOfBirth
            ?.takeIf { it.isNotBlank() }
            ?.let { placeOfBirth ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Place of birth",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = placeOfBirth,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = "Biography",
                style = MaterialTheme.typography.titleMedium,
            )

            val biography = person.biography?.trim().orEmpty()
            if (biography.isBlank()) {
                Text(
                    text = "No biography available",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Text(
                    text = biography,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = if (isBiographyExpanded) Int.MAX_VALUE else 5,
                    overflow = TextOverflow.Ellipsis,
                    onTextLayout = { result ->
                        if (!isBiographyExpanded) {
                            canExpandBiography = result.hasVisualOverflow
                        }
                    },
                )
                if (canExpandBiography || isBiographyExpanded) {
                    DeckarrButton(
                        style = DeckarrButtonStyle.Text,
                        onClick = { isBiographyExpanded = !isBiographyExpanded },
                    ) {
                        Text(if (isBiographyExpanded) "Show less" else "Show more")
                    }
                }
            }
        }
    }
}
