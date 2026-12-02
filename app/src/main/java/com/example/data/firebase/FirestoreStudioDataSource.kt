package com.example.data.firebase

import android.content.Context
import com.example.R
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
import com.example.data.repository.StudioDataSource
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

object StudioDefaults {
    const val OWNER_ADMIN_EMAIL = "godsredeemedwarrior@gmail.com"

    val defaultMarketplaces: Set<String> = setOf(
        "SHOPIFY", "WOOCOMMERCE", "GUMROAD", "PAYHIP", "ETSY", "CUSTOM_WEBHOOK"
    )

    val defaultPlans: List<MembershipPlanEntity> = listOf(
        MembershipPlanEntity(
            tierKey = MembershipTier.FREE_WARRIOR.name,
            displayName = "FREE WARRIOR",
            monthlyPriceUsd = 0.0,
            monthlyCredits = 25,
            maxStorefronts = 1,
            allowsAdvancedDesign = false,
            allowsMarketingDept = true,
            allowsStoreIntegrations = false,
            allowsAnalyticsPro = false,
            benefitsSummary = "25 monthly credits • Basic product templates • Starter AI assistant • 1 starter storefront"
        ),
        MembershipPlanEntity(
            tierKey = MembershipTier.PRO_WARRIOR.name,
            displayName = "PRO WARRIOR",
            monthlyPriceUsd = 39.0,
            monthlyCredits = 200,
            maxStorefronts = 3,
            allowsAdvancedDesign = true,
            allowsMarketingDept = true,
            allowsStoreIntegrations = true,
            allowsAnalyticsPro = true,
            benefitsSummary = "200 monthly credits • Premium templates • Full Design Studio • 10 AI Marketing Specialists • Marketplace APIs"
        ),
        MembershipPlanEntity(
            tierKey = MembershipTier.ELITE_WARRIOR.name,
            displayName = "ELITE WARRIOR",
            monthlyPriceUsd = 99.0,
            monthlyCredits = 1000,
            maxStorefronts = 10,
            allowsAdvancedDesign = true,
            allowsMarketingDept = true,
            allowsStoreIntegrations = true,
            allowsAnalyticsPro = true,
            benefitsSummary = "1,000 monthly credits • Full automation workflows • Multi-storefronts • Advanced Profit Analytics • Priority support"
        )
    )
}

class FirestoreStudioDataSource(
    context: Context,
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(
        context.getString(R.string.firestore_database_id)
    ),
    private val auth: FirebaseAuth = Firebase.auth
) : StudioDataSource {

    private fun requireUserId(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Please sign in with Google first.")

    private fun requireValidId(id: String, label: String): String {
        val clean = id.trim()
        require(clean.isNotEmpty() && clean.length <= 128 && clean.matches(Regex("^[a-zA-Z0-9_\\-]+$"))) {
            "Invalid $label identifier."
        }
        return clean
    }

    private fun userDoc(uid: String) = db.collection("users").document(requireValidId(uid, "user"))

    private fun <T> Query.observeList(
        path: String,
        ownerUid: String? = null,
        mapper: (com.google.firebase.firestore.DocumentSnapshot) -> T?
    ): Flow<List<T>> = snapshots()
        .map { snap -> snap.documents.mapNotNull(mapper) }
        .catch { e ->
            if (e is CancellationException) throw e
            val root = extractFirestoreRootError(e)
            if (ownerUid == null || auth.currentUser?.uid == ownerUid) {
                handleFirestoreError(root, OperationType.LIST, path)
            }
            throw root
        }

    override val plans: Flow<List<MembershipPlanEntity>> =
        db.collection("membership_plans")
            .observeList("membership_plans") { FirestoreMappers.toMembershipPlan(it) }
            .map { list ->
                (list.ifEmpty { StudioDefaults.defaultPlans }).sortedBy { it.monthlyPriceUsd }
            }

    override val announcements: Flow<List<AnnouncementEntity>> =
        db.collection("platform_announcements")
            .observeList("platform_announcements") { FirestoreMappers.toAnnouncement(it) }
            .map { list -> list.sortedByDescending { it.createdAt } }

    override val enabledMarketplaces: Flow<Set<String>> =
        db.collection("platform_config").document("marketplaces")
            .snapshots()
            .map { doc ->
                if (!doc.exists()) {
                    StudioDefaults.defaultMarketplaces
                } else {
                    @Suppress("UNCHECKED_CAST")
                    val raw = doc.get("enabledMarketplaces") as? List<*>
                    raw?.mapNotNull { it as? String }?.toSet() ?: StudioDefaults.defaultMarketplaces
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                val root = extractFirestoreRootError(e)
                handleFirestoreError(root, OperationType.GET, "platform_config/marketplaces")
                throw root
            }

    override val allUsers: Flow<List<UserAccountEntity>> =
        db.collection("users")
            .observeList("users") { FirestoreMappers.toUserAccount(it) }
            .map { list -> list.sortedByDescending { it.createdAt } }

    override val allProducts: Flow<List<DigitalProductEntity>> =
        db.collection("digital_products")
            .observeList("digital_products") { FirestoreMappers.toDigitalProduct(it) }
            .map { list -> list.sortedByDescending { it.updatedAt } }

    override val allOrders: Flow<List<OrderEntity>> =
        db.collection("store_orders")
            .observeList("store_orders") { FirestoreMappers.toOrder(it) }
            .map { list -> list.sortedByDescending { it.createdAt } }

    override val allUsageLogs: Flow<List<AiUsageLogEntity>> =
        db.collection("ai_usage_logs")
            .observeList("ai_usage_logs") { FirestoreMappers.toAiUsageLog(it) }
            .map { list -> list.sortedByDescending { it.createdAt } }

    override val allTickets: Flow<List<SupportTicketEntity>> =
        db.collection("support_tickets")
            .observeList("support_tickets") { FirestoreMappers.toSupportTicket(it) }
            .map { list -> list.sortedByDescending { it.createdAt } }

    override fun observeUser(userId: String): Flow<UserAccountEntity?> =
        userDoc(userId).snapshots()
            .map { FirestoreMappers.toUserAccount(it) }
            .catch { e ->
                if (e is CancellationException) throw e
                val root = extractFirestoreRootError(e)
                if (auth.currentUser?.uid == userId) {
                    handleFirestoreError(root, OperationType.GET, "users/$userId")
                }
                throw root
            }

    override fun observeUserProducts(userId: String): Flow<List<DigitalProductEntity>> =
        db.collection("digital_products")
            .whereEqualTo("userId", userId)
            .observeList("digital_products", userId) { FirestoreMappers.toDigitalProduct(it) }
            .map { list -> list.sortedByDescending { it.updatedAt } }

    override fun observeBrandKit(userId: String): Flow<BrandKitEntity?> =
        userDoc(userId).collection("brand_kits").document("default")
            .snapshots()
            .map { FirestoreMappers.toBrandKit(it, userId) }
            .catch { e ->
                if (e is CancellationException) throw e
                val root = extractFirestoreRootError(e)
                if (auth.currentUser?.uid == userId) {
                    handleFirestoreError(root, OperationType.GET, "users/$userId/brand_kits/default")
                }
                throw root
            }

    override fun observeStorefronts(userId: String): Flow<List<StorefrontEntity>> =
        userDoc(userId).collection("storefronts")
            .observeList("users/$userId/storefronts", userId) { FirestoreMappers.toStorefront(it, userId) }
            .map { list -> list.sortedByDescending { it.createdAt } }

    override fun observeDiscounts(userId: String): Flow<List<DiscountCodeEntity>> =
        userDoc(userId).collection("discount_codes")
            .observeList("users/$userId/discount_codes", userId) { FirestoreMappers.toDiscountCode(it, userId) }

    override fun observeUserOrders(userId: String): Flow<List<OrderEntity>> =
        db.collection("store_orders")
            .whereEqualTo("userId", userId)
            .observeList("store_orders", userId) { FirestoreMappers.toOrder(it) }
            .map { list -> list.sortedByDescending { it.createdAt } }

    override fun observeExpenses(userId: String): Flow<List<ExpenseEntity>> =
        userDoc(userId).collection("expenses")
            .observeList("users/$userId/expenses", userId) { FirestoreMappers.toExpense(it, userId) }
            .map { list -> list.sortedByDescending { it.createdAt } }

    override fun observePublishingRecords(userId: String): Flow<List<PublishingRecordEntity>> =
        userDoc(userId).collection("publishing_records")
            .observeList("users/$userId/publishing_records", userId) { FirestoreMappers.toPublishingRecord(it, userId) }
            .map { list -> list.sortedByDescending { it.updatedAt } }

    override fun observeMarketingAssets(userId: String): Flow<List<MarketingAssetEntity>> =
        userDoc(userId).collection("marketing_assets")
            .observeList("users/$userId/marketing_assets", userId) { FirestoreMappers.toMarketingAsset(it, userId) }
            .map { list -> list.sortedByDescending { it.createdAt } }

    override fun observeBlueprints(userId: String): Flow<List<BusinessBlueprintEntity>> =
        userDoc(userId).collection("business_blueprints")
            .observeList("users/$userId/business_blueprints", userId) { FirestoreMappers.toBusinessBlueprint(it, userId) }
            .map { list -> list.sortedByDescending { it.createdAt } }

    override fun observeLaunchSteps(userId: String): Flow<List<LaunchStepEntity>> =
        userDoc(userId).collection("launch_steps")
            .observeList("users/$userId/launch_steps", userId) { FirestoreMappers.toLaunchStep(it, userId) }
            .map { list -> list.sortedBy { it.stepNumber } }

    override fun observeCoachMessages(userId: String): Flow<List<CoachMessageEntity>> =
        userDoc(userId).collection("coach_messages")
            .observeList("users/$userId/coach_messages", userId) { FirestoreMappers.toCoachMessage(it, userId) }
            .map { list -> list.sortedBy { it.createdAt } }

    override fun observeCoachGoals(userId: String): Flow<List<CoachGoalEntity>> =
        userDoc(userId).collection("coach_goals")
            .observeList("users/$userId/coach_goals", userId) { FirestoreMappers.toCoachGoal(it, userId) }
            .map { list -> list.sortedByDescending { it.createdAt } }

    override fun observeUserUsageLogs(userId: String): Flow<List<AiUsageLogEntity>> =
        db.collection("ai_usage_logs")
            .whereEqualTo("userId", userId)
            .observeList("ai_usage_logs", userId) { FirestoreMappers.toAiUsageLog(it) }
            .map { list -> list.sortedByDescending { it.createdAt } }

    override fun observeUserTickets(userId: String): Flow<List<SupportTicketEntity>> =
        db.collection("support_tickets")
            .whereEqualTo("userId", userId)
            .observeList("support_tickets", userId) { FirestoreMappers.toSupportTicket(it) }
            .map { list -> list.sortedByDescending { it.createdAt } }

    override suspend fun getUserById(userId: String): UserAccountEntity? {
        return try {
            val doc = userDoc(userId).get().await()
            FirestoreMappers.toUserAccount(doc)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "users/$userId")
            null
        }
    }

    override suspend fun getPlan(tierKey: String): MembershipPlanEntity? {
        return try {
            val doc = db.collection("membership_plans").document(requireValidId(tierKey, "plan")).get().await()
            FirestoreMappers.toMembershipPlan(doc)
                ?: StudioDefaults.defaultPlans.firstOrNull { it.tierKey == tierKey }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "membership_plans/$tierKey")
            StudioDefaults.defaultPlans.firstOrNull { it.tierKey == tierKey }
        }
    }

    override suspend fun ensureSignedInProfile(
        uid: String,
        email: String,
        displayName: String,
        isEmailVerified: Boolean
    ): Result<UserAccountEntity> {
        val cleanUid = requireValidId(uid, "user")
        val cleanEmail = email.trim().lowercase().ifBlank { "$cleanUid@warrior.studio" }
        val isOwnerAdmin = cleanEmail == StudioDefaults.OWNER_ADMIN_EMAIL && isEmailVerified

        return try {
            val ref = userDoc(cleanUid)
            val existingSnap = ref.get().await()
            val user = if (existingSnap.exists()) {
                FirestoreMappers.toUserAccount(existingSnap)
                    ?: throw IllegalStateException("Corrupt user profile document.")
            } else {
                val created = UserAccountEntity(
                    id = cleanUid,
                    email = cleanEmail,
                    fullName = displayName.trim().ifBlank {
                        if (isOwnerAdmin) "Redeemed Warrior Owner" else cleanEmail.substringBefore("@")
                    }.take(120),
                    role = if (isOwnerAdmin) UserRole.ADMIN.name else UserRole.CREATOR.name,
                    membershipTier = if (isOwnerAdmin) MembershipTier.ELITE_WARRIOR.name else MembershipTier.FREE_WARRIOR.name,
                    creditsRemaining = if (isOwnerAdmin) 1000 else 25,
                    isSuspended = false
                )
                ref.set(FirestoreMappers.userCreateMap(created)).await()
                seedNewUserWorkspace(created)
                created
            }

            // Ensure owner admin global defaults are seeded if empty
            if (isOwnerAdmin || user.role == UserRole.ADMIN.name) {
                seedPlatformDefaultsIfNeeded(isOwnerAdmin)
            }
            Result.success(user)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$cleanUid")
            Result.failure(extractFirestoreRootError(e))
        }
    }

    private suspend fun seedNewUserWorkspace(user: UserAccountEntity) {
        val uid = user.id
        val firstWord = user.fullName.split(" ").firstOrNull()?.take(40).orEmpty().ifBlank { "Warrior" }
        val batch = db.batch()
        val uRef = userDoc(uid)

        batch.set(
            uRef.collection("brand_kits").document("default"),
            FirestoreMappers.brandKitCreateMap(
                BrandKitEntity(
                    userId = uid,
                    brandName = "$firstWord Studio",
                    tagline = "Built With Grace & Purpose"
                )
            )
        )

        val slug = user.email.substringBefore("@").replace(Regex("[^a-z0-9]"), "").ifBlank { "warrior" }
        batch.set(
            uRef.collection("storefronts").document("default_store"),
            FirestoreMappers.storefrontCreateMap(
                StorefrontEntity(
                    id = "default_store",
                    userId = uid,
                    storeName = "$firstWord Digital Boutique",
                    slug = slug,
                    bio = "Curated digital planners, guides, and resources crafted to help you thrive.",
                    welcomeHeadline = "Welcome to My Digital Studio"
                )
            )
        )

        batch.set(
            uRef.collection("discount_codes").document("warrior15"),
            FirestoreMappers.discountCreateMap(
                DiscountCodeEntity(
                    id = "warrior15",
                    userId = uid,
                    code = "WARRIOR15",
                    percentOff = 15,
                    isActive = true,
                    redemptions = 0
                )
            )
        )

        val steps = listOf(
            LaunchStepEntity("step_1", uid, 1, "Define Your Niche & Idea", "Use AI Business Builder to clarify who you serve and what transformation you deliver."),
            LaunchStepEntity("step_2", uid, 2, "Generate Your First Digital Product", "Create an e-book, planner, devotional, or workbook in the Product Generator."),
            LaunchStepEntity("step_3", uid, 3, "Customize Cover & Brand Kit", "Style your typography, colors, and layout in the AI Design Studio."),
            LaunchStepEntity("step_4", uid, 4, "Set Up Your Personal Storefront", "Assign your product to a collection, set your price, and test checkout."),
            LaunchStepEntity("step_5", uid, 5, "Prepare Marketplace Listing", "Connect Shopify/WooCommerce or export a Listing Package for Etsy/Payhip."),
            LaunchStepEntity("step_6", uid, 6, "Launch Marketing Campaign", "Generate social scripts, emails, and pins with your 10 AI Marketing Specialists.")
        )
        steps.forEach { step ->
            batch.set(
                uRef.collection("launch_steps").document(step.id),
                FirestoreMappers.launchStepCreateMap(step)
            )
        }

        batch.set(
            uRef.collection("coach_messages").document("welcome"),
            FirestoreMappers.coachMessageCreateMap(
                CoachMessageEntity(
                    id = "welcome",
                    userId = uid,
                    sender = "COACH",
                    message = "Welcome to Redeemed Warrior AI Monetization Studio, $firstWord! Tell me what digital product idea is on your heart today, or ask me about pricing, niches, or your first launch step."
                )
            )
        )

        batch.commit().await()
    }

    private suspend fun seedPlatformDefaultsIfNeeded(isOwnerAdmin: Boolean) {
        if (!isOwnerAdmin) return
        runCatching {
            val plansSnap = db.collection("membership_plans").limit(1).get().await()
            if (plansSnap.isEmpty) {
                val batch = db.batch()
                StudioDefaults.defaultPlans.forEach { plan ->
                    batch.set(
                        db.collection("membership_plans").document(plan.tierKey),
                        FirestoreMappers.planCreateMap(plan)
                    )
                }
                batch.set(
                    db.collection("platform_announcements").document("welcome_announcement"),
                    FirestoreMappers.announcementCreateMap(
                        title = "Welcome to Redeemed Warrior AI Monetization Studio",
                        message = "Create your first digital product, customize its luxury cover in the Design Studio, and launch your storefront in minutes.",
                        active = true
                    )
                )
                batch.set(
                    db.collection("platform_config").document("marketplaces"),
                    mapOf(
                        "enabledMarketplaces" to StudioDefaults.defaultMarketplaces.toList(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.commit().await()
            }
        }
    }

    override suspend fun spendCreditsAndLog(
        userId: String,
        actionName: String,
        cost: Int,
        isSampleMode: Boolean
    ): Result<UserAccountEntity> {
        val uid = requireValidId(userId, "user")
        val logId = UUID.randomUUID().toString()
        return try {
            val updatedUser = db.runTransaction { tx ->
                val uRef = userDoc(uid)
                val snap = tx.get(uRef)
                val current = FirestoreMappers.toUserAccount(snap)
                    ?: throw IllegalStateException("User session not found.")
                if (current.isSuspended) {
                    throw IllegalStateException("This account is currently suspended by the Platform Owner.")
                }
                if (current.creditsRemaining < cost) {
                    throw IllegalStateException("Insufficient credits ($cost required, ${current.creditsRemaining} available).")
                }
                val newBalance = (current.creditsRemaining - cost).coerceIn(0, 1_000_000)
                tx.update(
                    uRef,
                    mapOf(
                        "creditsRemaining" to newBalance.toLong(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                val logRef = db.collection("ai_usage_logs").document(logId)
                tx.set(
                    logRef,
                    FirestoreMappers.aiUsageLogCreateMap(
                        AiUsageLogEntity(
                            id = logId,
                            userId = uid,
                            userEmail = current.email,
                            actionName = actionName,
                            creditsSpent = cost,
                            isSampleMode = isSampleMode
                        )
                    )
                )
                current.copy(creditsRemaining = newBalance)
            }.await()
            Result.success(updatedUser)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid")
            Result.failure(extractFirestoreRootError(e))
        }
    }

    override suspend fun createProduct(product: DigitalProductEntity): Result<Unit> {
        val pid = requireValidId(product.id, "product")
        return executeWrite(OperationType.CREATE, "digital_products/$pid") {
            db.collection("digital_products").document(pid)
                .set(FirestoreMappers.productCreateMap(product))
                .await()
        }
    }

    override suspend fun updateProduct(product: DigitalProductEntity): Result<Unit> {
        val pid = requireValidId(product.id, "product")
        return executeWrite(OperationType.UPDATE, "digital_products/$pid") {
            db.collection("digital_products").document(pid)
                .update(FirestoreMappers.productOwnerUpdateMap(product))
                .await()
        }
    }

    override suspend fun deleteProduct(productId: String): Result<Unit> {
        val pid = requireValidId(productId, "product")
        return executeWrite(OperationType.DELETE, "digital_products/$pid") {
            db.collection("digital_products").document(pid).delete().await()
        }
    }

    override suspend fun saveBrandKit(kit: BrandKitEntity): Result<Unit> {
        val uid = requireValidId(kit.userId, "user")
        val ref = userDoc(uid).collection("brand_kits").document("default")
        return executeWrite(OperationType.WRITE, "users/$uid/brand_kits/default") {
            val snap = ref.get().await()
            if (snap.exists()) {
                ref.update(FirestoreMappers.brandKitUpdateMap(kit)).await()
            } else {
                ref.set(FirestoreMappers.brandKitCreateMap(kit)).await()
            }
        }
    }

    override suspend fun createStorefront(storefront: StorefrontEntity): Result<Unit> {
        val uid = requireValidId(storefront.userId, "user")
        val sid = requireValidId(storefront.id, "storefront")
        return executeWrite(OperationType.CREATE, "users/$uid/storefronts/$sid") {
            userDoc(uid).collection("storefronts").document(sid)
                .set(FirestoreMappers.storefrontCreateMap(storefront))
                .await()
        }
    }

    override suspend fun updateStorefront(storefront: StorefrontEntity): Result<Unit> {
        val uid = requireValidId(storefront.userId, "user")
        val sid = requireValidId(storefront.id, "storefront")
        val ref = userDoc(uid).collection("storefronts").document(sid)
        return executeWrite(OperationType.UPDATE, "users/$uid/storefronts/$sid") {
            val snap = ref.get().await()
            if (snap.exists()) {
                ref.update(FirestoreMappers.storefrontUpdateMap(storefront)).await()
            } else {
                ref.set(FirestoreMappers.storefrontCreateMap(storefront)).await()
            }
        }
    }

    override suspend fun createDiscountCode(userId: String, discount: DiscountCodeEntity): Result<Unit> {
        val uid = requireValidId(userId, "user")
        val cid = requireValidId(discount.id, "discount")
        return executeWrite(OperationType.CREATE, "users/$uid/discount_codes/$cid") {
            userDoc(uid).collection("discount_codes").document(cid)
                .set(FirestoreMappers.discountCreateMap(discount))
                .await()
        }
    }

    override suspend fun toggleDiscountCode(userId: String, discount: DiscountCodeEntity): Result<Unit> {
        val uid = requireValidId(userId, "user")
        val cid = requireValidId(discount.id, "discount")
        return executeWrite(OperationType.UPDATE, "users/$uid/discount_codes/$cid") {
            userDoc(uid).collection("discount_codes").document(cid)
                .update(
                    mapOf(
                        "active" to !discount.isActive,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
        }
    }

    override suspend fun findActiveDiscount(userId: String, code: String): DiscountCodeEntity? {
        val uid = requireValidId(userId, "user")
        val cleanCode = code.trim().uppercase()
        if (cleanCode.isEmpty()) return null
        return try {
            val snap = userDoc(uid).collection("discount_codes")
                .whereEqualTo("code", cleanCode)
                .whereEqualTo("active", true)
                .limit(1)
                .get()
                .await()
            snap.documents.firstOrNull()?.let { FirestoreMappers.toDiscountCode(it, uid) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "users/$uid/discount_codes")
            null
        }
    }

    override suspend fun incrementDiscountRedemption(userId: String, discountId: String): Result<Unit> {
        val uid = requireValidId(userId, "user")
        val cid = requireValidId(discountId, "discount")
        return executeWrite(OperationType.UPDATE, "users/$uid/discount_codes/$cid") {
            userDoc(uid).collection("discount_codes").document(cid)
                .update(
                    mapOf(
                        "redemptions" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
        }
    }

    override suspend fun insertOrder(order: OrderEntity): Result<Unit> {
        val oid = requireValidId(order.id, "order")
        return executeWrite(OperationType.CREATE, "store_orders/$oid") {
            db.collection("store_orders").document(oid)
                .set(FirestoreMappers.orderCreateMap(order))
                .await()
        }
    }

    override suspend fun insertExpense(expense: ExpenseEntity): Result<Unit> {
        val uid = requireValidId(expense.userId, "user")
        val eid = requireValidId(expense.id, "expense")
        return executeWrite(OperationType.CREATE, "users/$uid/expenses/$eid") {
            userDoc(uid).collection("expenses").document(eid)
                .set(FirestoreMappers.expenseCreateMap(expense))
                .await()
        }
    }

    override suspend fun deleteExpense(userId: String, expenseId: String): Result<Unit> {
        val uid = requireValidId(userId, "user")
        val eid = requireValidId(expenseId, "expense")
        return executeWrite(OperationType.DELETE, "users/$uid/expenses/$eid") {
            userDoc(uid).collection("expenses").document(eid).delete().await()
        }
    }

    override suspend fun insertPublishingRecord(record: PublishingRecordEntity): Result<Unit> {
        val uid = requireValidId(record.userId, "user")
        val rid = requireValidId(record.id, "publishing_record")
        return executeWrite(OperationType.CREATE, "users/$uid/publishing_records/$rid") {
            userDoc(uid).collection("publishing_records").document(rid)
                .set(FirestoreMappers.publishingRecordCreateMap(record))
                .await()
        }
    }

    override suspend fun insertBlueprint(blueprint: BusinessBlueprintEntity): Result<Unit> {
        val uid = requireValidId(blueprint.userId, "user")
        val bid = requireValidId(blueprint.id, "blueprint")
        return executeWrite(OperationType.CREATE, "users/$uid/business_blueprints/$bid") {
            userDoc(uid).collection("business_blueprints").document(bid)
                .set(FirestoreMappers.blueprintCreateMap(blueprint))
                .await()
        }
    }

    override suspend fun toggleLaunchStep(step: LaunchStepEntity): Result<Unit> {
        val uid = requireValidId(step.userId, "user")
        val sid = requireValidId(step.id, "launch_step")
        return executeWrite(OperationType.UPDATE, "users/$uid/launch_steps/$sid") {
            userDoc(uid).collection("launch_steps").document(sid)
                .update(
                    mapOf(
                        "completed" to !step.isCompleted,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
        }
    }

    override suspend fun insertMarketingAsset(asset: MarketingAssetEntity): Result<Unit> {
        val uid = requireValidId(asset.userId, "user")
        val aid = requireValidId(asset.id, "marketing_asset")
        return executeWrite(OperationType.CREATE, "users/$uid/marketing_assets/$aid") {
            userDoc(uid).collection("marketing_assets").document(aid)
                .set(FirestoreMappers.marketingAssetCreateMap(asset))
                .await()
        }
    }

    override suspend fun deleteMarketingAsset(userId: String, assetId: String): Result<Unit> {
        val uid = requireValidId(userId, "user")
        val aid = requireValidId(assetId, "marketing_asset")
        return executeWrite(OperationType.DELETE, "users/$uid/marketing_assets/$aid") {
            userDoc(uid).collection("marketing_assets").document(aid).delete().await()
        }
    }

    override suspend fun insertCoachMessage(message: CoachMessageEntity): Result<Unit> {
        val uid = requireValidId(message.userId, "user")
        val mid = requireValidId(message.id, "coach_message")
        return executeWrite(OperationType.CREATE, "users/$uid/coach_messages/$mid") {
            userDoc(uid).collection("coach_messages").document(mid)
                .set(FirestoreMappers.coachMessageCreateMap(message))
                .await()
        }
    }

    override suspend fun insertCoachGoal(goal: CoachGoalEntity): Result<Unit> {
        val uid = requireValidId(goal.userId, "user")
        val gid = requireValidId(goal.id, "coach_goal")
        return executeWrite(OperationType.CREATE, "users/$uid/coach_goals/$gid") {
            userDoc(uid).collection("coach_goals").document(gid)
                .set(FirestoreMappers.coachGoalCreateMap(goal))
                .await()
        }
    }

    override suspend fun toggleCoachGoal(goal: CoachGoalEntity): Result<Unit> {
        val uid = requireValidId(goal.userId, "user")
        val gid = requireValidId(goal.id, "coach_goal")
        return executeWrite(OperationType.UPDATE, "users/$uid/coach_goals/$gid") {
            userDoc(uid).collection("coach_goals").document(gid)
                .update(
                    mapOf(
                        "completed" to !goal.isCompleted,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
        }
    }

    override suspend fun updateUserMembership(userId: String, tierKey: String, credits: Int): Result<Unit> {
        val uid = requireValidId(userId, "user")
        return executeWrite(OperationType.UPDATE, "users/$uid") {
            userDoc(uid).update(
                mapOf(
                    "membershipTier" to tierKey,
                    "creditsRemaining" to credits.coerceIn(0, 1_000_000).toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    override suspend fun insertSupportTicket(ticket: SupportTicketEntity): Result<Unit> {
        val tid = requireValidId(ticket.id, "support_ticket")
        return executeWrite(OperationType.CREATE, "support_tickets/$tid") {
            db.collection("support_tickets").document(tid)
                .set(FirestoreMappers.supportTicketCreateMap(ticket))
                .await()
        }
    }

    override suspend fun adminAdjustUserCredits(userId: String, delta: Int): Result<Unit> {
        val uid = requireValidId(userId, "user")
        return executeWrite(OperationType.UPDATE, "users/$uid") {
            db.runTransaction { tx ->
                val ref = userDoc(uid)
                val snap = tx.get(ref)
                val current = FirestoreMappers.toUserAccount(snap)
                    ?: throw IllegalStateException("User not found.")
                val nextCredits = (current.creditsRemaining + delta).coerceIn(0, 1_000_000)
                tx.update(
                    ref,
                    mapOf(
                        "creditsRemaining" to nextCredits.toLong(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
        }
    }

    override suspend fun adminSetUserRole(userId: String, role: UserRole): Result<Unit> {
        val uid = requireValidId(userId, "user")
        val granterUid = requireUserId()
        return executeWrite(OperationType.UPDATE, "users/$uid") {
            val batch = db.batch()
            batch.update(
                userDoc(uid),
                mapOf(
                    "role" to role.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val adminDoc = db.collection("admins").document(uid)
            if (role == UserRole.ADMIN) {
                batch.set(
                    adminDoc,
                    mapOf(
                        "uid" to uid,
                        "grantedBy" to granterUid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                batch.delete(adminDoc)
            }
            batch.commit().await()
        }
    }

    override suspend fun adminSetUserSuspended(userId: String, suspended: Boolean): Result<Unit> {
        val uid = requireValidId(userId, "user")
        return executeWrite(OperationType.UPDATE, "users/$uid") {
            userDoc(uid).update(
                mapOf(
                    "suspended" to suspended,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    override suspend fun adminSavePlan(plan: MembershipPlanEntity): Result<Unit> {
        val key = requireValidId(plan.tierKey, "plan")
        val ref = db.collection("membership_plans").document(key)
        return executeWrite(OperationType.WRITE, "membership_plans/$key") {
            val snap = ref.get().await()
            if (snap.exists()) {
                ref.update(FirestoreMappers.planUpdateMap(plan)).await()
            } else {
                ref.set(FirestoreMappers.planCreateMap(plan)).await()
            }
        }
    }

    override suspend fun adminUpdateProductModeration(productId: String, status: String): Result<Unit> {
        val pid = requireValidId(productId, "product")
        return executeWrite(OperationType.UPDATE, "digital_products/$pid") {
            db.collection("digital_products").document(pid)
                .update(
                    mapOf(
                        "moderationStatus" to status,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
        }
    }

    override suspend fun adminPostAnnouncement(announcement: AnnouncementEntity): Result<Unit> {
        val aid = requireValidId(announcement.id, "announcement")
        return executeWrite(OperationType.CREATE, "platform_announcements/$aid") {
            db.collection("platform_announcements").document(aid)
                .set(
                    FirestoreMappers.announcementCreateMap(
                        title = announcement.title,
                        message = announcement.message,
                        active = announcement.isActive
                    )
                )
                .await()
        }
    }

    override suspend fun adminDeleteAnnouncement(id: String): Result<Unit> {
        val aid = requireValidId(id, "announcement")
        return executeWrite(OperationType.DELETE, "platform_announcements/$aid") {
            db.collection("platform_announcements").document(aid).delete().await()
        }
    }

    override suspend fun adminResolveTicket(ticket: SupportTicketEntity, reply: String): Result<Unit> {
        val tid = requireValidId(ticket.id, "support_ticket")
        return executeWrite(OperationType.UPDATE, "support_tickets/$tid") {
            db.collection("support_tickets").document(tid)
                .update(
                    mapOf(
                        "status" to "RESOLVED",
                        "adminReply" to reply.trim().take(2000),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
        }
    }

    override suspend fun adminSetMarketplaceEnabled(platformKey: String, enabled: Boolean): Result<Unit> {
        val ref = db.collection("platform_config").document("marketplaces")
        return executeWrite(OperationType.WRITE, "platform_config/marketplaces") {
            db.runTransaction { tx ->
                val snap = tx.get(ref)
                @Suppress("UNCHECKED_CAST")
                val current = (snap.get("enabledMarketplaces") as? List<*>)
                    ?.mapNotNull { it as? String }
                    ?.toMutableSet()
                    ?: StudioDefaults.defaultMarketplaces.toMutableSet()
                if (enabled) current.add(platformKey) else current.remove(platformKey)
                val list = current.toList().take(20)
                if (snap.exists()) {
                    tx.update(
                        ref,
                        mapOf(
                            "enabledMarketplaces" to list,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    tx.set(
                        ref,
                        mapOf(
                            "enabledMarketplaces" to list,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()
        }
    }

    private suspend inline fun executeWrite(
        operation: OperationType,
        path: String,
        crossinline block: suspend () -> Unit
    ): Result<Unit> {
        return try {
            block()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, operation, path)
            Result.failure(extractFirestoreRootError(e))
        }
    }
}
