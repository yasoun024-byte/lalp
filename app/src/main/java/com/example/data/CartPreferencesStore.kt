package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONObject

private val Context.dzittonDataStore: DataStore<Preferences> by preferencesDataStore(name = "dzitton_prefs")

class CartPreferencesStore(private val context: Context) {

    private object Keys {
        val CART_JSON = stringPreferencesKey("cart_json")
        val BOOKMARKS = stringSetPreferencesKey("bookmarked_articles")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val HAS_THEME_OVERRIDE = booleanPreferencesKey("has_theme_override")
        val CUSTOMER_NAME = stringPreferencesKey("customer_name")
        val CUSTOMER_PHONE = stringPreferencesKey("customer_phone")
        val CUSTOMER_WILAYA = stringPreferencesKey("customer_wilaya")
        val CUSTOMER_CITY = stringPreferencesKey("customer_city")
        val CUSTOMER_ADDRESS = stringPreferencesKey("customer_address")
    }

    val cartQuantitiesFlow: Flow<Map<String, Int>> = context.dzittonDataStore.data.map { prefs ->
        val raw = prefs[Keys.CART_JSON] ?: return@map emptyMap()
        runCatching {
            val json = JSONObject(raw)
            buildMap {
                val keys = json.keys()
                while (keys.hasNext()) {
                    val id = keys.next()
                    val qty = json.optInt(id, 0)
                    if (qty > 0) put(id, qty)
                }
            }
        }.getOrDefault(emptyMap())
    }

    val bookmarkedArticleIdsFlow: Flow<Set<Int>> = context.dzittonDataStore.data.map { prefs ->
        prefs[Keys.BOOKMARKS].orEmpty().mapNotNull { it.toIntOrNull() }.toSet()
    }

    val darkThemeOverrideFlow: Flow<Boolean?> = context.dzittonDataStore.data.map { prefs ->
        if (prefs[Keys.HAS_THEME_OVERRIDE] == true) {
            prefs[Keys.DARK_MODE] ?: false
        } else {
            null
        }
    }

    val savedCustomerInfoFlow: Flow<SavedCustomerInfo> = context.dzittonDataStore.data.map { prefs ->
        SavedCustomerInfo(
            fullName = prefs[Keys.CUSTOMER_NAME].orEmpty(),
            phone = prefs[Keys.CUSTOMER_PHONE].orEmpty(),
            wilayaCode = prefs[Keys.CUSTOMER_WILAYA].orEmpty(),
            city = prefs[Keys.CUSTOMER_CITY].orEmpty(),
            address = prefs[Keys.CUSTOMER_ADDRESS].orEmpty(),
        )
    }

    suspend fun saveCartQuantities(quantities: Map<String, Int>) {
        context.dzittonDataStore.edit { prefs ->
            val json = JSONObject()
            quantities.forEach { (id, qty) ->
                if (qty > 0) json.put(id, qty)
            }
            prefs[Keys.CART_JSON] = json.toString()
        }
    }

    suspend fun toggleBookmark(articleId: Int) {
        context.dzittonDataStore.edit { prefs ->
            val current = prefs[Keys.BOOKMARKS].orEmpty().toMutableSet()
            val key = articleId.toString()
            if (current.contains(key)) current.remove(key) else current.add(key)
            prefs[Keys.BOOKMARKS] = current
        }
    }

    suspend fun setDarkTheme(isDark: Boolean) {
        context.dzittonDataStore.edit { prefs ->
            prefs[Keys.HAS_THEME_OVERRIDE] = true
            prefs[Keys.DARK_MODE] = isDark
        }
    }

    suspend fun saveCustomerInfo(info: SavedCustomerInfo) {
        context.dzittonDataStore.edit { prefs ->
            prefs[Keys.CUSTOMER_NAME] = info.fullName
            prefs[Keys.CUSTOMER_PHONE] = info.phone
            prefs[Keys.CUSTOMER_WILAYA] = info.wilayaCode
            prefs[Keys.CUSTOMER_CITY] = info.city
            prefs[Keys.CUSTOMER_ADDRESS] = info.address
        }
    }
}
