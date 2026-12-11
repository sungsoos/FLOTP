package com.flotp.app.data

data class ParentAccessCodeResult(
  val code: String,
  val validDurationSeconds: Long,
  val validDurationNanos: Int,
  val fetchedAtEpochMillis: Long,
  val expiresAtEpochMillis: Long,
) {
  val totalValidityMillis: Long
    get() = (validDurationSeconds * 1_000L) + (validDurationNanos / 1_000_000L)
}

data class AuthSession(
  val cookies: String = "",
  val authUser: String = "0",
  val apiKey: String = DEFAULT_API_KEY,
  val clientVersionHeader: String = DEFAULT_CLIENT_VERSION_HEADER,
  val accountLabel: String = "",
) {
  val isConfigured: Boolean
    get() = SapisidAuth.extractSapisid(cookies) != null

  companion object {
    const val FAMILY_LINK_ORIGIN = "https://familylink.google.com"
    const val DEFAULT_API_KEY = "AIzaSyAQb1gupaJhY3CXQy2xmTwJMcjmot3M2hw"
    const val DEFAULT_CLIENT_VERSION_HEADER =
      "Kj4KLzIuMTEwLjAuMjAyNnc0Ny5mYW1pbHlsaW5rLndlYl8yMDI2MTExNi4wNF9SQzAwEAoiCQoHZmFtbGluaw=="
  }
}

class MissingAuthCookieException(message: String) : IllegalStateException(message)

class ApiHttpException(val statusCode: Int, message: String) : RuntimeException(message)
