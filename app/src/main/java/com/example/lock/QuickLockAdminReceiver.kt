package com.example.lock

import android.app.admin.DeviceAdminReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.service.quicksettings.TileService

class QuickLockAdminReceiver : DeviceAdminReceiver() {

  override fun onEnabled(context: Context, intent: Intent) {
    super.onEnabled(context, intent)
    refreshTileAndWidgets(context)
  }

  override fun onDisabled(context: Context, intent: Intent) {
    super.onDisabled(context, intent)
    refreshTileAndWidgets(context)
  }

  private fun refreshTileAndWidgets(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
      runCatching {
        TileService.requestListeningState(
          context,
          ComponentName(context, LockTileService::class.java),
        )
      }
    }
    LockWidgetProvider.refreshAllWidgets(context)
  }
}
