package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.G5Database
import com.example.data.local.ReminderPreferences
import com.example.data.local.RewardPreferences
import com.example.domain.RewardConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        val isDueAlarm = intent?.getBooleanExtra(ReminderScheduler.EXTRA_IS_DUE_ALARM, false) == true

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = ReminderPreferences(appContext).getSettings()
                val reward = RewardPreferences(appContext).getRewardState()
                val dao = G5Database.getInstance(appContext).flashcardDao()
                val now = System.currentTimeMillis()
                val dueCount = dao.getDueCardsCount(now)

                if (prefs.enabled && dueCount > 0) {
                    NotificationHelper.showReviewReminder(
                        context = appContext,
                        dueCount = dueCount,
                        species = reward.chosenSpecies,
                        creatureName = reward.creatureName,
                        hasHatched = reward.totalStars >= RewardConfig.STAGE_2_BABY_STARS,
                        isTest = false,
                        vibrationEnabled = prefs.vibrationEnabled
                    )
                }

                if (isDueAlarm) {
                    val nextDue = dao.getNextDueAtMillis(now + 60_000L)
                    ReminderScheduler.scheduleNextDueAlarm(appContext, nextDue)
                } else if (prefs.enabled) {
                    ReminderScheduler.scheduleDailyReminder(
                        context = appContext,
                        hour = prefs.hour,
                        minute = prefs.minute
                    )
                }
            } catch (_: Throwable) {
                // Ignore transient background I/O or permission errors cleanly
            } finally {
                pendingResult.finish()
            }
        }
    }
}
