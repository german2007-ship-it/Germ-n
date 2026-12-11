package com.example.notifications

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
import com.example.MainActivity
import com.example.R
import com.example.data.local.PetStateEntity

object NotificationHelper {

    const val CHANNEL_WELLNESS_ID = "vitalpet_wellness_alerts"
    const val CHANNEL_CARE_ID = "vitalpet_pet_care"
    const val NOTIFICATION_ID_WELLNESS = 4101
    const val NOTIFICATION_ID_WATCH_CONFIRM = 4102

    const val ACTION_DRINK_WATER = "com.example.ACTION_DRINK_WATER"
    const val ACTION_QUICK_BREATHE = "com.example.ACTION_QUICK_BREATHE"
    const val ACTION_CHECKIN_GOOD = "com.example.ACTION_CHECKIN_GOOD"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java)
            val wellnessChannel = NotificationChannel(
                CHANNEL_WELLNESS_ID,
                context.getString(R.string.notif_channel_wellness_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notif_channel_wellness_desc)
                enableVibration(true)
            }

            val careChannel = NotificationChannel(
                CHANNEL_CARE_ID,
                context.getString(R.string.notif_channel_care_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.notif_channel_care_desc)
            }

            manager.createNotificationChannel(wellnessChannel)
            manager.createNotificationChannel(careChannel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    fun postWatchBridgedWellnessNotification(
        context: Context,
        pet: PetStateEntity,
        includeWatchActions: Boolean = true,
        customHeadline: String? = null
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannels(context)

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPendingIntent = PendingIntent.getActivity(
            context,
            100,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val waterPendingIntent = createActionPendingIntent(context, ACTION_DRINK_WATER, 101)
        val breathePendingIntent = createActionPendingIntent(context, ACTION_QUICK_BREATHE, 102)
        val checkinPendingIntent = createActionPendingIntent(context, ACTION_CHECKIN_GOOD, 103)

        val diagnosis = com.example.data.SmartWellnessEngine.evaluate(pet, emptyList())
        val title = customHeadline ?: when (diagnosis.nudgeCategory) {
            com.example.data.NudgeCategory.CALM_BREATHING -> "Pulso ${pet.lastHeartRateBpm} BPM • Respira con ${pet.name}"
            com.example.data.NudgeCategory.HYDRATION -> "${pet.name} necesita hidratación"
            com.example.data.NudgeCategory.MOVEMENT -> "Pausa activa con ${pet.name}"
            com.example.data.NudgeCategory.SLEEP_RECOVERY -> "Modo noche • Descanso con ${pet.name}"
            com.example.data.NudgeCategory.STREAK_PRAISE -> "Check-in inteligente • ${pet.name}"
        }

        val body = "${diagnosis.petThought} (Prep. ${diagnosis.readinessScore}/100 • ${pet.stepsToday}/${pet.stepGoal} pasos). Responde desde tu teléfono o Galaxy Watch."

        val waterAction = NotificationCompat.Action.Builder(
            R.drawable.ic_launcher_foreground,
            context.getString(R.string.notif_action_water),
            waterPendingIntent
        ).build()

        val breatheAction = NotificationCompat.Action.Builder(
            R.drawable.ic_launcher_foreground,
            context.getString(R.string.notif_action_breathe),
            breathePendingIntent
        ).build()

        val checkinAction = NotificationCompat.Action.Builder(
            R.drawable.ic_launcher_foreground,
            context.getString(R.string.notif_action_checkin),
            checkinPendingIntent
        ).build()

        val wearableExtender = NotificationCompat.WearableExtender()
            .setDismissalId("vitalpet_wellness_sync")
            .apply {
                if (includeWatchActions) {
                    addAction(waterAction)
                    addAction(breatheAction)
                    addAction(checkinAction)
                }
            }

        val builder = NotificationCompat.Builder(context, CHANNEL_WELLNESS_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(openPendingIntent)
            .setAutoCancel(true)
            .addAction(waterAction)
            .addAction(breatheAction)
            .extend(wearableExtender)

        return try {
            NotificationManagerCompat.from(context)
                .notify(NOTIFICATION_ID_WELLNESS, builder.build())
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun postCareConfirmationNotification(
        context: Context,
        title: String,
        body: String
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannels(context)

        val builder = NotificationCompat.Builder(context, CHANNEL_CARE_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .extend(
                NotificationCompat.WearableExtender()
                    .setDismissalId("vitalpet_care_confirm")
            )

        try {
            NotificationManagerCompat.from(context)
                .notify(NOTIFICATION_ID_WATCH_CONFIRM, builder.build())
        } catch (_: SecurityException) {
        }
    }

    private fun createActionPendingIntent(
        context: Context,
        action: String,
        requestCode: Int
    ): PendingIntent {
        val intent = Intent(context, NotificationActionReceiver::class.java).apply {
            this.action = action
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
