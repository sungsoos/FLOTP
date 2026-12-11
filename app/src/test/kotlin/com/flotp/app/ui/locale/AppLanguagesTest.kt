package com.flotp.app.ui.locale

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AppLanguagesTest {

  @Test
  fun supportedLanguages_includeKoreanAndUseNativeNames() {
    assertEquals("English", AppLanguages.nativeNameFor("en"))
    assertEquals("한국어", AppLanguages.nativeNameFor("ko"))
    assertEquals("日本語", AppLanguages.nativeNameFor("ja"))
    assertEquals("简体中文", AppLanguages.nativeNameFor("zh-CN"))
    assertEquals("繁體中文", AppLanguages.nativeNameFor("zh-TW"))
    assertEquals("Español", AppLanguages.nativeNameFor("es"))
    assertEquals("Français", AppLanguages.nativeNameFor("fr"))
    assertEquals("Deutsch", AppLanguages.nativeNameFor("de"))
  }

  @Test
  fun normalizeTag_mapsRegionalAndLegacyTags() {
    assertEquals("ko", AppLanguages.normalizeTag("ko-KR"))
    assertEquals("en", AppLanguages.normalizeTag("en-US"))
    assertEquals("zh-CN", AppLanguages.normalizeTag("zh-Hans-CN"))
    assertEquals("zh-TW", AppLanguages.normalizeTag("zh-Hant-TW"))
    assertEquals("pt-BR", AppLanguages.normalizeTag("pt_BR"))
    assertEquals("id", AppLanguages.normalizeTag("in-ID"))
    assertNull(AppLanguages.normalizeTag(""))
  }
}
