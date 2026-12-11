package com.flotp.app.data

import com.flotp.app.ui.main.MainScreenViewModel
import com.flotp.app.ui.main.UiError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FamilyLinkApiClientTest {

  private val testDispatcher = StandardTestDispatcher()

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun unauthenticatedSession_showsUnauthenticatedStateWithoutError() = runTest {
    val repo = FakeSessionRepository(AuthSession())
    val api = FakeFamilyLinkApi()
    val viewModel = MainScreenViewModel(repo, api)
    advanceUntilIdle()

    val state = viewModel.uiState.value
    assertFalse(state.isAuthenticated)
    assertNull(state.activeCode)
    assertNull(state.error)
    assertEquals(0, api.callCount)
  }

  @Test
  fun authenticatedSession_automaticallyGeneratesParentAccessCode() = runTest {
    val now = 1_000_000L
    val repo = FakeSessionRepository(AuthSession(cookies = "SAPISID=valid_token"))
    val api = FakeFamilyLinkApi(
      nextResult = Result.success(
        ParentAccessCodeResult(
          code = "195763",
          validDurationSeconds = 361L,
          validDurationNanos = 0,
          fetchedAtEpochMillis = now,
          expiresAtEpochMillis = now + 361_000L,
        )
      )
    )
    val viewModel = MainScreenViewModel(repo, api, clockMillis = { now })

    // Run until initial fetch completes and first tick executes
    testDispatcher.scheduler.runCurrent()

    val state = viewModel.uiState.value
    assertTrue(state.isAuthenticated)
    assertEquals("195763", state.activeCode?.code)
    assertEquals(361_000L, state.remainingMillis)
    assertEquals(1, api.callCount)

    // Clean up countdown loop
    viewModel.signOut()
    advanceUntilIdle()
  }

  @Test
  fun apiError_surfacesErrorMessageInUiState() = runTest {
    val repo = FakeSessionRepository(AuthSession(cookies = "SAPISID=valid_token"))
    val api = FakeFamilyLinkApi(
      nextResult = Result.failure(IllegalStateException("Network unavailable"))
    )
    val viewModel = MainScreenViewModel(repo, api)
    advanceUntilIdle()

    val state = viewModel.uiState.value
    assertEquals(UiError.Message("Network unavailable"), state.error)
    assertFalse(state.isLoading)
  }
}

private class FakeSessionRepository(initial: AuthSession) : SessionRepository {
  private val _session = MutableStateFlow(initial)
  override val session: StateFlow<AuthSession> = _session.asStateFlow()

  override fun updateCookies(cookies: String, accountLabel: String) {
    _session.value = _session.value.copy(cookies = cookies, accountLabel = accountLabel)
  }

  override fun updateSettings(authUser: String, apiKey: String) {
    _session.value = _session.value.copy(authUser = authUser, apiKey = apiKey)
  }

  override fun syncFromWebViewCookies(): Boolean = false

  override fun clearSession() {
    _session.value = _session.value.copy(cookies = "", accountLabel = "")
  }

  override val dynamicColorEnabled: Boolean = true
  override fun setDynamicColorEnabled(enabled: Boolean) {}

  override val apiBaseUrl: String = "https://familylink.google.com"
  override fun setApiBaseUrl(url: String) {}

  override val userAgent: String = ""
  override fun setUserAgent(userAgent: String) {}
}

private class FakeFamilyLinkApi(
  var nextResult: Result<ParentAccessCodeResult> = Result.failure(IllegalStateException("Unset")),
) : FamilyLinkApi {
  var callCount = 0

  override suspend fun generateParentAccessCode(
    session: AuthSession
  ): Result<ParentAccessCodeResult> {
    callCount++
    return nextResult
  }
}