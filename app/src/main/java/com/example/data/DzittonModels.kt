package com.example.data

enum class AppLanguage(val code: String, val nativeLabel: String) {
    AR("ar", "العربية"),
    EN("en", "English"),
}

enum class ThemeMode {
    AUTO,
    LIGHT,
    DARK,
}

enum class ReadingTextSize(val scale: Float) {
    NORMAL(1.0f),
    LARGE(1.16f),
}

enum class ProductCategory(val label: String) {
    ALL("الكل"),
    OLIVE_OIL("زيت الزيتون البكر"),
    CARE_AND_GIFTS("العناية والهدايا"),
}

data class DzProduct(
    val id: String,
    val title: String,
    val priceDzd: Int,
    val shortDesc: String,
    val fullDesc: String,
    val imageUrl: String,
    val category: ProductCategory,
    val permalink: String,
    val highlights: List<String> = emptyList(),
)

data class DzArticle(
    val id: Int,
    val title: String,
    val excerpt: String,
    val paragraphs: List<ArticleBlock>,
    val dateFormatted: String,
    val imageUrl: String?,
    val permalink: String,
    val readMinutes: Int,
)

data class ArticleBlock(
    val text: String,
    val isHeading: Boolean = false,
    val isBullet: Boolean = false,
)

data class DzWilaya(
    val code: String,
    val name: String,
    val zone: String,
)

data class DzShippingConfig(
    val ratesByZone: Map<String, Int>,
    val freeThresholdDzd: Int,
    val ccpDetails: String,
    val ajaxUrl: String,
    val nonce: String,
    val communesUrl: String,
)

data class DzQualityPillar(
    val title: String,
    val description: String,
    val badge: String,
)

data class DzTestimonial(
    val quote: String,
    val author: String,
    val role: String,
)

data class CartItem(
    val product: DzProduct,
    val quantity: Int,
)

data class SavedCustomerInfo(
    val fullName: String = "",
    val phone: String = "",
    val wilayaCode: String = "",
    val city: String = "",
    val address: String = "",
)

data class OrderItemSnapshot(
    val productId: String,
    val title: String,
    val unitPriceDzd: Int,
    val quantity: Int,
)

data class OrderRecord(
    val orderNumber: String,
    val createdAtMillis: Long,
    val totalDzd: Int,
    val paymentMethod: String,
    val wilayaName: String,
    val city: String,
    val items: List<OrderItemSnapshot>,
)

data class SiteContent(
    val products: List<DzProduct>,
    val articles: List<DzArticle>,
    val wilayas: List<DzWilaya>,
    val shipping: DzShippingConfig,
    val aboutParagraphs: List<String>,
    val qualityPillars: List<DzQualityPillar>,
    val testimonials: List<DzTestimonial>,
    val isLiveSynced: Boolean,
)

sealed interface OrderSubmissionState {
    data object Idle : OrderSubmissionState
    data object Submitting : OrderSubmissionState
    data class Success(
        val orderNumber: String,
        val totalDzd: Int,
        val paymentMethod: String,
        val ccpInfo: String,
    ) : OrderSubmissionState
    data class Error(val message: String) : OrderSubmissionState
}

enum class PaymentMethod(val apiValue: String, val label: String) {
    COD("cod", "الدفع عند الاستلام"),
    CCP("ccp", "تحويل بريدي (CCP / بريدي موب)"),
}

object FallbackCatalog {
    val defaultShipping = DzShippingConfig(
        ratesByZone = mapOf("A" to 400, "N" to 600, "H" to 800, "S" to 1200),
        freeThresholdDzd = 10000,
        ccpDetails = "CCP: 00799999 0000000000 00 - باسم Dzitton",
        ajaxUrl = "https://dzitton.xo.je/wp-admin/admin-ajax.php",
        nonce = "",
        communesUrl = "https://dzitton.xo.je/wp-content/uploads/dz-communes.json",
    )

    val defaultProducts = listOf(
        DzProduct(
            id = "43",
            title = "زيت زيتون بكر ممتاز - 500 مل",
            priceDzd = 500,
            shortDesc = "عبوة 500 مل من زيت الزيتون البكر الممتاز المعصور على البارد.",
            fullDesc = "عبوة 500 مل من زيت الزيتون البكر الممتاز المعصور على البارد من بساتين الجزائر. مثالية للتجربة أو للاستعمال اليومي على السلطات والأطباق التقليدية.",
            imageUrl = "https://dzitton.xo.je/wp-content/uploads/2026/10/1792288615717.jpg",
            category = ProductCategory.OLIVE_OIL,
            permalink = "https://dzitton.xo.je/produit/%d8%b2%d9%8a%d8%aa-%d8%b2%d9%8a%d8%aa%d9%88%d9%86-%d8%a8%d9%83%d8%b1-%d9%85%d9%85%d8%aa%d8%a7%d8%b2-500-%d9%85%d9%84/",
            highlights = listOf("بكر ممتاز، معصور على البارد", "نقاء طبيعي 100% بدون إضافات", "توصيل لجميع الولايات والدفع عند الاستلام"),
        ),
        DzProduct(
            id = "45",
            title = "زيت زيتون بكر ممتاز - 1 لتر",
            priceDzd = 1000,
            shortDesc = "قارورة زيت بكر 1 لتر، الخيار المثالي للاستعمال اليومي في المطبخ.",
            fullDesc = "قارورة زيت بكر لتر من Dzitton، معصورة على البارد من ثمار جزائرية انتُقيت يدويًا. تحتفظ بنكهتها الفاكهية الغنية وعناصرها الغذائية الطبيعية، وهي خالية من أي إضافات أو مواد حافظة.",
            imageUrl = "https://dzitton.xo.je/wp-content/uploads/2026/10/grok_1792288397337.jpg",
            category = ProductCategory.OLIVE_OIL,
            permalink = "https://dzitton.xo.je/produit/%d8%b2%d9%8a%d8%aa-%d8%b2%d9%8a%d8%aa%d9%88%d9%86-1-%d9%84%d8%aa%d8%b1/",
            highlights = listOf("بكر ممتاز، معصور على البارد", "قارورة 1 لتر تكفي مطبخًا لعدة أسابيع", "توصيل لجميع الولايات والدفع عند الاستلام"),
        ),
        DzProduct(
            id = "47",
            title = "زيت زيتون بكر ممتاز - 5 لتر",
            priceDzd = 4500,
            shortDesc = "العبوة العائلية الاقتصادية، تكفي أسرتك لعدة أشهر.",
            fullDesc = "العبوة العائلية الاقتصادية بسعة 5 لتر من زيت الزيتون الجزائري البكر الممتاز المعصور على البارد، مثالية للطبخ اليومي وللعائلات.",
            imageUrl = "https://dzitton.xo.je/wp-content/uploads/2026/10/1792288723464.jpg",
            category = ProductCategory.OLIVE_OIL,
            permalink = "https://dzitton.xo.je/produit/%d8%b2%d9%8a%d8%aa-%d8%b2%d9%8a%d8%aa%d9%88%d9%86-%d8%a8%d9%83%d8%b1-%d9%85%d9%85%d8%aa%d8%a7%d8%b2-5-%d9%84%d8%aa%d8%b1/",
            highlights = listOf("سعر أوفر للتر", "عبوة عائلية محكمة الإغلاق", "توصيل لـ 69 ولاية"),
        ),
        DzProduct(
            id = "49",
            title = "صابون زيت الزيتون الطبيعي",
            priceDzd = 300,
            shortDesc = "صابون طبيعي بزيت الزيتون، لطيف على البشرة ومرطّب.",
            fullDesc = "صابون طبيعي محضر تقليديًا بزيت الزيتون البكر، غني بمضادات الأكسدة وفيتامين E، لطيف على البشرة الحساسة ومرطّب بعمق.",
            imageUrl = "https://dzitton.xo.je/wp-content/uploads/2026/10/1792289041344.jpg",
            category = ProductCategory.CARE_AND_GIFTS,
            permalink = "https://dzitton.xo.je/produit/%d8%b5%d8%a7%d8%a8%d9%88%d9%86-%d8%b2%d9%8a%d8%aa-%d8%a7%d9%84%d8%b2%d9%8a%d8%aa%d9%88%d9%86-%d8%a7%d9%84%d8%b7%d8%a8%d9%8a%d8%b9%d9%8a/",
            highlights = listOf("مكونات طبيعية 100%", "يرطب البشرة ويحافظ على نعومتها", "خالي من المواد الكيميائية"),
        ),
        DzProduct(
            id = "51",
            title = "طقم هدايا Dzitton",
            priceDzd = 2000,
            shortDesc = "طقم أنيق يضم زجاجتين من زيت الزيتون في علبة هدايا فاخرة.",
            fullDesc = "طقم أنيق يضم زجاجتين من زيت الزيتون البكر الممتاز في علبة هدايا فاخرة، هدية أصيلة تعبر عن الكرم والذوق الرفيع في المناسبات.",
            imageUrl = "https://dzitton.xo.je/wp-content/uploads/2026/10/1792289214505.jpg",
            category = ProductCategory.CARE_AND_GIFTS,
            permalink = "https://dzitton.xo.je/produit/%d8%b7%d9%82%d9%85-%d9%87%d8%af%d8%a7%d9%8a%d8%a7-dzitton/",
            highlights = listOf("علبة هدايا فاخرة", "زيت زيتون بكر ممتاز", "مناسب للمناسبات والأعياد"),
        ),
        DzProduct(
            id = "53",
            title = "زيتون المائدة المخلل",
            priceDzd = 800,
            shortDesc = "زيتون مخلل بطريقة تقليدية، مثالي للمائدة والمقبلات.",
            fullDesc = "زيتون مخلل بطريقة تقليدية أصيلة بدون مواد حافظة، مثالي للمائدة الجزائرية والمقبلات والسلطات.",
            imageUrl = "https://dzitton.xo.je/wp-content/uploads/2026/10/1792289417915.jpg",
            category = ProductCategory.CARE_AND_GIFTS,
            permalink = "https://dzitton.xo.je/produit/%d8%b2%d9%8a%d8%aa%d9%88%d9%86-%d8%a7%d9%84%d9%85%d8%a7%d8%a6%d8%af%d8%a9-%d8%a7%d9%84%d9%85%d8%ae%d9%84%d9%84/",
            highlights = listOf("تحضير تقليدي بدون مواد حافظة", "مذاق أصيل ومقرمش", "توصيل لجميع الولايات"),
        ),
    )

    val defaultAboutParagraphs = listOf(
        "في Dzitton، نؤمن أن زيت الزيتون ليس مجرد منتج، بل هو جزء من ذاكرة الأرض الجزائرية وإرثها الفلاحي العريق.",
        "من بساتين الهضاب والسهول، نختار بعناية أجود حبات الزيتون، ونسعى إلى الحفاظ على قيمتها وجودتها منذ لحظة القطاف. تُعصر الثمار على البارد في يوم قطافها، لنقدم لكم زيت زيتون بكر ممتاز بنكهة غنية وخصائص طبيعية مميزة.",
        "نعمل جنبًا إلى جنب مع فلاحين جزائريين من مناطق مختلفة، ونضع خبرتهم وعنايتهم بأشجار الزيتون في قلب رحلتنا. فكل قطرة من Dzitton تحمل حكاية أرض، ومجهود فلاح، وشغفًا بجودة المنتج الجزائري.",
        "هدفنا أن نجعل زيت الزيتون الجزائري الأصيل أقرب إليكم، لذلك نعمل على إيصال منتجاتنا إلى جميع ولايات الوطن، من قلب مناطق الإنتاج إلى موائد العائلات الجزائرية.",
    )

    val defaultPillars = listOf(
        DzQualityPillar(
            title = "نقاء لا يُضاهى",
            description = "خالٍ تمامًا من أي إضافات أو مواد حافظة، مع نقاء طبيعي 100% وحموضة منخفضة للغاية.",
            badge = "100% نقي",
        ),
        DzQualityPillar(
            title = "عضوي وطبيعي",
            description = "أشجار تُروى بطرق مستدامة وتربة خصبة، دون مبيدات كيميائية.",
            badge = "بساتين طبيعية",
        ),
        DzQualityPillar(
            title = "عصر على البارد",
            description = "استخلاص ميكانيكي بحرارة لا تتجاوز 27 درجة مئوية للحفاظ على مضادات الأكسدة.",
            badge = "< 27°C",
        ),
        DzQualityPillar(
            title = "إنتاج جزائري أصيل",
            description = "منتقى بعناية من بساتين الهضاب والسهول العريقة وبأيدي فلاحين جزائريين.",
            badge = "منتج بلادي",
        ),
    )

    val defaultTestimonials = listOf(
        DzTestimonial(
            quote = "جودة زيت الزيتون استثنائية ونكهته تذكرنا بزيوت الأجداد، والتوصيل كان سريعًا.",
            author = "عميل موثق",
            role = "زيت زيتون بكر ممتاز",
        ),
        DzTestimonial(
            quote = "الزيت المعصور على البارد أصبح أساسيًا في مطبخي اليومي، نكهة غنية وفرق واضح.",
            author = "عميل موثق",
            role = "عبوة 1 لتر",
        ),
        DzTestimonial(
            quote = "طقم الهدايا وصابون زيت الزيتون كانا رائعين، فخور بمنتج محلي بهذا المستوى.",
            author = "عميل موثق",
            role = "طقم هدايا Dzitton",
        ),
    )

    val defaultWilayas = listOf(
        DzWilaya("01", "أدرار", "S"), DzWilaya("02", "الشلف", "N"), DzWilaya("03", "الأغواط", "H"),
        DzWilaya("04", "أم البواقي", "H"), DzWilaya("05", "باتنة", "H"), DzWilaya("06", "بجاية", "N"),
        DzWilaya("07", "بسكرة", "H"), DzWilaya("08", "بشار", "S"), DzWilaya("09", "البليدة", "A"),
        DzWilaya("10", "البويرة", "N"), DzWilaya("11", "تمنراست", "S"), DzWilaya("12", "تبسة", "H"),
        DzWilaya("13", "تلمسان", "N"), DzWilaya("14", "تيارت", "H"), DzWilaya("15", "تيزي وزو", "N"),
        DzWilaya("16", "الجزائر", "A"), DzWilaya("17", "الجلفة", "H"), DzWilaya("18", "جيجل", "N"),
        DzWilaya("19", "سطيف", "H"), DzWilaya("20", "سعيدة", "H"), DzWilaya("21", "سكيكدة", "N"),
        DzWilaya("22", "سيدي بلعباس", "N"), DzWilaya("23", "عنابة", "N"), DzWilaya("24", "قالمة", "N"),
        DzWilaya("25", "قسنطينة", "N"), DzWilaya("26", "المدية", "N"), DzWilaya("27", "مستغانم", "N"),
        DzWilaya("28", "المسيلة", "H"), DzWilaya("29", "معسكر", "N"), DzWilaya("30", "ورقلة", "S"),
        DzWilaya("31", "وهران", "N"), DzWilaya("32", "البيض", "H"), DzWilaya("33", "إليزي", "S"),
        DzWilaya("34", "برج بوعريريج", "H"), DzWilaya("35", "بومرداس", "A"), DzWilaya("36", "الطارف", "N"),
        DzWilaya("37", "تندوف", "S"), DzWilaya("38", "تيسمسيلت", "N"), DzWilaya("39", "الوادي", "S"),
        DzWilaya("40", "خنشلة", "H"), DzWilaya("41", "سوق أهراس", "N"), DzWilaya("42", "تيبازة", "A"),
        DzWilaya("43", "ميلة", "N"), DzWilaya("44", "عين الدفلى", "N"), DzWilaya("45", "النعامة", "H"),
        DzWilaya("46", "عين تموشنت", "N"), DzWilaya("47", "غرداية", "S"), DzWilaya("48", "غليزان", "N"),
        DzWilaya("49", "تيميمون", "S"), DzWilaya("50", "برج باجي مختار", "S"), DzWilaya("51", "أولاد جلال", "S"),
        DzWilaya("52", "بني عباس", "S"), DzWilaya("53", "عين صالح", "S"), DzWilaya("54", "عين قزام", "S"),
        DzWilaya("55", "تقرت", "S"), DzWilaya("56", "جانت", "S"), DzWilaya("57", "المغير", "S"),
        DzWilaya("58", "المنيعة", "S"), DzWilaya("59", "آفلو", "H"), DzWilaya("60", "بريكة", "H"),
        DzWilaya("61", "القنطرة", "H"), DzWilaya("62", "بئر العاتر", "H"), DzWilaya("63", "العريشة", "N"),
        DzWilaya("64", "قصر الشلالة", "H"), DzWilaya("65", "عين وسارة", "H"), DzWilaya("66", "مسعد", "H"),
        DzWilaya("67", "قصر البخاري", "N"), DzWilaya("68", "بوسعادة", "H"), DzWilaya("69", "الأبيض سيدي الشيخ", "H"),
    )

    val defaultArticles = listOf(
        DzArticle(
            id = 25,
            title = "كيف تحفظ زيت الزيتون وتعرف الأصيل منه؟",
            excerpt = "نصائح للتخزين السليم وعلامات تدل على جودة زيت الزيتون البكر.",
            paragraphs = listOf(
                ArticleBlock("يُعد زيت الزيتون من أهم المنتجات الغذائية التي ارتبطت منذ قرون بالمطبخ المتوسطي، ولا تقتصر قيمته على مذاقه ورائحته المميزة، بل ترتبط جودته أيضاً بطريقة استخراجه وتخزينه وحمايته من العوامل التي تؤدي إلى تدهوره."),
                ArticleBlock("شروط التخزين المثالية", isHeading = true),
                ArticleBlock("احفظ الزيت في عبوات زجاجية داكنة أو معدن غير قابل للصدأ بعيداً عن أشعة الشمس المباشرة ومصادر الحرارة مثل الفرن.", isBullet = true),
                ArticleBlock("تأكد من إحكام إغلاق الغطاء بعد كل استخدام لتقليل تعرض الزيت للأكسجين.", isBullet = true),
                ArticleBlock("علامات جودة الزيت البكر الممتاز", isHeading = true),
                ArticleBlock("رائحة عشبية أو فاكهية طازجة تشبه ثمار الزيتون الأخضر.", isBullet = true),
                ArticleBlock("لسعة خفيفة في الحلق تدل على غناه بمضادات الأكسدة الطبيعية (البوليفينول).", isBullet = true),
            ),
            dateFormatted = "18 أكتوبر 2026",
            imageUrl = "https://dzitton.xo.je/wp-content/uploads/2026/10/file_00000000f08881f4ae98ef59c0bcad50-1024x683.png",
            permalink = "https://dzitton.xo.je/%d9%83%d9%8a%d9%81-%d8%aa%d8%ad%d9%81%d8%b8-%d8%b2%d9%8a%d8%aa-%d8%a7%d9%84%d8%b2%d9%8a%d8%aa%d9%88%d9%86-%d9%88%d8%aa%d8%b9%d8%b1%d9%81-%d8%a7%d9%84%d8%a3%d8%b5%d9%8a%d9%84-%d9%85%d9%86%d9%87%d8%9f/",
            readMinutes = 3,
        ),
        DzArticle(
            id = 23,
            title = "زيت الزيتون للعناية بالبشرة والشعر",
            excerpt = "استخدامات طبيعية بسيطة لترطيب البشرة وتغذية الشعر بزيت الزيتون.",
            paragraphs = listOf(
                ArticleBlock("يتميز زيت الزيتون البكر الممتاز بتركيبته الغنية بفيتامين E والأحماض الدهنية الأحادية غير المشبعة التي تغذي البشرة والشعر بعمق."),
                ArticleBlock("طرق استخدامه في روتين العناية", isHeading = true),
                ArticleBlock("حمام زيت دافئ للشعر الجاف قبل الغسل بـ 30 دقيقة لمنحه لمعاناً وحيوية.", isBullet = true),
                ArticleBlock("تدليك اليدين والأظافر بقطرات من زيت الزيتون ليلاً لترطيب عميق.", isBullet = true),
            ),
            dateFormatted = "18 أكتوبر 2026",
            imageUrl = "https://dzitton.xo.je/wp-content/uploads/2026/10/file_000000001f5c81f4996295ade8580824-1024x683.png",
            permalink = "https://dzitton.xo.je/%d8%b2%d9%8a%d8%aa-%d8%a7%d9%84%d8%b2%d9%8a%d8%aa%d9%88%d9%86-%d9%84%d9%84%d8%b9%d9%86%d8%a7%d9%8a%d8%a9-%d8%a8%d8%a7%d9%84%d8%a8%d8%b4%d8%b1%d8%a9-%d9%88%d8%a7%d9%84%d8%b4%d8%b9%d8%b1/",
            readMinutes = 3,
        ),
        DzArticle(
            id = 21,
            title = "كيف تستخدم زيت الزيتون في مطبخك؟",
            excerpt = "من السلطة إلى الكسكس والحلويات: طرق عملية لاستعمال زيت الزيتون يوميًا.",
            paragraphs = listOf(
                ArticleBlock("زيت الزيتون البكر الممتاز عنصر أساسي في المطبخ الجزائري والمتوسطي، يضفي نكهة أصيلة وقيمة غذائية عالية على مختلف الأطباق."),
                ArticleBlock("أفكار يومية في المطبخ", isHeading = true),
                ArticleBlock("إضافته نيئاً على السلطات والشربة والكسكس الساخن قبل التقديم مباشرة.", isBullet = true),
                ArticleBlock("استخدامه في تتبيل اللحوم والأسماك مع الأعشاب العطرية والثوم.", isBullet = true),
            ),
            dateFormatted = "18 أكتوبر 2026",
            imageUrl = "https://dzitton.xo.je/wp-content/uploads/2026/10/file_000000003d8081f49b3d9d54dad399d6-1024x683.png",
            permalink = "https://dzitton.xo.je/%d9%83%d9%8a%d9%81-%d8%aa%d8%b3%d8%aa%d8%ae%d8%af%d9%85-%d8%b2%d9%8a%d8%aa-%d8%a7%d9%84%d8%b2%d9%8a%d8%aa%d9%88%d9%86-%d9%81%d9%8a-%d9%85%d8%b7%d8%a8%d8%ae%d9%83%d8%9f/",
            readMinutes = 3,
        ),
        DzArticle(
            id = 19,
            title = "فوائد زيت الزيتون البكر الممتاز لصحتك",
            excerpt = "تعرف على القيمة الغذائية العالية ومضادات الأكسدة في زيت الزيتون البكر.",
            paragraphs = listOf(
                ArticleBlock("يمثل زيت الزيتون البكر الممتاز ركيزة أساسية في التغذية الصحية بفضل غناه بحمض الأوليك والمركبات الفينولية المفيدة لصحة القلب والمناعة."),
            ),
            dateFormatted = "18 أكتوبر 2026",
            imageUrl = "https://dzitton.xo.je/wp-content/uploads/2026/10/file_00000000da8881f4a6fb77e768b63207-1024x683.png",
            permalink = "https://dzitton.xo.je/%d9%81%d9%88%d8%a7%d8%a6%d8%af-%d8%b2%d9%8a%d8%aa-%d8%a7%d9%84%d8%b2%d9%8a%d8%aa%d9%88%d9%86-%d8%a7%d9%84%d8%a8%d9%83%d8%b1-%d8%a7%d9%84%d9%85%d9%85%d8%aa%d8%a7%d8%b2-%d9%84%d8%b5%d8%ad%d8%aa%d9%83/",
            readMinutes = 3,
        ),
    )

    fun defaultSiteContent() = SiteContent(
        products = defaultProducts,
        articles = defaultArticles,
        wilayas = defaultWilayas,
        shipping = defaultShipping,
        aboutParagraphs = defaultAboutParagraphs,
        qualityPillars = defaultPillars,
        testimonials = defaultTestimonials,
        isLiveSynced = false,
    )
}
