package com.flotp.app.ui.settings

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flotp.app.R
import com.flotp.app.data.AuthSession
import com.flotp.app.data.SapisidAuth
import com.flotp.app.data.SessionRepository
import com.flotp.app.ui.locale.AppLanguages
import com.flotp.app.ui.locale.LanguagePickerDialog
import com.flotp.app.ui.theme.FLOTPTheme
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@Composable
fun SessionSettingsScreen(
  sessionRepository: SessionRepository,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val session by sessionRepository.session.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val context = LocalContext.current
  val resources = LocalResources.current

  var showLanguageDialog by remember { mutableStateOf(false) }

  val currentLanguageTag = AppLanguages.currentSelectedTag()

  SessionSettingsContent(
    session = session,
    selectedLanguageTag = currentLanguageTag,
    snackbarHostState = snackbarHostState,
    onOpenLanguagePicker = { showLanguageDialog = true },
    onSave = { cookies, authUser, apiKey ->
      sessionRepository.updateSettings(authUser = authUser, apiKey = apiKey)
      if (cookies.isNotBlank()) {
        sessionRepository.updateCookies(
          cookies = cookies,
          accountLabel = resources.getString(R.string.manual_cookie_session),
        )
      }
      if (SapisidAuth.extractSapisid(cookies) == null && cookies.isNotBlank()) {
        val msg = resources.getString(R.string.saved_missing_sapisid)
        scope.launch {
          snackbarHostState.showSnackbar(msg)
        }
      } else {
        onBack()
      }
    },
    onClear = {
      sessionRepository.clearSession()
      val msg = resources.getString(R.string.session_cleared)
      scope.launch {
        snackbarHostState.showSnackbar(msg)
      }
    },
    onBack = onBack,
    sessionRepository = sessionRepository,
    modifier = modifier,
  )

  if (showLanguageDialog) {
    LanguagePickerDialog(
      selectedTag = currentLanguageTag,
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
internal fun SessionSettingsContent(
  session: AuthSession,
  selectedLanguageTag: String?,
  snackbarHostState: SnackbarHostState,
  onOpenLanguagePicker: () -> Unit,
  onSave: (cookies: String, authUser: String, apiKey: String) -> Unit,
  onClear: () -> Unit,
  onBack: () -> Unit,
  sessionRepository: SessionRepository,
  modifier: Modifier = Modifier,
) {
  var cookiesInput by remember(session.cookies) { mutableStateOf(session.cookies) }
  var authUserInput by remember(session.authUser) { mutableStateOf(session.authUser) }
  var apiKeyInput by remember(session.apiKey) { mutableStateOf(session.apiKey) }
  var showAdvanced by remember { mutableStateOf(false) }

  val hasSapisid = remember(cookiesInput) { SapisidAuth.extractSapisid(cookiesInput) != null }
  val languageDisplay = AppLanguages.nativeNameFor(selectedLanguageTag)
    ?: stringResource(R.string.language_match_system)

  Scaffold(
    modifier = modifier.fillMaxSize(),
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    topBar = {
      TopAppBar(
        title = { Text(stringResource(R.string.settings_screen_title)) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(
              imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
              contentDescription = stringResource(R.string.back_content_desc),
            )
          }
        },
      )
    },
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .consumeWindowInsets(innerPadding)
        .imePadding()
        .verticalScroll(rememberScrollState())
        .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
          containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        modifier = Modifier
          .fillMaxWidth()
          .clickable(onClick = onOpenLanguagePicker),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f),
          ) {
            Icon(
              imageVector = Icons.Outlined.Language,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(
                text = stringResource(R.string.language_section_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
              )
              Text(
                text = languageDisplay,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      Text(
        text = stringResource(R.string.settings_instructions),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      OutlinedTextField(
        value = cookiesInput,
        onValueChange = { cookiesInput = it },
        label = { Text(stringResource(R.string.google_cookies_label)) },
        placeholder = { Text(stringResource(R.string.google_cookies_placeholder)) },
        supportingText = {
          Text(
            stringResource(
              when {
                cookiesInput.isBlank() -> R.string.cookies_none
                hasSapisid -> R.string.cookies_detected
                else -> R.string.cookies_missing_sapisid
              }
            )
          )
        },
        isError = cookiesInput.isNotBlank() && !hasSapisid,
        minLines = 4,
        maxLines = 8,
        textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
        modifier = Modifier.fillMaxWidth(),
      )

      OutlinedTextField(
        value = authUserInput,
        onValueChange = { authUserInput = it },
        label = { Text(stringResource(R.string.auth_user_label)) },
        placeholder = { Text("0") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )

      OutlinedTextField(
        value = apiKeyInput,
        onValueChange = { apiKeyInput = it },
        label = { Text(stringResource(R.string.api_key_label)) },
        singleLine = true,
        textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
        modifier = Modifier.fillMaxWidth(),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Button(
          onClick = { onSave(cookiesInput, authUserInput, apiKeyInput) },
          modifier = Modifier.weight(1f),
        ) {
          Text(stringResource(R.string.save))
        }

        OutlinedButton(
          onClick = {
            cookiesInput = ""
            onClear()
          },
        ) {
          Icon(Icons.Outlined.DeleteOutline, contentDescription = null)
          Spacer(modifier = Modifier.width(6.dp))
          Text(stringResource(R.string.clear))
        }
      }
    }
  }
}

@Preview(name = "Session Settings", showSystemUi = true)
@Composable
fun SessionSettingsPreview() {
  FLOTPTheme {
    SessionSettingsContent(
      session = AuthSession(cookies = "SAPISID=sample; SID=sample;"),
      selectedLanguageTag = null,
      snackbarHostState = SnackbarHostState(),
      onOpenLanguagePicker = {},
      onSave = { _, _, _ -> },
      onClear = {},
      onBack = {},
      sessionRepository = object : SessionRepository {
        override val session: kotlinx.coroutines.flow.StateFlow<AuthSession> = kotlinx.coroutines.flow.MutableStateFlow(AuthSession()).asStateFlow()
        override fun updateCookies(cookies: String, accountLabel: String) {}
        override fun updateSettings(authUser: String, apiKey: String) {}
        override fun syncFromWebViewCookies(): Boolean = false
        override fun clearSession() {}
        override val dynamicColorEnabled: Boolean = true
        override fun setDynamicColorEnabled(enabled: Boolean) {}
        override val apiBaseUrl: String = "https://familylink.google.com"
        override fun setApiBaseUrl(url: String) {}
        override val userAgent: String = ""
        override fun setUserAgent(userAgent: String) {}
      },
    )
  }
}