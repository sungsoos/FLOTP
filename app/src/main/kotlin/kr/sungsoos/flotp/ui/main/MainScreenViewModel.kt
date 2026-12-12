package kr.sungsoos.flotp.ui.main

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kr.sungsoos.flotp.R
import kr.sungsoos.flotp.data.AuthSession
import kr.sungsoos.flotp.data.FamilyLinkApi
import kr.sungsoos.flotp.data.OkHttpFamilyLinkApi
import kr.sungsoos.flotp.data.ParentAccessCodeResult
import kr.sungsoos.flotp.data.SessionRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface UiError {
  data class Resource(@StringRes val resId: Int) : UiError
  data class Message(val text: String) : UiError
}

data class MainUiState(
  val session: AuthSession = AuthSession(),
  val activeCode: ParentAccessCodeResult? = null,
  val remainingMillis: Long = 0L,
  val isLoading: Boolean = false,
  val error: UiError? = null,
  val autoRefresh: Boolean = true,
) {
  val isAuthenticated: Boolean
    get() = session.isConfigured

  val isExpired: Boolean
    get() = activeCode != null && remainingMillis <= 0L

  val progressFraction: Float
    get() {
      if (activeCode == null) return 0f
      // Always use 60 minutes (3600 seconds = 3,600,000 ms) as max for progress bar
      val maxMillis = 60 * 60 * 1000L
      return (remainingMillis.toFloat() / maxMillis.toFloat()).coerceIn(0f, 1f)
    }
}

class MainScreenViewModel(
  private val sessionRepository: SessionRepository,
  private val api: FamilyLinkApi = OkHttpFamilyLinkApi(),
  private val clockMillis: () -> Long = { System.currentTimeMillis() },
) : ViewModel() {

  private val _uiState = MutableStateFlow(MainUiState(session = sessionRepository.session.value))
  val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

  private var tickerJob: Job? = null
  private var autoRefreshTriggeredForCurrentCode = false

  init {
    viewModelScope.launch {
      sessionRepository.session.collect { newSession ->
        val wasConfigured = _uiState.value.session.isConfigured
        _uiState.update { state ->
          if (!newSession.isConfigured) {
            tickerJob?.cancel()
            state.copy(
              session = newSession,
              activeCode = null,
              remainingMillis = 0L,
              error = null,
            )
          } else {
            state.copy(session = newSession, error = null)
          }
        }
        if (newSession.isConfigured && (!wasConfigured || _uiState.value.activeCode == null)) {
          generateCode()
        }
      }
    }
  }

  fun generateCode() {
    val currentSession = sessionRepository.session.value
    if (!currentSession.isConfigured) {
      _uiState.update {
        it.copy(
          isLoading = false,
          error = UiError.Resource(R.string.error_missing_auth),
        )
      }
      return
    }
    if (_uiState.value.isLoading) return

    viewModelScope.launch {
      _uiState.update { it.copy(isLoading = true, error = null) }
      val result = api.generateParentAccessCode(currentSession)
      result.fold(
        onSuccess = { codeResult ->
          autoRefreshTriggeredForCurrentCode = false
          val remaining = (codeResult.expiresAtEpochMillis - clockMillis()).coerceAtLeast(0L)
          _uiState.update {
            it.copy(
              activeCode = codeResult,
              remainingMillis = remaining,
              isLoading = false,
              error = null,
            )
          }
          startCountdown(codeResult)
        },
        onFailure = { throwable ->
          val uiError = throwable.message
            ?.takeIf { it.isNotBlank() }
            ?.let { UiError.Message(it) }
            ?: UiError.Resource(R.string.error_generate_failed)
          _uiState.update {
            it.copy(
              isLoading = false,
              error = uiError,
            )
          }
        },
      )
    }
  }

  fun setAutoRefresh(enabled: Boolean) {
    _uiState.update { it.copy(autoRefresh = enabled) }
  }

  fun clearError() {
    _uiState.update { it.copy(error = null) }
  }

  fun signOut() {
    tickerJob?.cancel()
    sessionRepository.clearSession()
  }

  private fun startCountdown(codeResult: ParentAccessCodeResult) {
    tickerJob?.cancel()
    tickerJob = viewModelScope.launch {
      while (true) {
        val remaining = (codeResult.expiresAtEpochMillis - clockMillis()).coerceAtLeast(0L)
        _uiState.update { it.copy(remainingMillis = remaining) }
        if (remaining <= 0L) {
          if (_uiState.value.autoRefresh && !autoRefreshTriggeredForCurrentCode) {
            autoRefreshTriggeredForCurrentCode = true
            // Refresh 3 times at 0s, 1s, 5s intervals from expiration
            val refreshDelays = longArrayOf(0L, 1000L, 5000L)
            for (i in refreshDelays.indices) {
              if (i > 0) {
                delay(refreshDelays[i] - refreshDelays[i - 1])
              }
              generateCode()
              // Wait a bit to see if code was generated successfully
              delay(500L)
              if (_uiState.value.activeCode != null && _uiState.value.activeCode!!.fetchedAtEpochMillis > codeResult.fetchedAtEpochMillis) {
                // New code generated successfully, stop retrying
                break
              }
            }
          }
          break
        }
        delay(250L)
      }
    }
  }

  companion object {
    fun factory(
      sessionRepository: SessionRepository,
      api: FamilyLinkApi = OkHttpFamilyLinkApi(),
    ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
      @Suppress("UNCHECKED_CAST")
      override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return MainScreenViewModel(sessionRepository = sessionRepository, api = api) as T
      }
    }
  }
}
