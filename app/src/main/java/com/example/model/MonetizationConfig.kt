package com.example.model

/**
 * Approved non-intrusive Banner-only placements in Nexa World.
 * No placements are allowed over quiz answer buttons, game controls, popups,
 * or full-screen overlays.
 */
enum class AdPlacement(val slotId: String, val label: String) {
    HOME_TOP("home_banner_top", "الرئيسية — أعلى القسم"),
    HOME_BOTTOM("home_banner_bottom", "الرئيسية — أسفل الصفحة"),
    ARTICLES_LIST("articles_banner_bottom", "المقالات — أسفل القائمة"),
    ARTICLE_FOOTER("article_reader_footer", "قارئ المقال — نهاية المقال"),
    QUIZZES_LIST("quizzes_banner_bottom", "الاختبارات — أسفل القائمة"),
    GAMES_LIST("games_banner_bottom", "الألعاب — أسفل القائمة")
}

/**
 * Contract for plugging in a real ad network SDK later without rewriting screens.
 * No test code, no invented Publisher IDs, and no secret keys live here.
 */
interface AdNetworkAdapter {
    val providerName: String
    val hasValidConfiguration: Boolean
    fun canRenderPlacement(placement: AdPlacement): Boolean
}

/**
 * Central ad control configuration.
 * - [adsEnabled] is strictly FALSE by default.
 * - [requireNetworkConsent] blocks all ads until explicit approval/consent is granted.
 * - No impressions or clicks are ever simulated.
 */
object AdConfig {
    const val adsEnabled: Boolean = false
    const val requireNetworkConsent: Boolean = true
    const val showReservedSlotOutline: Boolean = false

    @Volatile
    var userConsentGranted: Boolean = false

    @Volatile
    var activeProvider: AdNetworkAdapter? = null

    fun shouldShowAd(placement: AdPlacement, isOnline: Boolean): Boolean {
        if (!adsEnabled) return false
        if (requireNetworkConsent && !userConsentGranted) return false
        if (!isOnline) return false
        val provider = activeProvider ?: return false
        if (!provider.hasValidConfiguration) return false
        return provider.canRenderPlacement(placement)
    }

    fun shouldShowReservedPlaceholder(): Boolean = showReservedSlotOutline
}

/**
 * Structural placeholders for future optional monetization models ONLY.
 * No payment SDK, no checkout flow, no fake links, and no active subscriptions exist now.
 */
data class ReferralLinkSlot(
    val id: String,
    val label: String,
    val category: String,
    val targetUrl: String? = null,
    val isActive: Boolean = false
)

data class PremiumContentDescriptor(
    val id: String,
    val title: String,
    val scope: String,
    val isUnlockedByDefault: Boolean = true
)

data class OptionalSubscriptionPlan(
    val id: String,
    val title: String,
    val billingCycle: String,
    val benefits: List<String>,
    val isEnabled: Boolean = false
)

object FutureMonetizationConfig {
    const val paymentsEnabled: Boolean = false
    const val referralsEnabled: Boolean = false
    const val subscriptionsEnabled: Boolean = false

    val referralSlots: List<ReferralLinkSlot> = emptyList()
    val premiumContentCatalog: List<PremiumContentDescriptor> = emptyList()
    val optionalPlans: List<OptionalSubscriptionPlan> = emptyList()
}
