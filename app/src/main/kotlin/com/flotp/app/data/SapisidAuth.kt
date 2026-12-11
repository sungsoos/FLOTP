package com.flotp.app.data

import java.security.MessageDigest

object SapisidAuth {

  fun parseCookieMap(cookieHeader: String): Map<String, String> {
    if (cookieHeader.isBlank()) return emptyMap()
    val result = LinkedHashMap<String, String>()
    cookieHeader.split(";").forEach { part ->
      val trimmed = part.trim()
      if (trimmed.isNotEmpty()) {
        val eqIdx = trimmed.indexOf('=')
        if (eqIdx > 0) {
          val name = trimmed.substring(0, eqIdx).trim()
          val value = trimmed.substring(eqIdx + 1).trim()
          if (name.isNotEmpty() && value.isNotEmpty()) {
            result[name] = value
          }
        }
      }
    }
    return result
  }

  fun mergeCookieStrings(vararg cookieHeaders: String?): String {
    val merged = LinkedHashMap<String, String>()
    cookieHeaders.forEach { header ->
      if (!header.isNullOrBlank()) {
        merged.putAll(parseCookieMap(header))
      }
    }
    return merged.entries.joinToString("; ") { (k, v) -> "$k=$v" }
  }

  fun extractSapisid(cookieHeader: String): String? {
    val map = parseCookieMap(cookieHeader)
    return map["SAPISID"]
      ?: map["__Secure-3PAPISID"]
      ?: map["__Secure-1PAPISID"]
  }

  fun sha1Hex(input: String): String {
    val digest = MessageDigest.getInstance("SHA-1").digest(input.toByteArray(Charsets.UTF_8))
    val sb = StringBuilder(digest.size * 2)
    for (byte in digest) {
      val v = byte.toInt() and 0xFF
      sb.append(HEX_CHARS[v ushr 4])
      sb.append(HEX_CHARS[v and 0x0F])
    }
    return sb.toString()
  }

  fun generateSapisidHash(
    sapisid: String,
    origin: String = AuthSession.FAMILY_LINK_ORIGIN,
    timestampMillis: Long = System.currentTimeMillis(),
  ): String {
    val hash = sha1Hex("$timestampMillis $sapisid $origin")
    return "SAPISIDHASH ${timestampMillis}_$hash"
  }

  fun buildAuthorizationHeader(
    cookieHeader: String,
    origin: String = AuthSession.FAMILY_LINK_ORIGIN,
    timestampMillis: Long = System.currentTimeMillis(),
  ): String {
    val map = parseCookieMap(cookieHeader)
    val sapisid = map["SAPISID"] ?: map["__Secure-3PAPISID"] ?: map["__Secure-1PAPISID"]
      ?: throw MissingAuthCookieException(
        "Missing SAPISID / __Secure-3PAPISID cookie. Sign in to Family Link or paste your Google cookies."
      )
    val tokens = mutableListOf(generateSapisidHash(sapisid, origin, timestampMillis))
    map["__Secure-1PAPISID"]?.let { p1 ->
      tokens.add("SAPISID1PHASH ${timestampMillis}_${sha1Hex("$timestampMillis $p1 $origin")}")
    }
    map["__Secure-3PAPISID"]?.let { p3 ->
      tokens.add("SAPISID3PHASH ${timestampMillis}_${sha1Hex("$timestampMillis $p3 $origin")}")
    }
    return tokens.joinToString(" ")
  }

  fun buildRpcHttpHeaders(
    session: AuthSession,
    origin: String = AuthSession.FAMILY_LINK_ORIGIN,
    timestampMillis: Long = System.currentTimeMillis(),
  ): String {
    val authHeader = buildAuthorizationHeader(session.cookies, origin, timestampMillis)
    val lines = mutableListOf(
      "Content-Type:application/json+protobuf",
      "X-Goog-AuthUser:${session.authUser.ifBlank { "0" }}",
      "Authorization:$authHeader",
      "X-Goog-Api-Key:${session.apiKey}",
    )
    if (session.clientVersionHeader.isNotBlank()) {
      lines.add("x-goog-ext-223261916-bin:${session.clientVersionHeader}")
    }
    return lines.joinToString("\r\n", postfix = "\r\n")
  }

  private val HEX_CHARS = charArrayOf(
    '0', '1', '2', '3', '4', '5', '6', '7',
    '8', '9', 'a', 'b', 'c', 'd', 'e', 'f',
  )
}
