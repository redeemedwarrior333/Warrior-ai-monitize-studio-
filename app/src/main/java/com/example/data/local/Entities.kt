package com.example.data.local

import com.example.data.model.MembershipTier
import com.example.data.model.UserRole

data class UserAccountEntity(
    val id: String,
    val email: String,
    val fullName: String,
    val role: String = UserRole.CREATOR.name,
    val membershipTier: String = MembershipTier.FREE_WARRIOR.name,
    val creditsRemaining: Int = 25,
    val isSuspended: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class MembershipPlanEntity(
    val tierKey: String, // FREE_WARRIOR, PRO_WARRIOR, ELITE_WARRIOR
    val displayName: String,
    val monthlyPriceUsd: Double,
    val monthlyCredits: Int,
    val maxStorefronts: Int,
    val allowsAdvancedDesign: Boolean,
    val allowsMarketingDept: Boolean,
    val allowsStoreIntegrations: Boolean,
    val allowsAnalyticsPro: Boolean,
    val benefitsSummary: String
)

data class DigitalProductEntity(
    val id: String,
    val userId: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val productType: String,
    val visualStyle: String,
    val targetAudience: String,
    val chaptersJson: String,
    val designConfigJson: String,
    val priceUsd: Double = 27.0,
    val storefrontCollection: String = "Signature Collection",
    val isListedInStore: Boolean = false,
    val moderationStatus: String = "APPROVED", // APPROVED, FLAGGED, HIDDEN
    val isSampleAiGenerated: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class BrandKitEntity(
    val userId: String,
    val brandName: String,
    val tagline: String,
    val primaryColorHex: Long = 0xFFE81E78,
    val secondaryColorHex: Long = 0xFF7B114B,
    val accentColorHex: Long = 0xFFC9A14A,
    val fontPairing: String = "Playfair Display + Plus Jakarta Sans",
    val logoUri: String = ""
)

data class StorefrontEntity(
    val id: String,
    val userId: String,
    val storeName: String,
    val slug: String,
    val bio: String,
    val welcomeHeadline: String,
    val accentColorHex: Long = 0xFFE81E78,
    val collectionsCsv: String = "Signature Collection,Planners & Journals,Business Systems",
    val stripeConnected: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class DiscountCodeEntity(
    val id: String,
    val userId: String,
    val code: String,
    val percentOff: Int,
    val isActive: Boolean = true,
    val redemptions: Int = 0
)

data class OrderEntity(
    val id: String,
    val userId: String,
    val productId: String,
    val productTitle: String,
    val customerName: String,
    val customerEmail: String,
    val subtotalUsd: Double,
    val discountCode: String = "",
    val discountUsd: Double = 0.0,
    val totalUsd: Double,
    val paymentProcessor: String, // "Stripe Checkout" or "Direct Storefront Record"
    val paymentStatus: String, // "RECORDED_PAID", "STRIPE_SESSION_CREATED"
    val receiptNumber: String,
    val createdAt: Long = System.currentTimeMillis()
)

data class ExpenseEntity(
    val id: String,
    val userId: String,
    val title: String,
    val category: String,
    val amountUsd: Double,
    val createdAt: Long = System.currentTimeMillis()
)

data class PublishingRecordEntity(
    val id: String,
    val userId: String,
    val productId: String,
    val productTitle: String,
    val platform: String,
    val status: String,
    val externalProductId: String = "",
    val externalUrl: String = "",
    val responseMessage: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

data class MarketingAssetEntity(
    val id: String,
    val userId: String,
    val productId: String,
    val productTitle: String,
    val specialist: String,
    val headline: String,
    val bodyContent: String,
    val hashtags: String,
    val scheduledDateLabel: String,
    val createdAt: Long = System.currentTimeMillis()
)

data class BusinessBlueprintEntity(
    val id: String,
    val userId: String,
    val ideaPrompt: String,
    val blueprintJson: String,
    val createdAt: Long = System.currentTimeMillis()
)

data class LaunchStepEntity(
    val id: String,
    val userId: String,
    val stepNumber: Int,
    val title: String,
    val description: String,
    val isCompleted: Boolean = false
)

data class CoachMessageEntity(
    val id: String,
    val userId: String,
    val sender: String, // "USER" or "COACH"
    val message: String,
    val createdAt: Long = System.currentTimeMillis()
)

data class CoachGoalEntity(
    val id: String,
    val userId: String,
    val title: String,
    val timeframe: String, // "Weekly Goal" or "Daily Assignment"
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class AiUsageLogEntity(
    val id: String,
    val userId: String,
    val userEmail: String,
    val actionName: String,
    val creditsSpent: Int,
    val isSampleMode: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class AnnouncementEntity(
    val id: String,
    val title: String,
    val message: String,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

data class SupportTicketEntity(
    val id: String,
    val userId: String,
    val userEmail: String,
    val subject: String,
    val details: String,
    val status: String = "OPEN", // OPEN, RESOLVED
    val adminReply: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
