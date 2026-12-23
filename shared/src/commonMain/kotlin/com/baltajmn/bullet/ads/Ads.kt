package com.baltajmn.bullet.ads

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.unit.dp
import com.baltajmn.bullet.data.BobbinRepository
import com.baltajmn.bullet.data.PREF_ADS_DAY
import com.baltajmn.bullet.data.PREF_ADS_EXEMPT
import com.baltajmn.bullet.data.PREF_FIRST_LAUNCH
import com.baltajmn.bullet.data.PREF_GUIDE_SEEN
import com.baltajmn.bullet.data.PREF_PRO_SEEN_DAY
import com.baltajmn.bullet.data.PREF_REVIEW_ASK_DAY
import com.baltajmn.bullet.data.Prefs
import com.baltajmn.bullet.i18n.S
import com.baltajmn.bullet.ui.Paywall
import com.baltajmn.bullet.ui.QuietButton
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.withTimeoutOrNull

/** The ads switch: `"ads": false` in this file takes the banner and the consent form away without a release. */
const val ADS_CONFIG_URL = "https://bullet.baltajmn.dev/config.json"

const val REPORT_AD_URL = "mailto:baltajmn@gmail.com?subject=Bobbin%20-%20ad%20report"

/** The banner of the free tier (docs/tecnico.md 6.20). The platforms fill in [ready], [failed] and [privacyOptions]. */
object Ads {
    /** The consent is settled and AdMob is up. */
    var ready by mutableStateOf(false)

    /** No ad came and none was ever on screen: the tray folds until the next launch. */
    var failed by mutableStateOf(false)

    var loaded by mutableStateOf(false)

    /** Where the law asks for it (EEA, UK, Switzerland), Ajustes lets the consent be changed. */
    var privacyOptions by mutableStateOf(false)

    /** Debug builds only: the tray with Google's test ad, without the week nor the consent form. */
    var forced = false

    private var remoteOn by mutableStateOf<Boolean?>(null)
    private var exempt: Boolean? = null
    private var budgetOpen = false

    // The eighth day starts at a launch, never in the middle of one.
    private val launchedMs = Clock.System.now().toEpochMilliseconds()

    /** Once per launch, before the guide can be marked as seen. A failed read means no ads, never the other way round. */
    fun decide() {
        runCatching {
            val answer = adsExemptFor(Prefs.string(PREF_ADS_EXEMPT), Prefs.bool(PREF_GUIDE_SEEN))
            Prefs.setString(PREF_ADS_EXEMPT, answer.toString())
            val today = BobbinRepository.today().toString()
            budgetOpen = adsBudgetOpen(
                started = Prefs.string(PREF_ADS_DAY) != null,
                askedToday = Prefs.string(PREF_PRO_SEEN_DAY) == today || Prefs.string(PREF_REVIEW_ASK_DAY) == today,
            )
            exempt = answer
        }
    }

    /** Whether Pro takes ads away from this person, now or once their first week is over: what the paywall may say. */
    val proRemovesThem: Boolean get() = forced || (exempt == false && remoteOn != false)

    val on: Boolean
        get() = !BobbinRepository.isPro && (
            forced || showsAds(
                isPro = false,
                exempt = exempt,
                firstLaunchMs = Prefs.string(PREF_FIRST_LAUNCH)?.toLongOrNull(),
                nowMs = launchedMs,
                remoteOn = remoteOn,
                hasEntries = BobbinRepository.journal.entries.any { !it.gone },
                budgetOpen = budgetOpen,
            )
            )

    suspend fun refreshSwitch() {
        if (exempt != false || BobbinRepository.isPro) return
        remoteOn = nextAdsOn(remoteOn, withTimeoutOrNull(5.seconds) { fetchText(ADS_CONFIG_URL) })
    }

    /** The day the consent form may have come up: that day, no Pro card and no rating. */
    internal fun noteStarted() {
        runCatching { if (Prefs.string(PREF_ADS_DAY) == null) Prefs.setString(PREF_ADS_DAY, BobbinRepository.today().toString()) }
    }
}

/** The body of [url], or null on any failure. */
internal expect suspend fun fetchText(url: String): String?

/** The consent form where the law wants it and then AdMob, once per launch. */
@Composable
internal expect fun StartAds()

/** The 320 x 50 banner. One view per launch, kept while it is off screen: opening the keyboard never asks for another ad. */
@Composable
internal expect fun Banner(modifier: Modifier)

@Composable
expect fun rememberAdPrivacyOptions(): () -> Unit

/**
 * The strip between the page and the tabs. Not [calm] (a sheet, a dialog or a screen on top): the strip keeps
 * its place but the ad leaves it, because AdMob counts an ad nobody can see as a hidden one. The gaps keep a
 * finger that goes for the composer or a tab off the ad.
 */
@Composable
fun AdTray(calm: Boolean) {
    if (!Ads.on) return
    if (calm) {
        LaunchedEffect(Unit) { Ads.noteStarted() }
        StartAds()
    }
    if (!Ads.ready || Ads.failed) return
    val label = S.adLabel
    Column(
        Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)
            .semantics { contentDescription = label; isTraversalGroup = true; traversalIndex = 1f }
            .padding(bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        QuietButton(S.adsRemove, { Paywall.show("ads") })
        Box(Modifier.size(320.dp, 50.dp).background(MaterialTheme.colorScheme.surface), contentAlignment = Alignment.Center) {
            if (calm) Banner(Modifier.size(320.dp, 50.dp))
            if (!Ads.loaded) Text(label, style = MaterialTheme.typography.labelSmall, modifier = Modifier.clearAndSetSemantics {})
        }
    }
}
