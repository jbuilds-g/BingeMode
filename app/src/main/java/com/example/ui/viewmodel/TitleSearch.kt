package com.jbuilds.bingemode.ui.viewmodel

import com.jbuilds.bingemode.data.model.Show

enum class SearchFilter { TV, MOVIE, LIBRARY }

internal fun List<Show>.matchingTitles(query: String): List<Show> {
    val term = query.trim()
    return if (term.isEmpty()) this else filter { it.title.contains(term, ignoreCase = true) }
}

internal fun searchMatches(
    filter: SearchFilter?,
    query: String,
    catalog: List<Show>,
    library: List<Show>
): List<Show> = when (filter) {
    SearchFilter.TV -> catalog.filterNot { it.isMovie() }
    SearchFilter.MOVIE -> catalog.filter { it.isMovie() }
    SearchFilter.LIBRARY -> library.matchingTitles(query)
    null -> catalog
}

internal fun Show.matchesTrackedTitle(other: Show): Boolean {
    if (isMovie() != other.isMovie()) return false
    return if (tmdbId != null && other.tmdbId != null) tmdbId == other.tmdbId
    else title.equals(other.title, ignoreCase = true)
}
