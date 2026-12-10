package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.data.Profile
import java.util.Calendar

object ReminderScheduler {
    private const val NIGHT_REQ = 4201
    private const val NIGHT_FOLLOWUP_REQ = 4202
    private const val QURAN_REQ_BASE = 4300

    // 12 daily Quranic Ayat notification times from 07:00 to 21:30
    val DAILY_QURAN_SLOTS: List<Pair<Int, Int>> = listOf(
        7 to 0,
        8 to 20,
        9 to 40,
        11 to 0,
        12 to 20,
        13 to 40,
        15 to 0,
        16 to 20,
        17 to 40,
        19 to 0,
        20 to 15,
        21 to 30
    )

    fun scheduleOrCancel(context: Context, profile: Profile, todayNightDone: Boolean = false) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        NightReminderReceiver.createChannel(context)

        val nightRequests = listOf(
            NIGHT_REQ to ReminderKind.NIGHT_SLEEP,
            NIGHT_FOLLOWUP_REQ to ReminderKind.NIGHT_FOLLOWUP
        )

        if (!profile.setupComplete || !profile.remindersEnabled) {
            NightReminderReceiver.cancelPersistentPanicShieldNotification(context)
            nightRequests.forEach { (req, kind) ->
                alarmManager.cancel(buildPendingIntent(context, profile.name, kind, req, 0))
            }
            DAILY_QURAN_SLOTS.indices.forEach { idx ->
                alarmManager.cancel(
                    buildPendingIntent(context, profile.name, ReminderKind.QURAN_AYAH, QURAN_REQ_BASE + idx, idx)
                )
            }
            return
        }

        NightReminderReceiver.showPersistentPanicShieldNotification(context, profile.name)
        PanicWidgetProvider.refreshAllWidgets(context)

        // 1. Schedule 12 daily Quranic Ayat + Spiritual Growth reminders across the day
        DAILY_QURAN_SLOTS.forEachIndexed { idx, (hour, minute) ->
            val kind = if (idx % 2 == 0) ReminderKind.QURAN_AYAH else ReminderKind.SPIRITUAL_GROWTH
            scheduleDaily(
                alarmManager = alarmManager,
                context = context,
                name = profile.name,
                kind = kind,
                requestCode = QURAN_REQ_BASE + idx,
                hour = hour,
                minute = minute,
                ayahIndex = idx,
                spiritualFocus = profile.spiritualFocus
            )
        }

        // 2. Bedtime Night Alarm at user's chosen sleepTime
        val parts = profile.sleepTime.split(":")
        val hour = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 22
        val minute = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 30

        if (todayNightDone) {
            alarmManager.cancel(buildPendingIntent(context, profile.name, ReminderKind.NIGHT_FOLLOWUP, NIGHT_FOLLOWUP_REQ, 0))
            scheduleDaily(alarmManager, context, profile.name, ReminderKind.NIGHT_SLEEP, NIGHT_REQ, hour, minute, forceTomorrow = true)
        } else {
            scheduleDaily(alarmManager, context, profile.name, ReminderKind.NIGHT_SLEEP, NIGHT_REQ, hour, minute)
            // 3. Follow-up alert 20 minutes after sleep time if user hasn't responded
            val followCal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                add(Calendar.MINUTE, 20)
                if (timeInMillis <= System.currentTimeMillis()) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }
            alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                followCal.timeInMillis,
                AlarmManager.INTERVAL_DAY,
                buildPendingIntent(context, profile.name, ReminderKind.NIGHT_FOLLOWUP, NIGHT_FOLLOWUP_REQ, 0)
            )
        }
    }

    private fun scheduleDaily(
        alarmManager: AlarmManager,
        context: Context,
        name: String,
        kind: ReminderKind,
        requestCode: Int,
        hour: Int,
        minute: Int,
        ayahIndex: Int = 0,
        forceTomorrow: Boolean = false,
        spiritualFocus: String = "patience_hope"
    ) {
        val triggerAt = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (forceTomorrow || timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            triggerAt.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            buildPendingIntent(context, name, kind, requestCode, ayahIndex, spiritualFocus)
        )
    }

    private fun buildPendingIntent(
        context: Context,
        name: String,
        kind: ReminderKind,
        requestCode: Int,
        ayahIndex: Int,
        spiritualFocus: String = "patience_hope"
    ): PendingIntent {
        val intent = Intent(context, NightReminderReceiver::class.java).apply {
            putExtra(NightReminderReceiver.EXTRA_USER_NAME, name)
            putExtra(NightReminderReceiver.EXTRA_REMINDER_KIND, kind.key)
            putExtra(NightReminderReceiver.EXTRA_AYAH_INDEX, ayahIndex)
            putExtra(NightReminderReceiver.EXTRA_SPIRITUAL_FOCUS, spiritualFocus)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
