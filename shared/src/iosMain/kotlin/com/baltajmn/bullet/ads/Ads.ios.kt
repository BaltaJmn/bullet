package com.baltajmn.bullet.ads

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext
import platform.Foundation.NSString
import platform.Foundation.NSURL
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.stringWithContentsOfURL
import platform.UIKit.UIView

/** AdMob on iPhone is Swift (iosApp, Ads.swift): GoogleMobileAds has no Kotlin bindings. */
interface AdsBridge {
    /** Once per launch: the consent form if it applies and, with it settled, AdMob. Ends in [IosAds.settled]. */
    fun start()

    /** The banner, already loading. It reports to [IosAds.result]. */
    fun banner(): UIView

    fun showPrivacyOptions()
}

object IosAds {
    internal var bridge: AdsBridge? = null
    internal val view: UIView? by lazy { bridge?.banner() }

    /** iOSApp.swift, before the first screen. [forced] only comes true from a debug build. */
    fun plug(bridge: AdsBridge, forced: Boolean) {
        this.bridge = bridge
        Ads.forced = forced
    }

    fun settled(canRequest: Boolean, privacyOptions: Boolean) {
        Ads.privacyOptions = privacyOptions
        Ads.ready = canRequest
    }

    fun result(ok: Boolean) {
        if (ok) Ads.loaded = true else if (!Ads.loaded) Ads.failed = true
    }
}

internal actual suspend fun fetchText(url: String): String? = withContext(Dispatchers.IO) {
    NSURL.URLWithString(url)?.let { NSString.stringWithContentsOfURL(it, NSUTF8StringEncoding, null) }
}

@Composable
internal actual fun StartAds() {
    LaunchedEffect(Unit) { IosAds.bridge?.start() }
}

@Composable
internal actual fun Banner(modifier: Modifier) {
    val view = IosAds.view ?: return
    UIKitView(factory = { view }, modifier = modifier)
}

@Composable
actual fun rememberAdPrivacyOptions(): () -> Unit = { IosAds.bridge?.showPrivacyOptions() }
