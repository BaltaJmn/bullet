package com.baltajmn.bullet.ads

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** A week since the install: the eighth day is the first with a banner. */
const val ADS_AFTER_MS = 7L * 24 * 60 * 60 * 1000

/**
 * Who gets the banner (docs/tecnico.md 6.20): the free tier, from the eighth day, with something already
 * written (AdMob allows no ad on an empty screen). Never whoever used Bobbin before the version with ads
 * ([exempt], null until decided): they installed an app that had none. [remoteOn] is null until the switch
 * has been read in this launch. [budgetOpen]: see [adsBudgetOpen].
 */
fun showsAds(
    isPro: Boolean,
    exempt: Boolean?,
    firstLaunchMs: Long?,
    nowMs: Long,
    remoteOn: Boolean?,
    hasEntries: Boolean,
    budgetOpen: Boolean,
): Boolean =
    !isPro && exempt == false && remoteOn == true && hasEntries && budgetOpen &&
        firstLaunchMs != null && nowMs - firstLaunchMs >= ADS_AFTER_MS

/** Decided once, on the first launch of the version with ads: [guideSeen] by then means an earlier install. */
fun adsExemptFor(decided: String?, guideSeen: Boolean): Boolean = decided?.toBooleanStrictOrNull() ?: guideSeen

/** One request a day: the consent form waits for a launch on a day with no Pro surface and no rating. Once started, always. */
fun adsBudgetOpen(started: Boolean, askedToday: Boolean): Boolean = started || !askedToday

@Serializable
private class RemoteConfig(val ads: Boolean = true)

private val lenient = Json { ignoreUnknownKeys = true }

/** What the switch says after a read: the file if it parses, else what this launch already knew, else on. */
fun nextAdsOn(previous: Boolean?, json: String?): Boolean =
    json?.let { runCatching { lenient.decodeFromString<RemoteConfig>(it).ads }.getOrNull() } ?: previous ?: true
