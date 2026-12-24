package com.example

import com.example.model.AdConfig
import com.example.model.AdNetworkAdapter
import com.example.model.AdPlacement
import com.example.model.FutureMonetizationConfig
import com.example.model.InfoPageType
import com.example.model.SeoMetadata
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class MonetizationAndLegalPagesTest {

    @Test
    fun centralAdConfigIsStrictlyDisabledWithConsentGate() {
        assertFalse("adsEnabled must be false by default", AdConfig.adsEnabled)
        assertTrue("requireNetworkConsent must be true", AdConfig.requireNetworkConsent)
        assertFalse("showReservedSlotOutline must stay false to avoid fake ad boxes", AdConfig.showReservedSlotOutline)
        assertFalse("userConsentGranted must default to false", AdConfig.userConsentGranted)
        assertNull("activeProvider must be null until real SDK configured", AdConfig.activeProvider)
        assertFalse(AdConfig.shouldShowReservedPlaceholder())
    }

    @Test
    fun shouldShowAdReturnsFalseForEveryPlacementEvenWithProviderAndConsent() {
        val prevConsent = AdConfig.userConsentGranted
        val prevProvider = AdConfig.activeProvider
        try {
            AdConfig.userConsentGranted = true
            AdConfig.activeProvider = object : AdNetworkAdapter {
                override val providerName: String = "TestStub"
                override val hasValidConfiguration: Boolean = true
                override fun canRenderPlacement(placement: AdPlacement): Boolean = true
            }

            AdPlacement.entries.forEach { placement ->
                assertFalse("Must stay hidden online when adsEnabled=false: $placement", AdConfig.shouldShowAd(placement, isOnline = true))
                assertFalse("Must stay hidden offline when adsEnabled=false: $placement", AdConfig.shouldShowAd(placement, isOnline = false))
            }
        } finally {
            AdConfig.userConsentGranted = prevConsent
            AdConfig.activeProvider = prevProvider
        }
    }

    @Test
    fun approvedBannerPlacementsAreUniqueAndCoverRequiredScreens() {
        val placements = AdPlacement.entries
        assertEquals("Expected 6 approved Banner placements", 6, placements.size)
        assertEquals("slotIds must be unique", placements.size, placements.map { it.slotId }.toSet().size)
        placements.forEach { placement ->
            assertTrue("label must not be blank: $placement", placement.label.isNotBlank())
        }
        assertTrue(placements.contains(AdPlacement.HOME_TOP))
        assertTrue(placements.contains(AdPlacement.HOME_BOTTOM))
        assertTrue(placements.contains(AdPlacement.ARTICLES_LIST))
        assertTrue(placements.contains(AdPlacement.ARTICLE_FOOTER))
        assertTrue(placements.contains(AdPlacement.QUIZZES_LIST))
        assertTrue(placements.contains(AdPlacement.GAMES_LIST))
    }

    @Test
    fun futureMonetizationStructureIsInactiveWithNoPaymentsOrFakeData() {
        assertFalse(FutureMonetizationConfig.paymentsEnabled)
        assertFalse(FutureMonetizationConfig.referralsEnabled)
        assertFalse(FutureMonetizationConfig.subscriptionsEnabled)
        assertTrue(FutureMonetizationConfig.referralSlots.isEmpty())
        assertTrue(FutureMonetizationConfig.premiumContentCatalog.isEmpty())
        assertTrue(FutureMonetizationConfig.optionalPlans.isEmpty())
    }

    @Test
    fun allFiveLegalAndInfoPagesExistInSeoMetadata() {
        val routes = SeoMetadata.mainPages.map { it.route }.toSet()
        assertEquals(5, InfoPageType.entries.size)
        InfoPageType.entries.forEach { type ->
            val expectedRoute = "info/${type.name.lowercase()}"
            assertTrue("Missing SEO route for legal/info page: $expectedRoute", routes.contains(expectedRoute))
        }
        assertTrue(routes.contains("info/cookies"))
    }

    @Test
    fun noFakePublisherIdsEmailsOrLegacyEmptyBannerReferencesExist() {
        val filesToCheck = listOf(
            File("src/main/java/com/example/model/MonetizationConfig.kt"),
            File("src/main/java/com/example/ui/components/AdBannerSlot.kt"),
            File("src/main/java/com/example/ui/screens/DetailScreens.kt"),
            File("src/main/java/com/example/ui/screens/HomeScreen.kt"),
            File("src/main/java/com/example/ui/screens/TabScreens.kt"),
            File("src/main/java/com/example/ui/components/NexaSharedComponents.kt")
        )
        val forbiddenTokens = listOf("ca-app-pub-", "@example.com", "EmptyBannerAdSlot")
        filesToCheck.forEach { file ->
            val content = file.readText()
            forbiddenTokens.forEach { token ->
                assertFalse("Forbidden token '$token' found in ${file.path}", content.contains(token))
            }
        }

        val manifest = File("src/main/AndroidManifest.xml").readText()
        assertFalse("Manifest must NOT request INTERNET permission", manifest.contains("android.permission.INTERNET"))
    }
}
