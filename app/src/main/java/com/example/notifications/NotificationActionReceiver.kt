package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import com.example.data.WellnessRepository
import com.example.data.local.VitalPetDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class NotificationActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        val action = intent.action

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = VitalPetDatabase.getInstance(appContext).vitalPetDao()
                val repository = WellnessRepository(dao)

                when (action) {
                    NotificationHelper.ACTION_DRINK_WATER -> {
                        val updated = repository.addWater(250, source = "Galaxy Watch / Notificación")
                        NotificationHelper.postCareConfirmationNotification(
                            appContext,
                            title = "¡Hidratación sumada!",
                            body = "${updated.name} ahora tiene ${updated.hydration}% de hidratación."
                        )
                    }

                    NotificationHelper.ACTION_QUICK_BREATHE -> {
                        val updated = repository.logBreathingSession(1, source = "Galaxy Watch / Notificación")
                        NotificationHelper.postCareConfirmationNotification(
                            appContext,
                            title = "Calma recargada",
                            body = "${updated.name} subió su calma a ${updated.calm}%."
                        )
                    }

                    NotificationHelper.ACTION_CHECKIN_GOOD -> {
                        val updated = repository.petMochi(source = "Galaxy Watch / Notificación")
                        NotificationHelper.postCareConfirmationNotification(
                            appContext,
                            title = "¡${updated.name} está feliz!",
                            body = "Afecto al ${updated.affection}% • Nivel ${updated.level}."
                        )
                    }
                }

                NotificationManagerCompat.from(appContext)
                    .cancel(NotificationHelper.NOTIFICATION_ID_WELLNESS)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
