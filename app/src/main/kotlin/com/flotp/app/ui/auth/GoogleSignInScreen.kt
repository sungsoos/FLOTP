package com.flotp.app.ui.auth

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.webkit.CookieManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.foundation.layout.width
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.flotp.app.R
import com.flotp.app.data.AuthSession
import com.flotp.app.data.SapisidAuth
import com.flotp.app.data.SessionRepository
import kotlinx.coroutines.launch

@SuppressLint("SetJavaScriptEnabled")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoogleSignInScreen(
  sessionRepository: SessionRepository,
  onSignedIn: () -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var isPageLoading by remember { mutableStateOf(true) }
  var hasCapturedSession by remember { mutableStateOf(false) }
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val resources = LocalResources.current

  fun tryCaptureCookies(autoReturn: Boolean) {
    if (hasCapturedSession) return
    CookieManager.getInstance().flush()
    val captured = sessionRepository.syncFromWebViewCookies()
    if (captured) {
      hasCapturedSession = true
      onSignedIn()
    } else if (!autoReturn) {
      val msg = resources.getString(R.string.sign_in_incomplete_snackbar)
      scope.launch {
        snackbarHostState.showSnackbar(msg)
      }
    }
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    topBar = {
      TopAppBar(
        title = { Text(stringResource(R.string.sign_in_screen_title)) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(
              imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
              contentDescription = stringResource(R.string.back_content_desc),
            )
          }
        },
        actions = {
          TextButton(onClick = { tryCaptureCookies(autoReturn = false) }) {
            Icon(Icons.Outlined.Check, contentDescription = null)
            Text(stringResource(R.string.done))
          }
        },
      )
    },
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .consumeWindowInsets(innerPadding),
    ) {
      if (isPageLoading) {
        LinearProgressIndicator(
          modifier = Modifier.fillMaxWidth(),
          color = MaterialTheme.colorScheme.primary,
        )
      }

      AndroidView(
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f),
        factory = { viewContext ->
          WebView(viewContext).apply {
            val cm = CookieManager.getInstance()
            cm.setAcceptCookie(true)
            cm.setAcceptThirdPartyCookies(this, true)

            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true

            webViewClient = object : WebViewClient() {
              override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?,
              ): Boolean = false

              override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                isPageLoading = true
              }

              override fun onPageFinished(view: WebView?, url: String?) {
                isPageLoading = false
                if (url != null && url.startsWith(AuthSession.FAMILY_LINK_ORIGIN)) {
                  tryCaptureCookies(autoReturn = true)
                }
              }
            }

            loadUrl("${AuthSession.FAMILY_LINK_ORIGIN}/")
          }
        },
      )
      Spacer(modifier = Modifier.padding(16.dp))
    }
  }
}
