package com.jbuilds.bingemode.ui.viewmodel

import com.jbuilds.bingemode.data.model.Show
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class DiscoverySectionsTest {
    @Test
    fun everyGenreHasSeparateMovieAndTvRoutesAndTitles() {
        for (genre in discoveryGenres) {
            val movies = genre.sectionId(GenreContent.MOVIES)
            val tv = genre.sectionId(GenreContent.TV)
            assertNotEquals(movies, tv)
            assertEquals(GenreRequest(genre, GenreContent.MOVIES), genreRequest(movies))
            assertEquals(GenreRequest(genre, GenreContent.TV), genreRequest(tv))
            assertEquals("${genre.name} Movies", discoverySectionTitle(movies))
            assertEquals("${genre.name} TV Series", discoverySectionTitle(tv))
            assertEquals(GenreRequest(genre, null), genreRequest(genre.previewId))
        }
        val routes = discoveryGenres.flatMap { genre ->
            GenreContent.entries.map { genre.sectionId(it) }
        }
        assertEquals(routes.size, routes.toSet().size)
    }

    @Test
    fun viewAllFetchesOnlyTheRequestedMediaTypeOnEveryPage() = runBlocking {
        for (genre in discoveryGenres) {
            for (page in listOf(1, 2, 5)) {
                val movieResult = Show(title = "Movie", mediaType = "movie")
                val tvResult = Show(title = "Series", mediaType = "tv")
                val movies = genreRequest(genre.sectionId(GenreContent.MOVIES))!!.fetchPage(
                    page,
                    fetchMovies = { genreId, requestedPage ->
                        assertEquals(genre.movieGenreId, genreId)
                        assertEquals(page, requestedPage)
                        listOf(movieResult)
                    },
                    fetchTv = { _, _, _ -> error("Movie View All must not request TV") }
                )
                val tv = genreRequest(genre.sectionId(GenreContent.TV))!!.fetchPage(
                    page,
                    fetchMovies = { _, _ -> error("TV View All must not request movies") },
                    fetchTv = { movieId, tvId, requestedPage ->
                        assertEquals(genre.movieGenreId, movieId)
                        assertEquals(genre.tvGenreId, tvId)
                        assertEquals(page, requestedPage)
                        listOf(tvResult)
                    }
                )
                assertEquals(listOf(movieResult), movies)
                assertEquals(listOf(tvResult), tv)
            }
        }
    }

    @Test
    fun keywordBasedTvGenresPreserveTheOriginalMovieGenreId() {
        for (movieGenreId in listOf(27, 10402, 10749, 53)) {
            val request = genreRequest("genre_${movieGenreId}_0_tv")
            assertNotNull(request)
            assertEquals(movieGenreId, request?.genre?.movieGenreId)
            assertEquals(0, request?.genre?.tvGenreId)
            assertEquals(GenreContent.TV, request?.content)
        }
    }

    @Test
    fun latestSectionsHaveDistinctTitlesAndInvalidGenreRoutesAreRejected() {
        assertEquals("Latest Movies", discoverySectionTitle("latest_movies"))
        assertEquals("Latest TV Series", discoverySectionTitle("latest_tv"))
        assertNull(genreRequest("genre_28_10759_other"))
        assertNull(genreRequest("genre_28_10759_movies_extra"))
        assertNull(genreRequest("genre_999_999_tv"))
    }
}
