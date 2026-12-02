package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.firebase.StudioDefaults
import com.example.data.model.MarketplaceCredentials
import com.example.data.model.MarketplacePlatform
import com.example.data.model.MarketingSpecialist
import com.example.data.model.ProductType
import com.example.data.model.PublishStatus
import com.example.data.model.UserRole
import com.example.data.model.VisualStyle
import com.example.data.repository.StudioRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StudioCujRobolectricTest {

    private lateinit var context: Context
    private lateinit var dataSource: FakeStudioDataSource
    private lateinit var fakeAi: FakeAiStudioRepository
    private lateinit var repo: StudioRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        dataSource = FakeStudioDataSource()
        fakeAi = FakeAiStudioRepository()
        repo = StudioRepository(
            context = context,
            dataSource = dataSource,
            aiRepository = fakeAi
        )
    }

    @Test
    fun completeCreatorMonetizationJourney() = runTest {
        // 1. Bootstrap Google-authenticated creator profile (25 free credits)
        val user = repo.ensureSignedInProfile(
            uid = "creator-uid-1",
            email = "hannah@creator.test",
            displayName = "Hannah Grace",
            isEmailVerified = true
        ).getOrThrow()
        assertEquals(25, user.creditsRemaining)
        assertEquals(UserRole.CREATOR.name, user.role)

        // 2. Verify live AI flag
        assertTrue(repo.aiRepository.isLiveAiConnected)

        // 3. Generate a digital product (costs 5 credits)
        val product = repo.generateAndSaveProduct(
            userId = user.id,
            idea = "Morning Devotional & Goal Planner",
            productType = ProductType.DEVOTIONAL,
            style = VisualStyle.LUXURY_PINK_GOLD,
            audience = "Christian Women Founders"
        ).getOrThrow()
        assertFalse(product.isSampleAiGenerated)
        assertEquals(20, dataSource.getUserById(user.id)?.creditsRemaining)

        // 4. Regenerate section 1 without losing other chapters (costs 1 credit)
        val updatedProduct = repo.regenerateProductChapter(
            userId = user.id,
            product = product,
            chapterIndex = 0,
            customDirection = "Include morning prayer prompt"
        ).getOrThrow()
        val chapters = repo.parseChapters(updatedProduct.chaptersJson)
        assertEquals(4, chapters.size)
        assertTrue(chapters[0].content.contains("Include morning prayer prompt"))
        assertEquals(19, dataSource.getUserById(user.id)?.creditsRemaining)

        // 5. Generate marketing campaign from one of the 10 specialists (costs 2 credits)
        val marketingAsset = repo.generateMarketingAsset(
            userId = user.id,
            specialist = MarketingSpecialist.INSTAGRAM_EXPERT,
            product = updatedProduct
        ).getOrThrow()
        assertTrue(marketingAsset.headline.contains("Instagram"))
        assertEquals(17, dataSource.getUserById(user.id)?.creditsRemaining)

        // 6. Process a storefront order with WARRIOR15 discount code
        val (order, _) = repo.processStorefrontOrder(
            userId = user.id,
            product = updatedProduct,
            customerName = "Sarah Lee",
            customerEmail = "sarah@buyer.test",
            discountCodeInput = "WARRIOR15",
            useStripeCheckout = false,
            stripeSecretKey = ""
        ).getOrThrow()
        assertEquals("WARRIOR15", order.discountCode)
        assertTrue(order.totalUsd < order.subtotalUsd)

        // 7. Honest marketplace publishing: never falsely claims published without credentials
        val publishRes = repo.publishToMarketplace(
            userId = user.id,
            platform = MarketplacePlatform.SHOPIFY,
            product = updatedProduct,
            creds = MarketplaceCredentials()
        )
        assertEquals(PublishStatus.FAILED, publishRes.status)
        val history = repo.observePublishingRecords(user.id).first()
        assertEquals(1, history.size)
        assertEquals(PublishStatus.FAILED.name, history[0].status)
    }

    @Test
    fun insufficientCreditsAndAiFailureDoNotDeductCredits() = runTest {
        val user = repo.ensureSignedInProfile(
            uid = "creator-uid-2",
            email = "low@credit.test",
            displayName = "Test Creator",
            isEmailVerified = true
        ).getOrThrow()

        // AI failure before deduction preserves full 25 credits
        fakeAi.shouldFail = true
        val failedAiResult = repo.generateAndSaveProduct(
            userId = user.id,
            idea = "Luxury E-Book",
            productType = ProductType.EBOOK,
            style = VisualStyle.IVORY_BOUTIQUE,
            audience = "Entrepreneurs"
        )
        assertTrue(failedAiResult.isFailure)
        assertEquals(25, dataSource.getUserById(user.id)?.creditsRemaining)

        // Reduce credits below cost -> blocks generation cleanly
        fakeAi.shouldFail = false
        repo.adminAdjustUserCredits(user.id, -22) // Leaves 3 credits (< 5 required)
        val lowCreditsResult = repo.generateAndSaveProduct(
            userId = user.id,
            idea = "Luxury E-Book",
            productType = ProductType.EBOOK,
            style = VisualStyle.IVORY_BOUTIQUE,
            audience = "Entrepreneurs"
        )
        assertTrue(lowCreditsResult.isFailure)
        assertEquals(3, dataSource.getUserById(user.id)?.creditsRemaining)
    }

    @Test
    fun verifiedOwnerEmailGrantsAdminWorkspace() = runTest {
        val owner = repo.ensureSignedInProfile(
            uid = "owner-uid-1",
            email = StudioDefaults.OWNER_ADMIN_EMAIL,
            displayName = "Redeemed Warrior Owner",
            isEmailVerified = true
        ).getOrThrow()
        assertEquals(UserRole.ADMIN.name, owner.role)
        assertEquals(1000, owner.creditsRemaining)
    }
}
