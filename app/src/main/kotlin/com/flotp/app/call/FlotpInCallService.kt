package com.flotp.app.call

import android.content.Intent
import android.telecom.Call
import android.telecom.InCallService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object ActiveCallRegistry {
  private val _currentCall = MutableStateFlow<Call?>(null)
  val currentCall: StateFlow<Call?> = _currentCall.asStateFlow()

  private val _callState = MutableStateFlow(Call.STATE_DISCONNECTED)
  val callState: StateFlow<Int> = _callState.asStateFlow()

  private val _isMuted = MutableStateFlow(false)
  val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

  private val _isSpeakerOn = MutableStateFlow(false)
  val isSpeakerOn: StateFlow<Boolean> = _isSpeakerOn.asStateFlow()

  internal var serviceRef: FlotpInCallService? = null

  fun updateCall(call: Call?, state: Int) {
    _currentCall.value = call
    _callState.value = state
  }

  fun updateAudio(muted: Boolean, speakerOn: Boolean) {
    _isMuted.value = muted
    _isSpeakerOn.value = speakerOn
  }

  fun answer() {
    _currentCall.value?.answer(0)
  }

  fun disconnect() {
    val call = _currentCall.value ?: return
    if (call.state == Call.STATE_RINGING) {
      call.reject(false, null)
    } else {
      call.disconnect()
    }
  }

  fun toggleMute() {
    val next = !_isMuted.value
    serviceRef?.setMuted(next)
    _isMuted.value = next
  }

  fun toggleSpeaker() {
    val next = !_isSpeakerOn.value
    val route = if (next) {
      android.telecom.CallAudioState.ROUTE_SPEAKER
    } else {
      android.telecom.CallAudioState.ROUTE_WIRED_OR_EARPIECE
    }
    @Suppress("DEPRECATION")
    serviceRef?.setAudioRoute(route)
    _isSpeakerOn.value = next
  }
}

class FlotpInCallService : InCallService() {

  private val callCallback = object : Call.Callback() {
    override fun onStateChanged(call: Call, state: Int) {
      ActiveCallRegistry.updateCall(call, state)
    }
  }

  override fun onCreate() {
    super.onCreate()
    ActiveCallRegistry.serviceRef = this
  }

  override fun onDestroy() {
    if (ActiveCallRegistry.serviceRef === this) {
      ActiveCallRegistry.serviceRef = null
    }
    super.onDestroy()
  }

  override fun onCallAdded(call: Call) {
    super.onCallAdded(call)
    call.registerCallback(callCallback)
    @Suppress("DEPRECATION")
    ActiveCallRegistry.updateCall(call, call.state)
    startActivity(
      Intent(this, InCallActivity::class.java).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
      }
    )
  }

  override fun onCallRemoved(call: Call) {
    super.onCallRemoved(call)
    call.unregisterCallback(callCallback)
    if (ActiveCallRegistry.currentCall.value === call) {
      ActiveCallRegistry.updateCall(null, Call.STATE_DISCONNECTED)
    }
  }

  @Suppress("DEPRECATION")
  @Deprecated("Deprecated in Java")
  override fun onCallAudioStateChanged(audioState: android.telecom.CallAudioState) {
    super.onCallAudioStateChanged(audioState)
    ActiveCallRegistry.updateAudio(
      muted = audioState.isMuted,
      speakerOn = (audioState.route and android.telecom.CallAudioState.ROUTE_SPEAKER) != 0,
    )
  }
}
