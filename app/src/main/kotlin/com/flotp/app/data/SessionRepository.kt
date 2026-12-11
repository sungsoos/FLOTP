package com.flotp.app.data

import android.content.Context
import android.content.SharedPreferences
import android.webkit.CookieManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

interface SessionRepository {
  val session: StateFlow<AuthSession>
  fun updateCookies(cookies: String, accountLabel: String = session.value.accountLabel)
  fun updateSettings(authUser: String, apiKey: String)
  fun syncFromWebViewCookies(): Boolean
  fun clearSession()
  val dynamicColorEnabled: Boolean
  fun setDynamicColorEnabled(enabled: Boolean)
  val apiBaseUrl: String
  fun setApiBaseUrl(url: String)
  val userAgent: String
  fun setUserAgent(userAgent: String)
}

class SharedPrefsSessionRepository(context: Context) : SessionRepository {
  private val prefs: SharedPreferences =
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  private val _session = MutableStateFlow(loadSession())
  override val session: StateFlow<AuthSession> = _session.asStateFlow()

  override val dynamicColorEnabled: Boolean
    get() = prefs.getBoolean(KEY_DYNAMIC_COLOR, true)

  override fun setDynamicColorEnabled(enabled: Boolean) {
    prefs.edit().putBoolean(KEY_DYNAMIC_COLOR, enabled).apply()
  }

  override val apiBaseUrl: String
    get() = prefs.getString(KEY_API_BASE_URL, AuthSession.FAMILY_LINK_ORIGIN) ?: AuthSession.FAMILY_LINK_ORIGIN

  override fun setApiBaseUrl(url: String) {
    prefs.edit().putString(KEY_API_BASE_URL, url).apply()
  }

  override val userAgent: String
    get() = prefs.getString(KEY_USER_AGENT, "").orEmpty()

  override fun setUserAgent(userAgent: String) {
    prefs.edit().putString(KEY_USER_AGENT, userAgent).apply()
  }

  private fun loadSession(): AuthSession {
    return AuthSession(
      cookies = prefs.getString(KEY_COOKIES, "").orEmpty(),
      authUser = prefs.getString(KEY_AUTH_USER, "0").orEmpty().ifBlank { "0" },
      apiKey = prefs.getString(KEY_API_KEY, AuthSession.DEFAULT_API_KEY).orEmpty(),
      accountLabel = prefs.getString(KEY_ACCOUNT_LABEL, "").orEmpty(),
    )
  }

  override fun updateCookies(cookies: String, accountLabel: String) {
    val cleaned = SapisidAuth.mergeCookieStrings(cookies)
    prefs.edit()
      .putString(KEY_COOKIES, cleaned)
      .putString(KEY_ACCOUNT_LABEL, accountLabel)
      .apply()
    _session.value = _session.value.copy(cookies = cleaned, accountLabel = accountLabel)
  }

  override fun updateSettings(authUser: String, apiKey: String) {
    val cleanUser = authUser.trim().ifBlank { "0" }
    val cleanKey = apiKey.trim()
    prefs.edit()
      .putString(KEY_AUTH_USER, cleanUser)
      .putString(KEY_API_KEY, cleanKey)
      .apply()
    _session.value = _session.value.copy(authUser = cleanUser, apiKey = cleanKey)
  }

  override fun syncFromWebViewCookies(): Boolean {
    val cm = CookieManager.getInstance()
    val merged = SapisidAuth.mergeCookieStrings(
      cm.getCookie("https://google.com"),
      cm.getCookie("https://accounts.google.com"),
      cm.getCookie("https://familylink.google.com"),
      cm.getCookie("https://kidsmanagement-pa.clients6.google.com"),
    )
    return if (SapisidAuth.extractSapisid(merged) != null) {
      updateCookies(merged, accountLabel = "Google Web Session")
      true
    } else {
      false
    }
  }

  override fun clearSession() {
    runCatching {
      CookieManager.getInstance().removeAllCookies(null)
      CookieManager.getInstance().flush()
    }
    prefs.edit()
      .remove(KEY_COOKIES)
      .remove(KEY_ACCOUNT_LABEL)
      .apply()
    _session.value = _session.value.copy(cookies = "", accountLabel = "")
  }

  companion object {
    private const val PREFS_NAME = "flotp_session_prefs"
    private const val KEY_COOKIES = "cookies"
    private const val KEY_AUTH_USER = "auth_user"
    private const val KEY_API_KEY = "api_key"
    private const val KEY_ACCOUNT_LABEL = "account_label"
    private const val KEY_DYNAMIC_COLOR = "dynamic_color_enabled"
    private const val KEY_API_BASE_URL = "api_base_url"
    private const val KEY_USER_AGENT = "user_agent"
  }
}