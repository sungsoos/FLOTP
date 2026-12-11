package com.flotp.app.call

import android.os.Bundle
import android.telecom.Call
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.CallEnd
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.MicOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.flotp.app.R
import com.flotp.app.ui.theme.FLOTPTheme

class InCallActivity : AppCompatActivity() {

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      FLOTPTheme {
        val currentCall by ActiveCallRegistry.currentCall.collectAsStateWithLifecycle()
        val callState by ActiveCallRegistry.callState.collectAsStateWithLifecycle()
        val isMuted by ActiveCallRegistry.isMuted.collectAsStateWithLifecycle()
        val isSpeakerOn by ActiveCallRegistry.isSpeakerOn.collectAsStateWithLifecycle()

        LaunchedEffect(currentCall, callState) {
          if (currentCall == null && callState == Call.STATE_DISCONNECTED) {
            finish()
          }
        }

        val callerLabel = currentCall?.details?.handle?.schemeSpecificPart
          ?.takeIf { it.isNotBlank() }
          ?: stringResource(R.string.in_call_unknown)

        InCallScreen(
          callerLabel = callerLabel,
          callState = callState,
          isMuted = isMuted,
          isSpeakerOn = isSpeakerOn,
          onAnswer = ActiveCallRegistry::answer,
          onDisconnect = {
            ActiveCallRegistry.disconnect()
            finish()
          },
          onToggleMute = ActiveCallRegistry::toggleMute,
          onToggleSpeaker = ActiveCallRegistry::toggleSpeaker,
        )
      }
    }
  }
}

@Composable
private fun InCallScreen(
  callerLabel: String,
  callState: Int,
  isMuted: Boolean,
  isSpeakerOn: Boolean,
  onAnswer: () -> Unit,
  onDisconnect: () -> Unit,
  onToggleMute: () -> Unit,
  onToggleSpeaker: () -> Unit,
) {
  val statusText = when (callState) {
    Call.STATE_RINGING -> stringResource(R.string.in_call_incoming)
    Call.STATE_DIALING, Call.STATE_CONNECTING -> stringResource(R.string.in_call_dialing)
    Call.STATE_ACTIVE -> stringResource(R.string.in_call_connected)
    Call.STATE_DISCONNECTED -> stringResource(R.string.in_call_ended)
    else -> stringResource(R.string.in_call_title)
  }

  Surface(
    modifier = Modifier.fillMaxSize(),
    color = MaterialTheme.colorScheme.background,
  ) {
    Scaffold { innerPadding ->
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .consumeWindowInsets(innerPadding)
          .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.padding(top = 48.dp),
        ) {
          Text(
            text = statusText,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
          )
          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = callerLabel,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
          )
        }

        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 32.dp),
          verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            FilledTonalButton(
              onClick = onToggleMute,
              modifier = Modifier.weight(1f),
            ) {
              Icon(
                imageVector = if (isMuted) Icons.Outlined.MicOff else Icons.Outlined.Mic,
                contentDescription = null,
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(stringResource(R.string.in_call_mute))
            }

            FilledTonalButton(
              onClick = onToggleSpeaker,
              modifier = Modifier.weight(1f),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Outlined.VolumeUp,
                contentDescription = null,
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(stringResource(R.string.in_call_speaker))
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            if (callState == Call.STATE_RINGING) {
              Button(
                onClick = onAnswer,
                modifier = Modifier
                  .weight(1f)
                  .height(56.dp),
              ) {
                Icon(Icons.Outlined.Call, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.in_call_answer))
              }
            }

            Button(
              onClick = onDisconnect,
              colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError,
              ),
              modifier = Modifier
                .weight(1f)
                .height(56.dp),
            ) {
              Icon(Icons.Outlined.CallEnd, contentDescription = null, modifier = Modifier.size(20.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                stringResource(
                  if (callState == Call.STATE_RINGING) R.string.in_call_decline else R.string.in_call_hangup
                )
              )
            }
          }
        }
      }
    }
  }
}
