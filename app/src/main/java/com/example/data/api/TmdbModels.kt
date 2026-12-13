package com.jbuilds.bingemode.data.api

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class TmdbSearchResponse(
    val results: List<TmdbSearchShow>
)

@JsonClass(generateAdapter = true)
data class TmdbSearchMultiResponse(
    val results: List<TmdbSearchMultiResult>
)

@JsonClass(generateAdapter = true)
data class TmdbSearchMultiResult(
    val id: Int,
    @Json(name = "media_type") val mediaType: String?,
    val name: String? = null,
    val title: String? = null,
    @Json(name = "poster_path") val posterPath: String? = null,
    @Json(name = "first_air_date") val firstAirDate: String? = null,
    @Json(name = "release_date") val releaseDate: String? = null,
    @Json(name = "vote_average") val voteAverage: Double? = null
)

@JsonClass(generateAdapter = true)
data class TmdbSearchShow(
    val id: Int,
    val name: String,
    @Json(name = "poster_path") val posterPath: String?,
    @Json(name = "first_air_date") val firstAirDate: String?
)

@JsonClass(generateAdapter = true)
data class TmdbGenre(
    val id: Int,
    val name: String
)

@JsonClass(generateAdapter = true)
data class TmdbTvDetails(
    val id: Int,
    val name: String,
    @Json(name = "poster_path") val posterPath: String?,
    val status: String?,
    @Json(name = "vote_average") val voteAverage: Double?,
    val seasons: List<TmdbSeason>?,
    @Json(name = "first_air_date") val firstAirDate: String? = null,
    val overview: String? = null,
    val genres: List<TmdbGenre>? = null
)

@JsonClass(generateAdapter = true)
data class TmdbSeason(
    @Json(name = "season_number") val seasonNumber: Int,
    @Json(name = "episode_count") val episodeCount: Int
)

@JsonClass(generateAdapter = true)
data class TmdbSeasonDetailsResponse(
    val episodes: List<TmdbEpisode>
)

@JsonClass(generateAdapter = true)
data class TmdbEpisode(
    @Json(name = "episode_number") val episodeNumber: Int,
    val name: String,
    val overview: String?,
    @Json(name = "runtime") val runtime: Int? = null,
    @Json(name = "still_path") val stillPath: String? = null
)

@JsonClass(generateAdapter = true)
data class TmdbTrendingTvResponse(
    val results: List<TmdbTrendingTvShow>
)

@JsonClass(generateAdapter = true)
data class TmdbTrendingTvShow(
    val id: Int,
    val name: String,
    @Json(name = "poster_path") val posterPath: String?,
    @Json(name = "vote_average") val voteAverage: Double?,
    val overview: String?
)

@JsonClass(generateAdapter = true)
data class TmdbTrendingMovieResponse(
    val results: List<TmdbTrendingMovie>
)

@JsonClass(generateAdapter = true)
data class TmdbTrendingMovie(
    val id: Int,
    val title: String,
    @Json(name = "poster_path") val posterPath: String?,
    @Json(name = "vote_average") val voteAverage: Double?,
    val overview: String?,
    @Json(name = "release_date") val releaseDate: String? = null
)

@JsonClass(generateAdapter = true)
data class TmdbMovieDetails(
    val id: Int,
    val title: String,
    @Json(name = "poster_path") val posterPath: String?,
    val overview: String?,
    val runtime: Int?,
    @Json(name = "vote_average") val voteAverage: Double?,
    @Json(name = "release_date") val releaseDate: String? = null,
    val genres: List<TmdbGenre>? = null,
    @Json(name = "release_dates") val releaseDates: TmdbReleaseDates? = null
)

@JsonClass(generateAdapter = true)
data class TmdbReleaseDates(val results: List<TmdbCountryReleaseDates> = emptyList())

@JsonClass(generateAdapter = true)
data class TmdbCountryReleaseDates(
    @Json(name = "iso_3166_1") val country: String,
    @Json(name = "release_dates") val dates: List<TmdbReleaseDate> = emptyList()
)

@JsonClass(generateAdapter = true)
data class TmdbReleaseDate(
    @Json(name = "release_date") val date: String?,
    val type: Int
)

/** Prefer general theatrical, then limited theatrical, then home releases.
 * Do not substitute a festival premiere or another country's date.
 */
fun TmdbMovieDetails.regionalReleaseDate(country: String): String? {
    val dates = releaseDates?.results.orEmpty()
        .filter { it.country.equals(country, ignoreCase = true) }
        .flatMap { it.dates }
    for (types in listOf(setOf(3), setOf(2), setOf(4, 5, 6))) {
        val earliest = dates.asSequence()
            .filter { it.type in types }
            .mapNotNull { it.date?.substringBefore('T') }
            .filter { date ->
                if (!Regex("\\d{4}-\\d{2}-\\d{2}").matches(date)) false
                else try {
                    java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
                        .apply { isLenient = false }.parse(date) != null
                } catch (_: java.text.ParseException) { false }
            }
            .minOrNull()
        if (earliest != null) return earliest
    }
    return null
}

@JsonClass(generateAdapter = true)
data class TmdbKeywordSearchResponse(
    val results: List<TmdbKeyword>
)

@JsonClass(generateAdapter = true)
data class TmdbKeyword(
    val id: Int,
    val name: String
)

@JsonClass(generateAdapter = true)
data class TmdbDiscoverResponse(
    val results: List<TmdbDiscoverItem>
)

@JsonClass(generateAdapter = true)
data class TmdbDiscoverItem(
    val id: Int,
    val title: String? = null,
    val name: String? = null,
    @Json(name = "poster_path") val posterPath: String? = null,
    @Json(name = "vote_average") val voteAverage: Double? = null,
    @Json(name = "release_date") val releaseDate: String? = null,
    @Json(name = "first_air_date") val firstAirDate: String? = null
)

@JsonClass(generateAdapter = true)
data class TmdbImagesResponse(
    val posters: List<TmdbImageItem> = emptyList(),
    val backdrops: List<TmdbImageItem> = emptyList(),
    val logos: List<TmdbImageItem> = emptyList(),
    val stills: List<TmdbImageItem> = emptyList()
)

data class ArtworkGallery(
    val posters: List<String> = emptyList(),
    val backdrops: List<String> = emptyList(),
    val logos: List<String> = emptyList(),
    val stills: List<String> = emptyList()
)

@JsonClass(generateAdapter = true)
data class TmdbImageItem(
    @Json(name = "file_path") val filePath: String,
    @Json(name = "iso_639_1") val language: String? = null,
    val width: Int? = null,
    val height: Int? = null
)
