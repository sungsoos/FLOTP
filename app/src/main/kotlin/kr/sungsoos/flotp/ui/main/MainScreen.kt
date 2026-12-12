package kr.sungsoos.flotp.ui.main

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kr.sungsoos.flotp.R
import kr.sungsoos.flotp.data.AuthSession
import kr.sungsoos.flotp.data.ParentAccessCodeResult
import kr.sungsoos.flotp.data.SessionRepository
import kr.sungsoos.flotp.ui.locale.AppLanguages
import kr.sungsoos.flotp.ui.locale.LanguagePickerDialog
import kr.sungsoos.flotp.ui.theme.FLOTPTheme
import kotlinx.coroutines.launch

@Composable
fun MainScreen(
  sessionRepository: SessionRepository,
  onOpenSignIn: () -> Unit,
  onOpenSettings: () -> Unit,
  modifier: Modifier = Modifier,
  dialedNumber: String? = null,
  onDismissDialedNumber: () -> Unit = {},
  viewModel: MainScreenViewModel = viewModel(
    factory = MainScreenViewModel.factory(sessionRepository)
  ),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val resources = LocalResources.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  var showLanguageDialog by remember { mutableStateOf(false) }

  MainScreenContent(
    uiState = uiState,
    dialedNumber = dialedNumber,
    snackbarHostState = snackbarHostState,
    onGenerateClick = viewModel::generateCode,
    onCopyCode = { code ->
      copyToClipboard(context, code)
      val message = resources.getString(R.string.copied_snackbar, code)
      scope.launch {
        snackbarHostState.showSnackbar(message)
      }
    },
    onToggleAutoRefresh = viewModel::setAutoRefresh,
    onOpenSignIn = onOpenSignIn,
    onOpenSettings = onOpenSettings,
    onOpenLanguagePicker = { showLanguageDialog = true },
    onDismissError = viewModel::clearError,
    onDismissDialedNumber = onDismissDialedNumber,
    modifier = modifier,
  )

  if (showLanguageDialog) {
    val selectedTag = AppLanguages.currentSelectedTag()
    LanguagePickerDialog(
      selectedTag = selectedTag,
      onSelectLanguage = { tag ->
        showLanguageDialog = false
        AppLanguages.applyLanguage(tag)
      },
      onDismiss = { showLanguageDialog = false },
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MainScreenContent(
  uiState: MainUiState,
  dialedNumber: String?,
  snackbarHostState: SnackbarHostState,
  onGenerateClick: () -> Unit,
  onCopyCode: (String) -> Unit,
  onToggleAutoRefresh: (Boolean) -> Unit,
  onOpenSignIn: () -> Unit,
  onOpenSettings: () -> Unit,
  onOpenLanguagePicker: () -> Unit,
  onDismissError: () -> Unit,
  onDismissDialedNumber: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Scaffold(
    modifier = modifier.fillMaxSize(),
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    topBar = {
      CenterAlignedTopAppBar(
        title = {},
        navigationIcon = {
          IconButton(onClick = onOpenLanguagePicker) {
            Icon(
              imageVector = Icons.Outlined.Language,
              contentDescription = stringResource(R.string.language_content_desc),
            )
          }
        },
        actions = {
          IconButton(onClick = onOpenSettings) {
            Icon(
              imageVector = Icons.Outlined.Settings,
              contentDescription = stringResource(R.string.settings_content_desc),
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.surface,
        ),
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .consumeWindowInsets(innerPadding),
    ) {
      if (!uiState.isAuthenticated) {
        // Unauthenticated state - scrollable with spaced layout
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          AnimatedVisibility(visible = !dialedNumber.isNullOrBlank()) {
            dialedNumber?.let { number ->
              DialerIntentBanner(
                dialedNumber = number,
                onDismiss = onDismissDialedNumber,
              )
            }
          }

          AnimatedVisibility(visible = uiState.error != null) {
            uiState.error?.let { uiError ->
              val errorText = when (uiError) {
                is UiError.Resource -> stringResource(uiError.resId)
                is UiError.Message -> uiError.text
              }
              Card(
                colors = CardDefaults.cardColors(
                  containerColor = MaterialTheme.colorScheme.errorContainer,
                ),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(16.dp)) {
                  Text(
                    text = errorText,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    style = MaterialTheme.typography.bodyMedium,
                  )
                  Spacer(modifier = Modifier.height(8.dp))
                  Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                    TextButton(onClick = onDismissError) {
                      Text(
                        stringResource(R.string.dismiss),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                      )
                    }
                    if (!uiState.isAuthenticated || errorText.contains("401") || errorText.contains("403")) {
                      TextButton(onClick = onOpenSignIn) {
                        Text(
                          stringResource(R.string.sign_in),
                          color = MaterialTheme.colorScheme.onErrorContainer,
                        )
                      }
                    }
                  }
                }
              }
            }
          }

          UnauthenticatedCard(
            onOpenSignIn = onOpenSignIn,
            onOpenSettings = onOpenSettings,
          )
        }
      } else {
        // Authenticated state - centered vertically using Box with scroll
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .verticalScroll(rememberScrollState()),
          contentAlignment = Alignment.Center,
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(top = 0.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            AnimatedVisibility(visible = !dialedNumber.isNullOrBlank()) {
              dialedNumber?.let { number ->
                DialerIntentBanner(
                  dialedNumber = number,
                  onDismiss = onDismissDialedNumber,
                )
              }
            }

            AnimatedVisibility(visible = uiState.error != null) {
              uiState.error?.let { uiError ->
                val errorText = when (uiError) {
                  is UiError.Resource -> stringResource(uiError.resId)
                  is UiError.Message -> uiError.text
                }
                Card(
                  colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                  ),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                      text = errorText,
                      color = MaterialTheme.colorScheme.onErrorContainer,
                      style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                      TextButton(onClick = onDismissError) {
                        Text(
                          stringResource(R.string.dismiss),
                          color = MaterialTheme.colorScheme.onErrorContainer,
                        )
                      }
                      if (!uiState.isAuthenticated || errorText.contains("401") || errorText.contains("403")) {
                        TextButton(onClick = onOpenSignIn) {
                          Text(
                            stringResource(R.string.sign_in),
                            color = MaterialTheme.colorScheme.onErrorContainer,
                          )
                        }
                      }
                    }
                  }
                }
              }
            }

            AccessCodeCard(
              uiState = uiState,
              onGenerateClick = onGenerateClick,
              onCopyCode = onCopyCode,
              onToggleAutoRefresh = onToggleAutoRefresh,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun DialerIntentBanner(
  dialedNumber: String,
  onDismiss: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.tertiaryContainer,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.weight(1f),
      ) {
        Icon(
          imageVector = Icons.Outlined.Call,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onTertiaryContainer,
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
          Text(
            text = stringResource(R.string.dialer_banner_title, dialedNumber),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onTertiaryContainer,
          )
          Text(
            text = stringResource(R.string.dialer_banner_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onTertiaryContainer,
          )
        }
      }
      TextButton(onClick = onDismiss) {
        Text(
          text = stringResource(R.string.dismiss),
          color = MaterialTheme.colorScheme.onTertiaryContainer,
        )
      }
    }
  }
}

@Composable
private fun UnauthenticatedCard(
  onOpenSignIn: () -> Unit,
  onOpenSettings: () -> Unit,
) {
  Card(
    shape = RoundedCornerShape(24.dp),
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Icon(
        imageVector = Icons.AutoMirrored.Outlined.Login,
        contentDescription = null,
        modifier = Modifier.size(40.dp),
        tint = MaterialTheme.colorScheme.primary,
      )
      Text(
        text = stringResource(R.string.connect_title),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        textAlign = TextAlign.Center,
      )
      Text(
        text = stringResource(R.string.connect_desc),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Button(
        onClick = onOpenSignIn,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Icon(Icons.AutoMirrored.Outlined.Login, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text(stringResource(R.string.sign_in_with_google))
      }
      OutlinedButton(
        onClick = onOpenSettings,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(stringResource(R.string.paste_cookies_manually))
      }
    }
  }
}

@Composable
private fun AccessCodeCard(
  uiState: MainUiState,
  onGenerateClick: () -> Unit,
  onCopyCode: (String) -> Unit,
  onToggleAutoRefresh: (Boolean) -> Unit,
) {
  val activeCode = uiState.activeCode
  val animatedProgress by animateFloatAsState(
    targetValue = uiState.progressFraction,
    label = "code_validity_progress",
  )

  Card(
    shape = RoundedCornerShape(24.dp),
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
    ),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {

      if (uiState.isLoading && activeCode == null) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(96.dp),
          contentAlignment = Alignment.Center,
        ) {
          CircularProgressIndicator()
        }
      } else if (activeCode != null) {
        Surface(
          onClick = { onCopyCode(activeCode.code) },
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surface,
          tonalElevation = 2.dp,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(vertical = 20.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text = formatCode(activeCode.code),
              style = MaterialTheme.typography.displayMedium.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                letterSpacing = 4.sp,
              ),
              color = if (uiState.isExpired) {
                MaterialTheme.colorScheme.outline
              } else {
                MaterialTheme.colorScheme.onSurface
              },
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Outlined.ContentCopy,
                contentDescription = stringResource(R.string.copy_content_desc),
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.primary,
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = stringResource(R.string.tap_to_copy),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }

        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = stringResource(
                if (uiState.isExpired) R.string.code_expired else R.string.expires_in
              ),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = formatRemainingTime(uiState.remainingMillis),
              style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold,
              ),
              color = if (uiState.remainingMillis in 1..30_000) {
                MaterialTheme.colorScheme.error
              } else {
                MaterialTheme.colorScheme.onSurface
              },
            )
          }
          LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
              .fillMaxWidth()
              .height(8.dp),
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
          )
        }
      } else {
        Text(
          text = stringResource(R.string.no_active_code),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Button(
          onClick = onGenerateClick,
          enabled = !uiState.isLoading,
          modifier = Modifier.weight(1f),
        ) {
          if (uiState.isLoading) {
            CircularProgressIndicator(
              modifier = Modifier.size(18.dp),
              strokeWidth = 2.dp,
              color = MaterialTheme.colorScheme.onPrimary,
            )
          } else {
            Icon(Icons.Outlined.Refresh, contentDescription = null)
          }
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            stringResource(
              if (activeCode == null) R.string.generate_code else R.string.refresh_code
            )
          )
        }

        if (activeCode != null) {
          FilledTonalButton(onClick = { onCopyCode(activeCode.code) }) {
            Icon(Icons.Outlined.ContentCopy, contentDescription = null)
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(R.string.copy))
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.auto_refresh_title),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
          )
          Text(
            text = stringResource(R.string.auto_refresh_desc),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Switch(
          checked = uiState.autoRefresh,
          onCheckedChange = onToggleAutoRefresh,
        )
      }
    }
  }
}

internal fun formatCode(code: String): String {
  return if (code.length == 6) {
    "${code.substring(0, 3)} ${code.substring(3)}"
  } else {
    code
  }
}

internal fun formatRemainingTime(remainingMillis: Long): String {
  val totalSeconds = (remainingMillis.coerceAtLeast(0L) + 999L) / 1000L
  val hours = totalSeconds / 3600L
  val minutes = (totalSeconds % 3600L) / 60L
  val seconds = totalSeconds % 60L
  return if (hours > 0L) {
    "%d:%02d:%02d".format(hours, minutes, seconds)
  } else {
    "%02d:%02d".format(minutes, seconds)
  }
}

private fun copyToClipboard(context: Context, code: String) {
  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
  clipboard.setPrimaryClip(ClipData.newPlainText("Parent Access Code", code))
}

@Preview(name = "Active Code Light", showSystemUi = true)
@Composable
private fun MainScreenActivePreview() {
  FLOTPTheme {
    MainScreenContent(
      uiState = MainUiState(
        session = AuthSession(
          cookies = "SAPISID=preview_token",
          accountLabel = "Google Web Session",
        ),
        activeCode = ParentAccessCodeResult(
          code = "195763",
          validDurationSeconds = 3567L,
          validDurationNanos = 319805000,
          fetchedAtEpochMillis = 0L,
          expiresAtEpochMillis = 3567319L,
        ),
        remainingMillis = 2_450_000L,
      ),
      dialedNumber = null,
      snackbarHostState = SnackbarHostState(),
      onGenerateClick = {},
      onCopyCode = {},
      onToggleAutoRefresh = {},
      onOpenSignIn = {},
      onOpenSettings = {},
      onOpenLanguagePicker = {},
      onDismissError = {},
      onDismissDialedNumber = {},
    )
  }
}

@Preview(name = "Signed Out Dark", showSystemUi = true)
@Composable
private fun MainScreenSignedOutPreview() {
  FLOTPTheme(darkTheme = true) {
    MainScreenContent(
      uiState = MainUiState(),
      dialedNumber = null,
      snackbarHostState = SnackbarHostState(),
      onGenerateClick = {},
      onCopyCode = {},
      onToggleAutoRefresh = {},
      onOpenSignIn = {},
      onOpenSettings = {},
      onOpenLanguagePicker = {},
      onDismissError = {},
      onDismissDialedNumber = {},
    )
  }
}
