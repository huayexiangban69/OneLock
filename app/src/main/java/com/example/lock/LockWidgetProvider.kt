package com.example.lock

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.R

class LockWidgetProvider : AppWidgetProvider() {

  override fun onUpdate(
    context: Context,
    appWidgetManager: AppWidgetManager,
    appWidgetIds: IntArray,
  ) {
    appWidgetIds.forEach { widgetId ->
      updateWidget(context, appWidgetManager, widgetId)
    }
  }

  companion object {
    fun refreshAllWidgets(context: Context) {
      val manager = AppWidgetManager.getInstance(context)
      val component = ComponentName(context, LockWidgetProvider::class.java)
      val ids = manager.getAppWidgetIds(component)
      ids.forEach { id -> updateWidget(context, manager, id) }
    }

    private fun updateWidget(
      context: Context,
      appWidgetManager: AppWidgetManager,
      appWidgetId: Int,
    ) {
      val lockIntent =
        Intent(context, QuickLockActivity::class.java).apply {
          action = LockManager.ACTION_QUICK_LOCK
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
      val pendingIntent =
        PendingIntent.getActivity(
          context,
          appWidgetId,
          lockIntent,
          PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
      val views =
        RemoteViews(context.packageName, R.layout.widget_quick_lock).apply {
          setOnClickPendingIntent(R.id.widget_root, pendingIntent)
        }
      appWidgetManager.updateAppWidget(appWidgetId, views)
    }
  }
}
