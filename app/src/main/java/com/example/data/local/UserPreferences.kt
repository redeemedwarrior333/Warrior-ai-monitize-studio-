package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.MarketplaceCredentials
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.studioDataStore: DataStore<Preferences> by preferencesDataStore(name = "studio_prefs")

class UserPreferences(private val context: Context) {

    private object Keys {
        val DARK_MODE_OVERRIDE = stringPreferencesKey("dark_mode_override") // "SYSTEM", "LIGHT", "DARK"
        val SHOPIFY_DOMAIN = stringPreferencesKey("shopify_domain")
        val SHOPIFY_TOKEN = stringPreferencesKey("shopify_token")
        val WOO_URL = stringPreferencesKey("woo_url")
        val WOO_KEY = stringPreferencesKey("woo_key")
        val WOO_SECRET = stringPreferencesKey("woo_secret")
        val GUMROAD_TOKEN = stringPreferencesKey("gumroad_token")
        val WEBHOOK_URL = stringPreferencesKey("webhook_url")
        val WEBHOOK_BEARER = stringPreferencesKey("webhook_bearer")
        val STRIPE_SECRET_KEY = stringPreferencesKey("stripe_secret_key")
        val STRIPE_LINK_BASE = stringPreferencesKey("stripe_link_base")
    }

    val themeMode: Flow<String> = context.studioDataStore.data.map {
        it[Keys.DARK_MODE_OVERRIDE] ?: "SYSTEM"
    }

    val marketplaceCredentials: Flow<MarketplaceCredentials> = context.studioDataStore.data.map { prefs ->
        MarketplaceCredentials(
            shopifyDomain = prefs[Keys.SHOPIFY_DOMAIN].orEmpty(),
            shopifyToken = prefs[Keys.SHOPIFY_TOKEN].orEmpty(),
            wooUrl = prefs[Keys.WOO_URL].orEmpty(),
            wooConsumerKey = prefs[Keys.WOO_KEY].orEmpty(),
            wooConsumerSecret = prefs[Keys.WOO_SECRET].orEmpty(),
            gumroadToken = prefs[Keys.GUMROAD_TOKEN].orEmpty(),
            webhookUrl = prefs[Keys.WEBHOOK_URL].orEmpty(),
            webhookBearer = prefs[Keys.WEBHOOK_BEARER].orEmpty(),
            stripeSecretKey = prefs[Keys.STRIPE_SECRET_KEY].orEmpty(),
            stripePaymentLinkBase = prefs[Keys.STRIPE_LINK_BASE].orEmpty()
        )
    }

    suspend fun setThemeMode(mode: String) {
        context.studioDataStore.edit { it[Keys.DARK_MODE_OVERRIDE] = mode }
    }

    suspend fun saveCredentials(creds: MarketplaceCredentials) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.SHOPIFY_DOMAIN] = creds.shopifyDomain.trim()
            prefs[Keys.SHOPIFY_TOKEN] = creds.shopifyToken.trim()
            prefs[Keys.WOO_URL] = creds.wooUrl.trim()
            prefs[Keys.WOO_KEY] = creds.wooConsumerKey.trim()
            prefs[Keys.WOO_SECRET] = creds.wooConsumerSecret.trim()
            prefs[Keys.GUMROAD_TOKEN] = creds.gumroadToken.trim()
            prefs[Keys.WEBHOOK_URL] = creds.webhookUrl.trim()
            prefs[Keys.WEBHOOK_BEARER] = creds.webhookBearer.trim()
            prefs[Keys.STRIPE_SECRET_KEY] = creds.stripeSecretKey.trim()
            prefs[Keys.STRIPE_LINK_BASE] = creds.stripePaymentLinkBase.trim()
        }
    }
}
