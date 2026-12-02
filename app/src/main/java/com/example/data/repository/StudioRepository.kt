package com.example.data.repository

import android.content.Context
import com.example.data.ai.AiStudioRepository
import com.example.data.ai.CoachReply
import com.example.data.ai.FirebaseAiStudioRepository
import com.example.data.ai.GeneratedDesignConcept
import com.example.data.ai.GeneratedMarketingPack
import com.example.data.export.ProductExporter
import com.example.data.firebase.FirestoreStudioDataSource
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
import com.example.data.local.UserPreferences
import com.example.data.model.BusinessBlueprint
import com.example.data.model.CreditCosts
import com.example.data.model.DesignConfig
import com.example.data.model.MarketplaceCredentials
import com.example.data.model.MarketplacePlatform
import com.example.data.model.MarketingSpecialist
import com.example.data.model.ProductChapter
import com.example.data.model.ProductType
import com.example.data.model.PublishStatus
import com.example.data.model.UserRole
import com.example.data.model.VisualStyle
import com.example.data.network.MarketplacePublishResult
import com.example.data.network.MarketplacePublisher
import com.example.data.network.StripeCheckoutResult
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class StudioRepository(
    context: Context,
    private val dataSource: StudioDataSource = FirestoreStudioDataSource(context),
    val prefs: UserPreferences = UserPreferences(context),
    val aiRepository: AiStudioRepository = FirebaseAiStudioRepository(),
    val publisher: MarketplacePublisher = MarketplacePublisher(),
    val exporter: ProductExporter = ProductExporter(context)
) {
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val chapterListType = Types.newParameterizedType(List::class.java, ProductChapter::class.java)
    private val chaptersAdapter = moshi.adapter<List<ProductChapter>>(chapterListType)
    private val designAdapter = moshi.adapter(DesignConfig::class.java)
    private val blueprintAdapter = moshi.adapter(BusinessBlueprint::class.java)

    val themeMode: Flow<String> = prefs.themeMode
    val credentials: Flow<MarketplaceCredentials> = prefs.marketplaceCredentials
    val enabledMarketplaces: Flow<Set<String>> = dataSource.enabledMarketplaces
    val plans: Flow<List<MembershipPlanEntity>> = dataSource.plans
    val announcements: Flow<List<AnnouncementEntity>> = dataSource.announcements

    // Admin global streams (collect only when verified admin)
    val allUsers: Flow<List<UserAccountEntity>> = dataSource.allUsers
    val allProducts: Flow<List<DigitalProductEntity>> = dataSource.allProducts
    val allOrders: Flow<List<OrderEntity>> = dataSource.allOrders
    val allUsageLogs: Flow<List<AiUsageLogEntity>> = dataSource.allUsageLogs
    val allTickets: Flow<List<SupportTicketEntity>> = dataSource.allTickets

    fun observeUser(userId: String): Flow<UserAccountEntity?> = dataSource.observeUser(userId)
    fun observeUserProducts(userId: String): Flow<List<DigitalProductEntity>> = dataSource.observeUserProducts(userId)
    fun observeBrandKit(userId: String): Flow<BrandKitEntity?> = dataSource.observeBrandKit(userId)
    fun observeStorefronts(userId: String): Flow<List<StorefrontEntity>> = dataSource.observeStorefronts(userId)
    fun observeDiscounts(userId: String): Flow<List<DiscountCodeEntity>> = dataSource.observeDiscounts(userId)
    fun observeUserOrders(userId: String): Flow<List<OrderEntity>> = dataSource.observeUserOrders(userId)
    fun observeExpenses(userId: String): Flow<List<ExpenseEntity>> = dataSource.observeExpenses(userId)
    fun observePublishingRecords(userId: String): Flow<List<PublishingRecordEntity>> = dataSource.observePublishingRecords(userId)
    fun observeMarketingAssets(userId: String): Flow<List<MarketingAssetEntity>> = dataSource.observeMarketingAssets(userId)
    fun observeBlueprints(userId: String): Flow<List<BusinessBlueprintEntity>> = dataSource.observeBlueprints(userId)
    fun observeLaunchSteps(userId: String): Flow<List<LaunchStepEntity>> = dataSource.observeLaunchSteps(userId)
    fun observeCoachMessages(userId: String): Flow<List<CoachMessageEntity>> = dataSource.observeCoachMessages(userId)
    fun observeCoachGoals(userId: String): Flow<List<CoachGoalEntity>> = dataSource.observeCoachGoals(userId)
    fun observeUserUsageLogs(userId: String): Flow<List<AiUsageLogEntity>> = dataSource.observeUserUsageLogs(userId)
    fun observeUserTickets(userId: String): Flow<List<SupportTicketEntity>> = dataSource.observeUserTickets(userId)

    fun parseChapters(json: String): List<ProductChapter> =
        runCatching { chaptersAdapter.fromJson(json) }.getOrNull().orEmpty()

    fun serializeChapters(chapters: List<ProductChapter>): String =
        chaptersAdapter.toJson(chapters)

    fun parseDesignConfig(json: String): DesignConfig =
        runCatching { designAdapter.fromJson(json) }.getOrNull() ?: DesignConfig()

    fun serializeDesignConfig(config: DesignConfig): String =
        designAdapter.toJson(config)

    fun parseBlueprint(json: String): BusinessBlueprint? =
        runCatching { blueprintAdapter.fromJson(json) }.getOrNull()

    suspend fun ensureSignedInProfile(
        uid: String,
        email: String,
        displayName: String,
        isEmailVerified: Boolean
    ): Result<UserAccountEntity> =
        dataSource.ensureSignedInProfile(uid, email, displayName, isEmailVerified)

    private suspend fun verifyCreditBalance(userId: String, cost: Int): Result<UserAccountEntity> {
        val user = dataSource.getUserById(userId)
            ?: return Result.failure(IllegalStateException("Creator profile not found."))
        if (user.isSuspended) {
            return Result.failure(IllegalStateException("This account is currently suspended by the Platform Owner."))
        }
        if (user.creditsRemaining < cost) {
            return Result.failure(
                IllegalStateException("Insufficient credits ($cost required, ${user.creditsRemaining} available).")
            )
        }
        return Result.success(user)
    }

    suspend fun generateAndSaveProduct(
        userId: String,
        idea: String,
        productType: ProductType,
        style: VisualStyle,
        audience: String
    ): Result<DigitalProductEntity> {
        verifyCreditBalance(userId, CreditCosts.GENERATE_FULL_PRODUCT).onFailure { return Result.failure(it) }

        return try {
            val draft = aiRepository.generateProduct(idea, productType, style, audience)
            val designConfig = DesignConfig(
                primaryColorHex = style.primaryHex,
                accentColorHex = style.accentHex,
                coverPresetKey = if (style == VisualStyle.IVORY_BOUTIQUE) "champagne_glow" else "luxe_pink"
            )
            val entity = DigitalProductEntity(
                id = UUID.randomUUID().toString(),
                userId = userId,
                title = draft.title,
                subtitle = draft.subtitle,
                description = draft.description,
                productType = productType.displayName,
                visualStyle = style.displayName,
                targetAudience = audience.ifBlank { "Ambitious Digital Creators" },
                chaptersJson = serializeChapters(draft.chapters),
                designConfigJson = serializeDesignConfig(designConfig),
                priceUsd = productType.suggestedPriceUsd,
                isSampleAiGenerated = draft.isSampleOutput
            )
            dataSource.spendCreditsAndLog(
                userId = userId,
                actionName = "Generate ${productType.displayName}",
                cost = CreditCosts.GENERATE_FULL_PRODUCT,
                isSampleMode = draft.isSampleOutput
            ).onFailure { return Result.failure(it) }
            dataSource.createProduct(entity).onFailure { return Result.failure(it) }
            Result.success(entity)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun regenerateProductChapter(
        userId: String,
        product: DigitalProductEntity,
        chapterIndex: Int,
        customDirection: String
    ): Result<DigitalProductEntity> {
        verifyCreditBalance(userId, CreditCosts.REGENERATE_SECTION).onFailure { return Result.failure(it) }

        val chapters = parseChapters(product.chaptersJson).toMutableList()
        if (chapterIndex !in chapters.indices) {
            return Result.failure(IllegalArgumentException("Section not found."))
        }
        val productType = ProductType.entries.firstOrNull { it.displayName == product.productType } ?: ProductType.EBOOK
        return try {
            val updatedChapter = aiRepository.regenerateChapter(
                productTitle = product.title,
                productType = productType,
                audience = product.targetAudience,
                chapterIndex = chapterIndex,
                existingChapterTitle = chapters[chapterIndex].title,
                customDirection = customDirection
            )
            chapters[chapterIndex] = updatedChapter
            val updatedProduct = product.copy(
                chaptersJson = serializeChapters(chapters),
                updatedAt = System.currentTimeMillis()
            )
            dataSource.spendCreditsAndLog(
                userId = userId,
                actionName = "Regenerate Section ${chapterIndex + 1}",
                cost = CreditCosts.REGENERATE_SECTION,
                isSampleMode = !aiRepository.isLiveAiConnected
            ).onFailure { return Result.failure(it) }
            dataSource.updateProduct(updatedProduct).onFailure { return Result.failure(it) }
            Result.success(updatedProduct)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveProductEdits(product: DigitalProductEntity): Result<Unit> =
        dataSource.updateProduct(product.copy(updatedAt = System.currentTimeMillis()))

    suspend fun deleteProduct(productId: String): Result<Unit> =
        dataSource.deleteProduct(productId)

    suspend fun generateDesignConcept(
        userId: String,
        product: DigitalProductEntity,
        style: VisualStyle
    ): Result<GeneratedDesignConcept> {
        verifyCreditBalance(userId, CreditCosts.GENERATE_DESIGN_CONCEPT).onFailure { return Result.failure(it) }
        val type = ProductType.entries.firstOrNull { it.displayName == product.productType } ?: ProductType.EBOOK
        return try {
            val concept = aiRepository.generateDesignConcept(product.title, type, style)
            dataSource.spendCreditsAndLog(
                userId = userId,
                actionName = "AI Cover & Layout Concept",
                cost = CreditCosts.GENERATE_DESIGN_CONCEPT,
                isSampleMode = concept.isSampleOutput
            ).onFailure { return Result.failure(it) }
            Result.success(concept)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveBrandKit(kit: BrandKitEntity): Result<Unit> =
        dataSource.saveBrandKit(kit)

    suspend fun generateBusinessBlueprint(
        userId: String,
        idea: String,
        audience: String,
        brandHint: String
    ): Result<BusinessBlueprint> {
        verifyCreditBalance(userId, CreditCosts.GENERATE_BUSINESS_BLUEPRINT).onFailure { return Result.failure(it) }
        return try {
            val blueprint = aiRepository.generateBusinessBlueprint(idea, audience, brandHint)
            dataSource.spendCreditsAndLog(
                userId = userId,
                actionName = "AI Business Blueprint",
                cost = CreditCosts.GENERATE_BUSINESS_BLUEPRINT,
                isSampleMode = !aiRepository.isLiveAiConnected
            ).onFailure { return Result.failure(it) }
            dataSource.insertBlueprint(
                BusinessBlueprintEntity(
                    id = UUID.randomUUID().toString(),
                    userId = userId,
                    ideaPrompt = idea,
                    blueprintJson = blueprintAdapter.toJson(blueprint)
                )
            ).onFailure { return Result.failure(it) }
            Result.success(blueprint)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleLaunchStep(step: LaunchStepEntity): Result<Unit> =
        dataSource.toggleLaunchStep(step)

    suspend fun generateMarketingAsset(
        userId: String,
        specialist: MarketingSpecialist,
        product: DigitalProductEntity
    ): Result<MarketingAssetEntity> {
        verifyCreditBalance(userId, CreditCosts.GENERATE_MARKETING_PACK).onFailure { return Result.failure(it) }
        val type = ProductType.entries.firstOrNull { it.displayName == product.productType } ?: ProductType.EBOOK
        return try {
            val pack: GeneratedMarketingPack = aiRepository.generateMarketingPack(
                specialist = specialist,
                productTitle = product.title,
                productType = type,
                priceUsd = product.priceUsd,
                targetAudience = product.targetAudience
            )
            dataSource.spendCreditsAndLog(
                userId = userId,
                actionName = "${specialist.title} Campaign",
                cost = CreditCosts.GENERATE_MARKETING_PACK,
                isSampleMode = pack.isSampleOutput
            ).onFailure { return Result.failure(it) }
            val asset = MarketingAssetEntity(
                id = UUID.randomUUID().toString(),
                userId = userId,
                productId = product.id,
                productTitle = product.title,
                specialist = specialist.title,
                headline = pack.headline,
                bodyContent = pack.bodyContent,
                hashtags = pack.hashtags,
                scheduledDateLabel = pack.scheduledDateLabel
            )
            dataSource.insertMarketingAsset(asset).onFailure { return Result.failure(it) }
            Result.success(asset)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteMarketingAsset(userId: String, id: String): Result<Unit> =
        dataSource.deleteMarketingAsset(userId, id)

    suspend fun sendCoachMessage(
        userId: String,
        creatorName: String,
        userText: String,
        productCount: Int,
        publishedCount: Int
    ): Result<CoachReply> {
        verifyCreditBalance(userId, CreditCosts.COACH_SESSION_MESSAGE).onFailure { return Result.failure(it) }
        return try {
            val reply = aiRepository.sendCoachMessage(userText, creatorName, productCount, publishedCount)
            dataSource.spendCreditsAndLog(
                userId = userId,
                actionName = "AI Business Coach Message",
                cost = CreditCosts.COACH_SESSION_MESSAGE,
                isSampleMode = reply.isSampleOutput
            ).onFailure { return Result.failure(it) }

            dataSource.insertCoachMessage(
                CoachMessageEntity(
                    id = UUID.randomUUID().toString(),
                    userId = userId,
                    sender = "USER",
                    message = userText.trim()
                )
            )
            dataSource.insertCoachMessage(
                CoachMessageEntity(
                    id = UUID.randomUUID().toString(),
                    userId = userId,
                    sender = "COACH",
                    message = reply.message
                )
            )
            reply.suggestedGoalTitle?.let { goalTitle ->
                dataSource.insertCoachGoal(
                    CoachGoalEntity(
                        id = UUID.randomUUID().toString(),
                        userId = userId,
                        title = goalTitle,
                        timeframe = reply.suggestedGoalTimeframe
                    )
                )
            }
            Result.success(reply)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleCoachGoal(goal: CoachGoalEntity): Result<Unit> =
        dataSource.toggleCoachGoal(goal)

    suspend fun saveStorefront(storefront: StorefrontEntity): Result<Unit> =
        dataSource.updateStorefront(storefront)

    suspend fun createStorefront(userId: String, name: String, bio: String): Result<Unit> {
        dataSource.getUserById(userId) ?: return Result.failure(IllegalStateException("User not found"))
        return dataSource.createStorefront(
            StorefrontEntity(
                id = UUID.randomUUID().toString(),
                userId = userId,
                storeName = name.trim().ifBlank { "New Warrior Boutique" },
                slug = name.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-'),
                bio = bio.trim().ifBlank { "Curated digital products built with purpose." },
                welcomeHeadline = "Shop Digital Downloads",
                stripeConnected = false
            )
        )
    }

    suspend fun addDiscountCode(userId: String, code: String, percentOff: Int): Result<Unit> {
        val cleanCode = code.trim().uppercase().replace(" ", "")
        if (cleanCode.isBlank()) return Result.failure(IllegalArgumentException("Enter a valid discount code."))
        return dataSource.createDiscountCode(
            userId,
            DiscountCodeEntity(
                id = UUID.randomUUID().toString(),
                userId = userId,
                code = cleanCode,
                percentOff = percentOff.coerceIn(5, 90),
                isActive = true
            )
        )
    }

    suspend fun toggleDiscountCode(userId: String, discount: DiscountCodeEntity): Result<Unit> =
        dataSource.toggleDiscountCode(userId, discount)

    suspend fun processStorefrontOrder(
        userId: String,
        product: DigitalProductEntity,
        customerName: String,
        customerEmail: String,
        discountCodeInput: String,
        useStripeCheckout: Boolean,
        stripeSecretKey: String
    ): Result<Pair<OrderEntity, StripeCheckoutResult?>> {
        val subtotal = product.priceUsd
        val discount = if (discountCodeInput.isNotBlank()) {
            dataSource.findActiveDiscount(userId, discountCodeInput.trim())
        } else null

        val discountAmt = if (discount != null) subtotal * (discount.percentOff / 100.0) else 0.0
        val finalTotal = (subtotal - discountAmt).coerceAtLeast(0.50)

        var stripeResult: StripeCheckoutResult? = null
        val processor = if (useStripeCheckout) {
            stripeResult = publisher.createStripeCheckoutSession(
                product = product,
                finalPriceUsd = finalTotal,
                customerEmail = customerEmail.trim(),
                stripeSecretKey = stripeSecretKey
            )
            if (!stripeResult.success) {
                return Result.failure(IllegalStateException(stripeResult.message))
            }
            "Stripe Checkout"
        } else {
            "Direct Storefront Record"
        }

        if (discount != null) {
            dataSource.incrementDiscountRedemption(userId, discount.id)
        }

        val order = OrderEntity(
            id = UUID.randomUUID().toString(),
            userId = userId,
            productId = product.id,
            productTitle = product.title,
            customerName = customerName.trim().ifBlank { "Valued Customer" },
            customerEmail = customerEmail.trim().ifBlank { "customer@example.com" },
            subtotalUsd = subtotal,
            discountCode = discount?.code.orEmpty(),
            discountUsd = discountAmt,
            totalUsd = finalTotal,
            paymentProcessor = processor,
            paymentStatus = if (useStripeCheckout) "STRIPE_SESSION_CREATED" else "RECORDED_PAID",
            receiptNumber = "RW-${(100000..999999).random()}"
        )
        dataSource.insertOrder(order).onFailure { return Result.failure(it) }
        return Result.success(order to stripeResult)
    }

    suspend fun addExpense(userId: String, title: String, category: String, amountUsd: Double): Result<Unit> =
        dataSource.insertExpense(
            ExpenseEntity(
                id = UUID.randomUUID().toString(),
                userId = userId,
                title = title.trim(),
                category = category.trim().ifBlank { "Tools & Marketing" },
                amountUsd = amountUsd.coerceAtLeast(0.0)
            )
        )

    suspend fun deleteExpense(userId: String, id: String): Result<Unit> =
        dataSource.deleteExpense(userId, id)

    suspend fun publishToMarketplace(
        userId: String,
        platform: MarketplacePlatform,
        product: DigitalProductEntity,
        creds: MarketplaceCredentials
    ): MarketplacePublishResult {
        val result = publisher.publishProduct(platform, product, creds)
        dataSource.insertPublishingRecord(
            PublishingRecordEntity(
                id = UUID.randomUUID().toString(),
                userId = userId,
                productId = product.id,
                productTitle = product.title,
                platform = platform.displayName,
                status = result.status.name,
                externalProductId = result.externalProductId,
                externalUrl = result.externalUrl,
                responseMessage = result.message
            )
        )
        return result
    }

    suspend fun recordManualPackageExport(
        userId: String,
        platform: MarketplacePlatform,
        product: DigitalProductEntity
    ): Result<Unit> = dataSource.insertPublishingRecord(
        PublishingRecordEntity(
            id = UUID.randomUUID().toString(),
            userId = userId,
            productId = product.id,
            productTitle = product.title,
            platform = platform.displayName,
            status = PublishStatus.EXPORTED_PACKAGE.name,
            responseMessage = "Ready-to-upload Listing Package exported for ${platform.displayName} manual publishing."
        )
    )

    suspend fun switchMembershipPlan(userId: String, tierKey: String): Result<Unit> {
        val plan = dataSource.getPlan(tierKey)
            ?: return Result.failure(IllegalArgumentException("Plan not found."))
        return dataSource.updateUserMembership(userId, plan.tierKey, plan.monthlyCredits)
    }

    suspend fun submitSupportTicket(userId: String, email: String, subject: String, details: String): Result<Unit> =
        dataSource.insertSupportTicket(
            SupportTicketEntity(
                id = UUID.randomUUID().toString(),
                userId = userId,
                userEmail = email,
                subject = subject.trim(),
                details = details.trim()
            )
        )

    // Admin actions
    suspend fun adminAdjustUserCredits(userId: String, delta: Int): Result<Unit> =
        dataSource.adminAdjustUserCredits(userId, delta)

    suspend fun adminSetUserRole(userId: String, role: UserRole): Result<Unit> =
        dataSource.adminSetUserRole(userId, role)

    suspend fun adminSetUserSuspended(userId: String, suspended: Boolean): Result<Unit> =
        dataSource.adminSetUserSuspended(userId, suspended)

    suspend fun adminSavePlan(plan: MembershipPlanEntity): Result<Unit> =
        dataSource.adminSavePlan(plan)

    suspend fun adminUpdateProductModeration(productId: String, status: String): Result<Unit> =
        dataSource.adminUpdateProductModeration(productId, status)

    suspend fun adminPostAnnouncement(title: String, message: String): Result<Unit> =
        dataSource.adminPostAnnouncement(
            AnnouncementEntity(
                id = UUID.randomUUID().toString(),
                title = title.trim(),
                message = message.trim(),
                isActive = true
            )
        )

    suspend fun adminDeleteAnnouncement(id: String): Result<Unit> =
        dataSource.adminDeleteAnnouncement(id)

    suspend fun adminResolveTicket(ticket: SupportTicketEntity, reply: String): Result<Unit> =
        dataSource.adminResolveTicket(ticket, reply.trim())

    suspend fun adminSetMarketplaceEnabled(platformKey: String, enabled: Boolean): Result<Unit> =
        dataSource.adminSetMarketplaceEnabled(platformKey, enabled)
}
