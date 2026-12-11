package com.flotp.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SapisidAuthTest {

  @Test
  fun parseCookieMap_parsesMultipleCookies() {
    val map = SapisidAuth.parseCookieMap("SID=abc; SAPISID=xyz123; __Secure-3PAPISID=p3val")
    assertEquals("abc", map["SID"])
    assertEquals("xyz123", map["SAPISID"])
    assertEquals("p3val", map["__Secure-3PAPISID"])
  }

  @Test
  fun extractSapisid_prefersSapisidThen3PThen1P() {
    assertEquals("s1", SapisidAuth.extractSapisid("SAPISID=s1; __Secure-3PAPISID=s3"))
    assertEquals("s3", SapisidAuth.extractSapisid("__Secure-3PAPISID=s3; __Secure-1PAPISID=s1p"))
    assertEquals("s1p", SapisidAuth.extractSapisid("__Secure-1PAPISID=s1p"))
    assertNull(SapisidAuth.extractSapisid("SID=only_sid"))
  }

  @Test
  fun generateSapisidHash_producesStandardSha1Format() {
    val header = SapisidAuth.generateSapisidHash(
      sapisid = "test_sapisid",
      origin = "https://familylink.google.com",
      timestampMillis = 1796709237860L,
    )
    assertTrue(header.startsWith("SAPISIDHASH 1796709237860_"))
    val digestPart = header.substringAfter("_")
    assertEquals(40, digestPart.length)
    assertEquals(
      SapisidAuth.sha1Hex("1796709237860 test_sapisid https://familylink.google.com"),
      digestPart,
    )
  }

  @Test
  fun buildAuthorizationHeader_includes1PAnd3PHashesWhenPresent() {
    val auth = SapisidAuth.buildAuthorizationHeader(
      cookieHeader = "SAPISID=s0; __Secure-1PAPISID=s1; __Secure-3PAPISID=s3",
      origin = "https://familylink.google.com",
      timestampMillis = 1796709237860L,
    )
    assertTrue(auth.contains("SAPISIDHASH 1796709237860_"))
    assertTrue(auth.contains("SAPISID1PHASH 1796709237860_"))
    assertTrue(auth.contains("SAPISID3PHASH 1796709237860_"))
  }

  @Test(expected = MissingAuthCookieException::class)
  fun buildAuthorizationHeader_throwsWhenMissingSapisid() {
    SapisidAuth.buildAuthorizationHeader("SID=abc")
  }
}
