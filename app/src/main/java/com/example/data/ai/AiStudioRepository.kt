package com.example.data.ai

import com.example.data.model.BusinessBlueprint
import com.example.data.model.MarketingSpecialist
import com.example.data.model.ProductChapter
import com.example.data.model.ProductType
import com.example.data.model.VisualStyle

data class GeneratedProductDraft(
    val title: String,
    val subtitle: String,
    val description: String,
    val chapters: List<ProductChapter>,
    val isSampleOutput: Boolean
)

data class GeneratedDesignConcept(
    val layoutNote: String,
    val coverConceptSummary: String,
    val illustrationPrompt: String,
    val recommendedFont: String,
    val isSampleOutput: Boolean
)

data class GeneratedMarketingPack(
    val headline: String,
    val bodyContent: String,
    val hashtags: String,
    val scheduledDateLabel: String,
    val isSampleOutput: Boolean
)

data class CoachReply(
    val message: String,
    val suggestedGoalTitle: String? = null,
    val suggestedGoalTimeframe: String = "Daily Assignment",
    val isSampleOutput: Boolean
)

/**
 * Single AI gateway interface for Redeemed Warrior AI Monetization Studio.
 * Backed by [com.example.data.ai.FirebaseAiStudioRepository] via Firebase AI Logic.
 */
interface AiStudioRepository {
    val isLiveAiConnected: Boolean

    suspend fun generateProduct(
        idea: String,
        productType: ProductType,
        style: VisualStyle,
        audience: String
    ): GeneratedProductDraft

    suspend fun regenerateChapter(
        productTitle: String,
        productType: ProductType,
        audience: String,
        chapterIndex: Int,
        existingChapterTitle: String,
        customDirection: String
    ): ProductChapter

    suspend fun generateDesignConcept(
        productTitle: String,
        productType: ProductType,
        style: VisualStyle
    ): GeneratedDesignConcept

    suspend fun generateBusinessBlueprint(
        idea: String,
        targetAudience: String,
        brandNameHint: String
    ): BusinessBlueprint

    suspend fun generateMarketingPack(
        specialist: MarketingSpecialist,
        productTitle: String,
        productType: ProductType,
        priceUsd: Double,
        targetAudience: String
    ): GeneratedMarketingPack

    suspend fun sendCoachMessage(
        userMessage: String,
        creatorName: String,
        productCount: Int,
        publishedCount: Int
    ): CoachReply
}
