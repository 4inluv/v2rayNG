package com.v2ray.ang.core

import android.util.Log
import com.google.gson.JsonParser
import com.tencent.mmkv.MMKV
import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.enums.EConfigType
import com.v2ray.ang.handler.MmkvManager
import com.v2ray.ang.util.JsonUtil
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.mockito.MockedStatic
import org.mockito.Mockito.mockStatic
import org.mockito.kotlin.mock

class CoreOutboundBuilderLantlsTest {

    // Synthetic values with the same shape as production ones (no real secrets).
    private val keyBody = "MC4CAQAwBQYDK2VwBCIEIAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"
    private val pem = "-----BEGIN PRIVATE KEY-----\n$keyBody\n-----END PRIVATE KEY-----"

    private fun lantlsProfile() = ProfileItem.create(EConfigType.LANTLS).apply {
        remarks = "lantls-sg"
        server = "sg.example.com"
        serverPort = "443"
        sni = "sg.example.com"
        fingerPrint = "chrome"
        lantlsDeploymentId = "sg"
        lantlsDeviceId = 1
        lantlsDevicePrivateKey = pem
        lantlsMasterSecret = "fake+master/secret="
    }

    @Test
    fun convertBuildsCoreLantlsSettings() {
        val outbound = CoreOutboundBuilder.convert(lantlsProfile())

        assertNotNull(outbound)
        outbound!!
        assertEquals("lantls", outbound.protocol)
        assertNull(outbound.streamSettings)

        // Compare the serialized settings field-by-field with the shape the
        // Xray-core lantls outbound expects.
        val settings = JsonParser.parseString(JsonUtil.toJson(outbound.settings)).asJsonObject
        assertEquals("sg.example.com", settings["address"].asString)
        assertEquals(443, settings["port"].asInt)
        assertEquals("sg.example.com", settings["serverName"].asString)
        assertEquals("sg", settings["deploymentId"].asString)
        assertEquals(1, settings["deviceId"].asInt)
        assertEquals(pem, settings["devicePrivateKey"].asString)
        assertEquals("fake+master/secret=", settings["masterSecret"].asString)
        assertEquals("chrome", settings["fingerprint"].asString)
    }

    @Test
    fun convertDefaultsDeviceIdAndFingerprint() {
        val profile = lantlsProfile().apply {
            lantlsDeviceId = null
            fingerPrint = null
        }
        val outbound = CoreOutboundBuilder.convert(profile)

        assertNotNull(outbound)
        val settings = JsonParser.parseString(JsonUtil.toJson(outbound!!.settings)).asJsonObject
        assertEquals(1, settings["deviceId"].asInt)
        assertEquals("chrome", settings["fingerprint"].asString)
    }

    companion object {
        private val main: MMKV = mock()
        private val subs: MMKV = mock()
        private val settings: MMKV = mock()
        private lateinit var mockLog: MockedStatic<Log>

        @BeforeAll
        @JvmStatic
        fun initializeHandles() {
            mockLog = mockStatic(Log::class.java)
            // Initialize MmkvManager's lazy storages against mock MMKV handles,
            // the same pattern as SubscriptionIndexTest.
            mockStatic(MMKV::class.java).use {
                it.`when`<MMKV> { MMKV.mmkvWithID("MAIN", MMKV.MULTI_PROCESS_MODE) }.thenReturn(main)
                it.`when`<MMKV> { MMKV.mmkvWithID("SUB", MMKV.MULTI_PROCESS_MODE) }.thenReturn(subs)
                it.`when`<MMKV> { MMKV.mmkvWithID("SETTING", MMKV.MULTI_PROCESS_MODE) }.thenReturn(settings)
                MmkvManager.decodeSettingsString("test-initialize")
            }
        }

        @AfterAll
        @JvmStatic
        fun closeLogMock() {
            mockLog.close()
        }
    }
}
