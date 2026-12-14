package com.jbuilds.bingemode.ui.viewmodel

import com.jbuilds.bingemode.data.model.Show
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TitleSearchTest {
    private val series = Show(title = "North", tmdbId = 20)
    private val movie = Show(title = "North", mediaType = "movie", tmdbId = 20)
    private val manual = Show(title = "North by Night", id = 1)
    private val legacyMovie = Show(title = "Northern Lights", status = "Movie")
    private val catalog = listOf(movie, series, legacyMovie)
    private val library = listOf(manual, movie, Show(title = "South"))

    @Test
    fun mediaFiltersKeepCatalogOrderAndSupportLegacyMovies() {
        assertEquals(listOf(series), searchMatches(SearchFilter.TV, "North", catalog, library))
        assertEquals(listOf(movie, legacyMovie), searchMatches(SearchFilter.MOVIE, "North", catalog, library))
        assertEquals(catalog, searchMatches(null, "North", catalog, library))
    }

    @Test
    fun libraryUsesLocalTitlesIncludingManualEntries() {
        assertEquals(listOf(manual, movie), searchMatches(SearchFilter.LIBRARY, " nOrTh ", catalog, library))
        assertEquals(listOf(manual), searchMatches(SearchFilter.LIBRARY, "night", emptyList(), library))
        assertTrue(searchMatches(SearchFilter.LIBRARY, "lights", catalog, library).isEmpty())
    }

    @Test
    fun localQueryCanBeClearedAndCombinedWithLibraryCategories() {
        assertEquals(library, library.matchingTitles("  "))
        val matches = library.matchingTitles("north")
        assertEquals(listOf(movie), matches.filter { it.isMovie() })
        assertEquals(listOf(manual), matches.filterNot { it.isMovie() })
    }

    @Test
    fun trackingRespectsMediaTypeAndDistinctCatalogIds() {
        assertFalse(series.matchesTrackedTitle(movie))
        assertFalse(series.matchesTrackedTitle(series.copy(tmdbId = 40)))
        assertTrue(series.matchesTrackedTitle(series.copy(title = "Localized title")))
        assertTrue(manual.matchesTrackedTitle(Show(title = "north BY night", tmdbId = 30)))
    }
}
