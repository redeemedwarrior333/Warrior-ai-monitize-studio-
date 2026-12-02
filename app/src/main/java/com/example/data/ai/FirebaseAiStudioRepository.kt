package com.example.data.ai

import android.util.Log
import com.example.data.model.BusinessBlueprint
import com.example.data.model.MarketingSpecialist
import com.example.data.model.ProductChapter
import com.example.data.model.ProductType
import com.example.data.model.VisualStyle
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.UUID

private const val TAG = "FirebaseAiStudioRepo"
private const val MODEL_NAME = "gemini-3.8-flash"
private const val AI_TIMEOUT_MS = 60_000L

class FirebaseAiStudioRepository : AiStudioRepository {

    override val isLiveAiConnected: Boolean = true

    private val productModel by lazy {
        val schema = Schema.obj(
            properties = mapOf(
                "title" to Schema.string(description = "Compelling commercial title for the digital product"),
                "subtitle" to Schema.string(description = "Luxury editorial subtitle tailored to target audience"),
                "description" to Schema.string(description = "Rich marketplace-ready product description"),
                "chapters" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "title" to Schema.string(description = "Chapter or section heading"),
                            "content" to Schema.string(description = "Complete, well-formatted written content, exercises, and practical takeaways"),
                            "illustrationPrompt" to Schema.string(description = "Art direction prompt for an accompanying illustration"),
                            "layoutNote" to Schema.string(description = "Interior page layout suggestion")
                        )
                    ),
                    description = "4 to 6 structured chapters or sections"
                )
            )
        )
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
            }
        )
    }

    private val chapterModel by lazy {
        val schema = Schema.obj(
            properties = mapOf(
                "title" to Schema.string(description = "Refined chapter or section title"),
                "content" to Schema.string(description = "Complete regenerated section content incorporating user direction"),
                "illustrationPrompt" to Schema.string(description = "Updated visual illustration prompt"),
                "layoutNote" to Schema.string(description = "Interior spread formatting note")
            )
        )
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
            }
        )
    }

    private val designConceptModel by lazy {
        val schema = Schema.obj(
            properties = mapOf(
                "layoutNote" to Schema.string(description = "Specific editorial cover and interior page layout guidance"),
                "coverConceptSummary" to Schema.string(description = "Luxury visual cover concept matching the brand style"),
                "illustrationPrompt" to Schema.string(description = "Detailed artwork prompt for cover or feature illustration"),
                "recommendedFont" to Schema.string(description = "Font pairing recommendation such as Playfair Display + Plus Jakarta Sans")
            )
        )
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
            }
        )
    }

    private val blueprintModel by lazy {
        val schema = Schema.obj(
            properties = mapOf(
                "businessName" to Schema.string(description = "Memorable feminine luxury brand name"),
                "nicheAnalysis" to Schema.string(description = "Market demand, differentiation, and niche positioning"),
                "targetCustomerProfile" to Schema.string(description = "Detailed ideal buyer persona and pain points"),
                "pricingStrategy" to Schema.string(description = "Tiered product pricing ladder recommendations"),
                "salesStrategy" to Schema.string(description = "Funnel, traffic, and conversion strategy"),
                "brandingConcept" to Schema.string(description = "Brand identity, tone of voice, and visual motif"),
                "salesPageHeadline" to Schema.string(description = "High-converting sales page hero headline"),
                "salesPageBody" to Schema.string(description = "Persuasive sales page copy"),
                "marketplaceListingBlurb" to Schema.string(description = "Concise Etsy/Shopify/Gumroad listing blurb")
            )
        )
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
            }
        )
    }

    private val marketingModel by lazy {
        val schema = Schema.obj(
            properties = mapOf(
                "headline" to Schema.string(description = "Attention-grabbing campaign headline or hook"),
                "bodyContent" to Schema.string(description = "Complete ready-to-post copy, video script, carousel slides, or email sequence"),
                "hashtags" to Schema.string(description = "Relevant hashtags or SEO keyword tags"),
                "scheduledDateLabel" to Schema.string(description = "Recommended promotional calendar timing")
            )
        )
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
            }
        )
    }

    private val coachModel by lazy {
        val schema = Schema.obj(
            properties = mapOf(
                "message" to Schema.string(description = "Warm, encouraging, strategic, never judgmental coaching reply with light humor when appropriate"),
                "suggestedGoalTitle" to Schema.string(description = "Concrete next weekly goal or daily assignment", nullable = true),
                "suggestedGoalTimeframe" to Schema.string(description = "Either 'Daily Assignment' or 'Weekly Goal'")
            ),
            optionalProperties = listOf("suggestedGoalTitle")
        )
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
            }
        )
    }

    override suspend fun generateProduct(
        idea: String,
        productType: ProductType,
        style: VisualStyle,
        audience: String
    ): GeneratedProductDraft {
        val cleanIdea = idea.trim().ifBlank { "Purpose-Driven Digital Freedom" }
        val cleanAudience = audience.trim().ifBlank { "Ambitious Women & Digital Creators" }
        val prompt = """
            You are the senior publishing architect inside Redeemed Warrior AI Monetization Studio.
            Create a complete, sell-ready ${productType.displayName} (${productType.defaultPagesHint}) based on:
            - Core Idea: $cleanIdea
            - Target Audience: $cleanAudience
            - Visual Aesthetic: ${style.displayName}

            Produce 4 substantial, well-structured chapters/sections with actionable prompts, exercises, or templates tailored to a ${productType.displayName}. Keep writing clear, inspiring, practical, and commercial quality.
        """.trimIndent()

        val json = executeJsonPrompt(prompt) { productModel.generateContent(it) }
        val chaptersArray = json.getJSONArray("chapters")
        val chapters = (0 until chaptersArray.length()).map { idx ->
            val obj = chaptersArray.getJSONObject(idx)
            ProductChapter(
                id = UUID.randomUUID().toString(),
                order = idx + 1,
                title = obj.getString("title"),
                content = obj.getString("content"),
                illustrationPrompt = obj.optString("illustrationPrompt", ""),
                layoutNote = obj.optString("layoutNote", "Editorial Spread")
            )
        }
        return GeneratedProductDraft(
            title = json.getString("title"),
            subtitle = json.getString("subtitle"),
            description = json.getString("description"),
            chapters = chapters,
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
        val direction = customDirection.trim().ifBlank { "Deepen practical value and polished formatting" }
        val prompt = """
            Regenerate ONLY Section ${chapterIndex + 1} for the ${productType.displayName} titled "$productTitle".
            Target audience: $audience
            Existing section heading: $existingChapterTitle
            Creator's custom direction: $direction

            Write rich, complete, immediately usable content for this section while matching the overall tone.
        """.trimIndent()

        val json = executeJsonPrompt(prompt) { chapterModel.generateContent(it) }
        return ProductChapter(
            id = UUID.randomUUID().toString(),
            order = chapterIndex + 1,
            title = json.getString("title"),
            content = json.getString("content"),
            illustrationPrompt = json.optString("illustrationPrompt", ""),
            layoutNote = json.optString("layoutNote", "Refreshed Editorial Spread")
        )
    }

    override suspend fun generateDesignConcept(
        productTitle: String,
        productType: ProductType,
        style: VisualStyle
    ): GeneratedDesignConcept {
        val prompt = """
            Act as an editorial luxury art director for Redeemed Warrior Studio.
            Create a cover & interior design direction for "$productTitle" (${productType.displayName}) in the ${style.displayName} aesthetic (hot pink, deep magenta, champagne gold, blush ivory).
        """.trimIndent()

        val json = executeJsonPrompt(prompt) { designConceptModel.generateContent(it) }
        return GeneratedDesignConcept(
            layoutNote = json.getString("layoutNote"),
            coverConceptSummary = json.getString("coverConceptSummary"),
            illustrationPrompt = json.getString("illustrationPrompt"),
            recommendedFont = json.getString("recommendedFont"),
            isSampleOutput = false
        )
    }

    override suspend fun generateBusinessBlueprint(
        idea: String,
        targetAudience: String,
        brandNameHint: String
    ): BusinessBlueprint {
        val prompt = """
            Act as an executive digital business architect for Redeemed Warrior AI Monetization Studio.
            Build a beginner-friendly, realistic launch blueprint (without guaranteeing earnings) for:
            - Product/Business Idea: ${idea.trim()}
            - Target Audience: ${targetAudience.trim().ifBlank { "Digital creators and aspiring entrepreneurs" }}
            - Brand Hint: ${brandNameHint.trim().ifBlank { "Generate an elevated luxury brand name" }}
        """.trimIndent()

        val json = executeJsonPrompt(prompt) { blueprintModel.generateContent(it) }
        return BusinessBlueprint(
            businessName = json.getString("businessName"),
            nicheAnalysis = json.getString("nicheAnalysis"),
            targetCustomerProfile = json.getString("targetCustomerProfile"),
            pricingStrategy = json.getString("pricingStrategy"),
            salesStrategy = json.getString("salesStrategy"),
            brandingConcept = json.getString("brandingConcept"),
            salesPageHeadline = json.getString("salesPageHeadline"),
            salesPageBody = json.getString("salesPageBody"),
            marketplaceListingBlurb = json.getString("marketplaceListingBlurb")
        )
    }

    override suspend fun generateMarketingPack(
        specialist: MarketingSpecialist,
        productTitle: String,
        productType: ProductType,
        priceUsd: Double,
        targetAudience: String
    ): GeneratedMarketingPack {
        val prompt = """
            You are the ${specialist.title} (${specialist.channel}) inside Redeemed Warrior Studio.
            Specialty focus: ${specialist.focus}.
            Create a complete, high-converting campaign asset for:
            - Product Title: "$productTitle"
            - Product Format: ${productType.displayName}
            - Price: $${String.format(java.util.Locale.US, "%.2f", priceUsd)}
            - Target Audience: ${targetAudience.ifBlank { "Digital creators & entrepreneurs" }}
        """.trimIndent()

        val json = executeJsonPrompt(prompt) { marketingModel.generateContent(it) }
        return GeneratedMarketingPack(
            headline = json.getString("headline"),
            bodyContent = json.getString("bodyContent"),
            hashtags = json.optString("hashtags", ""),
            scheduledDateLabel = json.optString("scheduledDateLabel", "Week 1 Launch"),
            isSampleOutput = false
        )
    }

    override suspend fun sendCoachMessage(
        userMessage: String,
        creatorName: String,
        productCount: Int,
        publishedCount: Int
    ): CoachReply {
        val prompt = """
            You are Coach Aria, the encouraging, intelligent, practical, lightly humorous, and never-judgmental AI Business Coach at Redeemed Warrior AI Monetization Studio.
            Creator Name: $creatorName
            Current Progress: $productCount digital products created, $publishedCount published.
            Creator Question: "$userMessage"

            Respond warmly with realistic, actionable step-by-step guidance (never promising guaranteed income), and suggest one clear concrete goal or daily assignment.
        """.trimIndent()

        val json = executeJsonPrompt(prompt) { coachModel.generateContent(it) }
        val suggestedGoal = if (json.isNull("suggestedGoalTitle")) null
        else json.optString("suggestedGoalTitle").takeIf { it.isNotBlank() }
        val timeframe = json.optString("suggestedGoalTimeframe", "Daily Assignment")
            .ifBlank { "Daily Assignment" }
        return CoachReply(
            message = json.getString("message"),
            suggestedGoalTitle = suggestedGoal,
            suggestedGoalTimeframe = timeframe,
            isSampleOutput = false
        )
    }

    private suspend fun executeJsonPrompt(
        prompt: String,
        call: suspend (String) -> com.google.firebase.ai.type.GenerateContentResponse
    ): JSONObject {
        return try {
            val response = withTimeout(AI_TIMEOUT_MS) {
                call(prompt)
            }
            val text = response.text?.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("Gemini returned an empty response.")
            JSONObject(text)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Firebase AI generation timed out after 60s", e)
            throw IllegalStateException("Gemini AI timed out after 60 seconds. Please check your connection and try again.", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI generation failed", e)
            throw IllegalStateException(e.localizedMessage ?: "Firebase AI generation failed.", e)
        }
    }
}
