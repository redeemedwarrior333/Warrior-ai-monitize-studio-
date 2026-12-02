package com.example.data.network

import com.example.data.local.DigitalProductEntity
import com.example.data.model.MarketplaceCredentials
import com.example.data.model.MarketplacePlatform
import com.example.data.model.PublishStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Credentials
import okhttp3.FormBody
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class MarketplacePublishResult(
    val status: PublishStatus,
    val externalProductId: String = "",
    val externalUrl: String = "",
    val message: String
)

data class StripeCheckoutResult(
    val success: Boolean,
    val checkoutUrl: String = "",
    val sessionId: String = "",
    val message: String
)

class MarketplacePublisher {

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()

    suspend fun publishProduct(
        platform: MarketplacePlatform,
        product: DigitalProductEntity,
        creds: MarketplaceCredentials
    ): MarketplacePublishResult = withContext(Dispatchers.IO) {
        when (platform) {
            MarketplacePlatform.SHOPIFY -> publishToShopify(product, creds)
            MarketplacePlatform.WOOCOMMERCE -> publishToWooCommerce(product, creds)
            MarketplacePlatform.GUMROAD -> publishToGumroad(product, creds)
            MarketplacePlatform.CUSTOM_WEBHOOK -> publishToWebhook(product, creds)
            MarketplacePlatform.PAYHIP,
            MarketplacePlatform.ETSY -> MarketplacePublishResult(
                status = PublishStatus.FAILED,
                message = "${platform.displayName} requires web OAuth or manual listing upload. Use 'Export Listing Package' below for a ready-to-upload bundle."
            )
        }
    }

    private fun publishToShopify(
        product: DigitalProductEntity,
        creds: MarketplaceCredentials
    ): MarketplacePublishResult {
        if (creds.shopifyDomain.isBlank() || creds.shopifyToken.isBlank()) {
            return MarketplacePublishResult(
                status = PublishStatus.FAILED,
                message = "Shopify credentials missing: enter your Store Domain and Admin API Access Token."
            )
        }
        val cleanDomain = creds.shopifyDomain.removePrefix("https://").removePrefix("http://").trimEnd('/')
        val payload = JSONObject().apply {
            put("product", JSONObject().apply {
                put("title", product.title)
                put("body_html", "<p>${product.description.replace("\n", "<br/>")}</p>")
                put("product_type", product.productType)
                put("status", "draft")
                put("variants", JSONArray().put(JSONObject().apply {
                    put("price", String.format("%.2f", product.priceUsd))
                    put("requires_shipping", false)
                }))
            })
        }
        val request = Request.Builder()
            .url("https://$cleanDomain/admin/api/2024-01/products.json")
            .addHeader("X-Shopify-Access-Token", creds.shopifyToken)
            .addHeader("Content-Type", "application/json")
            .post(payload.toString().toRequestBody("application/json".toMediaType()))
            .build()

        return executeAndParse(request, "Shopify") { json ->
            val p = json.optJSONObject("product")
            val id = p?.optLong("id")?.toString().orEmpty()
            val handle = p?.optString("handle").orEmpty()
            val url = if (handle.isNotBlank()) "https://$cleanDomain/products/$handle" else ""
            id to url
        }
    }

    private fun publishToWooCommerce(
        product: DigitalProductEntity,
        creds: MarketplaceCredentials
    ): MarketplacePublishResult {
        if (creds.wooUrl.isBlank() || creds.wooConsumerKey.isBlank() || creds.wooConsumerSecret.isBlank()) {
            return MarketplacePublishResult(
                status = PublishStatus.FAILED,
                message = "WooCommerce credentials missing: enter Site URL, Consumer Key, and Consumer Secret."
            )
        }
        val baseUrl = creds.wooUrl.trimEnd('/')
        val payload = JSONObject().apply {
            put("name", product.title)
            put("type", "simple")
            put("virtual", true)
            put("downloadable", true)
            put("regular_price", String.format("%.2f", product.priceUsd))
            put("description", product.description)
            put("short_description", product.subtitle)
            put("status", "draft")
        }
        val request = Request.Builder()
            .url("$baseUrl/wp-json/wc/v3/products")
            .addHeader("Authorization", Credentials.basic(creds.wooConsumerKey, creds.wooConsumerSecret))
            .addHeader("Content-Type", "application/json")
            .post(payload.toString().toRequestBody("application/json".toMediaType()))
            .build()

        return executeAndParse(request, "WooCommerce") { json ->
            val id = json.optLong("id").takeIf { it > 0 }?.toString().orEmpty()
            val url = json.optString("permalink")
            id to url
        }
    }

    private fun publishToGumroad(
        product: DigitalProductEntity,
        creds: MarketplaceCredentials
    ): MarketplacePublishResult {
        if (creds.gumroadToken.isBlank()) {
            return MarketplacePublishResult(
                status = PublishStatus.FAILED,
                message = "Gumroad Access Token missing. Configure your Gumroad token in Marketplace Credentials."
            )
        }
        // Gumroad public v2 API supports verifying seller products; product creation is via seller dashboard or OAuth app.
        val request = Request.Builder()
            .url("https://api.gumroad.com/v2/user?access_token=${creds.gumroadToken}")
            .get()
            .build()

        return try {
            client.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string().orEmpty()
                if (response.isSuccessful) {
                    MarketplacePublishResult(
                        status = PublishStatus.EXPORTED_PACKAGE,
                        message = "Gumroad token verified! Gumroad v2 API requires creating new product files in your seller dashboard — Listing Package is ready for upload."
                    )
                } else {
                    MarketplacePublishResult(
                        status = PublishStatus.FAILED,
                        message = "Gumroad HTTP ${response.code}: ${bodyStr.take(180)}"
                    )
                }
            }
        } catch (e: Exception) {
            MarketplacePublishResult(
                status = PublishStatus.FAILED,
                message = "Gumroad network error: ${e.localizedMessage ?: "Unable to connect"}"
            )
        }
    }

    private fun publishToWebhook(
        product: DigitalProductEntity,
        creds: MarketplaceCredentials
    ): MarketplacePublishResult {
        if (creds.webhookUrl.isBlank()) {
            return MarketplacePublishResult(
                status = PublishStatus.FAILED,
                message = "Custom Webhook URL is empty. Enter an HTTPS endpoint in Credentials."
            )
        }
        val payload = JSONObject().apply {
            put("title", product.title)
            put("subtitle", product.subtitle)
            put("description", product.description)
            put("productType", product.productType)
            put("priceUsd", product.priceUsd)
            put("collection", product.storefrontCollection)
        }
        val builder = Request.Builder()
            .url(creds.webhookUrl)
            .addHeader("Content-Type", "application/json")
            .post(payload.toString().toRequestBody("application/json".toMediaType()))
        if (creds.webhookBearer.isNotBlank()) {
            builder.addHeader("Authorization", "Bearer ${creds.webhookBearer}")
        }
        return executeAndParse(builder.build(), "Custom Webhook") { json ->
            json.optString("id") to json.optString("url")
        }
    }

    suspend fun createStripeCheckoutSession(
        product: DigitalProductEntity,
        finalPriceUsd: Double,
        customerEmail: String,
        stripeSecretKey: String
    ): StripeCheckoutResult = withContext(Dispatchers.IO) {
        if (stripeSecretKey.isBlank()) {
            return@withContext StripeCheckoutResult(
                success = false,
                message = "Stripe Secret Key not configured. Enter your Stripe key in Storefront Payment Settings to launch live Stripe Checkout."
            )
        }
        val unitAmountCents = (finalPriceUsd * 100).toLong().coerceAtLeast(50L)
        val formBody = FormBody.Builder()
            .add("mode", "payment")
            .add("success_url", "https://redeemedwarrior.studio/checkout/success")
            .add("cancel_url", "https://redeemedwarrior.studio/checkout/cancel")
            .add("customer_email", customerEmail)
            .add("line_items[0][quantity]", "1")
            .add("line_items[0][price_data][currency]", "usd")
            .add("line_items[0][price_data][unit_amount]", unitAmountCents.toString())
            .add("line_items[0][price_data][product_data][name]", product.title)
            .build()

        val request = Request.Builder()
            .url("https://api.stripe.com/v1/checkout/sessions")
            .addHeader("Authorization", "Bearer $stripeSecretKey")
            .post(formBody)
            .build()

        return@withContext try {
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                val json = runCatching { JSONObject(body) }.getOrNull()
                if (response.isSuccessful && json != null) {
                    StripeCheckoutResult(
                        success = true,
                        checkoutUrl = json.optString("url"),
                        sessionId = json.optString("id"),
                        message = "Stripe Checkout Session created!"
                    )
                } else {
                    val err = json?.optJSONObject("error")?.optString("message") ?: body.take(180)
                    StripeCheckoutResult(
                        success = false,
                        message = "Stripe HTTP ${response.code}: $err"
                    )
                }
            }
        } catch (e: Exception) {
            StripeCheckoutResult(
                success = false,
                message = "Stripe connection failed: ${e.localizedMessage ?: "Network error"}"
            )
        }
    }

    private fun executeAndParse(
        request: Request,
        label: String,
        extractor: (JSONObject) -> Pair<String, String>
    ): MarketplacePublishResult {
        return try {
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (response.isSuccessful) {
                    val json = runCatching { JSONObject(body) }.getOrNull() ?: JSONObject()
                    val (extId, extUrl) = extractor(json)
                    MarketplacePublishResult(
                        status = PublishStatus.PUBLISHED_LIVE,
                        externalProductId = extId,
                        externalUrl = extUrl,
                        message = "Successfully pushed to $label (HTTP ${response.code})."
                    )
                } else {
                    MarketplacePublishResult(
                        status = PublishStatus.FAILED,
                        message = "$label API rejected request (HTTP ${response.code}): ${body.take(180)}"
                    )
                }
            }
        } catch (e: Exception) {
            MarketplacePublishResult(
                status = PublishStatus.FAILED,
                message = "$label connection failed: ${e.localizedMessage ?: "Network error"}"
            )
        }
    }
}
