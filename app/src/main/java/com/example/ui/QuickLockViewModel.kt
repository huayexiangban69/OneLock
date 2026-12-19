package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.LockPreferences
import com.example.data.LockPreferencesRepository
import com.example.lock.LockManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class QuickLockUiState(
  val isAdminActive: Boolean = false,
  val delaySeconds: Int = 0,
  val hapticEnabled: Boolean = true,
  val autoLockOnLaunch: Boolean = false,
  val totalLocks: Int = 0,
  val todayLocks: Int = 0,
  val countdownRemaining: Int? = null,
  val autoLockBannerSeconds: Int? = null,
)

sealed interface QuickLockEvent {
  data object TriggerHaptic : QuickLockEvent
  data class ShowMessage(val messageResId: Int) : QuickLockEvent
  data object RequestAdminActivation : QuickLockEvent
}

class QuickLockViewModel(application: Application) : AndroidViewModel(application) {

  private val repository = LockPreferencesRepository(application)
  val lockManager = LockManager(application)

  private val isAdminActiveFlow = MutableStateFlow(lockManager.isAdminActive())
  private val countdownFlow = MutableStateFlow<Int?>(null)
  private val autoLockBannerFlow = MutableStateFlow<Int?>(null)

  private val _events = MutableSharedFlow<QuickLockEvent>()
  val events = _events.asSharedFlow()

  private var countdownJob: Job? = null
  private var autoLockJob: Job? = null
  private var hasHandledInitialAutoLock = false

  val uiState: StateFlow<QuickLockUiState> =
    combine(
        isAdminActiveFlow,
        repository.preferencesFlow,
        countdownFlow,
        autoLockBannerFlow,
      ) { isAdmin, prefs: LockPreferences, countdown, autoLockSec ->
        QuickLockUiState(
          isAdminActive = isAdmin,
          delaySeconds = prefs.delaySeconds,
          hapticEnabled = prefs.hapticEnabled,
          autoLockOnLaunch = prefs.autoLockOnLaunch,
          totalLocks = prefs.totalLocks,
          todayLocks = prefs.todayLocks,
          countdownRemaining = countdown,
          autoLockBannerSeconds = autoLockSec,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = QuickLockUiState(isAdminActive = lockManager.isAdminActive()),
      )

  init {
    lockManager.registerDynamicShortcut()
  }

  fun refreshAdminState() {
    isAdminActiveFlow.value = lockManager.isAdminActive()
  }

  fun checkInitialAutoLock() {
    if (hasHandledInitialAutoLock) return
    hasHandledInitialAutoLock = true
    viewModelScope.launch {
      val prefs = repository.preferencesFlow.first()
      if (prefs.autoLockOnLaunch && lockManager.isAdminActive()) {
        startAutoLockGraceCountdown()
      }
    }
  }

  private fun startAutoLockGraceCountdown() {
    autoLockJob?.cancel()
    autoLockJob =
      viewModelScope.launch {
        for (sec in 2 downTo 1) {
          autoLockBannerFlow.value = sec
          delay(1_000)
        }
        autoLockBannerFlow.value = null
        executeLock(withHaptic = uiState.value.hapticEnabled)
      }
  }

  fun cancelAutoLockBanner() {
    autoLockJob?.cancel()
    autoLockJob = null
    autoLockBannerFlow.value = null
  }

  fun onPrimaryActionClick() {
    cancelAutoLockBanner()

    if (countdownFlow.value != null) {
      cancelCountdown()
      return
    }

    if (!lockManager.isAdminActive()) {
      viewModelScope.launch { _events.emit(QuickLockEvent.RequestAdminActivation) }
      return
    }

    val state = uiState.value
    if (state.delaySeconds <= 0) {
      viewModelScope.launch { executeLock(withHaptic = state.hapticEnabled) }
    } else {
      startLockCountdown(state.delaySeconds, state.hapticEnabled)
    }
  }

  private fun startLockCountdown(seconds: Int, withHaptic: Boolean) {
    countdownJob?.cancel()
    countdownJob =
      viewModelScope.launch {
        for (remaining in seconds downTo 1) {
          countdownFlow.value = remaining
          delay(1_000)
        }
        countdownFlow.value = null
        executeLock(withHaptic = withHaptic)
      }
  }

  fun cancelCountdown() {
    countdownJob?.cancel()
    countdownJob = null
    countdownFlow.value = null
  }

  private suspend fun executeLock(withHaptic: Boolean) {
    if (withHaptic) {
      _events.emit(QuickLockEvent.TriggerHaptic)
      delay(40)
    }
    if (lockManager.lockNow()) {
      repository.recordLockEvent()
    } else {
      refreshAdminState()
      _events.emit(QuickLockEvent.RequestAdminActivation)
    }
  }

  fun setDelaySeconds(seconds: Int) {
    cancelCountdown()
    viewModelScope.launch { repository.setDelaySeconds(seconds) }
  }

  fun setHapticEnabled(enabled: Boolean) {
    viewModelScope.launch { repository.setHapticEnabled(enabled) }
  }

  fun setAutoLockOnLaunch(enabled: Boolean) {
    if (!enabled) cancelAutoLockBanner()
    viewModelScope.launch { repository.setAutoLockOnLaunch(enabled) }
  }

  fun deactivateAdmin() {
    cancelCountdown()
    cancelAutoLockBanner()
    lockManager.deactivateAdmin()
    refreshAdminState()
  }
}
