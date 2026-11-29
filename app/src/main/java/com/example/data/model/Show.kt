package com.jbuilds.bingemode.data.model

import androidx.room.Entity
import com.squareup.moshi.JsonClass
import androidx.room.PrimaryKey

@Entity(tableName = "shows")
@JsonClass(generateAdapter = true)
data class Show(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val tmdbId: Int? = null,
    val mediaType: String = "tv",
    val poster: String? = null,
    val status: String? = null,
    val rating: Double = 0.0,
    val seasonData: List<SeasonInfo> = emptyList(),
    val season: Int = 1,
    val episode: Int = 0,
    val updated: Long = System.currentTimeMillis(),
    val releaseDate: String? = null,
    val autoCheckEnabled: Boolean = false,
    val autoCheckDays: String = "",
    val autoCheckTime: String = "20:00",
    val autoCheckType: String = "daily",
    val autoCheckCount: Int = 1,
    val autoCheckLastRun: Long = 0L,
    val watchedEpisodes: String = ""
) {
    fun canTrack(release: String? = releaseDate): Boolean {
        if (mediaType != "movie" && status != "Movie") return true
        if (release == null || !Regex("\\d{4}-\\d{2}-\\d{2}").matches(release)) return false
        val format = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).apply { isLenient = false }
        return try {
            format.parse(release) != null && release > format.format(java.util.Date())
        } catch (_: java.text.ParseException) { false }
    }
}

@JsonClass(generateAdapter = true)
data class SeasonInfo(
    val number: Int,
    val episodes: Int,
    val episodeList: List<EpisodeInfo>? = null,
    val metadataFetched: Boolean = false
)

@JsonClass(generateAdapter = true)
data class EpisodeInfo(
    val number: Int,
    val name: String,
    val overview: String? = null,
    val runtime: Int? = null,
    val stillPath: String? = null
)

@Entity(tableName = "settings")
@JsonClass(generateAdapter = true)
data class Setting(
    @PrimaryKey val key: String,
    val value: String?
)
