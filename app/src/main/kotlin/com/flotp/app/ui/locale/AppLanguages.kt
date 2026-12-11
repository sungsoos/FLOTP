package com.flotp.app.ui.locale

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

data class LanguageOption(
  val tag: String,
  val nativeName: String,
)

object AppLanguages {
  val supported: List<LanguageOption> = listOf(
    LanguageOption(tag = "en", nativeName = "English"),
    LanguageOption(tag = "ko", nativeName = "한국어"),
    LanguageOption(tag = "ja", nativeName = "日本語"),
    LanguageOption(tag = "zh-CN", nativeName = "简体中文"),
    LanguageOption(tag = "zh-TW", nativeName = "繁體中文"),
    LanguageOption(tag = "es", nativeName = "Español"),
    LanguageOption(tag = "fr", nativeName = "Français"),
    LanguageOption(tag = "de", nativeName = "Deutsch"),
    LanguageOption(tag = "pt-BR", nativeName = "Português (Brasil)"),
    LanguageOption(tag = "vi", nativeName = "Tiếng Việt"),
    LanguageOption(tag = "id", nativeName = "Bahasa Indonesia"),
    LanguageOption(tag = "th", nativeName = "ไทย"),
    LanguageOption(tag = "ru", nativeName = "Русский"),
    LanguageOption(tag = "ar", nativeName = "العربية"),
  )

  fun currentSelectedTag(): String? {
    val locales = AppCompatDelegate.getApplicationLocales()
    if (locales.isEmpty) return null
    val first = locales[0] ?: return null
    return normalizeTag(first.toLanguageTag())
  }

  fun normalizeTag(rawTag: String): String? {
    if (rawTag.isBlank()) return null
    val normalized = rawTag.replace('_', '-')
      .let { if (it.equals("in", ignoreCase = true) || it.startsWith("in-", ignoreCase = true)) "id" + it.drop(2) else it }

    // Exact match first (e.g. zh-CN, zh-TW, pt-BR)
    supported.firstOrNull { it.tag.equals(normalized, ignoreCase = true) }?.let { return it.tag }

    // Special script mapping for Chinese
    if (normalized.startsWith("zh-Hans", ignoreCase = true)) return "zh-CN"
    if (normalized.startsWith("zh-Hant", ignoreCase = true)) return "zh-TW"

    // Language-only fallback (e.g. ko-KR -> ko, en-US -> en)
    val base = normalized.substringBefore('-')
    return supported.firstOrNull { it.tag.equals(base, ignoreCase = true) }?.tag
  }

  fun applyLanguage(tag: String?) {
    val list = if (tag.isNullOrBlank()) {
      LocaleListCompat.getEmptyLocaleList()
    } else {
      LocaleListCompat.forLanguageTags(tag)
    }
    AppCompatDelegate.setApplicationLocales(list)
  }

  fun nativeNameFor(tag: String?): String? {
    if (tag == null) return null
    return supported.firstOrNull { it.tag.equals(tag, ignoreCase = true) }?.nativeName
  }
}
