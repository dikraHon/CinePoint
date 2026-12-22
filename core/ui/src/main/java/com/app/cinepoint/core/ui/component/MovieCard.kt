package com.app.cinepoint.core.ui.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.app.cinepoint.core.model.Movie
import com.app.cinepoint.core.model.Rating
import com.app.cinepoint.core.ui.R
import com.app.cinepoint.core.ui.theme.CinePointGlass
import com.app.cinepoint.core.ui.theme.CinePointTheme
import com.app.cinepoint.core.ui.theme.LocalHazeState
import com.app.cinepoint.core.ui.theme.glassCardStyle
import com.app.cinepoint.core.ui.theme.safeHazeSource
import com.app.cinepoint.core.ui.util.formatRating
import dev.chrisbanes.haze.rememberHazeState

@Composable
fun MovieCard(
    movie: Movie,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = movie.displayName
    val posterPlaceholder = painterResource(R.drawable.poster_placeholder)
    val posterError = painterResource(R.drawable.photo_upload_error_image)
    val cardShape = remember { RoundedCornerShape(18.dp) }
    val posterShape = remember { RoundedCornerShape(12.dp) }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        label = "MovieCardPressScale",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .scale(scale)
            .glassCardStyle(
                shape = cardShape,
                isPressed = isPressed,
                interactionSource = interactionSource,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(width = 84.dp, height = 126.dp)
                    .clip(posterShape)
                    .border(
                        width = 1.dp,
                        brush = CinePointGlass.posterBorder,
                        shape = posterShape,
                    ),
            ) {
                AsyncImage(
                    model = movie.displayPosterUrl.ifBlank { null },
                    contentDescription = title,
                    placeholder = posterPlaceholder,
                    error = posterError,
                    fallback = posterPlaceholder,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (movie.year > 0) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(R.drawable.ic_calendar),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = movie.year.toString(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (movie.rating.kp > 0.0) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(
                            R.string.rating_format,
                            formatRating(movie.rating.kp),
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun MovieCardPreview() {
    CinePointTheme {
        val hazeState = rememberHazeState()
        CompositionLocalProvider(LocalHazeState provides hazeState) {
            Box {
                AppBackground(
                    modifier = Modifier
                        .matchParentSize()
                        .safeHazeSource(state = hazeState, zIndex = 0f),
                )
                MovieCard(
                    movie = Movie(
                        id = 1143242,
                        name = "Джентльмены",
                        alternativeName = "The Gentlemen",
                        year = 2019,
                        rating = Rating(kp = 8.7),
                    ),
                    onClick = {},
                    modifier = Modifier.padding(16.dp),
                )
            }
        }
    }
}
