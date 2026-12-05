package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppLanguage
import com.example.data.CartItem
import com.example.data.CartPreferencesStore
import com.example.data.DzArticle
import com.example.data.DzProduct
import com.example.data.DzittonRepository
import com.example.data.FallbackCatalog
import com.example.data.NetworkMonitor
import com.example.data.OrderItemSnapshot
import com.example.data.OrderRecord
import com.example.data.OrderSubmissionState
import com.example.data.PaymentMethod
import com.example.data.ProductCategory
import com.example.data.ReadingTextSize
import com.example.data.SavedCustomerInfo
import com.example.data.SiteContent
import com.example.data.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ShopSortOrder(val label: String) {
    FEATURED("الافتراضي"),
    PRICE_ASC("الأقل سعراً"),
    PRICE_DESC("الأعلى سعراً"),
}

data class DzittonUiState(
    val siteContent: SiteContent = FallbackCatalog.defaultSiteContent(),
    val isOnline: Boolean = true,
    val isRefreshing: Boolean = true,
    val syncError: String? = null,
    val lastSyncedAtMillis: Long? = null,
    val selectedCategory: ProductCategory = ProductCategory.ALL,
    val showFavoritesOnly: Boolean = false,
    val searchQuery: String = "",
    val sortOrder: ShopSortOrder = ShopSortOrder.FEATURED,
    val cartQuantities: Map<String, Int> = emptyMap(),
    val bookmarkedArticleIds: Set<Int> = emptySet(),
    val favoriteProductIds: Set<String> = emptySet(),
    val orderHistory: List<OrderRecord> = emptyList(),
    val themeMode: ThemeMode = ThemeMode.AUTO,
    val useSideMenu: Boolean = false,
    val language: AppLanguage = AppLanguage.AR,
    val readingTextSize: ReadingTextSize = ReadingTextSize.NORMAL,
    val savedCustomerInfo: SavedCustomerInfo = SavedCustomerInfo(),
    val communesByWilaya: Map<String, List<String>> = emptyMap(),
    val isLoadingCommunes: Boolean = false,
    val orderState: OrderSubmissionState = OrderSubmissionState.Idle,
) {
    val cartItems: List<CartItem>
        get() {
            val productMap = siteContent.products.associateBy { it.id }
            return cartQuantities.mapNotNull { (id, qty) ->
                val product = productMap[id] ?: return@mapNotNull null
                if (qty > 0) CartItem(product, qty) else null
            }
        }

    val cartTotalCount: Int
        get() = cartQuantities.values.sum()

    val cartSubtotalDzd: Int
        get() = cartItems.sumOf { it.product.priceDzd * it.quantity }

    val filteredProducts: List<DzProduct>
        get() {
            val query = searchQuery.trim()
            val filtered = siteContent.products.filter { product ->
                val matchesCat = selectedCategory == ProductCategory.ALL || product.category == selectedCategory
                val matchesFav = !showFavoritesOnly || favoriteProductIds.contains(product.id)
                val matchesQuery = query.isEmpty() ||
                    product.title.contains(query, ignoreCase = true) ||
                    product.shortDesc.contains(query, ignoreCase = true)
                matchesCat && matchesFav && matchesQuery
            }
            return when (sortOrder) {
                ShopSortOrder.FEATURED -> filtered
                ShopSortOrder.PRICE_ASC -> filtered.sortedBy { it.priceDzd }
                ShopSortOrder.PRICE_DESC -> filtered.sortedByDescending { it.priceDzd }
            }
        }

    fun shippingCostFor(wilayaCode: String): Int? {
        if (wilayaCode.isBlank()) return null
        val wilaya = siteContent.wilayas.find { it.code == wilayaCode } ?: return null
        val sub = cartSubtotalDzd
        if (siteContent.shipping.freeThresholdDzd > 0 && sub >= siteContent.shipping.freeThresholdDzd) {
            return 0
        }
        return siteContent.shipping.ratesByZone[wilaya.zone] ?: 600
    }

    fun findProduct(id: String): DzProduct? = siteContent.products.find { it.id == id }

    fun findArticle(id: Int): DzArticle? = siteContent.articles.find { it.id == id }

    fun relatedProductsFor(product: DzProduct): List<DzProduct> {
        val others = siteContent.products.filter { it.id != product.id }
        val sameCat = others.filter { it.category == product.category }
        val diffCat = others.filter { it.category != product.category }
        return (sameCat + diffCat).take(4)
    }
}

class DzittonViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = DzittonRepository()
    private val prefsStore = CartPreferencesStore(application.applicationContext)
    private val networkMonitor = NetworkMonitor(application.applicationContext)

    private val siteContentFlow = MutableStateFlow(FallbackCatalog.defaultSiteContent())
    private val isOnlineFlow = MutableStateFlow(networkMonitor.isOnline())
    private val isRefreshingFlow = MutableStateFlow(true)
    private val syncErrorFlow = MutableStateFlow<String?>(null)
    private val lastSyncedAtMillisFlow = MutableStateFlow<Long?>(null)
    private val selectedCategoryFlow = MutableStateFlow(ProductCategory.ALL)
    private val showFavoritesOnlyFlow = MutableStateFlow(false)
    private val searchQueryFlow = MutableStateFlow("")
    private val sortOrderFlow = MutableStateFlow(ShopSortOrder.FEATURED)
    private val communesFlow = MutableStateFlow<Map<String, List<String>>>(emptyMap())
    private val isLoadingCommunesFlow = MutableStateFlow(false)
    private val orderStateFlow = MutableStateFlow<OrderSubmissionState>(OrderSubmissionState.Idle)

    private val filterTupleFlow = combine(
        selectedCategoryFlow,
        showFavoritesOnlyFlow,
        searchQueryFlow,
        sortOrderFlow,
    ) { cat, favOnly, query, sort ->
        FilterTuple(
            category = cat,
            favoritesOnly = favOnly,
            query = query,
            sortOrder = sort,
        )
    }

    private val networkMetaFlow = combine(
        siteContentFlow,
        isOnlineFlow,
        isRefreshingFlow,
        syncErrorFlow,
        lastSyncedAtMillisFlow,
        communesFlow,
        isLoadingCommunesFlow,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val communesMap = values[5] as Map<String, List<String>>
        NetworkMeta(
            content = values[0] as SiteContent,
            isOnline = values[1] as Boolean,
            refreshing = values[2] as Boolean,
            error = values[3] as String?,
            lastSyncedAtMillis = values[4] as Long?,
            communes = communesMap,
            loadingCommunes = values[6] as Boolean,
        )
    }

    private val prefsTupleFlow = combine(
        prefsStore.cartQuantitiesFlow,
        prefsStore.bookmarkedArticleIdsFlow,
        prefsStore.favoriteProductIdsFlow,
        prefsStore.orderHistoryFlow,
        prefsStore.themeModeFlow,
        prefsStore.useSideMenuFlow,
        prefsStore.appLanguageFlow,
        prefsStore.readingTextSizeFlow,
        prefsStore.savedCustomerInfoFlow,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val cartMap = values[0] as Map<String, Int>
        @Suppress("UNCHECKED_CAST")
        val bookmarkSet = values[1] as Set<Int>
        @Suppress("UNCHECKED_CAST")
        val favProducts = values[2] as Set<String>
        @Suppress("UNCHECKED_CAST")
        val history = values[3] as List<OrderRecord>
        PrefsTuple(
            cart = cartMap,
            bookmarks = bookmarkSet,
            favoriteProducts = favProducts,
            orderHistory = history,
            themeMode = values[4] as ThemeMode,
            useSideMenu = values[5] as Boolean,
            language = values[6] as AppLanguage,
            readingTextSize = values[7] as ReadingTextSize,
            customer = values[8] as SavedCustomerInfo,
        )
    }

    val uiState: StateFlow<DzittonUiState> = combine(
        networkMetaFlow,
        filterTupleFlow,
        prefsTupleFlow,
        orderStateFlow,
    ) { net, filters, prefs, orderState ->
        DzittonUiState(
            siteContent = net.content,
            isOnline = net.isOnline,
            isRefreshing = net.refreshing,
            syncError = net.error,
            lastSyncedAtMillis = net.lastSyncedAtMillis,
            selectedCategory = filters.category,
            showFavoritesOnly = filters.favoritesOnly,
            searchQuery = filters.query,
            sortOrder = filters.sortOrder,
            cartQuantities = prefs.cart,
            bookmarkedArticleIds = prefs.bookmarks,
            favoriteProductIds = prefs.favoriteProducts,
            orderHistory = prefs.orderHistory,
            themeMode = prefs.themeMode,
            useSideMenu = prefs.useSideMenu,
            language = prefs.language,
            readingTextSize = prefs.readingTextSize,
            savedCustomerInfo = prefs.customer,
            communesByWilaya = net.communes,
            isLoadingCommunes = net.loadingCommunes,
            orderState = orderState,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DzittonUiState(),
    )

    init {
        viewModelScope.launch {
            networkMonitor.observeConnectivity().collect { online ->
                isOnlineFlow.value = online
                if (online && !siteContentFlow.value.isLiveSynced) {
                    refreshSiteContent()
                } else if (!online && !siteContentFlow.value.isLiveSynced) {
                    isRefreshingFlow.value = false
                    syncErrorFlow.value = stringsFor(uiState.value.language).offlineSavedContentMsg
                }
            }
        }
        refreshSiteContent()
    }

    fun refreshSiteContent() {
        viewModelScope.launch {
            val s = stringsFor(uiState.value.language)
            isRefreshingFlow.value = true
            syncErrorFlow.value = null
            if (!networkMonitor.isOnline()) {
                isOnlineFlow.value = false
                isRefreshingFlow.value = false
                syncErrorFlow.value = s.offlineSavedContentMsg
                return@launch
            }
            isOnlineFlow.value = true
            runCatching { repository.fetchSiteContent() }
                .onSuccess { content ->
                    siteContentFlow.value = content
                    if (content.isLiveSynced) {
                        lastSyncedAtMillisFlow.value = System.currentTimeMillis()
                    } else {
                        syncErrorFlow.value = stringsFor(uiState.value.language).syncFallbackMsg
                    }
                }
                .onFailure {
                    syncErrorFlow.value = stringsFor(uiState.value.language).syncFallbackMsg
                }
            isRefreshingFlow.value = false
        }
    }

    fun loadCommunesIfNeeded() {
        if (communesFlow.value.isNotEmpty() || isLoadingCommunesFlow.value) return
        viewModelScope.launch {
            isLoadingCommunesFlow.value = true
            runCatching { repository.fetchCommunes(siteContentFlow.value.shipping.communesUrl) }
                .onSuccess { communes ->
                    communesFlow.value = communes
                }
            isLoadingCommunesFlow.value = false
        }
    }

    fun selectCategory(category: ProductCategory) {
        selectedCategoryFlow.value = category
    }

    fun setFavoritesOnly(enabled: Boolean) {
        showFavoritesOnlyFlow.value = enabled
    }

    fun updateSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    fun cycleSortOrder() {
        val values = ShopSortOrder.entries
        val nextIndex = (values.indexOf(sortOrderFlow.value) + 1) % values.size
        sortOrderFlow.value = values[nextIndex]
    }

    fun addToCart(productId: String, amount: Int = 1) {
        viewModelScope.launch {
            val current = uiState.value.cartQuantities.toMutableMap()
            val next = ((current[productId] ?: 0) + amount).coerceIn(1, 99)
            current[productId] = next
            prefsStore.saveCartQuantities(current)
        }
    }

    fun updateCartQuantity(productId: String, delta: Int) {
        viewModelScope.launch {
            val current = uiState.value.cartQuantities.toMutableMap()
            val next = ((current[productId] ?: 0) + delta).coerceIn(0, 99)
            if (next <= 0) current.remove(productId) else current[productId] = next
            prefsStore.saveCartQuantities(current)
        }
    }

    fun removeFromCart(productId: String) {
        viewModelScope.launch {
            val current = uiState.value.cartQuantities.toMutableMap()
            current.remove(productId)
            prefsStore.saveCartQuantities(current)
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            prefsStore.saveCartQuantities(emptyMap())
        }
    }

    fun reorderFromHistory(record: OrderRecord) {
        viewModelScope.launch {
            val availableIds = uiState.value.siteContent.products.map { it.id }.toSet()
            val updated = uiState.value.cartQuantities.toMutableMap()
            record.items.forEach { item ->
                if (availableIds.contains(item.productId)) {
                    val next = ((updated[item.productId] ?: 0) + item.quantity).coerceIn(1, 99)
                    updated[item.productId] = next
                }
            }
            prefsStore.saveCartQuantities(updated)
        }
    }

    fun clearOrderHistory() {
        viewModelScope.launch {
            prefsStore.clearOrderHistory()
        }
    }

    fun toggleProductFavorite(productId: String) {
        viewModelScope.launch {
            prefsStore.toggleFavoriteProduct(productId)
        }
    }

    fun toggleArticleBookmark(articleId: Int) {
        viewModelScope.launch {
            prefsStore.toggleBookmark(articleId)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            prefsStore.setThemeMode(mode)
        }
    }

    fun setUseSideMenu(enabled: Boolean) {
        viewModelScope.launch {
            prefsStore.setUseSideMenu(enabled)
        }
    }

    fun setReadingTextSize(size: ReadingTextSize) {
        viewModelScope.launch {
            prefsStore.setReadingTextSize(size)
        }
    }

    fun setAppLanguage(language: AppLanguage) {
        viewModelScope.launch {
            prefsStore.setAppLanguage(language)
            if (syncErrorFlow.value != null) {
                syncErrorFlow.value = if (!isOnlineFlow.value) {
                    stringsFor(language).offlineSavedContentMsg
                } else {
                    stringsFor(language).syncFallbackMsg
                }
            }
        }
    }

    fun resetOrderState() {
        orderStateFlow.value = OrderSubmissionState.Idle
    }

    fun submitOrder(
        fullName: String,
        phone: String,
        wilayaCode: String,
        city: String,
        address: String,
        note: String,
        paymentMethod: PaymentMethod,
    ) {
        val items = uiState.value.cartItems
        if (items.isEmpty()) return

        val digitsOnly = phone.filter { it.isDigit() }
        if (fullName.isBlank() || digitsOnly.length < 9 || wilayaCode.isBlank() || city.isBlank()) {
            orderStateFlow.value = OrderSubmissionState.Error(
                stringsFor(uiState.value.language).validationMissingFieldsError,
            )
            return
        }

        viewModelScope.launch {
            orderStateFlow.value = OrderSubmissionState.Submitting
            prefsStore.saveCustomerInfo(
                SavedCustomerInfo(
                    fullName = fullName.trim(),
                    phone = phone.trim(),
                    wilayaCode = wilayaCode,
                    city = city.trim(),
                    address = address.trim(),
                )
            )
            val result = repository.submitOrder(
                shipping = uiState.value.siteContent.shipping,
                items = items,
                fullName = fullName,
                phone = phone,
                wilayaCode = wilayaCode,
                city = city,
                address = address,
                note = note,
                paymentMethod = paymentMethod,
            )
            orderStateFlow.value = result
            if (result is OrderSubmissionState.Success) {
                val wilayaName = uiState.value.siteContent.wilayas
                    .find { it.code == wilayaCode }?.name ?: wilayaCode
                prefsStore.addOrderRecord(
                    OrderRecord(
                        orderNumber = result.orderNumber,
                        createdAtMillis = System.currentTimeMillis(),
                        totalDzd = result.totalDzd,
                        paymentMethod = result.paymentMethod,
                        wilayaName = wilayaName,
                        city = city.trim(),
                        items = items.map {
                            OrderItemSnapshot(
                                productId = it.product.id,
                                title = it.product.title,
                                unitPriceDzd = it.product.priceDzd,
                                quantity = it.quantity,
                            )
                        },
                    )
                )
                prefsStore.saveCartQuantities(emptyMap())
            }
        }
    }

    private data class FilterTuple(
        val category: ProductCategory,
        val favoritesOnly: Boolean,
        val query: String,
        val sortOrder: ShopSortOrder,
    )

    private data class NetworkMeta(
        val content: SiteContent,
        val isOnline: Boolean,
        val refreshing: Boolean,
        val error: String?,
        val lastSyncedAtMillis: Long?,
        val communes: Map<String, List<String>>,
        val loadingCommunes: Boolean,
    )

    private data class PrefsTuple(
        val cart: Map<String, Int>,
        val bookmarks: Set<Int>,
        val favoriteProducts: Set<String>,
        val orderHistory: List<OrderRecord>,
        val themeMode: ThemeMode,
        val useSideMenu: Boolean,
        val language: AppLanguage,
        val readingTextSize: ReadingTextSize,
        val customer: SavedCustomerInfo,
    )
}

