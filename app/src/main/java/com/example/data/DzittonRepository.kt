package com.example.data

import android.text.Html
import java.util.concurrent.TimeUnit
import kotlin.math.max
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject

class DzittonRepository(
    private val client: OkHttpClient = sharedHttpClient,
) {

    suspend fun fetchSiteContent(): SiteContent = withContext(Dispatchers.IO) {
        val fallback = FallbackCatalog.defaultSiteContent()

        coroutineScope {
            val cartDeferred = async { runCatching { fetchCartDzConfig() }.getOrNull() }
            val shopDeferred = async { runCatching { fetchShopCards() }.getOrNull() }
            val postsDeferred = async { runCatching { fetchPosts() }.getOrNull() }
            val aboutDeferred = async { runCatching { fetchAboutParagraphs() }.getOrNull() }

            val dzConfig = cartDeferred.await()
            val shopCards = shopDeferred.await().orEmpty()
            val posts = postsDeferred.await()
            val aboutParagraphs = aboutDeferred.await()

            val products = buildProducts(dzConfig, shopCards, fallback.products)
            val shipping = dzConfig?.shipping ?: fallback.shipping
            val wilayas = dzConfig?.wilayas?.takeIf { it.isNotEmpty() } ?: fallback.wilayas
            val articles = posts?.takeIf { it.isNotEmpty() } ?: fallback.articles
            val about = aboutParagraphs?.takeIf { it.isNotEmpty() } ?: fallback.aboutParagraphs

            val anyLiveSuccess = dzConfig != null || shopCards.isNotEmpty() || !posts.isNullOrEmpty() || !aboutParagraphs.isNullOrEmpty()

            SiteContent(
                products = products,
                articles = articles,
                wilayas = wilayas,
                shipping = shipping,
                aboutParagraphs = about,
                qualityPillars = fallback.qualityPillars,
                testimonials = fallback.testimonials,
                isLiveSynced = anyLiveSuccess,
            )
        }
    }

    suspend fun fetchCommunes(communesUrl: String): Map<String, List<String>> = withContext(Dispatchers.IO) {
        val raw = getString(communesUrl)
        val json = JSONObject(raw)
        val result = mutableMapOf<String, List<String>>()
        val keys = json.keys()
        while (keys.hasNext()) {
            val code = keys.next()
            val arr = json.optJSONArray(code) ?: continue
            val list = buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val name = arr.optString(i).trim()
                    if (name.isNotEmpty()) add(name)
                }
            }
            result[code] = list
        }
        result
    }

    suspend fun submitOrder(
        shipping: DzShippingConfig,
        items: List<CartItem>,
        fullName: String,
        phone: String,
        wilayaCode: String,
        city: String,
        address: String,
        note: String,
        paymentMethod: PaymentMethod,
    ): OrderSubmissionState = withContext(Dispatchers.IO) {
        try {
            val activeShipping = if (shipping.nonce.isBlank()) {
                runCatching { fetchCartDzConfig()?.shipping }.getOrNull() ?: shipping
            } else {
                shipping
            }

            if (activeShipping.nonce.isBlank()) {
                return@withContext OrderSubmissionState.Error("تعذر الحصول على رمز الأمان من الموقع. تأكد من اتصالك بالإنترنت وحاول مجدداً.")
            }

            val itemsJson = JSONObject().apply {
                items.forEach { put(it.product.id, it.quantity) }
            }.toString()

            val body = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("action", "dz_order")
                .addFormDataPart("nonce", activeShipping.nonce)
                .addFormDataPart("items", itemsJson)
                .addFormDataPart("name", fullName.trim())
                .addFormDataPart("phone", phone.trim())
                .addFormDataPart("wilaya", wilayaCode)
                .addFormDataPart("city", city.trim())
                .addFormDataPart("addr", address.trim())
                .addFormDataPart("note", note.trim())
                .addFormDataPart("pay", paymentMethod.apiValue)
                .addFormDataPart("website", "")
                .build()

            val request = Request.Builder()
                .url(activeShipping.ajaxUrl)
                .post(body)
                .header("User-Agent", USER_AGENT)
                .header("Referer", "$BASE_URL/cart/")
                .build()

            val responseText = client.newCall(request).execute().use { resp ->
                resp.body?.string().orEmpty()
            }

            val jsonStart = responseText.indexOf('{')
            if (jsonStart < 0) {
                return@withContext OrderSubmissionState.Error("استجابة غير متوقعة من الخادم. حاول مجدداً.")
            }

            val json = JSONObject(responseText.substring(jsonStart))
            val success = json.optBoolean("success", false)
            val data = json.optJSONObject("data")
            if (success && data != null) {
                val orderNum = data.optString("num").ifBlank { "#${data.optString("id")}" }
                val total = data.optInt("total", 0)
                val pay = data.optString("pay", paymentMethod.apiValue)
                OrderSubmissionState.Success(
                    orderNumber = orderNum,
                    totalDzd = total,
                    paymentMethod = pay,
                    ccpInfo = activeShipping.ccpDetails,
                )
            } else {
                val msg = data?.optString("m")?.takeIf { it.isNotBlank() }
                    ?: "تعذر إتمام الطلب، تحقق من البيانات وحاول مرة أخرى."
                OrderSubmissionState.Error(msg)
            }
        } catch (e: Exception) {
            OrderSubmissionState.Error("تعذر الاتصال بالخادم لإتمام الطلب. تحقق من الإنترنت وحاول مجدداً.")
        }
    }

    private data class DzCartPayload(
        val products: Map<String, Pair<String, Int>>,
        val wilayas: List<DzWilaya>,
        val shipping: DzShippingConfig,
    )

    private data class ShopCardRaw(
        val id: String,
        val title: String,
        val priceDzd: Int,
        val imageUrl: String,
        val permalink: String,
    )

    private fun fetchCartDzConfig(): DzCartPayload? {
        val html = getString("$BASE_URL/cart/")
        val marker = "DZ = {"
        val start = html.indexOf(marker)
        if (start < 0) return null
        val jsonStart = html.indexOf('{', start)
        val endScript = html.indexOf(";</script>", jsonStart)
        if (jsonStart < 0 || endScript < 0) return null

        val jsonStr = html.substring(jsonStart, endScript)
        val root = JSONObject(jsonStr)

        val productsMap = mutableMapOf<String, Pair<String, Int>>()
        val pObj = root.optJSONObject("products")
        if (pObj != null) {
            val keys = pObj.keys()
            while (keys.hasNext()) {
                val id = keys.next()
                val item = pObj.optJSONObject(id) ?: continue
                val title = decodeHtml(item.optString("t"))
                val price = item.optInt("p", 0)
                if (title.isNotBlank()) {
                    productsMap[id] = title to price
                }
            }
        }

        val wilayasList = mutableListOf<DzWilaya>()
        val wArr = root.optJSONArray("wilayas")
        if (wArr != null) {
            for (i in 0 until wArr.length()) {
                val w = wArr.optJSONObject(i) ?: continue
                wilayasList.add(
                    DzWilaya(
                        code = w.optString("c"),
                        name = decodeHtml(w.optString("n")),
                        zone = w.optString("t", "N"),
                    )
                )
            }
        }

        val shipObj = root.optJSONObject("ship")
        val shipRates = mutableMapOf<String, Int>()
        if (shipObj != null) {
            val sKeys = shipObj.keys()
            while (sKeys.hasNext()) {
                val z = sKeys.next()
                shipRates[z] = shipObj.optInt(z, 600)
            }
        }

        val freeThreshold = root.optString("free", "10000").toIntOrNull() ?: 10000
        val shipping = DzShippingConfig(
            ratesByZone = shipRates.ifEmpty { FallbackCatalog.defaultShipping.ratesByZone },
            freeThresholdDzd = freeThreshold,
            ccpDetails = decodeHtml(root.optString("ccp")).ifBlank { FallbackCatalog.defaultShipping.ccpDetails },
            ajaxUrl = root.optString("ajax").ifBlank { FallbackCatalog.defaultShipping.ajaxUrl },
            nonce = root.optString("nonce"),
            communesUrl = root.optString("communes").ifBlank { FallbackCatalog.defaultShipping.communesUrl },
        )

        return DzCartPayload(productsMap, wilayasList, shipping)
    }

    private fun fetchShopCards(): List<ShopCardRaw> {
        val html = getString("$BASE_URL/shop/")
        val cardRegex = Regex("""<div class="pcard">(.*?)</div>\s*</div>""", setOf(RegexOption.DOT_MATCHES_ALL))
        val hrefRegex = Regex("""href="([^"]+)"""")
        val imgRegex = Regex("""<img[^>]+src="([^"]+)"""")
        val titleRegex = Regex("""<h3>(.*?)</h3>""", setOf(RegexOption.DOT_MATCHES_ALL))
        val priceRegex = Regex("""<p class="price">(.*?)</p>""", setOf(RegexOption.DOT_MATCHES_ALL))
        val idRegex = Regex("""data-add="(\d+)"""")

        return cardRegex.findAll(html).mapNotNull { match ->
            val block = match.groupValues[1]
            val id = idRegex.find(block)?.groupValues?.get(1) ?: return@mapNotNull null
            val title = decodeHtml(titleRegex.find(block)?.groupValues?.get(1).orEmpty())
            val priceDigits = priceRegex.find(block)?.groupValues?.get(1).orEmpty().filter { it.isDigit() }
            val price = priceDigits.toIntOrNull() ?: 0
            val img = imgRegex.find(block)?.groupValues?.get(1).orEmpty()
            val href = hrefRegex.find(block)?.groupValues?.get(1).orEmpty()
            ShopCardRaw(id = id, title = title, priceDzd = price, imageUrl = img, permalink = href)
        }.toList()
    }

    private suspend fun buildProducts(
        dzPayload: DzCartPayload?,
        shopCards: List<ShopCardRaw>,
        fallbackProducts: List<DzProduct>,
    ): List<DzProduct> = coroutineScope {
        val fallbackById = fallbackProducts.associateBy { it.id }

        if (shopCards.isEmpty() && dzPayload == null) {
            return@coroutineScope fallbackProducts
        }

        val baseList = if (shopCards.isNotEmpty()) {
            shopCards.map { card ->
                val dzEntry = dzPayload?.products?.get(card.id)
                val fb = fallbackById[card.id]
                val title = dzEntry?.first ?: card.title.ifBlank { fb?.title.orEmpty() }
                val price = dzEntry?.second?.takeIf { it > 0 } ?: card.priceDzd.takeIf { it > 0 } ?: fb?.priceDzd ?: 0
                DzProduct(
                    id = card.id,
                    title = title,
                    priceDzd = price,
                    shortDesc = fb?.shortDesc ?: title,
                    fullDesc = fb?.fullDesc ?: fb?.shortDesc ?: title,
                    imageUrl = card.imageUrl.ifBlank { fb?.imageUrl.orEmpty() },
                    category = classifyProduct(title),
                    permalink = card.permalink.ifBlank { fb?.permalink.orEmpty() },
                    highlights = fb?.highlights ?: defaultHighlightsFor(title),
                )
            }
        } else {
            dzPayload!!.products.entries.map { (id, pair) ->
                val fb = fallbackById[id]
                DzProduct(
                    id = id,
                    title = pair.first,
                    priceDzd = pair.second,
                    shortDesc = fb?.shortDesc ?: pair.first,
                    fullDesc = fb?.fullDesc ?: fb?.shortDesc ?: pair.first,
                    imageUrl = fb?.imageUrl.orEmpty(),
                    category = classifyProduct(pair.first),
                    permalink = fb?.permalink.orEmpty(),
                    highlights = fb?.highlights ?: defaultHighlightsFor(pair.first),
                )
            }
        }

        // Enrich descriptions from individual /produit/... pages in parallel
        baseList.map { product ->
            async {
                if (product.permalink.isBlank()) return@async product
                runCatching {
                    val pageHtml = getString(product.permalink)
                    val descMatch = Regex(
                        """<p class="price"[^>]*>.*?</p>\s*<div>(.*?)</div>""",
                        setOf(RegexOption.DOT_MATCHES_ALL),
                    ).find(pageHtml)
                    val rawDescHtml = descMatch?.groupValues?.get(1).orEmpty()
                    val blocks = parseHtmlToBlocks(rawDescHtml)
                    val fullText = blocks.joinToString("\n\n") { it.text }.trim()
                    val firstParagraph = blocks.firstOrNull { !it.isHeading && it.text.length > 15 }?.text
                        ?: product.shortDesc
                    val bullets = blocks.filter { it.isBullet }.map { it.text }.takeIf { it.isNotEmpty() }
                        ?: product.highlights
                    product.copy(
                        shortDesc = firstParagraph,
                        fullDesc = fullText.ifBlank { product.fullDesc },
                        highlights = bullets,
                    )
                }.getOrDefault(product)
            }
        }.awaitAll()
    }

    private fun fetchPosts(): List<DzArticle> {
        val raw = getString("$BASE_URL/wp-json/wp/v2/posts?per_page=20&_embed")
        val arr = JSONArray(raw)
        val result = mutableListOf<DzArticle>()
        for (i in 0 until arr.length()) {
            val post = arr.optJSONObject(i) ?: continue
            val id = post.optInt("id")
            val title = decodeHtml(post.optJSONObject("title")?.optString("rendered").orEmpty())
            if (title.equals("Hello world!", ignoreCase = true) || title.isBlank()) continue

            val excerptHtml = post.optJSONObject("excerpt")?.optString("rendered").orEmpty()
            val contentHtml = post.optJSONObject("content")?.optString("rendered").orEmpty()
            val blocks = parseHtmlToBlocks(contentHtml)
            val excerpt = decodeHtml(excerptHtml).ifBlank {
                blocks.firstOrNull { !it.isHeading }?.text.orEmpty()
            }
            val wordCount = blocks.sumOf { it.text.split(Regex("\\s+")).size }
            val readMin = max(2, wordCount / 140)

            var imageUrl: String? = null
            val embedded = post.optJSONObject("_embedded")
            val mediaArr = embedded?.optJSONArray("wp:featuredmedia")
            if (mediaArr != null && mediaArr.length() > 0) {
                imageUrl = mediaArr.optJSONObject(0)?.optString("source_url")?.takeIf { it.isNotBlank() }
            }

            val rawDate = post.optString("date").take(10)
            result.add(
                DzArticle(
                    id = id,
                    title = title,
                    excerpt = excerpt,
                    paragraphs = blocks,
                    dateFormatted = formatArabicDate(rawDate),
                    imageUrl = imageUrl,
                    permalink = post.optString("link"),
                    readMinutes = readMin,
                )
            )
        }
        return result
    }

    private fun fetchAboutParagraphs(): List<String> {
        val html = getString("$BASE_URL/about/")
        val mainRegex = Regex("""<main[^>]*>(.*?)</main>""", setOf(RegexOption.DOT_MATCHES_ALL))
        val chunk = mainRegex.find(html)?.groupValues?.get(1) ?: html
        val pRegex = Regex("""<p>(.*?)</p>""", setOf(RegexOption.DOT_MATCHES_ALL))
        return pRegex.findAll(chunk)
            .map { decodeHtml(it.groupValues[1]) }
            .filter { it.length > 35 && !it.contains("جافاسكربت") && !it.contains("جميع الحقوق") }
            .distinct()
            .toList()
    }

    private fun parseHtmlToBlocks(rawHtml: String): List<ArticleBlock> {
        if (rawHtml.isBlank()) return emptyList()
        val blocks = mutableListOf<ArticleBlock>()
        val blockRegex = Regex(
            """<(h[2-4]|p|li)[^>]*>(.*?)</\1>""",
            setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE),
        )
        for (match in blockRegex.findAll(rawHtml)) {
            val tag = match.groupValues[1].lowercase()
            val text = decodeHtml(match.groupValues[2])
            if (text.isBlank()) continue
            blocks.add(
                ArticleBlock(
                    text = text,
                    isHeading = tag.startsWith("h"),
                    isBullet = tag == "li",
                )
            )
        }
        if (blocks.isEmpty()) {
            val plain = decodeHtml(rawHtml)
            if (plain.isNotBlank()) blocks.add(ArticleBlock(plain))
        }
        return blocks
    }

    private fun decodeHtml(input: String): String {
        if (input.isBlank()) return ""
        val spanned = Html.fromHtml(input, Html.FROM_HTML_MODE_LEGACY).toString()
        return spanned
            .replace('\u00A0', ' ')
            .replace(Regex("""\s+"""), " ")
            .trim()
    }

    private fun classifyProduct(title: String): ProductCategory {
        return if (title.contains("زيت زيتون")) {
            ProductCategory.OLIVE_OIL
        } else {
            ProductCategory.CARE_AND_GIFTS
        }
    }

    private fun defaultHighlightsFor(title: String): List<String> {
        return when {
            title.contains("زيت زيتون") -> listOf("معصور على البارد", "إنتاج جزائري أصيل", "الدفع عند الاستلام")
            title.contains("صابون") -> listOf("تركيبة طبيعية لطيفة", "غني بزيت الزيتون البكر", "ترطيب وتغذية")
            title.contains("هدايا") -> listOf("تغليف فاخر للهدايا", "جودة مضمونة", "توصيل لجميع الولايات")
            else -> listOf("تحضير تقليدي أصيل", "بدون مواد حافظة", "توصيل لـ 69 ولاية")
        }
    }

    private fun formatArabicDate(isoDate: String): String {
        val parts = isoDate.split("-")
        if (parts.size != 3) return isoDate
        val months = mapOf(
            "01" to "جانفي", "02" to "فيفري", "03" to "مارس", "04" to "أفريل",
            "05" to "ماي", "06" to "جوان", "07" to "جويلية", "08" to "أوت",
            "09" to "سبتمبر", "10" to "أكتوبر", "11" to "نوفمبر", "12" to "ديسمبر",
        )
        val day = parts[2].toIntOrNull()?.toString() ?: parts[2]
        val month = months[parts[1]] ?: parts[1]
        return "$day $month ${parts[0]}"
    }

    private fun getString(url: String): String {
        val req = Request.Builder()
            .url(url)
            .build()
        return client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) throw IllegalStateException("HTTP ${resp.code}")
            resp.body?.string().orEmpty()
        }
    }

    companion object {
        const val BASE_URL = "https://dzitton.xo.je"
        private const val USER_AGENT =
            "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Mobile Safari/537.36"

        val sharedHttpClient: OkHttpClient by lazy {
            OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .writeTimeout(20, TimeUnit.SECONDS)
                .followRedirects(true)
                .addInterceptor { chain ->
                    val req = chain.request().newBuilder()
                        .header("User-Agent", USER_AGENT)
                        .header("Accept-Language", "ar,en-US;q=0.9,en;q=0.8")
                        .build()
                    chain.proceed(req)
                }
                .build()
        }
    }
}
