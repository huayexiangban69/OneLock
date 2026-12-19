package com.example.lock

import android.app.PendingIntent
import android.app.admin.DevicePolicyManager
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.example.R

class LockManager(private val context: Context) {

  private val devicePolicyManager: DevicePolicyManager =
    context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager

  val adminComponent: ComponentName =
    ComponentName(context, QuickLockAdminReceiver::class.java)

  fun isAdminActive(): Boolean = devicePolicyManager.isAdminActive(adminComponent)

  fun buildAddAdminIntent(): Intent =
    Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
      putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent)
      putExtra(
        DevicePolicyManager.EXTRA_ADD_EXPLANATION,
        context.getString(R.string.device_admin_description),
      )
    }

  fun lockNow(): Boolean {
    if (!isAdminActive()) return false
    return try {
      devicePolicyManager.lockNow()
      true
    } catch (_: SecurityException) {
      false
    }
  }

  fun deactivateAdmin(): Boolean {
    if (!isAdminActive()) return false
    return try {
      devicePolicyManager.removeActiveAdmin(adminComponent)
      true
    } catch (_: SecurityException) {
      false
    }
  }

  fun buildUninstallIntent(): Intent =
    Intent(Intent.ACTION_DELETE).apply {
      data = Uri.parse("package:${context.packageName}")
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

  fun buildAppSettingsIntent(): Intent =
    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
      data = Uri.parse("package:${context.packageName}")
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

  fun registerDynamicShortcut() {
    val shortcut = buildLockShortcutInfo()
    runCatching { ShortcutManagerCompat.pushDynamicShortcut(context, shortcut) }
  }

  fun isPinShortcutSupported(): Boolean =
    ShortcutManagerCompat.isRequestPinShortcutSupported(context)

  fun requestPinLockShortcut(): Boolean {
    if (!ShortcutManagerCompat.isRequestPinShortcutSupported(context)) {
      return false
    }
    val shortcut = buildLockShortcutInfo()
    val callbackIntent =
      ShortcutManagerCompat.createShortcutResultIntent(context, shortcut)
    val successCallback =
      PendingIntent.getBroadcast(
        context,
        1001,
        callbackIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )
    return ShortcutManagerCompat.requestPinShortcut(
      context,
      shortcut,
      successCallback.intentSender,
    )
  }

  fun isPinWidgetSupported(): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
    val appWidgetManager = AppWidgetManager.getInstance(context)
    return appWidgetManager.isRequestPinAppWidgetSupported
  }

  fun requestPinWidget(): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
    val appWidgetManager = AppWidgetManager.getInstance(context)
    if (!appWidgetManager.isRequestPinAppWidgetSupported) return false
    val provider = ComponentName(context, LockWidgetProvider::class.java)
    return appWidgetManager.requestPinAppWidget(provider, null, null)
  }

  private fun buildLockShortcutInfo(): ShortcutInfoCompat {
    val lockIntent =
      Intent(context, QuickLockActivity::class.java).apply {
        action = ACTION_QUICK_LOCK
      }
    return ShortcutInfoCompat.Builder(context, SHORTCUT_ID_LOCK)
      .setShortLabel(context.getString(R.string.shortcut_lock_label))
      .setLongLabel(context.getString(R.string.shortcut_lock_long_label))
      .setIcon(IconCompat.createWithResource(context, R.mipmap.ic_launcher_round))
      .setIntent(lockIntent)
      .build()
  }

  companion object {
    const val ACTION_QUICK_LOCK = "com.example.ACTION_QUICK_LOCK"
    const val SHORTCUT_ID_LOCK = "quick_lock_now"
  }
}
