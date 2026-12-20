package com.v2ray.ang.enums

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class LanguageTest {

    // This fork ships only AUTO / ENGLISH / CHINA (EN + Simplified Chinese UI).
    // Codes for languages that are not shipped fall back to AUTO; every
    // Chinese tag resolves to CHINA.

    @Test
    fun fromCode_mapsCodesToCorrectLanguages() {
        assertEquals(Language.AUTO, Language.fromCode("auto"))
        assertEquals(Language.ENGLISH, Language.fromCode("en"))
        assertEquals(Language.CHINA, Language.fromCode("zh-rCN"))
        assertEquals(Language.AUTO, Language.fromCode("zh-rTW"))
        assertEquals(Language.AUTO, Language.fromCode("vi"))
        assertEquals(Language.AUTO, Language.fromCode("ru"))
        assertEquals(Language.AUTO, Language.fromCode("fa"))
        assertEquals(Language.AUTO, Language.fromCode("ar"))
        assertEquals(Language.AUTO, Language.fromCode("az"))
        assertEquals(Language.AUTO, Language.fromCode("bn"))
        assertEquals(Language.AUTO, Language.fromCode("bqi-rIR"))
        assertEquals(Language.AUTO, Language.fromCode("pt-rBR"))
        assertEquals(Language.AUTO, Language.fromCode("pt-rPT"))
        assertEquals(Language.AUTO, Language.fromCode("ps"))
        assertEquals(Language.AUTO, Language.fromCode("unknown"))
    }

    @Test
    fun fromLanguageTag_mapsLanguageTagsToCorrectLanguages() {
        assertEquals(Language.AUTO, Language.fromLanguageTag(null))
        assertEquals(Language.AUTO, Language.fromLanguageTag(""))
        assertEquals(Language.ENGLISH, Language.fromLanguageTag("en"))
        assertEquals(Language.ENGLISH, Language.fromLanguageTag("en-US"))
        assertEquals(Language.CHINA, Language.fromLanguageTag("zh-CN"))
        assertEquals(Language.CHINA, Language.fromLanguageTag("zh-rCN"))
        assertEquals(Language.CHINA, Language.fromLanguageTag("zh-Hans"))
        assertEquals(Language.CHINA, Language.fromLanguageTag("zh-TW"))
        assertEquals(Language.CHINA, Language.fromLanguageTag("zh-HK"))
        assertEquals(Language.CHINA, Language.fromLanguageTag("zh-Hant"))
        assertEquals(Language.AUTO, Language.fromLanguageTag("vi"))
        assertEquals(Language.AUTO, Language.fromLanguageTag("ru"))
        assertEquals(Language.AUTO, Language.fromLanguageTag("fa"))
        assertEquals(Language.AUTO, Language.fromLanguageTag("ar"))
        assertEquals(Language.AUTO, Language.fromLanguageTag("az"))
        assertEquals(Language.AUTO, Language.fromLanguageTag("bn"))
        assertEquals(Language.AUTO, Language.fromLanguageTag("bqi-IR"))
        assertEquals(Language.AUTO, Language.fromLanguageTag("pt-BR"))
        assertEquals(Language.AUTO, Language.fromLanguageTag("pt-PT"))
        assertEquals(Language.AUTO, Language.fromLanguageTag("ps"))
        assertEquals(Language.AUTO, Language.fromLanguageTag("ps-AF"))
    }

    @Test
    fun languageEntriesAndValues_containAllLanguagesInOrder() {
        val expectedEntries = listOf(
            "auto",
            "English",
            "中文简体"
        )
        val expectedValues = listOf(
            "auto",
            "en",
            "zh-rCN"
        )

        assertEquals(expectedEntries, Language.languageEntries)
        assertEquals(expectedValues, Language.languageValues)
    }

    @Test
    fun chinaLocale_usesZhCn() {
        assertEquals("zh", Language.CHINA.locale?.language)
        assertEquals("CN", Language.CHINA.locale?.country)
    }
}
