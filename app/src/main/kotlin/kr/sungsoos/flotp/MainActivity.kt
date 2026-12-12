package kr.sungsoos.flotp

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import kr.sungsoos.flotp.data.SessionRepository
import kr.sungsoos.flotp.data.SharedPrefsSessionRepository
import kr.sungsoos.flotp.ui.theme.FLOTPTheme

class MainActivity : AppCompatActivity() {

  private var dialedNumber by mutableStateOf<String?>(null)
  private lateinit var sessionRepository: SessionRepository

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    sessionRepository = SharedPrefsSessionRepository(this)
    dialedNumber = extractDialedNumber(intent)

    enableEdgeToEdge()
    setContent {
      FLOTPTheme(
        dynamicColorEnabled = sessionRepository.dynamicColorEnabled,
      ) {
        Surface(
          modifier = Modifier.fillMaxSize(),
          color = MaterialTheme.colorScheme.background,
        ) {
          MainNavigation(
            dialedNumber = dialedNumber,
            onDismissDialedNumber = { dialedNumber = null },
          )
        }
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    extractDialedNumber(intent)?.let { dialedNumber = it }
  }

  private fun extractDialedNumber(intent: Intent?): String? {
    val data = intent?.data ?: return null
    return if (data.scheme.equals("tel", ignoreCase = true)) {
      data.schemeSpecificPart?.takeIf { it.isNotBlank() }
    } else {
      null
    }
  }
}