package com.example.data.firebase

import androidx.annotation.Keep
import com.example.data.local.AiUsageLogEntity
import com.example.data.local.AnnouncementEntity
import com.example.data.local.BrandKitEntity
import com.example.data.local.BusinessBlueprintEntity
import com.example.data.local.CoachGoalEntity
import com.example.data.local.CoachMessageEntity
import com.example.data.local.DigitalProductEntity
import com.example.data.local.DiscountCodeEntity
import com.example.data.local.ExpenseEntity
import com.example.data.local.LaunchStepEntity
import com.example.data.local.MarketingAssetEntity
import com.example.data.local.MembershipPlanEntity
import com.example.data.local.OrderEntity
import com.example.data.local.PublishingRecordEntity
import com.example.data.local.StorefrontEntity
import com.example.data.local.SupportTicketEntity
import com.example.data.local.UserAccountEntity
import com.example.data.model.MembershipTier
import com.example.data.model.UserRole
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class FirestoreUserAccount(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val fullName: String = "",
    val role: String = UserRole.CREATOR.name,
    val membershipTier: String = MembershipTier.FREE_WARRIOR.name,
    val creditsRemaining: Long = 25L,
    val suspended: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreMembershipPlan(
    @DocumentId val id: String = "",
    val tierKey: String = MembershipTier.FREE_WARRIOR.name,
    val displayName: String = "",
    val monthlyPriceUsd: Double = 0.0,
    val monthlyCredits: Long = 25L,
    val maxStorefronts: Long = 1L,
    val allowsAdvancedDesign: Boolean = false,
    val allowsMarketingDept: Boolean = true,
    val allowsStoreIntegrations: Boolean = false,
    val allowsAnalyticsPro: Boolean = false,
    val benefitsSummary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreAnnouncement(
    @DocumentId val id: String = "",
    val title: String = "",
    val message: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreDigitalProduct(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val subtitle: String = "",
    val description: String = "",
    val productType: String = "",
    val visualStyle: String = "",
    val targetAudience: String = "",
    val chaptersJson: String = "[]",
    val designConfigJson: String = "{}",
    val priceUsd: Double = 27.0,
    val storefrontCollection: String = "Signature Collection",
    val listedInStore: Boolean = false,
    val moderationStatus: String = "APPROVED",
    val sampleAiGenerated: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreBrandKit(
    @DocumentId val id: String = "",
    val brandName: String = "",
    val tagline: String = "",
    val primaryColorHex: Long = 0xFFE81E78,
    val secondaryColorHex: Long = 0xFF7B114B,
    val accentColorHex: Long = 0xFFC9A14A,
    val fontPairing: String = "Playfair Display + Plus Jakarta Sans",
    val logoUri: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreStorefront(
    @DocumentId val id: String = "",
    val storeName: String = "",
    val slug: String = "",
    val bio: String = "",
    val welcomeHeadline: String = "",
    val accentColorHex: Long = 0xFFE81E78,
    val collectionsCsv: String = "Signature Collection,Planners & Journals,Business Systems",
    val stripeConnected: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreDiscountCode(
    @DocumentId val id: String = "",
    val code: String = "",
    val percentOff: Long = 15L,
    val active: Boolean = true,
    val redemptions: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreStoreOrder(
    @DocumentId val id: String = "",
    val userId: String = "",
    val productId: String = "",
    val productTitle: String = "",
    val customerName: String = "",
    val customerEmail: String = "",
    val subtotalUsd: Double = 0.0,
    val discountCode: String = "",
    val discountUsd: Double = 0.0,
    val totalUsd: Double = 0.0,
    val paymentProcessor: String = "",
    val paymentStatus: String = "",
    val receiptNumber: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreExpense(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = "",
    val amountUsd: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestorePublishingRecord(
    @DocumentId val id: String = "",
    val productId: String = "",
    val productTitle: String = "",
    val platform: String = "",
    val status: String = "",
    val externalProductId: String = "",
    val externalUrl: String = "",
    val responseMessage: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreMarketingAsset(
    @DocumentId val id: String = "",
    val productId: String = "",
    val productTitle: String = "",
    val specialist: String = "",
    val headline: String = "",
    val bodyContent: String = "",
    val hashtags: String = "",
    val scheduledDateLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreBusinessBlueprint(
    @DocumentId val id: String = "",
    val ideaPrompt: String = "",
    val blueprintJson: String = "{}",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreLaunchStep(
    @DocumentId val id: String = "",
    val stepNumber: Long = 1L,
    val title: String = "",
    val description: String = "",
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreCoachMessage(
    @DocumentId val id: String = "",
    val sender: String = "COACH",
    val message: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreCoachGoal(
    @DocumentId val id: String = "",
    val title: String = "",
    val timeframe: String = "Weekly Goal",
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreAiUsageLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userEmail: String = "",
    val actionName: String = "",
    val creditsSpent: Long = 0L,
    val sampleMode: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreSupportTicket(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userEmail: String = "",
    val subject: String = "",
    val details: String = "",
    val status: String = "OPEN",
    val adminReply: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

internal object FirestoreMappers {
    private val EST = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE

    private fun tsMillis(doc: DocumentSnapshot, field: String): Long {
        return doc.getTimestamp(field, EST)?.toDate()?.time ?: System.currentTimeMillis()
    }

    private fun longVal(doc: DocumentSnapshot, field: String, default: Long = 0L): Long {
        return (doc.get(field) as? Number)?.toLong() ?: default
    }

    private fun doubleVal(doc: DocumentSnapshot, field: String, default: Double = 0.0): Double {
        return (doc.get(field) as? Number)?.toDouble() ?: default
    }

    fun toUserAccount(doc: DocumentSnapshot): UserAccountEntity? {
        if (!doc.exists()) return null
        val uid = doc.getString("userId")?.ifBlank { doc.id } ?: doc.id
        return UserAccountEntity(
            id = uid,
            email = doc.getString("email").orEmpty(),
            fullName = doc.getString("fullName").orEmpty().ifBlank { "Warrior Creator" },
            role = doc.getString("role")?.let { r -> UserRole.entries.firstOrNull { it.name == r }?.name } ?: UserRole.CREATOR.name,
            membershipTier = doc.getString("membershipTier")?.let { t -> MembershipTier.entries.firstOrNull { it.name == t }?.name } ?: MembershipTier.FREE_WARRIOR.name,
            creditsRemaining = longVal(doc, "creditsRemaining", 25L).toInt(),
            isSuspended = doc.getBoolean("suspended") ?: false,
            createdAt = tsMillis(doc, "createdAt")
        )
    }

    fun userCreateMap(user: UserAccountEntity): Map<String, Any> = mapOf<String, Any?>(
        "userId" to user.id.take(128),
        "email" to user.email.take(254),
        "fullName" to user.fullName.trim().ifBlank { "Warrior Creator" }.take(120),
        "role" to user.role,
        "membershipTier" to user.membershipTier,
        "creditsRemaining" to user.creditsRemaining.coerceIn(0, 1_000_000).toLong(),
        "suspended" to user.isSuspended,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    ).filterValues { it != null }.mapValues { it.value!! }

    fun toMembershipPlan(doc: DocumentSnapshot): MembershipPlanEntity? {
        if (!doc.exists()) return null
        val tierKey = doc.getString("tierKey")?.ifBlank { doc.id } ?: doc.id
        return MembershipPlanEntity(
            tierKey = tierKey,
            displayName = doc.getString("displayName").orEmpty(),
            monthlyPriceUsd = doubleVal(doc, "monthlyPriceUsd", 0.0),
            monthlyCredits = longVal(doc, "monthlyCredits", 25L).toInt(),
            maxStorefronts = longVal(doc, "maxStorefronts", 1L).toInt(),
            allowsAdvancedDesign = doc.getBoolean("allowsAdvancedDesign") ?: false,
            allowsMarketingDept = doc.getBoolean("allowsMarketingDept") ?: true,
            allowsStoreIntegrations = doc.getBoolean("allowsStoreIntegrations") ?: false,
            allowsAnalyticsPro = doc.getBoolean("allowsAnalyticsPro") ?: false,
            benefitsSummary = doc.getString("benefitsSummary").orEmpty()
        )
    }

    fun planCreateMap(plan: MembershipPlanEntity): Map<String, Any> = mapOf<String, Any>(
        "tierKey" to plan.tierKey,
        "displayName" to plan.displayName.trim().ifBlank { plan.tierKey }.take(60),
        "monthlyPriceUsd" to plan.monthlyPriceUsd.coerceIn(0.0, 10_000.0),
        "monthlyCredits" to plan.monthlyCredits.coerceIn(0, 1_000_000).toLong(),
        "maxStorefronts" to plan.maxStorefronts.coerceIn(1, 500).toLong(),
        "allowsAdvancedDesign" to plan.allowsAdvancedDesign,
        "allowsMarketingDept" to plan.allowsMarketingDept,
        "allowsStoreIntegrations" to plan.allowsStoreIntegrations,
        "allowsAnalyticsPro" to plan.allowsAnalyticsPro,
        "benefitsSummary" to plan.benefitsSummary.take(500),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun planUpdateMap(plan: MembershipPlanEntity): Map<String, Any> = mapOf<String, Any>(
        "displayName" to plan.displayName.trim().ifBlank { plan.tierKey }.take(60),
        "monthlyPriceUsd" to plan.monthlyPriceUsd.coerceIn(0.0, 10_000.0),
        "monthlyCredits" to plan.monthlyCredits.coerceIn(0, 1_000_000).toLong(),
        "maxStorefronts" to plan.maxStorefronts.coerceIn(1, 500).toLong(),
        "allowsAdvancedDesign" to plan.allowsAdvancedDesign,
        "allowsMarketingDept" to plan.allowsMarketingDept,
        "allowsStoreIntegrations" to plan.allowsStoreIntegrations,
        "allowsAnalyticsPro" to plan.allowsAnalyticsPro,
        "benefitsSummary" to plan.benefitsSummary.take(500),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toAnnouncement(doc: DocumentSnapshot): AnnouncementEntity? {
        if (!doc.exists()) return null
        return AnnouncementEntity(
            id = doc.id,
            title = doc.getString("title").orEmpty(),
            message = doc.getString("message").orEmpty(),
            isActive = doc.getBoolean("active") ?: true,
            createdAt = tsMillis(doc, "createdAt")
        )
    }

    fun announcementCreateMap(title: String, message: String, active: Boolean = true): Map<String, Any> = mapOf(
        "title" to title.trim().take(160),
        "message" to message.trim().take(1000),
        "active" to active,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toDigitalProduct(doc: DocumentSnapshot): DigitalProductEntity? {
        if (!doc.exists()) return null
        return DigitalProductEntity(
            id = doc.id,
            userId = doc.getString("userId").orEmpty(),
            title = doc.getString("title").orEmpty(),
            subtitle = doc.getString("subtitle").orEmpty(),
            description = doc.getString("description").orEmpty(),
            productType = doc.getString("productType").orEmpty(),
            visualStyle = doc.getString("visualStyle").orEmpty(),
            targetAudience = doc.getString("targetAudience").orEmpty(),
            chaptersJson = doc.getString("chaptersJson") ?: "[]",
            designConfigJson = doc.getString("designConfigJson") ?: "{}",
            priceUsd = doubleVal(doc, "priceUsd", 27.0),
            storefrontCollection = doc.getString("storefrontCollection") ?: "Signature Collection",
            isListedInStore = doc.getBoolean("listedInStore") ?: false,
            moderationStatus = doc.getString("moderationStatus") ?: "APPROVED",
            isSampleAiGenerated = doc.getBoolean("sampleAiGenerated") ?: false,
            createdAt = tsMillis(doc, "createdAt"),
            updatedAt = tsMillis(doc, "updatedAt")
        )
    }

    fun productCreateMap(product: DigitalProductEntity): Map<String, Any> = mapOf(
        "userId" to product.userId.take(128),
        "title" to product.title.trim().ifBlank { "Untitled Digital Product" }.take(200),
        "subtitle" to product.subtitle.take(300),
        "description" to product.description.take(8000),
        "productType" to product.productType.ifBlank { "E-Book" }.take(80),
        "visualStyle" to product.visualStyle.ifBlank { "Luxury Pink & Gold" }.take(80),
        "targetAudience" to product.targetAudience.take(300),
        "chaptersJson" to product.chaptersJson.take(400_000),
        "designConfigJson" to product.designConfigJson.take(16_000),
        "priceUsd" to product.priceUsd.coerceIn(0.0, 100_000.0),
        "storefrontCollection" to product.storefrontCollection.take(120),
        "listedInStore" to product.isListedInStore,
        "moderationStatus" to "APPROVED",
        "sampleAiGenerated" to product.isSampleAiGenerated,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun productOwnerUpdateMap(product: DigitalProductEntity): Map<String, Any> = mapOf(
        "title" to product.title.trim().ifBlank { "Untitled Digital Product" }.take(200),
        "subtitle" to product.subtitle.take(300),
        "description" to product.description.take(8000),
        "chaptersJson" to product.chaptersJson.take(400_000),
        "designConfigJson" to product.designConfigJson.take(16_000),
        "priceUsd" to product.priceUsd.coerceIn(0.0, 100_000.0),
        "storefrontCollection" to product.storefrontCollection.take(120),
        "listedInStore" to product.isListedInStore,
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toBrandKit(doc: DocumentSnapshot, userId: String): BrandKitEntity? {
        if (!doc.exists()) return null
        return BrandKitEntity(
            userId = userId,
            brandName = doc.getString("brandName").orEmpty().ifBlank { "Warrior Studio" },
            tagline = doc.getString("tagline").orEmpty(),
            primaryColorHex = longVal(doc, "primaryColorHex", 0xFFE81E78),
            secondaryColorHex = longVal(doc, "secondaryColorHex", 0xFF7B114B),
            accentColorHex = longVal(doc, "accentColorHex", 0xFFC9A14A),
            fontPairing = doc.getString("fontPairing") ?: "Playfair Display + Plus Jakarta Sans",
            logoUri = doc.getString("logoUri").orEmpty()
        )
    }

    fun brandKitCreateMap(kit: BrandKitEntity): Map<String, Any> = mapOf(
        "brandName" to kit.brandName.trim().ifBlank { "Warrior Studio" }.take(120),
        "tagline" to kit.tagline.take(200),
        "primaryColorHex" to kit.primaryColorHex,
        "secondaryColorHex" to kit.secondaryColorHex,
        "accentColorHex" to kit.accentColorHex,
        "fontPairing" to kit.fontPairing.take(120),
        "logoUri" to kit.logoUri.take(1000),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun brandKitUpdateMap(kit: BrandKitEntity): Map<String, Any> = mapOf(
        "brandName" to kit.brandName.trim().ifBlank { "Warrior Studio" }.take(120),
        "tagline" to kit.tagline.take(200),
        "primaryColorHex" to kit.primaryColorHex,
        "secondaryColorHex" to kit.secondaryColorHex,
        "accentColorHex" to kit.accentColorHex,
        "fontPairing" to kit.fontPairing.take(120),
        "logoUri" to kit.logoUri.take(1000),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toStorefront(doc: DocumentSnapshot, userId: String): StorefrontEntity? {
        if (!doc.exists()) return null
        return StorefrontEntity(
            id = doc.id,
            userId = userId,
            storeName = doc.getString("storeName").orEmpty(),
            slug = doc.getString("slug").orEmpty(),
            bio = doc.getString("bio").orEmpty(),
            welcomeHeadline = doc.getString("welcomeHeadline").orEmpty(),
            accentColorHex = longVal(doc, "accentColorHex", 0xFFE81E78),
            collectionsCsv = doc.getString("collectionsCsv") ?: "Signature Collection,Planners & Journals,Business Systems",
            stripeConnected = doc.getBoolean("stripeConnected") ?: false,
            createdAt = tsMillis(doc, "createdAt")
        )
    }

    fun storefrontCreateMap(s: StorefrontEntity): Map<String, Any> = mapOf(
        "storeName" to s.storeName.trim().ifBlank { "Warrior Digital Boutique" }.take(120),
        "slug" to s.slug.take(120),
        "bio" to s.bio.take(1000),
        "welcomeHeadline" to s.welcomeHeadline.take(200),
        "accentColorHex" to s.accentColorHex,
        "collectionsCsv" to s.collectionsCsv.take(1000),
        "stripeConnected" to s.stripeConnected,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun storefrontUpdateMap(s: StorefrontEntity): Map<String, Any> = mapOf(
        "storeName" to s.storeName.trim().ifBlank { "Warrior Digital Boutique" }.take(120),
        "slug" to s.slug.take(120),
        "bio" to s.bio.take(1000),
        "welcomeHeadline" to s.welcomeHeadline.take(200),
        "accentColorHex" to s.accentColorHex,
        "collectionsCsv" to s.collectionsCsv.take(1000),
        "stripeConnected" to s.stripeConnected,
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toDiscountCode(doc: DocumentSnapshot, userId: String): DiscountCodeEntity? {
        if (!doc.exists()) return null
        return DiscountCodeEntity(
            id = doc.id,
            userId = userId,
            code = doc.getString("code").orEmpty(),
            percentOff = longVal(doc, "percentOff", 15L).toInt(),
            isActive = doc.getBoolean("active") ?: true,
            redemptions = longVal(doc, "redemptions", 0L).toInt()
        )
    }

    fun discountCreateMap(d: DiscountCodeEntity): Map<String, Any> = mapOf(
        "code" to d.code.trim().uppercase().take(40),
        "percentOff" to d.percentOff.coerceIn(1, 95).toLong(),
        "active" to d.isActive,
        "redemptions" to d.redemptions.coerceIn(0, 1_000_000).toLong(),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toOrder(doc: DocumentSnapshot): OrderEntity? {
        if (!doc.exists()) return null
        return OrderEntity(
            id = doc.id,
            userId = doc.getString("userId").orEmpty(),
            productId = doc.getString("productId").orEmpty(),
            productTitle = doc.getString("productTitle").orEmpty(),
            customerName = doc.getString("customerName").orEmpty(),
            customerEmail = doc.getString("customerEmail").orEmpty(),
            subtotalUsd = doubleVal(doc, "subtotalUsd", 0.0),
            discountCode = doc.getString("discountCode").orEmpty(),
            discountUsd = doubleVal(doc, "discountUsd", 0.0),
            totalUsd = doubleVal(doc, "totalUsd", 0.0),
            paymentProcessor = doc.getString("paymentProcessor").orEmpty(),
            paymentStatus = doc.getString("paymentStatus").orEmpty(),
            receiptNumber = doc.getString("receiptNumber").orEmpty(),
            createdAt = tsMillis(doc, "createdAt")
        )
    }

    fun orderCreateMap(order: OrderEntity): Map<String, Any> = mapOf(
        "userId" to order.userId.take(128),
        "productId" to order.productId.take(128),
        "productTitle" to order.productTitle.ifBlank { "Digital Product" }.take(200),
        "customerName" to order.customerName.ifBlank { "Valued Customer" }.take(120),
        "customerEmail" to order.customerEmail.ifBlank { "customer@example.com" }.take(254),
        "subtotalUsd" to order.subtotalUsd.coerceIn(0.0, 100_000.0),
        "discountCode" to order.discountCode.take(40),
        "discountUsd" to order.discountUsd.coerceIn(0.0, 100_000.0),
        "totalUsd" to order.totalUsd.coerceIn(0.0, 100_000.0),
        "paymentProcessor" to order.paymentProcessor.ifBlank { "Direct Storefront Record" }.take(80),
        "paymentStatus" to order.paymentStatus.ifBlank { "RECORDED_PAID" }.take(60),
        "receiptNumber" to order.receiptNumber.ifBlank { "RW-000001" }.take(40),
        "createdAt" to FieldValue.serverTimestamp()
    )

    fun toExpense(doc: DocumentSnapshot, userId: String): ExpenseEntity? {
        if (!doc.exists()) return null
        return ExpenseEntity(
            id = doc.id,
            userId = userId,
            title = doc.getString("title").orEmpty(),
            category = doc.getString("category").orEmpty(),
            amountUsd = doubleVal(doc, "amountUsd", 0.0),
            createdAt = tsMillis(doc, "createdAt")
        )
    }

    fun expenseCreateMap(e: ExpenseEntity): Map<String, Any> = mapOf(
        "title" to e.title.trim().ifBlank { "Studio Expense" }.take(160),
        "category" to e.category.trim().ifBlank { "Tools & Marketing" }.take(80),
        "amountUsd" to e.amountUsd.coerceIn(0.0, 1_000_000.0),
        "createdAt" to FieldValue.serverTimestamp()
    )

    fun toPublishingRecord(doc: DocumentSnapshot, userId: String): PublishingRecordEntity? {
        if (!doc.exists()) return null
        return PublishingRecordEntity(
            id = doc.id,
            userId = userId,
            productId = doc.getString("productId").orEmpty(),
            productTitle = doc.getString("productTitle").orEmpty(),
            platform = doc.getString("platform").orEmpty(),
            status = doc.getString("status").orEmpty(),
            externalProductId = doc.getString("externalProductId").orEmpty(),
            externalUrl = doc.getString("externalUrl").orEmpty(),
            responseMessage = doc.getString("responseMessage").orEmpty(),
            updatedAt = tsMillis(doc, "updatedAt")
        )
    }

    fun publishingRecordCreateMap(r: PublishingRecordEntity): Map<String, Any> = mapOf(
        "productId" to r.productId.take(128),
        "productTitle" to r.productTitle.ifBlank { "Digital Product" }.take(200),
        "platform" to r.platform.ifBlank { "Marketplace" }.take(60),
        "status" to r.status.ifBlank { "PENDING" }.take(60),
        "externalProductId" to r.externalProductId.take(128),
        "externalUrl" to r.externalUrl.take(1000),
        "responseMessage" to r.responseMessage.take(1000),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toMarketingAsset(doc: DocumentSnapshot, userId: String): MarketingAssetEntity? {
        if (!doc.exists()) return null
        return MarketingAssetEntity(
            id = doc.id,
            userId = userId,
            productId = doc.getString("productId").orEmpty(),
            productTitle = doc.getString("productTitle").orEmpty(),
            specialist = doc.getString("specialist").orEmpty(),
            headline = doc.getString("headline").orEmpty(),
            bodyContent = doc.getString("bodyContent").orEmpty(),
            hashtags = doc.getString("hashtags").orEmpty(),
            scheduledDateLabel = doc.getString("scheduledDateLabel").orEmpty(),
            createdAt = tsMillis(doc, "createdAt")
        )
    }

    fun marketingAssetCreateMap(a: MarketingAssetEntity): Map<String, Any> = mapOf(
        "productId" to a.productId.take(128),
        "productTitle" to a.productTitle.ifBlank { "Digital Product" }.take(200),
        "specialist" to a.specialist.ifBlank { "Marketing Specialist" }.take(100),
        "headline" to a.headline.ifBlank { "Campaign Headline" }.take(300),
        "bodyContent" to a.bodyContent.ifBlank { "Campaign Content" }.take(10_000),
        "hashtags" to a.hashtags.take(1000),
        "scheduledDateLabel" to a.scheduledDateLabel.take(120),
        "createdAt" to FieldValue.serverTimestamp()
    )

    fun toBusinessBlueprint(doc: DocumentSnapshot, userId: String): BusinessBlueprintEntity? {
        if (!doc.exists()) return null
        return BusinessBlueprintEntity(
            id = doc.id,
            userId = userId,
            ideaPrompt = doc.getString("ideaPrompt").orEmpty(),
            blueprintJson = doc.getString("blueprintJson") ?: "{}",
            createdAt = tsMillis(doc, "createdAt")
        )
    }

    fun blueprintCreateMap(b: BusinessBlueprintEntity): Map<String, Any> = mapOf(
        "ideaPrompt" to b.ideaPrompt.ifBlank { "Digital Business Blueprint" }.take(1000),
        "blueprintJson" to b.blueprintJson.ifBlank { "{}" }.take(50_000),
        "createdAt" to FieldValue.serverTimestamp()
    )

    fun toLaunchStep(doc: DocumentSnapshot, userId: String): LaunchStepEntity? {
        if (!doc.exists()) return null
        return LaunchStepEntity(
            id = doc.id,
            userId = userId,
            stepNumber = longVal(doc, "stepNumber", 1L).toInt(),
            title = doc.getString("title").orEmpty(),
            description = doc.getString("description").orEmpty(),
            isCompleted = doc.getBoolean("completed") ?: false
        )
    }

    fun launchStepCreateMap(step: LaunchStepEntity): Map<String, Any> = mapOf(
        "stepNumber" to step.stepNumber.coerceIn(1, 50).toLong(),
        "title" to step.title.ifBlank { "Launch Step" }.take(160),
        "description" to step.description.take(1000),
        "completed" to step.isCompleted,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toCoachMessage(doc: DocumentSnapshot, userId: String): CoachMessageEntity? {
        if (!doc.exists()) return null
        return CoachMessageEntity(
            id = doc.id,
            userId = userId,
            sender = doc.getString("sender") ?: "COACH",
            message = doc.getString("message").orEmpty(),
            createdAt = tsMillis(doc, "createdAt")
        )
    }

    fun coachMessageCreateMap(m: CoachMessageEntity): Map<String, Any> = mapOf(
        "sender" to if (m.sender == "USER") "USER" else "COACH",
        "message" to m.message.ifBlank { "..." }.take(10_000),
        "createdAt" to FieldValue.serverTimestamp()
    )

    fun toCoachGoal(doc: DocumentSnapshot, userId: String): CoachGoalEntity? {
        if (!doc.exists()) return null
        return CoachGoalEntity(
            id = doc.id,
            userId = userId,
            title = doc.getString("title").orEmpty(),
            timeframe = doc.getString("timeframe") ?: "Weekly Goal",
            isCompleted = doc.getBoolean("completed") ?: false,
            createdAt = tsMillis(doc, "createdAt")
        )
    }

    fun coachGoalCreateMap(g: CoachGoalEntity): Map<String, Any> = mapOf(
        "title" to g.title.ifBlank { "Weekly Goal" }.take(300),
        "timeframe" to g.timeframe.ifBlank { "Weekly Goal" }.take(80),
        "completed" to g.isCompleted,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toAiUsageLog(doc: DocumentSnapshot): AiUsageLogEntity? {
        if (!doc.exists()) return null
        return AiUsageLogEntity(
            id = doc.id,
            userId = doc.getString("userId").orEmpty(),
            userEmail = doc.getString("userEmail").orEmpty(),
            actionName = doc.getString("actionName").orEmpty(),
            creditsSpent = longVal(doc, "creditsSpent", 0L).toInt(),
            isSampleMode = doc.getBoolean("sampleMode") ?: false,
            createdAt = tsMillis(doc, "createdAt")
        )
    }

    fun aiUsageLogCreateMap(log: AiUsageLogEntity): Map<String, Any> = mapOf(
        "userId" to log.userId.take(128),
        "userEmail" to log.userEmail.ifBlank { "creator@example.com" }.take(254),
        "actionName" to log.actionName.ifBlank { "AI Action" }.take(160),
        "creditsSpent" to log.creditsSpent.coerceIn(0, 1000).toLong(),
        "sampleMode" to log.isSampleMode,
        "createdAt" to FieldValue.serverTimestamp()
    )

    fun toSupportTicket(doc: DocumentSnapshot): SupportTicketEntity? {
        if (!doc.exists()) return null
        return SupportTicketEntity(
            id = doc.id,
            userId = doc.getString("userId").orEmpty(),
            userEmail = doc.getString("userEmail").orEmpty(),
            subject = doc.getString("subject").orEmpty(),
            details = doc.getString("details").orEmpty(),
            status = doc.getString("status") ?: "OPEN",
            adminReply = doc.getString("adminReply").orEmpty(),
            createdAt = tsMillis(doc, "createdAt")
        )
    }

    fun supportTicketCreateMap(t: SupportTicketEntity): Map<String, Any> = mapOf(
        "userId" to t.userId.take(128),
        "userEmail" to t.userEmail.ifBlank { "creator@example.com" }.take(254),
        "subject" to t.subject.trim().ifBlank { "Support Request" }.take(200),
        "details" to t.details.trim().ifBlank { "Support details" }.take(2000),
        "status" to "OPEN",
        "adminReply" to "",
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}
