package com.jbuilds.bingemode.data.database

import androidx.room.*
import com.jbuilds.bingemode.data.model.Show
import com.jbuilds.bingemode.data.model.Setting
import kotlinx.coroutines.flow.Flow

@Dao
interface ShowDao {
    @Query("SELECT * FROM shows ORDER BY id ASC")
    fun getAllShowsFlow(): Flow<List<Show>>

    @Query("SELECT * FROM shows ORDER BY id ASC")
    suspend fun getAllShows(): List<Show>

    @Query("SELECT * FROM shows WHERE id = :id")
    suspend fun getShowById(id: Int): Show?

    @Query("SELECT * FROM shows WHERE id = :id")
    fun getShowFlowById(id: Int): Flow<Show?>

    @Query("UPDATE shows SET title = :title, poster = COALESCE(:poster, poster), status = 'Movie', mediaType = 'movie', rating = CASE WHEN rating = 0 THEN :rating ELSE rating END, releaseDate = :releaseDate, releaseAlertPending = CASE WHEN :armAlert THEN 1 ELSE releaseAlertPending END WHERE id = :id AND tmdbId = :tmdbId AND (mediaType = 'movie' OR status = 'Movie')")
    suspend fun updateMovieRelease(id: Int, tmdbId: Int, title: String, poster: String?, rating: Double, releaseDate: String?, armAlert: Boolean): Int

    @Query("UPDATE shows SET releaseAlertPending = 0 WHERE id = :id AND tmdbId = :tmdbId AND releaseDate = :releaseDate AND releaseAlertPending = 1")
    suspend fun markMovieReleaseNotified(id: Int, tmdbId: Int, releaseDate: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShow(show: Show): Long

    @Delete
    suspend fun deleteShow(show: Show)

    @Query("DELETE FROM shows")
    suspend fun deleteAllShows()

    @Query("DELETE FROM shows WHERE id = :id")
    suspend fun deleteShowById(id: Int)
}

@Dao
interface SettingDao {
    @Query("SELECT * FROM settings WHERE `key` = :key")
    suspend fun getSettingValue(key: String): Setting?

    @Query("SELECT * FROM settings WHERE `key` = :key")
    fun getSettingValueFlow(key: String): Flow<Setting?>

    @Query("SELECT * FROM settings")
    suspend fun getAllSettings(): List<Setting>

    @Query("DELETE FROM settings WHERE `key` = :key")
    suspend fun deleteSetting(key: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSetting(setting: Setting)
}
