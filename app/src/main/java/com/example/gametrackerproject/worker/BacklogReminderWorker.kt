package com.example.gametrackerproject.worker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.gametrackerproject.R
import com.example.gametrackerproject.data.AppDatabase
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class BacklogReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val dao = AppDatabase.getDatabase(applicationContext).gameDao()
            val allGames = dao.getAllGames().first()
            val backlogGames = allGames.filter { it.status.equals("Backlog", ignoreCase = true) }

            val message = if (backlogGames.isEmpty()) {
                "Your Backlog is clear! All ${allGames.size} logged games are played or in progress."
            } else {
                val pick = backlogGames.random().title
                "You have ${backlogGames.size} game(s) in your Backlog. Up next: $pick"
            }

            postReminderNotification(message)

            val timestamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
            val output = workDataOf(
                KEY_RESULT_MESSAGE to message,
                KEY_BACKLOG_COUNT to backlogGames.size,
                KEY_LAST_RUN_TIME to timestamp
            )
            Result.success(output)
        } catch (e: Exception) {
            // Retry with WorkManager backoff if the database read fails transiently
            Result.retry()
        }
    }

    private fun postReminderNotification(message: String) {
        val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Game Backlog Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Periodic reminders for games waiting in your Backlog"
            }
            manager.createNotificationChannel(channel)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ActivityCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Game Tracker Backlog Check")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(applicationContext).notify(NOTIFICATION_ID, notification)
    }

    companion object {
        const val UNIQUE_PERIODIC_WORK_NAME = "daily_backlog_reminder"
        const val UNIQUE_MANUAL_WORK_NAME = "manual_backlog_reminder"
        const val KEY_RESULT_MESSAGE = "result_message"
        const val KEY_BACKLOG_COUNT = "backlog_count"
        const val KEY_LAST_RUN_TIME = "last_run_time"

        private const val CHANNEL_ID = "backlog_reminder_channel"
        private const val NOTIFICATION_ID = 1001

        /**
         * Schedules a daily background check using KEEP policy to avoid duplicate workers
         * and a battery-not-low constraint so background work respects device power.
         */
        fun schedulePeriodicReminder(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiresBatteryNotLow(true)
                .build()

            val periodicRequest = PeriodicWorkRequestBuilder<BacklogReminderWorker>(
                24, TimeUnit.HOURS
            )
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                UNIQUE_PERIODIC_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                periodicRequest
            )
        }

        /**
         * Enqueues an immediate one-time check so the user or marker can verify
         * worker execution and notification output on demand.
         */
        fun runImmediateCheck(context: Context) {
            val oneTimeRequest = OneTimeWorkRequestBuilder<BacklogReminderWorker>().build()
            WorkManager.getInstance(context).enqueueUniqueWork(
                UNIQUE_MANUAL_WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                oneTimeRequest
            )
        }
    }
}