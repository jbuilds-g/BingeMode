package com.jbuilds.bingemode.ui.viewmodel

import com.jbuilds.bingemode.data.model.Show

internal enum class GenreContent(val routeSuffix: String, val titleSuffix: String) {
    MOVIES("movies", "Movies"),
    TV("tv", "TV Series")
}

internal data class GenreSection(
    val name: String,
    val movieGenreId: Int,
    val tvGenreId: Int
) {
    val key: String get() = "${movieGenreId}_${tvGenreId}"
    val previewId: String get() = "genre_$key"

    fun sectionId(content: GenreContent): String = "${previewId}_${content.routeSuffix}"
    fun title(content: GenreContent): String = "$name ${content.titleSuffix}"
}

internal val discoveryGenres = listOf(
    GenreSection("Action", 28, 10759),
    GenreSection("Adventure", 12, 10759),
    GenreSection("Animation", 16, 16),
    GenreSection("Comedy", 35, 35),
    GenreSection("Crime", 80, 80),
    GenreSection("Documentary", 99, 99),
    GenreSection("Drama", 18, 18),
    GenreSection("Family", 10751, 10751),
    GenreSection("Fantasy", 14, 10765),
    GenreSection("Horror", 27, 0),
    GenreSection("Music", 10402, 0),
    GenreSection("Mystery", 9648, 9648),
    GenreSection("Romance", 10749, 0),
    GenreSection("Science Fiction", 878, 10765),
    GenreSection("Thriller", 53, 0),
    GenreSection("War", 10752, 10768),
    GenreSection("Western", 37, 37)
)

internal data class GenreRequest(val genre: GenreSection, val content: GenreContent?)

internal fun genreRequest(sectionId: String): GenreRequest? {
    for (genre in discoveryGenres) {
        if (sectionId == genre.previewId) return GenreRequest(genre, null)
        for (content in GenreContent.entries) {
            if (sectionId == genre.sectionId(content)) return GenreRequest(genre, content)
        }
    }
    return null
}

internal fun discoverySectionTitle(sectionId: String): String = when (sectionId) {
    "coming_soon" -> "Coming Soon"
    "latest_movies" -> "Latest Movies"
    "latest_tv" -> "Latest TV Series"
    "trending_movies" -> "Trending Movies"
    "top_rated_movies" -> "Best Movies of All Time"
    "trending_tv" -> "Trending TV Series"
    "top_rated_tv" -> "Highly Rated Series"
    "popular_tv" -> "Popular Series Right Now"
    else -> genreRequest(sectionId)?.let { request ->
        request.content?.let(request.genre::title) ?: request.genre.name
    } ?: "Discover Feed"
}

internal suspend fun GenreRequest.fetchPage(
    page: Int,
    fetchMovies: suspend (genreId: Int, page: Int) -> List<Show>,
    fetchTv: suspend (movieGenreId: Int, tvGenreId: Int, page: Int) -> List<Show>
): List<Show> = when (content) {
    GenreContent.MOVIES -> fetchMovies(genre.movieGenreId, page)
    GenreContent.TV -> fetchTv(genre.movieGenreId, genre.tvGenreId, page)
    null -> (fetchMovies(genre.movieGenreId, page) +
        fetchTv(genre.movieGenreId, genre.tvGenreId, page)).sortedByDescending { it.rating }
}
