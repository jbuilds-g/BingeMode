package com.jbuilds.bingemode

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.*
import com.jbuilds.bingemode.data.model.Show
import com.jbuilds.bingemode.data.repository.BingeRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.TimeUnit

/** Release-date monitoring is independent from TV episode automation. */
class MovieReleaseWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result =
        refresh(applicationContext, BingeRepository(applicationContext))

    companion object {
        private const val CHANNEL = "movie_releases"
        private val mutex = Mutex()

        suspend fun refresh(context: Context, repository: BingeRepository, showId: Int? = null): Result = mutex.withLock {
            if (repository.getSetting("tmdb_key").isNullOrBlank()) return@withLock Result.success()
            var retry = false
            val shows = if (showId == null) repository.getAllShowsList() else listOfNotNull(repository.getShowById(showId))
            for (tracked in shows) {
                val tmdbId = tracked.tmdbId ?: continue
                if (!tracked.isMovie()) continue
                try {
                    val fresh = repository.getMovieDetails(tmdbId) ?: continue
                    val current = repository.updateMovieRelease(tracked, fresh) ?: continue
                    val days = current.daysUntilRelease() ?: continue
                    if (current.releaseAlertPending && days <= 0L && notifyRelease(context, current)) {
                        repository.markMovieReleaseNotified(current)
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    android.util.Log.w("MovieReleaseWorker", "Release check failed: ${e.javaClass.simpleName}")
                    retry = true
                }
            }
            if (retry) Result.retry() else Result.success()
        }
    
        private fun notifyRelease(context: Context, show: Show): Boolean {
            if (Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) return false
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (Build.VERSION.SDK_INT >= 26) {
                manager.createNotificationChannel(NotificationChannel(CHANNEL, "Movie releases", NotificationManager.IMPORTANCE_HIGH))
                if (manager.getNotificationChannel(CHANNEL)?.importance == NotificationManager.IMPORTANCE_NONE) return false
            }
            if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return false
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("target_route", "checklist/${show.id}")
            }
            val pendingIntent = PendingIntent.getActivity(context, show.id, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            val notification = NotificationCompat.Builder(context, CHANNEL)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Movie release")
                .setContentText("${show.title} has reached its listed release date.")
                .setStyle(NotificationCompat.BigTextStyle().bigText("${show.title} has reached its listed release date."))
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setOnlyAlertOnce(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .build()
            // A stable tag replaces an existing alert if the worker is interrupted before saving.
            manager.notify("movie_release_${show.id}", show.id, notification)
            return true
        }

        fun schedule(context: Context) {
            val constraints = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
            val periodic = PeriodicWorkRequestBuilder<MovieReleaseWorker>(6, TimeUnit.HOURS)
                .setConstraints(constraints).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "MovieReleaseScanner", ExistingPeriodicWorkPolicy.KEEP, periodic
            )
            val immediate = OneTimeWorkRequestBuilder<MovieReleaseWorker>()
                .setConstraints(constraints).build()
            WorkManager.getInstance(context).enqueueUniqueWork(
                "MovieReleaseStartup", ExistingWorkPolicy.KEEP, immediate
            )
        }
    }
}
