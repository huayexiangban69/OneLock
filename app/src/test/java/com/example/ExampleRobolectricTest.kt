package com.example

import android.app.admin.DevicePolicyManager
import android.content.Context
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.lock.LockManager
import com.example.ui.QuickLockScreen
import com.example.ui.QuickLockUiState
import com.example.ui.theme.QuickLockTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun `app name matches expected Chinese title`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertEquals("一键锁屏", context.getString(R.string.app_name))
  }

  @Test
  fun `lockManager enforces admin activation before locking and supports deactivation`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val lockManager = LockManager(context)
    val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
    val shadowDpm = Shadows.shadowOf(dpm)

    assertFalse(lockManager.isAdminActive())
    assertFalse(lockManager.lockNow())

    shadowDpm.setActiveAdmin(lockManager.adminComponent)
    assertTrue(lockManager.isAdminActive())
    assertTrue(lockManager.lockNow())

    assertTrue(lockManager.deactivateAdmin())
    assertFalse(lockManager.isAdminActive())
  }

  @Test
  fun `quickLockScreen renders setup and active states properly`() {
    var primaryClicked = false
    var selectedDelay = -1

    composeTestRule.setContent {
      QuickLockTheme {
        val snackbarHostState = remember { SnackbarHostState() }
        QuickLockScreen(
          uiState = QuickLockUiState(isAdminActive = true, todayLocks = 5, totalLocks = 42),
          snackbarHostState = snackbarHostState,
          onPrimaryLockClick = { primaryClicked = true },
          onSelectDelay = { selectedDelay = it },
          onToggleHaptic = {},
          onToggleAutoLock = {},
          onPinShortcutClick = {},
          onPinWidgetClick = {},
          onQuickTileGuideClick = {},
          onDeactivateAdmin = {},
          onCancelAutoLockBanner = {},
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("admin_status_badge").assertIsDisplayed()
    composeTestRule.onNodeWithTag("primary_lock_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("primary_lock_button").assertTextContains("立即锁屏")
    composeTestRule.onNodeWithTag("primary_lock_button").performClick()
    assertTrue(primaryClicked)

    composeTestRule.onNodeWithTag("delay_3").performClick()
    assertEquals(3, selectedDelay)
  }
}
