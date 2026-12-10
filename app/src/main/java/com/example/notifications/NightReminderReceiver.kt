package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.IslamicSpiritualLibrary
import com.example.data.SpiritualFocus
import com.example.data.SpiritualVerses

enum class ReminderKind(val key: String) {
    QURAN_AYAH("quran_ayah"),
    DAY_STEP("day_step"),
    SPIRITUAL_GROWTH("spiritual_growth"),
    NIGHT_SLEEP("night_sleep"),
    NIGHT_FOLLOWUP("night_followup")
}

class NightReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val userName = intent.getStringExtra(EXTRA_USER_NAME)?.takeIf { it.isNotBlank() } ?: "Dost"
        val kindKey = intent.getStringExtra(EXTRA_REMINDER_KIND) ?: ReminderKind.QURAN_AYAH.key
        val kind = ReminderKind.entries.firstOrNull { it.key == kindKey } ?: ReminderKind.QURAN_AYAH
        val ayahIndex = intent.getIntExtra(EXTRA_AYAH_INDEX, 0)
        val focusKey = intent.getStringExtra(EXTRA_SPIRITUAL_FOCUS) ?: SpiritualFocus.PATIENCE_HOPE.key
        showReminderNotification(context, userName, kind, ayahIndex, focusKey)
    }

    companion object {
        const val CHANNEL_ID = "jannat_night_reminder"
        const val PANIC_SHIELD_CHANNEL_ID = "jannat_panic_shield"
        const val EXTRA_USER_NAME = "extra_user_name"
        const val EXTRA_TARGET_TAB = "extra_target_tab"
        const val EXTRA_REMINDER_KIND = "extra_reminder_kind"
        const val EXTRA_AYAH_INDEX = "extra_ayah_index"
        const val EXTRA_SPIRITUAL_FOCUS = "extra_spiritual_focus"
        const val EXTRA_OPEN_PANIC = "extra_open_panic"
        const val PANIC_SHIELD_NOTIFICATION_ID = 9001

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

        fun createChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.notification_channel_name),
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = context.getString(R.string.notification_channel_desc)
                    enableVibration(true)
                }
                manager.createNotificationChannel(channel)

                val panicChannel = NotificationChannel(
                    PANIC_SHIELD_CHANNEL_ID,
                    "Always-On Panic Shield",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Mobile lock screen aur notification bar par hamesha mojood Panic Dua button"
                    lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
                    setShowBadge(false)
                }
                manager.createNotificationChannel(panicChannel)
            }
        }

        fun showPersistentPanicShieldNotification(
            context: Context,
            userName: String
        ): Boolean {
            createChannel(context)
            if (!hasNotificationPermission(context)) return false
            val displayName = userName.takeIf { it.isNotBlank() } ?: "Dost"

            val panicIntent = Intent(context, MainActivity::class.java).apply {
                action = PanicWidgetProvider.ACTION_OPEN_PANIC
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(EXTRA_OPEN_PANIC, true)
                putExtra(EXTRA_TARGET_TAB, "home")
            }
            val panicPendingIntent = PendingIntent.getActivity(
                context,
                PANIC_SHIELD_NOTIFICATION_ID,
                panicIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(context, PANIC_SHIELD_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notif_crescent)
                .setContentTitle("PANIC SHIELD — Allah Ki Panah")
                .setContentText("$displayName, jab bhi nafs ya waswasa aaye foran tap karein — 3 Duas shuru hongi.")
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setContentIntent(panicPendingIntent)
                .addAction(
                    R.drawable.ic_notif_crescent,
                    "3 Duas Shuru Karein",
                    panicPendingIntent
                )
                .build()

            return try {
                NotificationManagerCompat.from(context).notify(PANIC_SHIELD_NOTIFICATION_ID, notification)
                true
            } catch (_: SecurityException) {
                false
            }
        }

        fun cancelPersistentPanicShieldNotification(context: Context) {
            runCatching {
                NotificationManagerCompat.from(context).cancel(PANIC_SHIELD_NOTIFICATION_ID)
            }
        }

        fun showReminderNotification(
            context: Context,
            userName: String,
            kind: ReminderKind = ReminderKind.NIGHT_SLEEP,
            ayahIndex: Int = 0,
            spiritualFocusKey: String = SpiritualFocus.PATIENCE_HOPE.key
        ): Boolean {
            createChannel(context)
            if (!hasNotificationPermission(context)) return false

            val verses = SpiritualVerses.dailyMotivations
            val safeIdx = ((ayahIndex % verses.size) + verses.size) % verses.size
            val verse = verses[safeIdx]

            val targetTab = when (kind) {
                ReminderKind.QURAN_AYAH, ReminderKind.DAY_STEP, ReminderKind.SPIRITUAL_GROWTH -> "home"
                ReminderKind.NIGHT_SLEEP, ReminderKind.NIGHT_FOLLOWUP -> "night"
            }

            val (title, body, notificationId) = when (kind) {
                ReminderKind.QURAN_AYAH -> Triple(
                    "$userName — ${verse.reference}",
                    "\"${verse.urdu}\"\n${verse.romanUrdu}\nJannat ki taraf ik qadam aur barhao!",
                    2000 + safeIdx
                )
                ReminderKind.DAY_STEP -> Triple(
                    "Jannat Ki Taraf — ${verse.reference}",
                    "$userName, Jannat ki taraf ik qadam aur barhao! ${verse.romanUrdu}",
                    1002
                )
                ReminderKind.SPIRITUAL_GROWTH -> {
                    val payload = IslamicSpiritualLibrary.dailyReminderPayload(
                        index = ayahIndex,
                        focus = SpiritualFocus.fromKey(spiritualFocusKey)
                    )
                    Triple(
                        "$userName · ${payload.title}",
                        payload.body,
                        3000 + (ayahIndex.mod(7))
                    )
                }
                ReminderKind.NIGHT_SLEEP -> Triple(
                    "Raat ki akhiri neki",
                    "$userName, aaj ki raat ki akhiri neki nahi karo gay? Sone se pehle Tilawat karein.",
                    1001
                )
                ReminderKind.NIGHT_FOLLOWUP -> Triple(
                    "$userName, tum kiyu nahi aa rahe?",
                    "Kya tumne Allah ko phir se naraz kar diya? Phir se mushkil mein ho? App khol kar Tilawat aur Taubah karein.",
                    1003
                )
            }

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(EXTRA_TARGET_TAB, targetTab)
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                notificationId,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notif_crescent)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setSound(alarmSound)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build()

            return try {
                NotificationManagerCompat.from(context).notify(notificationId, notification)
                true
            } catch (_: SecurityException) {
                false
            }
        }
    }
}
