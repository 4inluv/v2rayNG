package com.v2ray.ang.ui.mobile.server

import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.v2ray.ang.R
import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.enums.EConfigType
import com.v2ray.ang.extension.toast
import com.v2ray.ang.ui.mobile.compose.FormTextField

class ServerLantlsActivity : BaseServerActivity() {

    override val serverConfigType: EConfigType = EConfigType.LANTLS

    @Composable
    override fun ScreenContent() {
        val uiState = rememberSaveable(saver = ServerUiState.Saver) {
            ServerUiState.from(initialConfig = initialConfig).apply {
                if (fingerPrint.isBlank()) {
                    fingerPrint = "chrome"
                }
                if (sni.isBlank()) {
                    sni = address
                }
            }
        }.apply {
            configType = EConfigType.LANTLS
        }

        ServerEditorScaffold(
            title = serverConfigType.toString(),
            onSaveClick = { saveServer(uiState) }
        ) {
            CommonBasicFields(uiState)
            LantlsProtocolFields(uiState)
        }
    }

    override fun validateProtocolConfig(config: ProfileItem): Boolean {
        if (config.lantlsDeploymentId.isNullOrBlank()
            || config.lantlsDeviceId == null
            || config.lantlsDevicePrivateKey.isNullOrBlank()
            || config.lantlsMasterSecret.isNullOrBlank()
        ) {
            toast(R.string.toast_incorrect_protocol)
            return false
        }
        if (config.sni.isNullOrBlank()) {
            config.sni = config.server
        }
        if (config.fingerPrint.isNullOrBlank()) {
            config.fingerPrint = "chrome"
        }
        return true
    }

    @Composable
    private fun LantlsProtocolFields(state: ServerUiState) {
        FormTextField(
            stringResource(R.string.server_lab_lantls_deployment_id),
            state.lantlsDeploymentId,
            { state.lantlsDeploymentId = it }
        )
        FormTextField(
            stringResource(R.string.server_lab_lantls_device_id),
            state.lantlsDeviceId,
            { state.lantlsDeviceId = it },
            keyboardType = KeyboardType.Number
        )
        FormTextField(
            stringResource(R.string.server_lab_lantls_device_private_key),
            state.lantlsDevicePrivateKey,
            { state.lantlsDevicePrivateKey = it }
        )
        FormTextField(
            stringResource(R.string.server_lab_lantls_master_secret),
            state.lantlsMasterSecret,
            { state.lantlsMasterSecret = it }
        )
        FormTextField(
            stringResource(R.string.server_lab_sni),
            state.sni,
            { state.sni = it }
        )
        FormTextField(
            stringResource(R.string.server_lab_stream_fingerprint),
            state.fingerPrint,
            { state.fingerPrint = it }
        )
    }
}
