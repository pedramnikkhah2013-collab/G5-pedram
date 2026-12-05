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
import com.example.domain.CreatureSpecies
import com.example.domain.StoryCatalog
import com.example.util.toPersianDigits

object NotificationHelper {
    const val CHANNEL_ID_VIBRATE = "g5_box_review_reminders_v2"
    const val CHANNEL_ID_QUIET = "g5_box_review_reminders_quiet_v2"
    private const val NOTIFICATION_ID = 5001
    private const val PREFS_NAME = "g5_notification_prefs"
    private const val KEY_LAST_LINE = "last_notification_line"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val name = context.getString(R.string.notification_channel_name)
            val descriptionText = context.getString(R.string.notification_channel_description)

            val vibrateChannel = NotificationChannel(
                CHANNEL_ID_VIBRATE,
                name,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = descriptionText
                enableVibration(true)
                vibrationPattern = longArrayOf(0L, 120L, 70L, 150L)
            }

            val quietChannel = NotificationChannel(
                CHANNEL_ID_QUIET,
                "$name (بدون لرزش)",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = descriptionText
                enableVibration(false)
            }

            manager.createNotificationChannel(vibrateChannel)
            manager.createNotificationChannel(quietChannel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showReviewReminder(
        context: Context,
        dueCount: Int,
        species: CreatureSpecies? = null,
        creatureName: String = "",
        hasHatched: Boolean = false,
        isTest: Boolean = false,
        vibrationEnabled: Boolean = true
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannel(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val senderName = when {
            species == null -> "جعبه جی ۵"
            hasHatched && creatureName.isNotBlank() -> creatureName
            else -> species.eggTitlePersian
        }

        val title = if (isTest) {
            "پیام آزمایشی از $senderName"
        } else {
            "$senderName صدات می‌کنه!"
        }

        val voicePool = when {
            species != null && hasHatched -> StoryCatalog.voiceFor(species).notificationLines
            species != null -> StoryCatalog.EGG_NOTIFICATION_MESSAGES
            else -> StoryCatalog.NEUTRAL_NOTIFICATION_MESSAGES
        }
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val lastLine = prefs.getString(KEY_LAST_LINE, null)
        val chosenLine = StoryCatalog.pickRandomLine(voicePool, lastLine)

        val message = when {
            dueCount > 0 -> "$chosenLine (${dueCount.toPersianDigits()} کارت آماده‌ی مرور)"
            isTest -> "$chosenLine — هر وقت کارت‌ها آماده مرور بشن، همین‌جا خبرت می‌کنم!"
            else -> chosenLine
        }

        val channelId = if (vibrationEnabled) CHANNEL_ID_VIBRATE else CHANNEL_ID_QUIET
        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification_box)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(contentPendingIntent)
            .setAutoCancel(true)

        if (vibrationEnabled) {
            builder.setVibrate(longArrayOf(0L, 120L, 70L, 150L))
        } else {
            builder.setSilent(false)
        }

        return try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, builder.build())
            prefs.edit().putString(KEY_LAST_LINE, chosenLine).apply()
            true
        } catch (_: SecurityException) {
            // Permission revoked concurrently; report failure gracefully
            false
        }
    }
}
