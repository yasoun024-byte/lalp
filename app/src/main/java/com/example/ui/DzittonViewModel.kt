package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CartItem
import com.example.data.CartPreferencesStore
import com.example.data.DzArticle
import com.example.data.DzProduct
import com.example.data.DzittonRepository
import com.example.data.FallbackCatalog
import com.example.data.OrderSubmissionState
import com.example.data.PaymentMethod
import com.example.data.ProductCategory
import com.example.data.SavedCustomerInfo
import com.example.data.SiteContent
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
    val isRefreshing: Boolean = true,
    val syncError: String? = null,
    val selectedCategory: ProductCategory = ProductCategory.ALL,
    val searchQuery: String = "",
    val sortOrder: ShopSortOrder = ShopSortOrder.FEATURED,
    val cartQuantities: Map<String, Int> = emptyMap(),
    val bookmarkedArticleIds: Set<Int> = emptySet(),
    val darkThemeOverride: Boolean? = null,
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
                val matchesQuery = query.isEmpty() ||
                    product.title.contains(query, ignoreCase = true) ||
                    product.shortDesc.contains(query, ignoreCase = true)
                matchesCat && matchesQuery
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
}

class DzittonViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = DzittonRepository()
    private val prefsStore = CartPreferencesStore(application.applicationContext)

    private val siteContentFlow = MutableStateFlow(FallbackCatalog.defaultSiteContent())
    private val isRefreshingFlow = MutableStateFlow(true)
    private val syncErrorFlow = MutableStateFlow<String?>(null)
    private val selectedCategoryFlow = MutableStateFlow(ProductCategory.ALL)
    private val searchQueryFlow = MutableStateFlow("")
    private val sortOrderFlow = MutableStateFlow(ShopSortOrder.FEATURED)
    private val communesFlow = MutableStateFlow<Map<String, List<String>>>(emptyMap())
    private val isLoadingCommunesFlow = MutableStateFlow(false)
    private val orderStateFlow = MutableStateFlow<OrderSubmissionState>(OrderSubmissionState.Idle)

    private val filterTupleFlow = combine(
        selectedCategoryFlow,
        searchQueryFlow,
        sortOrderFlow,
    ) { cat, query, sort -> Triple(cat, query, sort) }

    private val networkMetaFlow = combine(
        siteContentFlow,
        isRefreshingFlow,
        syncErrorFlow,
        communesFlow,
        isLoadingCommunesFlow,
    ) { content, refreshing, err, communes, loadingCommunes ->
        NetworkMeta(content, refreshing, err, communes, loadingCommunes)
    }

    private val prefsTupleFlow = combine(
        prefsStore.cartQuantitiesFlow,
        prefsStore.bookmarkedArticleIdsFlow,
        prefsStore.darkThemeOverrideFlow,
        prefsStore.savedCustomerInfoFlow,
    ) { cart, bookmarks, dark, customer ->
        PrefsTuple(cart, bookmarks, dark, customer)
    }

    val uiState: StateFlow<DzittonUiState> = combine(
        networkMetaFlow,
        filterTupleFlow,
        prefsTupleFlow,
        orderStateFlow,
    ) { net, filters, prefs, orderState ->
        DzittonUiState(
            siteContent = net.content,
            isRefreshing = net.refreshing,
            syncError = net.error,
            selectedCategory = filters.first,
            searchQuery = filters.second,
            sortOrder = filters.third,
            cartQuantities = prefs.cart,
            bookmarkedArticleIds = prefs.bookmarks,
            darkThemeOverride = prefs.darkOverride,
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
        refreshSiteContent()
    }

    fun refreshSiteContent() {
        viewModelScope.launch {
            isRefreshingFlow.value = true
            syncErrorFlow.value = null
            runCatching { repository.fetchSiteContent() }
                .onSuccess { content ->
                    siteContentFlow.value = content
                    if (!content.isLiveSynced) {
                        syncErrorFlow.value = "يتم عرض المحتوى المحفوظ (تعذر الوصول إلى الموقع حالياً)"
                    }
                }
                .onFailure {
                    syncErrorFlow.value = "يتم عرض المحتوى المحفوظ (تحقق من الاتصال بالإنترنت)"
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

    fun toggleArticleBookmark(articleId: Int) {
        viewModelScope.launch {
            prefsStore.toggleBookmark(articleId)
        }
    }

    fun toggleDarkTheme(currentlyDark: Boolean) {
        viewModelScope.launch {
            prefsStore.setDarkTheme(!currentlyDark)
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
            orderStateFlow.value = OrderSubmissionState.Error("يرجى ملء الاسم الكامل ورقم الهاتف (9 أرقام على الأقل) والولاية والبلدية.")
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
                prefsStore.saveCartQuantities(emptyMap())
            }
        }
    }

    private data class NetworkMeta(
        val content: SiteContent,
        val refreshing: Boolean,
        val error: String?,
        val communes: Map<String, List<String>>,
        val loadingCommunes: Boolean,
    )

    private data class PrefsTuple(
        val cart: Map<String, Int>,
        val bookmarks: Set<Int>,
        val darkOverride: Boolean?,
        val customer: SavedCustomerInfo,
    )
}
