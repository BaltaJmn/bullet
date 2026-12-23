package com.baltajmn.bullet

import com.baltajmn.bullet.ads.ADS_AFTER_MS
import com.baltajmn.bullet.ads.adsBudgetOpen
import com.baltajmn.bullet.ads.adsExemptFor
import com.baltajmn.bullet.ads.nextAdsOn
import com.baltajmn.bullet.ads.showsAds
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** docs/tecnico.md 6.20. */
class AdPolicyTest {
    private fun shows(
        isPro: Boolean = false,
        exempt: Boolean? = false,
        first: Long? = 0,
        now: Long = ADS_AFTER_MS,
        remote: Boolean? = true,
        entries: Boolean = true,
        budget: Boolean = true,
    ) = showsAds(isPro, exempt, first, now, remote, entries, budget)

    @Test
    fun everyConditionCanStopTheBanner() {
        assertTrue(shows())
        assertFalse(shows(isPro = true))
        assertFalse(shows(exempt = true))
        assertFalse(shows(exempt = null))
        assertFalse(shows(first = null))
        assertFalse(shows(now = ADS_AFTER_MS - 1))
        assertFalse(shows(remote = false))
        assertFalse(shows(remote = null))
        assertFalse(shows(entries = false))
        assertFalse(shows(budget = false))
    }

    @Test
    fun whoeverCameBeforeTheAdsNeverSeesThem() {
        assertTrue(adsExemptFor(decided = null, guideSeen = true))
        assertFalse(adsExemptFor(decided = null, guideSeen = false))
        // Decided once: the guide being seen by the second launch changes nothing.
        assertFalse(adsExemptFor(decided = "false", guideSeen = true))
        assertTrue(adsExemptFor(decided = "true", guideSeen = false))
    }

    @Test
    fun theConsentWaitsForADayWithoutOtherRequests() {
        assertFalse(adsBudgetOpen(started = false, askedToday = true))
        assertTrue(adsBudgetOpen(started = false, askedToday = false))
        assertTrue(adsBudgetOpen(started = true, askedToday = true))
    }

    @Test
    fun theSwitchTurnsOffAndSurvivesABadFile() {
        assertFalse(nextAdsOn(null, """{"ads": false}"""))
        assertTrue(nextAdsOn(false, """{"ads": true, "other": 1}"""))
        assertTrue(nextAdsOn(null, "<html>"))
        assertFalse(nextAdsOn(false, null))
    }
}
