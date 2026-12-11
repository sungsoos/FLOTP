package com.flotp.app.ui.auth

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.FlashOn
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flotp.app.R
import com.flotp.app.data.AuthSession
import com.flotp.app.data.SapisidAuth
import com.flotp.app.data.SessionRepository
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import kotlinx.coroutines.flow.asStateFlow

// ZXing intent action for barcode scanning
private const val ZXING_SCAN_ACTION = "com.google.zxing.client.android.SCAN"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QRCodeScannerScreen(
  sessionRepository: SessionRepository,
  onBack: () -> Unit,
  onQrScanned: (String) -> Boolean,
  modifier: Modifier = Modifier,
) {
  val resources = LocalResources.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  fun parseCookiesFromQrCode(qrContent: String): Boolean {
    val cookies = qrContent.trim()
    if (cookies.isBlank()) return false

    val hasSapisid = SapisidAuth.extractSapisid(cookies) != null
    if (!hasSapisid) return false

    sessionRepository.updateCookies(
      cookies = cookies,
      accountLabel = resources.getString(R.string.qr_code_session),
    )
    return true
  }

  val qrCodeScannerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.StartActivityForResult(),
  ) { result ->
    if (result.resultCode == Activity.RESULT_OK) {
      val data = result.data
      if (data != null) {
        val qrContent = data.getStringExtra("SCAN_RESULT")
        if (qrContent != null) {
          val success = parseCookiesFromQrCode(qrContent)
          scope.launch {
            if (success) {
              snackbarHostState.showSnackbar(resources.getString(R.string.qr_code_success))
              onQrScanned("")
            } else {
              snackbarHostState.showSnackbar(resources.getString(R.string.qr_code_invalid))
            }
          }
        }
      }
    }
  }

  val appContext = LocalContext.current
  Scaffold(
    modifier = Modifier.fillMaxSize(),
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    topBar = {
      TopAppBar(
        title = { Text(stringResource(R.string.scan_qr_code)) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(
              imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
              contentDescription = stringResource(R.string.back_content_desc),
            )
          }
        },
        actions = {
          IconButton(onClick = {
            val intent = Intent(ZXING_SCAN_ACTION).apply {
              putExtra("SCAN_MODE", "QR_CODE_MODE")
            }
            if (intent.resolveActivity(appContext.packageManager) != null) {
              qrCodeScannerLauncher.launch(intent)
            } else {
              scope.launch {
                snackbarHostState.showSnackbar(resources.getString(R.string.qr_scanner_not_available))
              }
            }
          }) {
            Icon(
              imageVector = Icons.Outlined.QrCodeScanner,
              contentDescription = stringResource(R.string.scan_qr_code),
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
        .consumeWindowInsets(innerPadding),
      verticalArrangement = Arrangement.spacedBy(16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Scanning frame placeholder
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(240.dp)
          .padding(16.dp)
      ) {
        Box(
          modifier = Modifier
            .size(240.dp)
            .padding(16.dp)
            .background(
              Color.Transparent,
              shape = RoundedCornerShape(16.dp)
            )
            .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
        ) {
          // Corner indicators
          Box(modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
          ) {
            // Top-left
            Box(modifier = Modifier
              .align(Alignment.TopStart)
              .size(40.dp)
              .border(4.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp))
            )
            // Top-right
            Box(modifier = Modifier
              .align(Alignment.TopEnd)
              .size(40.dp)
              .border(4.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp))
            )
            // Bottom-left
            Box(modifier = Modifier
              .align(Alignment.BottomStart)
              .size(40.dp)
              .border(4.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp))
            )
            // Bottom-right
            Box(modifier = Modifier
              .align(Alignment.BottomEnd)
              .size(40.dp)
              .border(4.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp))
            )
          }
        }
      }

      Text(
        text = stringResource(R.string.qr_scanner_instruction),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(horizontal = 24.dp)
      )

      Spacer(modifier = Modifier.weight(1f))

      // Bottom controls
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Button(
          onClick = { onBack() },
          modifier = Modifier.weight(1f).height(56.dp),
          colors = androidx.compose.material3.ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface,
          ),
        ) {
          Text(stringResource(R.string.cancel))
        }

        Button(
          onClick = { /* Switch camera - not implemented */ },
          modifier = Modifier.weight(1f).height(56.dp),
        ) {
          Text(stringResource(R.string.switch_camera))
        }
      }
    }
  }
}

@Preview(name = "QR Code Scanner Light", showSystemUi = true)
@Composable
fun QRCodeScannerPreview() {
  androidx.compose.material3.MaterialTheme {
    QRCodeScannerScreen(
      sessionRepository = object : SessionRepository {
        override val session: kotlinx.coroutines.flow.StateFlow<com.flotp.app.data.AuthSession> = kotlinx.coroutines.flow.MutableStateFlow(com.flotp.app.data.AuthSession()).asStateFlow()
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
      onBack = {},
      onQrScanned = { true },
    )
  }
}

@Preview(name = "QR Code Scanner Dark", showSystemUi = true)
@Composable
fun QRCodeScannerDarkPreview() {
  androidx.compose.material3.MaterialTheme {
    QRCodeScannerScreen(
      sessionRepository = object : SessionRepository {
        override val session: kotlinx.coroutines.flow.StateFlow<com.flotp.app.data.AuthSession> = kotlinx.coroutines.flow.MutableStateFlow(com.flotp.app.data.AuthSession()).asStateFlow()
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
      onBack = {},
      onQrScanned = { true },
    )
  }
}
