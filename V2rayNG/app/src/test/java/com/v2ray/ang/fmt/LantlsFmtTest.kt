package com.v2ray.ang.fmt

import com.v2ray.ang.AppConfig
import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.enums.EConfigType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class LantlsFmtTest {

    // Synthetic values with the same shape as production ones (no real secrets).
    private val keyBody = "MC4CAQAwBQYDK2VwBCIEIAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"
    private val pem = "-----BEGIN PRIVATE KEY-----\n$keyBody\n-----END PRIVATE KEY-----"
    private val masterSecret = "fake+master/secret="

    @Test
    fun parseValidLantlsUriWithFullParameters() {
        val uri = "lantls://$keyBody@sg.example.com:443" +
            "?deployment=sg&device=2&secret=fake%2Bmaster%2Fsecret%3D&sni=sg.example.com&fp=go#Lantls%20SG"
        val profile = LantlsFmt.parse(uri)

        assertNotNull(profile)
        profile!!
        assertEquals(EConfigType.LANTLS, profile.configType)
        assertEquals("sg.example.com", profile.server)
        assertEquals("443", profile.serverPort)
        assertEquals(pem, profile.lantlsDevicePrivateKey)
        assertEquals("sg", profile.lantlsDeploymentId)
        assertEquals(2, profile.lantlsDeviceId)
        assertEquals(masterSecret, profile.lantlsMasterSecret)
        assertEquals("sg.example.com", profile.sni)
        assertEquals("go", profile.fingerPrint)
        assertEquals("Lantls SG", profile.remarks)
    }

    @Test
    fun parsePercentEncodedKeyBodyWithSpecialChars() {
        // Key body of 64 base64 chars ending in "+/" travels percent-encoded in the user-info.
        val encodedBody = "A".repeat(62) + "%2B%2F"
        val expectedPem = "-----BEGIN PRIVATE KEY-----\n" + "A".repeat(62) + "+/\n-----END PRIVATE KEY-----"
        val uri = "lantls://$encodedBody@sg.example.com:443?deployment=sg&secret=abc%3D"
        val profile = LantlsFmt.parse(uri)

        assertNotNull(profile)
        assertEquals(expectedPem, profile?.lantlsDevicePrivateKey)
    }

    @Test
    fun parseDefaultsDeviceFingerprintAndSni() {
        val uri = "lantls://$keyBody@us.example.com:443?deployment=us&secret=abc%3D"
        val profile = LantlsFmt.parse(uri)

        assertNotNull(profile)
        assertEquals(1, profile?.lantlsDeviceId)
        assertEquals("chrome", profile?.fingerPrint)
        assertEquals("us.example.com", profile?.sni)
        assertEquals("none", profile?.remarks)
    }

    @Test
    fun parseReturnsNullWhenKeyMissing() {
        val uri = "lantls://us.example.com:443?deployment=us&secret=abc%3D"
        assertNull(LantlsFmt.parse(uri))
    }

    @Test
    fun parseReturnsNullWhenDeploymentMissing() {
        val uri = "lantls://$keyBody@us.example.com:443?secret=abc%3D"
        assertNull(LantlsFmt.parse(uri))
    }

    @Test
    fun parseReturnsNullWhenSecretMissing() {
        val uri = "lantls://$keyBody@us.example.com:443?deployment=us"
        assertNull(LantlsFmt.parse(uri))
    }

    @Test
    fun parseReturnsNullWhenQueryMissing() {
        val uri = "lantls://$keyBody@us.example.com:443"
        assertNull(LantlsFmt.parse(uri))
    }

    @Test
    fun lantlsUriRoundTrip() {
        val originalProfile = ProfileItem.create(EConfigType.LANTLS).apply {
            server = "sg.example.com"
            serverPort = "443"
            lantlsDeploymentId = "sg"
            lantlsDeviceId = 1
            lantlsDevicePrivateKey = pem
            lantlsMasterSecret = masterSecret
            sni = "sg.example.com"
            fingerPrint = "chrome"
            remarks = "RoundTrip Test"
        }

        val exportedUri = AppConfig.LANTLS + LantlsFmt.toUri(originalProfile)
        val reparsedProfile = LantlsFmt.parse(exportedUri)

        assertNotNull(reparsedProfile)
        reparsedProfile!!
        assertEquals(originalProfile.server, reparsedProfile.server)
        assertEquals(originalProfile.serverPort, reparsedProfile.serverPort)
        assertEquals(originalProfile.lantlsDeploymentId, reparsedProfile.lantlsDeploymentId)
        assertEquals(originalProfile.lantlsDeviceId, reparsedProfile.lantlsDeviceId)
        assertEquals(originalProfile.lantlsDevicePrivateKey, reparsedProfile.lantlsDevicePrivateKey)
        assertEquals(originalProfile.lantlsMasterSecret, reparsedProfile.lantlsMasterSecret)
        assertEquals(originalProfile.sni, reparsedProfile.sni)
        assertEquals(originalProfile.fingerPrint, reparsedProfile.fingerPrint)
        assertEquals(originalProfile.remarks, reparsedProfile.remarks)
    }
}
