package com.v2ray.ang.fmt

import com.v2ray.ang.AppConfig
import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.enums.EConfigType
import com.v2ray.ang.extension.idnHost
import com.v2ray.ang.extension.nullIfBlank
import com.v2ray.ang.util.Utils
import java.net.URI

/**
 * Parser/serializer for the private `lantls` outbound protocol.
 *
 * Link format (see docs/lantls-link-format.md):
 *
 * ```
 * lantls://<key>@<server>:<port>?deployment=<id>&device=<n>&secret=<masterSecret>&sni=<serverName>&fp=<fingerprint>#<remarks>
 * ```
 *
 * - `<key>` is the device private key with the PEM armor lines and whitespace
 *   stripped (the base64 body only), carried as the URI user-info and
 *   URL-encoded like the other protocols' credentials. Parsing rebuilds the
 *   standard `-----BEGIN PRIVATE KEY-----` PEM (64-column wrap) that the
 *   Xray-core lantls outbound expects.
 * - `deployment` (required): the deployment id.
 * - `device`: numeric device id, defaults to 1.
 * - `secret` (required): the deployment master secret, base64.
 * - `sni`: TLS server name; defaults to the server address when absent.
 * - `fp`: TLS fingerprint for the core, `chrome` (default) or `go`.
 */
object LantlsFmt : FmtBase() {

    private const val PEM_HEADER = "-----BEGIN PRIVATE KEY-----"
    private const val PEM_FOOTER = "-----END PRIVATE KEY-----"
    private const val DEFAULT_FINGERPRINT = "chrome"
    private const val DEFAULT_DEVICE_ID = 1

    /**
     * Parses a lantls URI string into a ProfileItem object.
     *
     * @param str the lantls URI string to parse
     * @return the parsed ProfileItem object, or null if a required field is missing
     */
    fun parse(str: String): ProfileItem? {
        val config = ProfileItem.create(EConfigType.LANTLS)

        val uri = URI(Utils.fixIllegalUrl(str))
        config.remarks = Utils.decodeURIComponent(uri.fragment.orEmpty()).let { it.ifEmpty { "none" } }
        config.server = uri.idnHost
        config.serverPort = (if (uri.port == -1) AppConfig.DEFAULT_PORT else uri.port).toString()

        val keyBody = uri.userInfo?.trim().orEmpty()
        if (keyBody.isEmpty()) return null
        config.lantlsDevicePrivateKey = pemFromBody(keyBody)

        if (uri.rawQuery.isNullOrEmpty()) return null
        val queryParam = getQueryParam(uri)

        config.lantlsDeploymentId = queryParam["deployment"]?.takeIf { it.isNotEmpty() } ?: return null
        config.lantlsDeviceId = queryParam["device"]?.toIntOrNull() ?: DEFAULT_DEVICE_ID
        config.lantlsMasterSecret = queryParam["secret"]?.takeIf { it.isNotEmpty() } ?: return null
        config.sni = queryParam["sni"]?.takeIf { it.isNotEmpty() } ?: config.server
        config.fingerPrint = queryParam["fp"]?.takeIf { it.isNotEmpty() } ?: DEFAULT_FINGERPRINT

        return config
    }

    /**
     * Converts a ProfileItem object to a lantls URI string.
     *
     * @param config the ProfileItem object to convert
     * @return the converted URI string
     */
    fun toUri(config: ProfileItem): String {
        val dicQuery = HashMap<String, String>()
        dicQuery["deployment"] = config.lantlsDeploymentId.orEmpty()
        dicQuery["device"] = (config.lantlsDeviceId ?: DEFAULT_DEVICE_ID).toString()
        dicQuery["secret"] = config.lantlsMasterSecret.orEmpty()
        config.sni?.nullIfBlank()?.let { dicQuery["sni"] = it }
        dicQuery["fp"] = config.fingerPrint?.nullIfBlank() ?: DEFAULT_FINGERPRINT

        return toUri(config, pemBody(config.lantlsDevicePrivateKey), dicQuery)
    }

    /** Strips the PEM armor lines and whitespace, leaving the base64 body. */
    private fun pemBody(pem: String?): String =
        pem.orEmpty()
            .lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("-----") }
            .joinToString("")

    /** Rebuilds a standard PEM block (64-column wrap) from its base64 body. */
    private fun pemFromBody(body: String): String =
        PEM_HEADER + "\n" + body.chunked(64).joinToString("\n") + "\n" + PEM_FOOTER
}
