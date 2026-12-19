package com.example.lock

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.example.MainActivity
import com.example.R
import com.example.data.LockPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class QuickLockActivity : ComponentActivity() {

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    val lockManager = LockManager(applicationContext)
    if (lockManager.lockNow()) {
      val repo = LockPreferencesRepository(applicationContext)
      CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
        repo.recordLockEvent()
      }
      finish()
    } else {
      Toast.makeText(
        this,
        getString(R.string.toast_need_admin_first),
        Toast.LENGTH_SHORT,
      ).show()
      startActivity(
        Intent(this, MainActivity::class.java).apply {
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
      )
      finish()
    }
    @Suppress("DEPRECATION")
    overridePendingTransition(0, 0)
  }
}
