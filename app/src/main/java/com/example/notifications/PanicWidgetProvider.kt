package com.example.notifications

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R

class PanicWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { widgetId ->
            updateAppWidget(context, appWidgetManager, widgetId)
        }
    }

    companion object {
        const val ACTION_OPEN_PANIC = "com.aistudio.jannatkitaraf.qmpzrx.OPEN_PANIC"

        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val intent = Intent(context, MainActivity::class.java).apply {
                action = ACTION_OPEN_PANIC
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(NightReminderReceiver.EXTRA_OPEN_PANIC, true)
                putExtra(NightReminderReceiver.EXTRA_TARGET_TAB, "home")
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                9100 + appWidgetId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val views = RemoteViews(context.packageName, R.layout.widget_panic_shield).apply {
                setOnClickPendingIntent(R.id.panic_widget_root, pendingIntent)
            }
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        fun refreshAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, PanicWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isNotEmpty()) {
                ids.forEach { updateAppWidget(context, manager, it) }
            }
        }

        fun isWidgetPinned(context: Context): Boolean {
            return runCatching {
                val manager = AppWidgetManager.getInstance(context)
                val component = ComponentName(context, PanicWidgetProvider::class.java)
                manager.getAppWidgetIds(component).isNotEmpty()
            }.getOrDefault(false)
        }

        /**
         * Requests the phone's Home Screen launcher (API 26+) to pin the 1-tap Panic Shield widget
         * directly on the mobile Home Screen so it remains accessible even when the app is closed.
         */
        fun pinToHomeScreen(context: Context): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
                return false
            }
            val manager = AppWidgetManager.getInstance(context)
            if (!manager.isRequestPinAppWidgetSupported) {
                return false
            }
            val provider = ComponentName(context, PanicWidgetProvider::class.java)
            val callbackIntent = Intent(context, MainActivity::class.java).apply {
                action = ACTION_OPEN_PANIC
                putExtra(NightReminderReceiver.EXTRA_OPEN_PANIC, true)
            }
            val successCallback = PendingIntent.getActivity(
                context,
                9199,
                callbackIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            return manager.requestPinAppWidget(provider, null, successCallback)
        }
    }
}
