package com.app.cinepoint.core.data.mapper

import com.app.cinepoint.core.network.model.ImageDto
import com.app.cinepoint.core.network.model.MovieCollectionDto
import com.app.cinepoint.core.network.model.MovieCollectionResponseDto
import com.app.cinepoint.core.network.model.MovieDto
import com.app.cinepoint.core.network.model.MovieResponseDto
import com.app.cinepoint.core.network.model.NamedItemDto
import com.app.cinepoint.core.network.model.RatingDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MovieMapperTest {

    @Test
    fun `movie dto maps nested poster backdrop and filters blank genres`() {
        val dto = MovieDto(
            id = 42L,
            name = null,
            alternativeName = "Alt Name",
            enName = "En Name",
            year = 2024,
            description = null,
            shortDescription = "Short",
            movieLength = 120,
            rating = RatingDto(kp = 8.4, imdb = null),
            poster = ImageDto(
                url = "https://example.com/poster.jpg",
                previewUrl = "https://example.com/preview.jpg",
            ),
            backdrop = ImageDto(url = "https://example.com/backdrop.jpg"),
            genres = listOf(NamedItemDto("драма"), NamedItemDto("  "), NamedItemDto(null)),
            countries = listOf(NamedItemDto("США")),
        )

        val movie = dto.toDomain()

        assertEquals(42L, movie.id)
        assertEquals("", movie.name)
        assertEquals("Alt Name", movie.displayName)
        assertEquals("https://example.com/poster.jpg", movie.posterUrl)
        assertEquals("https://example.com/preview.jpg", movie.posterPreviewUrl)
        assertEquals("https://example.com/backdrop.jpg", movie.backdropUrl)
        assertEquals("Short", movie.displayDescription)
        assertEquals(8.4, movie.rating.kp, 0.001)
        assertEquals(0.0, movie.rating.imdb, 0.001)
        assertEquals(listOf("драма"), movie.genres.map { it.name })
        assertEquals(listOf("США"), movie.countries.map { it.name })
    }

    @Test
    fun `movie cursor response maps next prev and hasNext`() {
        val response = MovieResponseDto(
            docs = listOf(MovieDto(id = 1L, name = "Movie 1")),
            limit = 10,
            next = "cursor_2",
            prev = null,
            hasNext = true,
            hasPrev = false,
            total = null,
        )

        val page = response.toDomain()

        assertEquals(1, page.movies.size)
        assertEquals(10, page.limit)
        assertEquals("cursor_2", page.nextCursor)
        assertTrue(page.hasNext)
        assertFalse(page.hasPrev)
    }

    @Test
    fun `collection cursor response preserves actual cursor instead of pages`() {
        val response = MovieCollectionResponseDto(
            docs = listOf(
                MovieCollectionDto(
                    name = "Top 250",
                    slug = "top250",
                    cover = ImageDto(url = "https://example.com/cover.jpg"),
                ),
            ),
            limit = 10,
            next = "next_cursor_token",
            hasNext = true,
        )

        val page = response.toDomain()

        assertEquals("next_cursor_token", page.nextCursor)
        assertTrue(page.hasNext)
        assertEquals("https://example.com/cover.jpg", page.collections.first().coverUrl)
    }
}
