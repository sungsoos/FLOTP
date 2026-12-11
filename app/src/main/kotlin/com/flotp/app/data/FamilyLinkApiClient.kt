package com.flotp.app.data

import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

interface FamilyLinkApi {
  suspend fun generateParentAccessCode(session: AuthSession): Result<ParentAccessCodeResult>
}

class OkHttpFamilyLinkApi(
  private val client: OkHttpClient = defaultOkHttpClient(),
  private val baseUrl: String = DEFAULT_BASE_URL,
  private val clockMillis: () -> Long = { System.currentTimeMillis() },
) : FamilyLinkApi {

  private val json = Json { ignoreUnknownKeys = true }

  override suspend fun generateParentAccessCode(
    session: AuthSession
  ): Result<ParentAccessCodeResult> = withContext(Dispatchers.IO) {
    runCatching {
      val nowMillis = clockMillis()
      val httpHeadersParam = SapisidAuth.buildRpcHttpHeaders(
        session = session,
        origin = AuthSession.FAMILY_LINK_ORIGIN,
        timestampMillis = nowMillis,
      )

      val url = baseUrl.toHttpUrl()
        .newBuilder()
        .addPathSegments(RPC_PATH)
        .addQueryParameter("\$httpHeaders", httpHeadersParam)
        .build()

      val request = Request.Builder()
        .url(url)
        .post("[]".toRequestBody(TEXT_PLAIN_MEDIA_TYPE))
        .header("Accept", "*/*")
        .header("Content-Type", "text/plain;charset=UTF-8")
        .header("Origin", AuthSession.FAMILY_LINK_ORIGIN)
        .header("Referer", "${AuthSession.FAMILY_LINK_ORIGIN}/")
        .header("Cookie", session.cookies)
        .build()

      client.newCall(request).execute().use { response ->
        val bodyText = response.body?.string().orEmpty()
        if (!response.isSuccessful) {
          val detail = when (response.code) {
            401, 403 -> "Authentication rejected (${response.code}). Your Google session may have expired — sign in again."
            else -> "Server returned HTTP ${response.code}: ${bodyText.take(200)}"
          }
          throw ApiHttpException(response.code, detail)
        }
        parseGenerateParentAccessCodeResponse(bodyText, nowMillis)
      }
    }
  }

  internal fun parseGenerateParentAccessCodeResponse(
    rawJson: String,
    fetchedAtEpochMillis: Long,
  ): ParentAccessCodeResult {
    val root = try {
      json.parseToJsonElement(rawJson).jsonArray
    } catch (e: Exception) {
      throw IOException("Unexpected response format from KidsManagementService: ${rawJson.take(120)}", e)
    }

    if (root.isEmpty()) {
      throw IOException("Empty response array from KidsManagementService")
    }

    val code = (root[0] as? JsonPrimitive)?.content
      ?.takeIf { it.isNotBlank() }
      ?: throw IOException("Missing parent access code in response: ${rawJson.take(120)}")

    var seconds = 3600L
    var nanos = 0
    if (root.size > 1 && root[1] is JsonArray) {
      val durationArr = root[1].jsonArray
      if (durationArr.isNotEmpty()) {
        seconds = durationArr[0].jsonPrimitive.let { prim ->
          prim.longOrNull ?: prim.content.toLongOrNull() ?: 3600L
        }
      }
      if (durationArr.size > 1) {
        nanos = durationArr[1].jsonPrimitive.let { prim ->
          prim.intOrNull ?: prim.content.toIntOrNull() ?: 0
        }
      }
    }

    val validityMillis = (seconds * 1_000L) + (nanos / 1_000_000L)
    return ParentAccessCodeResult(
      code = code,
      validDurationSeconds = seconds,
      validDurationNanos = nanos,
      fetchedAtEpochMillis = fetchedAtEpochMillis,
      expiresAtEpochMillis = fetchedAtEpochMillis + validityMillis,
    )
  }

  companion object {
    const val DEFAULT_BASE_URL = "https://kidsmanagement-pa.clients6.google.com"
    const val RPC_PATH = "\$rpc/google.kidsmanagement.v1.KidsManagementService/GenerateParentAccessCode"
    private val TEXT_PLAIN_MEDIA_TYPE = "text/plain;charset=UTF-8".toMediaType()

    fun defaultOkHttpClient(): OkHttpClient =
      OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()
  }
}
