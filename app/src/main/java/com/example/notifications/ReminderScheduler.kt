package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.data.local.G5Database
import java.util.Calendar

object ReminderScheduler {
    private const val REQUEST_CODE_DAILY_REMINDER = 5100
    private const val REQUEST_CODE_NEXT_DUE = 5101
    const val EXTRA_IS_DUE_ALARM = "extra_is_due_alarm"

    fun scheduleDailyReminder(context: Context, hour: Int, minute: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pendingIntent = buildDailyPendingIntent(context)

        val triggerAtMillis = computeNextDailyTriggerMillis(hour, minute)
        runCatching {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    fun cancelDailyReminder(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        runCatching {
            alarmManager.cancel(buildDailyPendingIntent(context))
        }
    }

    fun scheduleNextDueAlarm(context: Context, dueAtMillis: Long?) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pendingIntent = buildNextDuePendingIntent(context)
        if (dueAtMillis == null) {
            runCatching { alarmManager.cancel(pendingIntent) }
            return
        }

        val safeTrigger = maxOf(dueAtMillis, System.currentTimeMillis() + 5_000L)
        runCatching {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                safeTrigger,
                pendingIntent
            )
        }
    }

    suspend fun syncNextDueAlarmFromDatabase(context: Context) {
        runCatching {
            val now = System.currentTimeMillis()
            val nextDue = G5Database.getInstance(context.applicationContext)
                .flashcardDao()
                .getNextDueAtMillis(now)
            scheduleNextDueAlarm(context, nextDue)
        }
    }

    private fun buildDailyPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_IS_DUE_ALARM, false)
        }
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_DAILY_REMINDER,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun buildNextDuePendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_IS_DUE_ALARM, true)
        }
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_NEXT_DUE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun computeNextDailyTriggerMillis(hour: Int, minute: Int): Long {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (target.timeInMillis <= now.timeInMillis) {
            target.add(Calendar.DAY_OF_YEAR, 1)
        }
        return target.timeInMillis
    }
}
