package com.example.data.model

import com.squareup.moshi.JsonClass

enum class UserRole {
    CREATOR,
    ADMIN
}

enum class MembershipTier(val displayName: String, val badgeLabel: String) {
    FREE_WARRIOR("FREE WARRIOR", "Starter"),
    PRO_WARRIOR("PRO WARRIOR", "Pro Creator"),
    ELITE_WARRIOR("ELITE WARRIOR", "Elite Empire")
}

enum class ProductType(
    val displayName: String,
    val defaultPagesHint: String,
    val suggestedPriceUsd: Double
) {
    EBOOK("E-Book", "40-65 pages", 27.0),
    DIGITAL_PLANNER("Digital Planner", "Hyperlinked 365-day planner", 24.0),
    JOURNAL("Journal", "Guided 90-day reflection journal", 19.0),
    WORKBOOK("Workbook", "Interactive exercises & worksheets", 29.0),
    DEVOTIONAL("Devotional", "30-day devotional & scripture guide", 22.0),
    ONLINE_COURSE("Online Course", "6-module curriculum & scripts", 97.0),
    PRINTABLE_WORKSHEET("Printable Worksheet", "Printable toolkit & templates", 12.0),
    TEMPLATE("Template", "Plug-and-play creator templates", 19.0),
    SOCIAL_MEDIA_PACK("Social Media Content Pack", "30-day captions, hooks & layouts", 25.0),
    BUSINESS_GUIDE("Business Guide", "Step-by-step strategic playbook", 34.0),
    CHECKLIST("Checklist", "Actionable launch & audit checklists", 9.0),
    DIGITAL_INVITATION("Digital Invitation", "Editable boutique invite suite", 15.0),
    COLORING_BOOK("Coloring Book", "30 printable illustration sheets", 14.0),
    CHILDRENS_ACTIVITY_BOOK("Children's Activity Book", "Printable parent-led activity pack", 16.0),
    AI_BUSINESS_RESOURCE("AI Business Resource", "Prompt vault & workflow system", 37.0),
    SUBSCRIPTION_PRODUCT("Subscription Digital Product", "Monthly VIP membership bundle", 19.0)
}

enum class VisualStyle(
    val displayName: String,
    val primaryHex: Long,
    val accentHex: Long,
    val backgroundHex: Long,
    val isDark: Boolean = false
) {
    LUXURY_PINK_GOLD("Hot Pink & Champagne Gold", 0xFFE81E78, 0xFFC9A14A, 0xFFFFF2F7),
    DEEP_MAGENTA_ROYAL("Deep Magenta Royal", 0xFF7B114B, 0xFFF3DFB4, 0xFF520831, true),
    IVORY_BOUTIQUE("Ivory & Soft Neutrals", 0xFFC9A14A, 0xFFE81E78, 0xFFFFFBF8),
    BLUSH_MINIMAL("Blush Editorial", 0xFFD84B8C, 0xFF9C7625, 0xFFFCE7F0),
    VELVET_TECH_NOIR("Velvet Plum Noir", 0xFFFF5FA8, 0xFFE4C578, 0xFF24111C, true)
}

enum class PageLayoutPreset(val displayName: String, val subtitle: String) {
    EDITORIAL_SPLIT("Editorial Split", "Champagne foil header + generous ivory margins"),
    CHAMPAGNE_ARCH("Champagne Arch", "Centered luxury arch frame & seal badge"),
    BLUSH_GRID("Workbook Grid", "Guided callouts, reflection boxes & checklists"),
    MAGENTA_COVER("Bold Magenta Cover", "Full-bleed jewel tone cover & gold serif title"),
    MINIMAL_LUXE("Minimalist Boutique", "Clean airy typography with subtle rose hairline")
}

enum class MarketplacePlatform(
    val displayName: String,
    val supportsDirectApi: Boolean,
    val requiredCredentialsHint: String
) {
    SHOPIFY("Shopify", true, "Store Domain (e.g. mystore.myshopify.com) + Admin API Access Token"),
    WOOCOMMERCE("WooCommerce", true, "WordPress Site URL + Consumer Key & Consumer Secret"),
    GUMROAD("Gumroad", true, "Gumroad OAuth / Access Token"),
    PAYHIP("Payhip", false, "Payhip uses web upload — download our ready Listing Package & follow guided steps"),
    ETSY("Etsy", false, "Etsy OAuth + API Key (download Listing Package for instant manual upload)"),
    CUSTOM_WEBHOOK("Custom Store Webhook", true, "Authorized HTTPS Webhook Endpoint URL + Bearer Secret")
}

enum class PublishStatus(val label: String) {
    DRAFT("Draft"),
    EXPORTED_PACKAGE("Listing Package Exported"),
    PUBLISHED_LIVE("Published Live"),
    FAILED("API Error — Check Credentials")
}

enum class MarketingSpecialist(
    val title: String,
    val channel: String,
    val focus: String
) {
    SOCIAL_MEDIA_MANAGER("AI Social Media Manager", "Multi-Channel", "Brand voice calendar, cross-platform posts & engagement"),
    TIKTOK_EXPERT("AI TikTok Marketing Expert", "TikTok", "Viral hooks, 30s video scripts, trending sounds & CTA"),
    INSTAGRAM_EXPERT("AI Instagram Marketing Expert", "Instagram", "Carousels, Reels scripts, Story sequences & aesthetic captions"),
    FACEBOOK_EXPERT("AI Facebook Marketing Expert", "Facebook", "Community storytelling posts, group promos & lead magnets"),
    PINTEREST_EXPERT("AI Pinterest Marketing Expert", "Pinterest", "Search-optimized Pin titles, board keywords & visual prompts"),
    SALES_COPYWRITER("AI Sales Copywriter", "Sales Page", "High-converting headlines, bullets, urgency & checkout copy"),
    AD_CREATOR("AI Advertisement Creator", "Paid Ads", "Meta/TikTok ad variations, creative angles & promo graphics"),
    EMAIL_ASSISTANT("AI Email Marketing Assistant", "Email", "Welcome drip, launch countdown & cart recovery sequences"),
    SEO_SPECIALIST("AI SEO Specialist", "Search & Etsy", "Long-tail keywords, marketplace tags & meta descriptions"),
    LAUNCH_STRATEGIST("AI Product Launch Strategist", "Launch Plan", "7-day launch timeline, VIP waitlist & promotional calendar")
}

@JsonClass(generateAdapter = true)
data class ProductChapter(
    val id: String,
    val order: Int,
    val title: String,
    val content: String,
    val illustrationPrompt: String = "",
    val layoutNote: String = "Standard Editorial"
)

@JsonClass(generateAdapter = true)
data class DesignConfig(
    val layoutPreset: String = PageLayoutPreset.CHAMPAGNE_ARCH.name,
    val fontStyle: String = "Playfair + Jakarta",
    val primaryColorHex: Long = 0xFFE81E78,
    val accentColorHex: Long = 0xFFC9A14A,
    val coverPresetKey: String = "luxe_pink", // "luxe_pink", "champagne_glow", "custom"
    val customCoverUri: String = "",
    val titleOffsetX: Float = 0f,
    val titleOffsetY: Float = 0f,
    val badgeOffsetX: Float = 0f,
    val badgeOffsetY: Float = 0f,
    val footerOffsetX: Float = 0f,
    val footerOffsetY: Float = 0f,
    val showGoldFoilBorder: Boolean = true
)

@JsonClass(generateAdapter = true)
data class BusinessBlueprint(
    val businessName: String,
    val nicheAnalysis: String,
    val targetCustomerProfile: String,
    val pricingStrategy: String,
    val salesStrategy: String,
    val brandingConcept: String,
    val salesPageHeadline: String,
    val salesPageBody: String,
    val marketplaceListingBlurb: String
)

data class MarketplaceCredentials(
    val shopifyDomain: String = "",
    val shopifyToken: String = "",
    val wooUrl: String = "",
    val wooConsumerKey: String = "",
    val wooConsumerSecret: String = "",
    val gumroadToken: String = "",
    val webhookUrl: String = "",
    val webhookBearer: String = "",
    val stripeSecretKey: String = "",
    val stripePaymentLinkBase: String = ""
)

object CreditCosts {
    const val GENERATE_FULL_PRODUCT = 5
    const val REGENERATE_SECTION = 1
    const val GENERATE_DESIGN_CONCEPT = 2
    const val GENERATE_BUSINESS_BLUEPRINT = 3
    const val GENERATE_MARKETING_PACK = 2
    const val COACH_SESSION_MESSAGE = 1
}
