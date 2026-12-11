package com.example.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.data.WellnessRepository
import com.example.data.local.VitalPetDatabase
import com.example.data.local.WatchPreferencesRepository
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

class WellnessReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val prefs = WatchPreferencesRepository(applicationContext).preferences.first()
        if (!prefs.notificationsEnabled) {
            return Result.success()
        }

        val dao = VitalPetDatabase.getInstance(applicationContext).vitalPetDao()
        val repository = WellnessRepository(dao)
        val pet = repository.getPetStateSnapshot()

        NotificationHelper.postWatchBridgedWellnessNotification(
            context = applicationContext,
            pet = pet,
            includeWatchActions = prefs.bridgedWatchActionsEnabled
        )
        return Result.success()
    }

    companion object {
        private const val UNIQUE_WORK_NAME = "vitalpet_periodic_wellness_reminder"

        fun schedule(context: Context, intervalHours: Int, enabled: Boolean) {
            val workManager = WorkManager.getInstance(context)
            if (!enabled) {
                workManager.cancelUniqueWork(UNIQUE_WORK_NAME)
                return
            }

            val hours = intervalHours.coerceIn(1, 6).toLong()
            val request = PeriodicWorkRequestBuilder<WellnessReminderWorker>(
                hours,
                TimeUnit.HOURS
            ).build()

            workManager.enqueueUniquePeriodicWork(
                UNIQUE_WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
        }
    }
}
