package com.example

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.QuickLockEvent
import com.example.ui.QuickLockScreen
import com.example.ui.QuickLockViewModel
import com.example.ui.theme.QuickLockTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

  private val viewModel: QuickLockViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    setContent {
      QuickLockTheme {
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        val snackbarHostState = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()
        val haptic = LocalHapticFeedback.current
        val lifecycleOwner = LocalLifecycleOwner.current

        val adminLauncher =
          rememberLauncherForActivityResult(
            contract = ActivityResultContracts.StartActivityForResult()
          ) { result ->
            viewModel.refreshAdminState()
            if (result.resultCode == Activity.RESULT_OK || viewModel.lockManager.isAdminActive()) {
              scope.launch {
                snackbarHostState.showSnackbar(getString(R.string.toast_admin_activated))
              }
            }
          }

        DisposableEffect(lifecycleOwner) {
          val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
              viewModel.refreshAdminState()
            }
          }
          lifecycleOwner.lifecycle.addObserver(observer)
          onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
        }

        LaunchedEffect(Unit) {
          viewModel.checkInitialAutoLock()
          viewModel.events.collect { event ->
            when (event) {
              QuickLockEvent.TriggerHaptic -> {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
              }
              is QuickLockEvent.ShowMessage -> {
                snackbarHostState.showSnackbar(getString(event.messageResId))
              }
              QuickLockEvent.RequestAdminActivation -> {
                adminLauncher.launch(viewModel.lockManager.buildAddAdminIntent())
              }
            }
          }
        }

        QuickLockScreen(
          uiState = uiState,
          snackbarHostState = snackbarHostState,
          onPrimaryLockClick = { viewModel.onPrimaryActionClick() },
          onSelectDelay = { viewModel.setDelaySeconds(it) },
          onToggleHaptic = { viewModel.setHapticEnabled(it) },
          onToggleAutoLock = { viewModel.setAutoLockOnLaunch(it) },
          onPinShortcutClick = {
            val requested = viewModel.lockManager.requestPinLockShortcut()
            scope.launch {
              snackbarHostState.showSnackbar(
                getString(
                  if (requested) R.string.toast_shortcut_requested
                  else R.string.toast_shortcut_unsupported
                )
              )
            }
          },
          onPinWidgetClick = {
            val requested = viewModel.lockManager.requestPinWidget()
            scope.launch {
              snackbarHostState.showSnackbar(
                getString(
                  if (requested) R.string.toast_widget_added
                  else R.string.toast_widget_unsupported
                )
              )
            }
          },
          onQuickTileGuideClick = {
            scope.launch {
              snackbarHostState.showSnackbar(getString(R.string.toast_tile_hint))
            }
          },
          onDeactivateAdmin = { viewModel.deactivateAdmin() },
          onCancelAutoLockBanner = { viewModel.cancelAutoLockBanner() },
        )
      }
    }
  }
}
