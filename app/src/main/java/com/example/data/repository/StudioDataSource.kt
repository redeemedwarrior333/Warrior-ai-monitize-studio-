package com.example.data.repository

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
import com.example.data.model.UserRole
import kotlinx.coroutines.flow.Flow

interface StudioDataSource {
    val plans: Flow<List<MembershipPlanEntity>>
    val announcements: Flow<List<AnnouncementEntity>>
    val enabledMarketplaces: Flow<Set<String>>

    // Admin global streams (must only be observed by authenticated Admins)
    val allUsers: Flow<List<UserAccountEntity>>
    val allProducts: Flow<List<DigitalProductEntity>>
    val allOrders: Flow<List<OrderEntity>>
    val allUsageLogs: Flow<List<AiUsageLogEntity>>
    val allTickets: Flow<List<SupportTicketEntity>>

    fun observeUser(userId: String): Flow<UserAccountEntity?>
    fun observeUserProducts(userId: String): Flow<List<DigitalProductEntity>>
    fun observeBrandKit(userId: String): Flow<BrandKitEntity?>
    fun observeStorefronts(userId: String): Flow<List<StorefrontEntity>>
    fun observeDiscounts(userId: String): Flow<List<DiscountCodeEntity>>
    fun observeUserOrders(userId: String): Flow<List<OrderEntity>>
    fun observeExpenses(userId: String): Flow<List<ExpenseEntity>>
    fun observePublishingRecords(userId: String): Flow<List<PublishingRecordEntity>>
    fun observeMarketingAssets(userId: String): Flow<List<MarketingAssetEntity>>
    fun observeBlueprints(userId: String): Flow<List<BusinessBlueprintEntity>>
    fun observeLaunchSteps(userId: String): Flow<List<LaunchStepEntity>>
    fun observeCoachMessages(userId: String): Flow<List<CoachMessageEntity>>
    fun observeCoachGoals(userId: String): Flow<List<CoachGoalEntity>>
    fun observeUserUsageLogs(userId: String): Flow<List<AiUsageLogEntity>>
    fun observeUserTickets(userId: String): Flow<List<SupportTicketEntity>>

    suspend fun getUserById(userId: String): UserAccountEntity?
    suspend fun getPlan(tierKey: String): MembershipPlanEntity?
    suspend fun ensureSignedInProfile(
        uid: String,
        email: String,
        displayName: String,
        isEmailVerified: Boolean
    ): Result<UserAccountEntity>

    suspend fun spendCreditsAndLog(
        userId: String,
        actionName: String,
        cost: Int,
        isSampleMode: Boolean
    ): Result<UserAccountEntity>

    suspend fun createProduct(product: DigitalProductEntity): Result<Unit>
    suspend fun updateProduct(product: DigitalProductEntity): Result<Unit>
    suspend fun deleteProduct(productId: String): Result<Unit>

    suspend fun saveBrandKit(kit: BrandKitEntity): Result<Unit>

    suspend fun createStorefront(storefront: StorefrontEntity): Result<Unit>
    suspend fun updateStorefront(storefront: StorefrontEntity): Result<Unit>

    suspend fun createDiscountCode(userId: String, discount: DiscountCodeEntity): Result<Unit>
    suspend fun toggleDiscountCode(userId: String, discount: DiscountCodeEntity): Result<Unit>
    suspend fun findActiveDiscount(userId: String, code: String): DiscountCodeEntity?
    suspend fun incrementDiscountRedemption(userId: String, discountId: String): Result<Unit>

    suspend fun insertOrder(order: OrderEntity): Result<Unit>
    suspend fun insertExpense(expense: ExpenseEntity): Result<Unit>
    suspend fun deleteExpense(userId: String, expenseId: String): Result<Unit>
    suspend fun insertPublishingRecord(record: PublishingRecordEntity): Result<Unit>

    suspend fun insertBlueprint(blueprint: BusinessBlueprintEntity): Result<Unit>
    suspend fun toggleLaunchStep(step: LaunchStepEntity): Result<Unit>
    suspend fun insertMarketingAsset(asset: MarketingAssetEntity): Result<Unit>
    suspend fun deleteMarketingAsset(userId: String, assetId: String): Result<Unit>
    suspend fun insertCoachMessage(message: CoachMessageEntity): Result<Unit>
    suspend fun insertCoachGoal(goal: CoachGoalEntity): Result<Unit>
    suspend fun toggleCoachGoal(goal: CoachGoalEntity): Result<Unit>

    suspend fun updateUserMembership(userId: String, tierKey: String, credits: Int): Result<Unit>
    suspend fun insertSupportTicket(ticket: SupportTicketEntity): Result<Unit>

    // Admin actions
    suspend fun adminAdjustUserCredits(userId: String, delta: Int): Result<Unit>
    suspend fun adminSetUserRole(userId: String, role: UserRole): Result<Unit>
    suspend fun adminSetUserSuspended(userId: String, suspended: Boolean): Result<Unit>
    suspend fun adminSavePlan(plan: MembershipPlanEntity): Result<Unit>
    suspend fun adminUpdateProductModeration(productId: String, status: String): Result<Unit>
    suspend fun adminPostAnnouncement(announcement: AnnouncementEntity): Result<Unit>
    suspend fun adminDeleteAnnouncement(id: String): Result<Unit>
    suspend fun adminResolveTicket(ticket: SupportTicketEntity, reply: String): Result<Unit>
    suspend fun adminSetMarketplaceEnabled(platformKey: String, enabled: Boolean): Result<Unit>
}
