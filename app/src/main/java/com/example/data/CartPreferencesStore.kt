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
import org.json.JSONArray
import org.json.JSONObject

private val Context.dzittonDataStore: DataStore<Preferences> by preferencesDataStore(name = "dzitton_prefs")

class CartPreferencesStore(private val context: Context) {

    private object Keys {
        val CART_JSON = stringPreferencesKey("cart_json")
        val BOOKMARKS = stringSetPreferencesKey("bookmarked_articles")
        val FAVORITE_PRODUCTS = stringSetPreferencesKey("favorite_products")
        val ORDER_HISTORY_JSON = stringPreferencesKey("order_history_json")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val HAS_THEME_OVERRIDE = booleanPreferencesKey("has_theme_override")
        val USE_SIDE_MENU = booleanPreferencesKey("use_side_menu")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val READING_TEXT_SIZE = stringPreferencesKey("reading_text_size")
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

    val favoriteProductIdsFlow: Flow<Set<String>> = context.dzittonDataStore.data.map { prefs ->
        prefs[Keys.FAVORITE_PRODUCTS].orEmpty()
    }

    val orderHistoryFlow: Flow<List<OrderRecord>> = context.dzittonDataStore.data.map { prefs ->
        val raw = prefs[Keys.ORDER_HISTORY_JSON] ?: return@map emptyList()
        parseOrderHistoryJson(raw)
    }

    val themeModeFlow: Flow<ThemeMode> = context.dzittonDataStore.data.map { prefs ->
        if (prefs[Keys.HAS_THEME_OVERRIDE] == true) {
            if (prefs[Keys.DARK_MODE] == true) ThemeMode.DARK else ThemeMode.LIGHT
        } else {
            ThemeMode.AUTO
        }
    }

    val useSideMenuFlow: Flow<Boolean> = context.dzittonDataStore.data.map { prefs ->
        prefs[Keys.USE_SIDE_MENU] ?: false
    }

    val appLanguageFlow: Flow<AppLanguage> = context.dzittonDataStore.data.map { prefs ->
        when (prefs[Keys.APP_LANGUAGE]) {
            AppLanguage.EN.code -> AppLanguage.EN
            else -> AppLanguage.AR
        }
    }

    val readingTextSizeFlow: Flow<ReadingTextSize> = context.dzittonDataStore.data.map { prefs ->
        when (prefs[Keys.READING_TEXT_SIZE]) {
            ReadingTextSize.LARGE.name -> ReadingTextSize.LARGE
            else -> ReadingTextSize.NORMAL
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

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dzittonDataStore.edit { prefs ->
            when (mode) {
                ThemeMode.AUTO -> {
                    prefs[Keys.HAS_THEME_OVERRIDE] = false
                }
                ThemeMode.LIGHT -> {
                    prefs[Keys.HAS_THEME_OVERRIDE] = true
                    prefs[Keys.DARK_MODE] = false
                }
                ThemeMode.DARK -> {
                    prefs[Keys.HAS_THEME_OVERRIDE] = true
                    prefs[Keys.DARK_MODE] = true
                }
            }
        }
    }

    suspend fun setUseSideMenu(enabled: Boolean) {
        context.dzittonDataStore.edit { prefs ->
            prefs[Keys.USE_SIDE_MENU] = enabled
        }
    }

    suspend fun setAppLanguage(language: AppLanguage) {
        context.dzittonDataStore.edit { prefs ->
            prefs[Keys.APP_LANGUAGE] = language.code
        }
    }

    suspend fun setReadingTextSize(size: ReadingTextSize) {
        context.dzittonDataStore.edit { prefs ->
            prefs[Keys.READING_TEXT_SIZE] = size.name
        }
    }

    suspend fun toggleFavoriteProduct(productId: String) {
        context.dzittonDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_PRODUCTS].orEmpty().toMutableSet()
            if (current.contains(productId)) current.remove(productId) else current.add(productId)
            prefs[Keys.FAVORITE_PRODUCTS] = current
        }
    }

    suspend fun addOrderRecord(record: OrderRecord) {
        context.dzittonDataStore.edit { prefs ->
            val existing = prefs[Keys.ORDER_HISTORY_JSON]?.let { parseOrderHistoryJson(it) }.orEmpty()
            val updated = (listOf(record) + existing.filterNot { it.orderNumber == record.orderNumber })
                .take(25)
            prefs[Keys.ORDER_HISTORY_JSON] = serializeOrderHistory(updated)
        }
    }

    suspend fun clearOrderHistory() {
        context.dzittonDataStore.edit { prefs ->
            prefs.remove(Keys.ORDER_HISTORY_JSON)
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

    private fun parseOrderHistoryJson(raw: String): List<OrderRecord> = runCatching {
        val arr = JSONArray(raw)
        buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val itemsArr = obj.optJSONArray("items")
                val items = buildList {
                    if (itemsArr != null) {
                        for (j in 0 until itemsArr.length()) {
                            val itemObj = itemsArr.optJSONObject(j) ?: continue
                            add(
                                OrderItemSnapshot(
                                    productId = itemObj.optString("productId"),
                                    title = itemObj.optString("title"),
                                    unitPriceDzd = itemObj.optInt("unitPriceDzd", 0),
                                    quantity = itemObj.optInt("quantity", 1),
                                )
                            )
                        }
                    }
                }
                add(
                    OrderRecord(
                        orderNumber = obj.optString("orderNumber"),
                        createdAtMillis = obj.optLong("createdAtMillis", 0L),
                        totalDzd = obj.optInt("totalDzd", 0),
                        paymentMethod = obj.optString("paymentMethod", "cod"),
                        wilayaName = obj.optString("wilayaName"),
                        city = obj.optString("city"),
                        items = items,
                    )
                )
            }
        }
    }.getOrDefault(emptyList())

    private fun serializeOrderHistory(records: List<OrderRecord>): String {
        val arr = JSONArray()
        records.forEach { record ->
            val itemsArr = JSONArray()
            record.items.forEach { item ->
                itemsArr.put(
                    JSONObject().apply {
                        put("productId", item.productId)
                        put("title", item.title)
                        put("unitPriceDzd", item.unitPriceDzd)
                        put("quantity", item.quantity)
                    }
                )
            }
            arr.put(
                JSONObject().apply {
                    put("orderNumber", record.orderNumber)
                    put("createdAtMillis", record.createdAtMillis)
                    put("totalDzd", record.totalDzd)
                    put("paymentMethod", record.paymentMethod)
                    put("wilayaName", record.wilayaName)
                    put("city", record.city)
                    put("items", itemsArr)
                }
            )
        }
        return arr.toString()
    }
}
