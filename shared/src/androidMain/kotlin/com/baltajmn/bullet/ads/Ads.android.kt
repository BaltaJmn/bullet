package com.baltajmn.bullet.ads

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ApplicationInfo
import android.provider.Settings
import android.view.ViewGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.ump.ConsentInformation.PrivacyOptionsRequirementStatus
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** AdMob on Android. The app id is in androidApp's manifest. */
@SuppressLint("StaticFieldLeak") // The banner is replaced and destroyed when its Activity changes.
private object AdMob {
    private const val TEST = "ca-app-pub-3940256099942544/9214589741"
    private const val REAL = "ca-app-pub-1605179202100483/3371500143"

    private var asked = false
    private var started = false
    private var view: AdView? = null

    fun start(activity: Activity) {
        if (asked) return
        asked = true
        val consent = UserMessagingPlatform.getConsentInformation(activity)
        consent.requestConsentInfoUpdate(
            activity,
            ConsentRequestParameters.Builder().build(),
            { UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { settle(activity) } },
            { settle(activity) },
        )
    }

    /** After the form, or after the choice was changed in Ajustes: without leave to ask for ads, no banner. */
    fun settle(activity: Activity) {
        val consent = UserMessagingPlatform.getConsentInformation(activity)
        Ads.privacyOptions = consent.privacyOptionsRequirementStatus == PrivacyOptionsRequirementStatus.REQUIRED
        if (!consent.canRequestAds()) {
            Ads.ready = false
            return
        }
        if (started) {
            Ads.ready = true
            return
        }
        started = true
        MobileAds.setRequestConfiguration(
            RequestConfiguration.Builder().setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_G).build(),
        )
        val app = activity.applicationContext
        // Off the main thread, as Google asks: it takes a while.
        thread { MobileAds.initialize(app) { activity.runOnUiThread { Ads.ready = true } } }
    }

    fun banner(context: Context): AdView {
        view?.let { kept ->
            (kept.parent as? ViewGroup)?.removeView(kept)
            if (kept.context === context) return kept.apply { resume() }
            kept.destroy()
            Ads.loaded = false
        }
        return AdView(context).apply {
            setAdSize(AdSize.BANNER)
            adUnitId = if (context.isTest()) TEST else REAL
            adListener = object : AdListener() {
                override fun onAdLoaded() {
                    Ads.loaded = true
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    if (!Ads.loaded) Ads.failed = true
                }
            }
            loadAd(AdRequest.Builder().build())
            view = this
        }
    }

    /** Debug builds and Play's pre-launch robots, which tap everything: tapping our own real ads closes the account. */
    private fun Context.isTest() = applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0 ||
        Settings.System.getString(contentResolver, "firebase.test.lab") == "true"
}

internal actual suspend fun fetchText(url: String): String? = withContext(Dispatchers.IO) {
    runCatching {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 4_000
        connection.readTimeout = 4_000
        try {
            if (connection.responseCode == 200) connection.inputStream.bufferedReader().use { it.readText() } else null
        } finally {
            connection.disconnect()
        }
    }.getOrNull()
}

@Composable
internal actual fun StartAds() {
    val activity = LocalContext.current.activity() ?: return
    LaunchedEffect(activity) { AdMob.start(activity) }
}

@Composable
internal actual fun Banner(modifier: Modifier) {
    AndroidView(factory = AdMob::banner, modifier = modifier, onRelease = AdView::pause)
}

@Composable
actual fun rememberAdPrivacyOptions(): () -> Unit {
    val activity = LocalContext.current.activity() ?: return {}
    return { UserMessagingPlatform.showPrivacyOptionsForm(activity) { AdMob.settle(activity) } }
}

private tailrec fun Context.activity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.activity()
    else -> null
}
