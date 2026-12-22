package com.v2ray.ang.vm

import android.app.Application
import com.v2ray.ang.BuildConfig
import com.v2ray.ang.core.CoreNativeManager

class AboutViewModel(application: Application) : BaseViewModel(application) {

    val versionText: String by lazy {
        val libVersion = CoreNativeManager.getLibVersion()
        "v${BuildConfig.VERSION_NAME} ($libVersion)"
    }

    val appIdText: String = BuildConfig.APPLICATION_ID
}
