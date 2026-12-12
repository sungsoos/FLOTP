package kr.sungsoos.flotp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import kr.sungsoos.flotp.data.SessionRepository
import kr.sungsoos.flotp.data.SharedPrefsSessionRepository
import kr.sungsoos.flotp.ui.auth.GoogleSignInScreen
import kr.sungsoos.flotp.ui.main.MainScreen
import kr.sungsoos.flotp.ui.settings.SessionSettingsScreen

@Composable
fun MainNavigation(
  dialedNumber: String? = null,
  onDismissDialedNumber: () -> Unit = {},
) {
  val context = LocalContext.current
  val sessionRepository: SessionRepository = remember(context) {
    SharedPrefsSessionRepository(context.applicationContext)
  }
  val backStack = rememberNavBackStack(Main)

  NavDisplay(
    backStack = backStack,
    onBack = { backStack.removeLastOrNull() },
    entryProvider =
      entryProvider {
        entry<Main> {
          MainScreen(
            sessionRepository = sessionRepository,
            dialedNumber = dialedNumber,
            onDismissDialedNumber = onDismissDialedNumber,
            onOpenSignIn = { backStack.add(SignIn) },
            onOpenSettings = { backStack.add(SessionSettings) },
          )
        }
        entry<SignIn> {
          GoogleSignInScreen(
            sessionRepository = sessionRepository,
            onSignedIn = { backStack.removeLastOrNull() },
            onBack = { backStack.removeLastOrNull() },
          )
        }
        entry<SessionSettings> {
          SessionSettingsScreen(
            sessionRepository = sessionRepository,
            onBack = { backStack.removeLastOrNull() },
          )
        }
      },
  )
}
