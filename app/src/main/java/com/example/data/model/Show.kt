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
    val watchedEpisodes: String = "",
    @androidx.room.ColumnInfo(defaultValue = "0") val releaseAlertPending: Boolean = false
) {
    fun isMovie(): Boolean = mediaType == "movie" || status == "Movie"

    fun daysUntilRelease(release: String? = releaseDate): Long? {
        if (release == null || !Regex("\\d{4}-\\d{2}-\\d{2}").matches(release)) return null
        val localFormat = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
        val today = localFormat.format(java.util.Date())
        val format = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).apply {
            isLenient = false
            timeZone = java.util.TimeZone.getTimeZone("UTC")
        }
        return try {
            val target = format.parse(release) ?: return null
            val current = format.parse(today) ?: return null
            (target.time - current.time) / 86400000L
        } catch (_: java.text.ParseException) { null }
    }

    fun canTrack(release: String? = releaseDate): Boolean =
        !isMovie() || (daysUntilRelease(release) ?: 0L) > 0L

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
