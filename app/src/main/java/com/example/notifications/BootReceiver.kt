package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.ReminderPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) return
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = ReminderPreferences(appContext).getSettings()
                if (prefs.enabled) {
                    ReminderScheduler.scheduleDailyReminder(
                        context = appContext,
                        hour = prefs.hour,
                        minute = prefs.minute
                    )
                    ReminderScheduler.syncNextDueAlarmFromDatabase(appContext)
                }
            } catch (_: Throwable) {
                // Ignore transient boot storage errors cleanly
            } finally {
                pendingResult.finish()
            }
        }
    }
}
