package com.example

import com.example.data.ai.AiStudioRepository
import com.example.data.ai.CoachReply
import com.example.data.ai.GeneratedDesignConcept
import com.example.data.ai.GeneratedMarketingPack
import com.example.data.ai.GeneratedProductDraft
import com.example.data.firebase.StudioDefaults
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
import com.example.data.model.BusinessBlueprint
import com.example.data.model.MarketingSpecialist
import com.example.data.model.MembershipTier
import com.example.data.model.ProductChapter
import com.example.data.model.ProductType
import com.example.data.model.UserRole
import com.example.data.model.VisualStyle
import com.example.data.repository.StudioDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.util.UUID

class FakeAiStudioRepository(var shouldFail: Boolean = false) : AiStudioRepository {
    override val isLiveAiConnected: Boolean = true

    override suspend fun generateProduct(
        idea: String,
        productType: ProductType,
        style: VisualStyle,
        audience: String
    ): GeneratedProductDraft {
        if (shouldFail) throw IllegalStateException("Simulated Gemini outage")
        return GeneratedProductDraft(
            title = "Purpose & Profit: $idea",
            subtitle = "A complete ${productType.displayName} for $audience",
            description = "Structured digital download designed in ${style.displayName}.",
            chapters = listOf(
                ProductChapter("c1", 1, "Foundation", "Core mindset and mission."),
                ProductChapter("c2", 2, "Blueprint", "Step-by-step action framework."),
                ProductChapter("c3", 3, "Worksheets", "Guided implementation exercises."),
                ProductChapter("c4", 4, "Launch Plan", "First 14-day monetization checklist.")
            ),
            isSampleOutput = false
        )
    }

    override suspend fun regenerateChapter(
        productTitle: String,
        productType: ProductType,
        audience: String,
        chapterIndex: Int,
        existingChapterTitle: String,
        customDirection: String
    ): ProductChapter {
        if (shouldFail) throw IllegalStateException("Simulated Gemini outage")
        return ProductChapter(
            id = UUID.randomUUID().toString(),
            order = chapterIndex + 1,
            title = "$existingChapterTitle (Refined)",
            content = "Updated section incorporating: $customDirection"
        )
    }

    override suspend fun generateDesignConcept(
        productTitle: String,
        productType: ProductType,
        style: VisualStyle
    ): GeneratedDesignConcept = GeneratedDesignConcept(
        layoutNote = "Editorial luxury spread",
        coverConceptSummary = "Magenta & champagne gold cover",
        illustrationPrompt = "Botanical rose-gold crest",
        recommendedFont = "Playfair Display + Plus Jakarta Sans",
        isSampleOutput = false
    )

    override suspend fun generateBusinessBlueprint(
        idea: String,
        targetAudience: String,
        brandNameHint: String
    ): BusinessBlueprint = BusinessBlueprint(
        businessName = brandNameHint.ifBlank { "Warrior Co." },
        nicheAnalysis = "High-intent creator tools",
        targetCustomerProfile = targetAudience,
        pricingStrategy = "$27 starter / $97 bundle",
        salesStrategy = "Lead magnet + storefront checkout",
        brandingConcept = "Pink, magenta & champagne gold",
        salesPageHeadline = "Launch Faster with $idea",
        salesPageBody = "Complete ready-to-use digital toolkit.",
        marketplaceListingBlurb = "Instant digital download."
    )

    override suspend fun generateMarketingPack(
        specialist: MarketingSpecialist,
        productTitle: String,
        productType: ProductType,
        priceUsd: Double,
        targetAudience: String
    ): GeneratedMarketingPack = GeneratedMarketingPack(
        headline = "${specialist.title}: Launch $productTitle",
        bodyContent = "Complete campaign script for $targetAudience.",
        hashtags = "#digitalproducts #redeemedwarrior",
        scheduledDateLabel = "Week 1",
        isSampleOutput = false
    )

    override suspend fun sendCoachMessage(
        userMessage: String,
        creatorName: String,
        productCount: Int,
        publishedCount: Int
    ): CoachReply = CoachReply(
        message = "Great progress $creatorName! Focus on your next launch step.",
        suggestedGoalTitle = "Publish 1 storefront listing",
        suggestedGoalTimeframe = "Daily Assignment",
        isSampleOutput = false
    )
}

class FakeStudioDataSource : StudioDataSource {
    private val _users = MutableStateFlow<List<UserAccountEntity>>(emptyList())
    private val _plans = MutableStateFlow(StudioDefaults.defaultPlans)
    private val _announcements = MutableStateFlow<List<AnnouncementEntity>>(emptyList())
    private val _marketplaces = MutableStateFlow(StudioDefaults.defaultMarketplaces)
    private val _products = MutableStateFlow<List<DigitalProductEntity>>(emptyList())
    private val _brandKits = MutableStateFlow<Map<String, BrandKitEntity>>(emptyMap())
    private val _storefronts = MutableStateFlow<List<StorefrontEntity>>(emptyList())
    private val _discounts = MutableStateFlow<List<DiscountCodeEntity>>(emptyList())
    private val _orders = MutableStateFlow<List<OrderEntity>>(emptyList())
    private val _expenses = MutableStateFlow<List<ExpenseEntity>>(emptyList())
    private val _publishing = MutableStateFlow<List<PublishingRecordEntity>>(emptyList())
    private val _marketing = MutableStateFlow<List<MarketingAssetEntity>>(emptyList())
    private val _blueprints = MutableStateFlow<List<BusinessBlueprintEntity>>(emptyList())
    private val _steps = MutableStateFlow<List<LaunchStepEntity>>(emptyList())
    private val _messages = MutableStateFlow<List<CoachMessageEntity>>(emptyList())
    private val _goals = MutableStateFlow<List<CoachGoalEntity>>(emptyList())
    private val _usageLogs = MutableStateFlow<List<AiUsageLogEntity>>(emptyList())
    private val _tickets = MutableStateFlow<List<SupportTicketEntity>>(emptyList())

    override val plans: Flow<List<MembershipPlanEntity>> = _plans
    override val announcements: Flow<List<AnnouncementEntity>> = _announcements
    override val enabledMarketplaces: Flow<Set<String>> = _marketplaces
    override val allUsers: Flow<List<UserAccountEntity>> = _users
    override val allProducts: Flow<List<DigitalProductEntity>> = _products
    override val allOrders: Flow<List<OrderEntity>> = _orders
    override val allUsageLogs: Flow<List<AiUsageLogEntity>> = _usageLogs
    override val allTickets: Flow<List<SupportTicketEntity>> = _tickets

    override fun observeUser(userId: String) = _users.map { list -> list.firstOrNull { it.id == userId } }
    override fun observeUserProducts(userId: String) = _products.map { it.filter { p -> p.userId == userId } }
    override fun observeBrandKit(userId: String) = _brandKits.map { it[userId] }
    override fun observeStorefronts(userId: String) = _storefronts.map { it.filter { s -> s.userId == userId } }
    override fun observeDiscounts(userId: String) = _discounts.map { it.filter { d -> d.userId == userId } }
    override fun observeUserOrders(userId: String) = _orders.map { it.filter { o -> o.userId == userId } }
    override fun observeExpenses(userId: String) = _expenses.map { it.filter { e -> e.userId == userId } }
    override fun observePublishingRecords(userId: String) = _publishing.map { it.filter { p -> p.userId == userId } }
    override fun observeMarketingAssets(userId: String) = _marketing.map { it.filter { m -> m.userId == userId } }
    override fun observeBlueprints(userId: String) = _blueprints.map { it.filter { b -> b.userId == userId } }
    override fun observeLaunchSteps(userId: String) = _steps.map { it.filter { s -> s.userId == userId } }
    override fun observeCoachMessages(userId: String) = _messages.map { it.filter { m -> m.userId == userId } }
    override fun observeCoachGoals(userId: String) = _goals.map { it.filter { g -> g.userId == userId } }
    override fun observeUserUsageLogs(userId: String) = _usageLogs.map { it.filter { u -> u.userId == userId } }
    override fun observeUserTickets(userId: String) = _tickets.map { it.filter { t -> t.userId == userId } }

    override suspend fun getUserById(userId: String) = _users.value.firstOrNull { it.id == userId }
    override suspend fun getPlan(tierKey: String) = _plans.value.firstOrNull { it.tierKey == tierKey }

    override suspend fun ensureSignedInProfile(
        uid: String,
        email: String,
        displayName: String,
        isEmailVerified: Boolean
    ): Result<UserAccountEntity> {
        val existing = getUserById(uid)
        if (existing != null) return Result.success(existing)
        val isOwner = email.equals(StudioDefaults.OWNER_ADMIN_EMAIL, ignoreCase = true) && isEmailVerified
        val created = UserAccountEntity(
            id = uid,
            email = email,
            fullName = displayName.ifBlank { "Warrior" },
            role = if (isOwner) UserRole.ADMIN.name else UserRole.CREATOR.name,
            membershipTier = if (isOwner) MembershipTier.ELITE_WARRIOR.name else MembershipTier.FREE_WARRIOR.name,
            creditsRemaining = if (isOwner) 1000 else 25
        )
        _users.value = _users.value + created
        _discounts.value = _discounts.value + DiscountCodeEntity("warrior15", uid, "WARRIOR15", 15, true, 0)
        return Result.success(created)
    }

    override suspend fun spendCreditsAndLog(
        userId: String,
        actionName: String,
        cost: Int,
        isSampleMode: Boolean
    ): Result<UserAccountEntity> {
        val user = getUserById(userId) ?: return Result.failure(IllegalStateException("Missing user"))
        if (user.creditsRemaining < cost) return Result.failure(IllegalStateException("Insufficient credits"))
        val updated = user.copy(creditsRemaining = user.creditsRemaining - cost)
        _users.value = _users.value.map { if (it.id == userId) updated else it }
        _usageLogs.value = _usageLogs.value + AiUsageLogEntity(
            id = UUID.randomUUID().toString(),
            userId = userId,
            userEmail = user.email,
            actionName = actionName,
            creditsSpent = cost,
            isSampleMode = isSampleMode
        )
        return Result.success(updated)
    }

    override suspend fun createProduct(product: DigitalProductEntity): Result<Unit> {
        _products.value = _products.value + product
        return Result.success(Unit)
    }

    override suspend fun updateProduct(product: DigitalProductEntity): Result<Unit> {
        _products.value = _products.value.map { if (it.id == product.id) product else it }
        return Result.success(Unit)
    }

    override suspend fun deleteProduct(productId: String): Result<Unit> {
        _products.value = _products.value.filterNot { it.id == productId }
        return Result.success(Unit)
    }

    override suspend fun saveBrandKit(kit: BrandKitEntity): Result<Unit> {
        _brandKits.value = _brandKits.value + (kit.userId to kit)
        return Result.success(Unit)
    }

    override suspend fun createStorefront(storefront: StorefrontEntity): Result<Unit> {
        _storefronts.value = _storefronts.value + storefront
        return Result.success(Unit)
    }

    override suspend fun updateStorefront(storefront: StorefrontEntity): Result<Unit> {
        _storefronts.value = _storefronts.value.filterNot { it.id == storefront.id } + storefront
        return Result.success(Unit)
    }

    override suspend fun createDiscountCode(userId: String, discount: DiscountCodeEntity): Result<Unit> {
        _discounts.value = _discounts.value + discount
        return Result.success(Unit)
    }

    override suspend fun toggleDiscountCode(userId: String, discount: DiscountCodeEntity): Result<Unit> {
        _discounts.value = _discounts.value.map { if (it.id == discount.id) it.copy(isActive = !it.isActive) else it }
        return Result.success(Unit)
    }

    override suspend fun findActiveDiscount(userId: String, code: String): DiscountCodeEntity? =
        _discounts.value.firstOrNull { it.userId == userId && it.code.equals(code, ignoreCase = true) && it.isActive }

    override suspend fun incrementDiscountRedemption(userId: String, discountId: String): Result<Unit> {
        _discounts.value = _discounts.value.map { if (it.id == discountId) it.copy(redemptions = it.redemptions + 1) else it }
        return Result.success(Unit)
    }

    override suspend fun insertOrder(order: OrderEntity): Result<Unit> {
        _orders.value = _orders.value + order
        return Result.success(Unit)
    }

    override suspend fun insertExpense(expense: ExpenseEntity): Result<Unit> {
        _expenses.value = _expenses.value + expense
        return Result.success(Unit)
    }

    override suspend fun deleteExpense(userId: String, expenseId: String): Result<Unit> {
        _expenses.value = _expenses.value.filterNot { it.id == expenseId }
        return Result.success(Unit)
    }

    override suspend fun insertPublishingRecord(record: PublishingRecordEntity): Result<Unit> {
        _publishing.value = _publishing.value + record
        return Result.success(Unit)
    }

    override suspend fun insertBlueprint(blueprint: BusinessBlueprintEntity): Result<Unit> {
        _blueprints.value = _blueprints.value + blueprint
        return Result.success(Unit)
    }

    override suspend fun toggleLaunchStep(step: LaunchStepEntity): Result<Unit> {
        _steps.value = _steps.value.map { if (it.id == step.id) it.copy(isCompleted = !it.isCompleted) else it }
        return Result.success(Unit)
    }

    override suspend fun insertMarketingAsset(asset: MarketingAssetEntity): Result<Unit> {
        _marketing.value = _marketing.value + asset
        return Result.success(Unit)
    }

    override suspend fun deleteMarketingAsset(userId: String, assetId: String): Result<Unit> {
        _marketing.value = _marketing.value.filterNot { it.id == assetId }
        return Result.success(Unit)
    }

    override suspend fun insertCoachMessage(message: CoachMessageEntity): Result<Unit> {
        _messages.value = _messages.value + message
        return Result.success(Unit)
    }

    override suspend fun insertCoachGoal(goal: CoachGoalEntity): Result<Unit> {
        _goals.value = _goals.value + goal
        return Result.success(Unit)
    }

    override suspend fun toggleCoachGoal(goal: CoachGoalEntity): Result<Unit> {
        _goals.value = _goals.value.map { if (it.id == goal.id) it.copy(isCompleted = !it.isCompleted) else it }
        return Result.success(Unit)
    }

    override suspend fun updateUserMembership(userId: String, tierKey: String, credits: Int): Result<Unit> {
        _users.value = _users.value.map {
            if (it.id == userId) it.copy(membershipTier = tierKey, creditsRemaining = credits) else it
        }
        return Result.success(Unit)
    }

    override suspend fun insertSupportTicket(ticket: SupportTicketEntity): Result<Unit> {
        _tickets.value = _tickets.value + ticket
        return Result.success(Unit)
    }

    override suspend fun adminAdjustUserCredits(userId: String, delta: Int): Result<Unit> {
        _users.value = _users.value.map {
            if (it.id == userId) it.copy(creditsRemaining = (it.creditsRemaining + delta).coerceAtLeast(0)) else it
        }
        return Result.success(Unit)
    }

    override suspend fun adminSetUserRole(userId: String, role: UserRole): Result<Unit> {
        _users.value = _users.value.map { if (it.id == userId) it.copy(role = role.name) else it }
        return Result.success(Unit)
    }

    override suspend fun adminSetUserSuspended(userId: String, suspended: Boolean): Result<Unit> {
        _users.value = _users.value.map { if (it.id == userId) it.copy(isSuspended = suspended) else it }
        return Result.success(Unit)
    }

    override suspend fun adminSavePlan(plan: MembershipPlanEntity): Result<Unit> {
        _plans.value = _plans.value.map { if (it.tierKey == plan.tierKey) plan else it }
        return Result.success(Unit)
    }

    override suspend fun adminUpdateProductModeration(productId: String, status: String): Result<Unit> {
        _products.value = _products.value.map { if (it.id == productId) it.copy(moderationStatus = status) else it }
        return Result.success(Unit)
    }

    override suspend fun adminPostAnnouncement(announcement: AnnouncementEntity): Result<Unit> {
        _announcements.value = _announcements.value + announcement
        return Result.success(Unit)
    }

    override suspend fun adminDeleteAnnouncement(id: String): Result<Unit> {
        _announcements.value = _announcements.value.filterNot { it.id == id }
        return Result.success(Unit)
    }

    override suspend fun adminResolveTicket(ticket: SupportTicketEntity, reply: String): Result<Unit> {
        _tickets.value = _tickets.value.map { if (it.id == ticket.id) it.copy(status = "RESOLVED", adminReply = reply) else it }
        return Result.success(Unit)
    }

    override suspend fun adminSetMarketplaceEnabled(platformKey: String, enabled: Boolean): Result<Unit> {
        _marketplaces.value = if (enabled) _marketplaces.value + platformKey else _marketplaces.value - platformKey
        return Result.success(Unit)
    }
}
