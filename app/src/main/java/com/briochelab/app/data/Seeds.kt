package com.briochelab.app.data

import com.briochelab.app.calc.Cat

/**
 * Akali / Zula / BriocheLab Signature deneysel receteleri (500 g un).
 *
 * Kaynak: Aralik 2026 Ar-Ge arastirma raporu (1000 g un bazli AK-001, ZL-001, MX-001). Gramajlar
 * yarıya indirildi ve bagimsiz olarak dogrulandi (toplamlar 1009,75 / 996 / 1019,75 g). Bu receteler
 * TEST EDILMEMIS deneysel baslangic noktalaridir; Akali ve Zula'nin gercek receteleri kamuya acik degildir.
 */
data class SeedIng(
    val name: String,
    val cat: String,
    val comp: String,
    val grams: Double,
    val water: Double? = null,
    val inFormula: Boolean = true,
    val priceKey: String = ""
)

data class SeedStep(
    val stage: Int,
    val title: String,
    val body: String = "",
    val params: String = "",
    val check: String = "",
    val warning: String = "",
    val expected: String = "",
    val tMin: Int? = null,
    val tMax: Int? = null,
    val tLabel: String = "",
    val measure: String = "",
    val durKey: String = "",
    val day: Int = 0,
    val parallel: Boolean = false,
    val optional: Boolean = false
)

data class SeedRecipe(
    val code: String,
    val prefix: String,
    val name: String,
    val description: String,
    val goal: String,
    val pieceG: Double,
    val flourType: String,
    val mixMethod: String,
    val fermentMethod: String,
    val bakeMethod: String,
    val profile: RecipeProfile,
    val ings: List<SeedIng>,
    val steps: List<SeedStep>
)

object Seeds {
    const val PREF_KEY = "arge_seed_v1"

    val stageTitles: Map<Int, String> = mapOf(
        1 to "Malzeme hazırlığı",
        2 to "Ön hazırlık",
        3 to "Ana hamur ve gluten gelişimi",
        4 to "İlk fermantasyon",
        5 to "Bölme, gramajlama ve yuvarlama",
        6 to "Son mayalandırma",
        7 to "Pişirme",
        8 to "Soğutma ve paketleme"
    )

    // ------------------------------------------------------------------------------ Fiyat listesi
    private const val DEC7 = 1796634000000L // 07.12.2026 12:00 Türkiye

    val prices: List<PriceEntry> = listOf(
        PriceEntry("UN_KRUVASAN", "Kruvasan unu (Tellioğlu 5×1 kg)", 104.0, "KG", null,
            "Tellioğlu resmi satış sitesi, 5×1 kg = 520 TL", DEC7, "Doğrulandı (site listesi)."),
        PriceEntry("SUT", "Tam yağlı süt", 40.0, "KG", null,
            "Araştırma raporu varsayımı (Kasım 2026)", null, "Doğrulanmadı – kendi fişinle güncelle. 1 L ≈ 1,03 kg."),
        PriceEntry("SUT_TOZU", "Yağsız süt tozu (Milkkar 500 g)", 579.6, "KG", null,
            "idefix ürün sayfası, 500 g = 289,80 TL (sepette)", DEC7, "Doğrulandı."),
        PriceEntry("TEREYAGI", "Tuzsuz tereyağı %82", 690.33, "KG", null,
            "TZOB Kasım 2026 market ortalaması (araştırma raporu)", null, "Ortalama – markete göre değişir."),
        PriceEntry("SEKER", "Toz şeker", 59.12, "KG", null,
            "TZOB Kasım 2026 (araştırma raporu)", null, ""),
        PriceEntry("TUZ", "Tuz", 20.0, "KG", null, "Varsayım", null, "Doğrulanmadı."),
        PriceEntry("MAYA", "İnstant maya (Pakmaya 9'lu 90 g)", 827.78, "KG", null,
            "cimri fiyat listesi: 9'lu paket 74,50 TL", DEC7, "Ürün sayfasında doğrulanamadı."),
        PriceEntry("YUMURTA", "Yumurta (kabuksuz ≈50 g)", 6.0, "ADET", 50.0,
            "Araştırma raporu varsayımı", null, "Doğrulanmadı – kendi fişinle güncelle."),
        PriceEntry("YUMURTA_SARISI", "Yumurta sarısı (1 yumurtadan ≈18 g)", 6.0, "ADET", 18.0,
            "Araştırma raporu varsayımı (sarı için tam yumurta alınır)", null, "Beyaz başka işte kullanılmazsa fire sayılır."),
        PriceEntry("SU", "Su", 0.0, "KG", null, "Şebeke suyu – ihmal edilebilir", null, "")
    )

    // ------------------------------------------------------------------------------ Ortak adim metinleri
    private const val NO_MIXER = "Mikser yoksa: elle 'slap & fold' ile 15–25 dk yoğurman gerekir; tereyağını gluten gelişince azar azar ekle. Pencere testi yine şart."
    private const val PROOF_OVEN_WARN = "Mayalandırmayı fırının içinde yapıyorsan, ön ısıtmaya başlamadan önce ekmekleri fırından çıkar!"

    private fun weighStep(extra: String) = SeedStep(
        1, "Tüm malzemeleri tart",
        body = "Ekranın üstündeki listeden her malzemeyi tartıp tek tek işaretle. $extra Maya ve tuzu ayrı kaplara koy.",
        params = "Terazi: 1 g · Maya ve tuz için 0,01 g hassas terazi",
        check = "Listedeki bütün satırlar işaretli",
        warning = "Mayayı tuzla doğrudan temas ettirme.",
        expected = "Her malzeme ayrı, etiketli kapta hazır.",
        measure = "flourBrandUsed,flourProteinUsed,ambientTemp"
    )

    private fun equipStep(pieces: String) = SeedStep(
        1, "Ekipmanı hazırla",
        body = "Prob termometre, hamur kazıyıcı, hafif yağlanmış ölçekli fermantasyon kabı, yağlı kağıt serili tepsiler ($pieces adet ekmek için 2 tepsi), tel ızgara ve fırça.",
        check = "Termometre buzlu suda 0 °C'yi gösteriyor (kalibrasyon)",
        expected = "Ekipman tezgâhta, termometre çalışıyor."
    )

    private fun shapeSteps(benchMin: Int, benchMax: Int, coldNote: String) = listOf(
        SeedStep(
            5, "Böl ve tart",
            body = "Hamurun tamamını tart (hesaplanan toplam ≈ {dough} g). {piece} g ± 1 g parçalara böl: {pieces} adet çıkar. Kalan ≈ {remnant} g; kase/tezgâh kaybı olursa son parça birkaç gram eksik kalabilir.$coldNote",
            params = "Parça: {piece} g ± 1 g",
            check = "Her parça tartıldı, tolerans içinde",
            expected = "{pieces} eşit parça.",
            measure = "pieceG"
        ),
        SeedStep(
            5, "Ön yuvarlama ve dinlendirme",
            body = "Parçaları gevşek top yap, üstünü örtüp dinlendir.",
            check = "Hamur gevşedi, bastırınca yırtılmıyor",
            tMin = benchMin, tMax = benchMax, tLabel = "Dinlenme"
        ),
        SeedStep(
            5, "Son yuvarlama ve bastırma",
            body = "Her topu sıkı yüzey gerilimiyle yuvarla, dikişi alta al. Avuçla 8–8,5 cm çapa bastır. Tepside aralarında en az 4–5 cm boşluk bırak.",
            params = "Hedef çap 8–8,5 cm · pişmiş yükseklik/çap ≈ 0,40–0,45",
            check = "Pürüzsüz, kabarcıksız yüzey; dikiş altta",
            expected = "Eşit çaplı, düzgün diskler.",
            measure = "roundMethod,trayLayout"
        )
    )

    private fun coolSteps(postButter: Boolean, butterName: String) = buildList {
        if (postButter) add(
            SeedStep(
                7, "Pişince tereyağı sür",
                body = "Fırından çıkar çıkmaz {g:$butterName} g eritilmiş tereyağını ekmeklere paylaştırarak sür (adet başına ≈ 2–3 g).",
                check = "Yüzey ince ve eşit yağlı, akıntı yok",
                expected = "Saten parlaklık, tereyağı kokusu."
            )
        )
        add(
            SeedStep(
                8, "Tel ızgarada soğut",
                body = "Ekmekleri hemen tepsiden alıp tel ızgaraya koy, cereyansız yerde soğut.",
                params = "Hedef iç sıcaklık 32–35 °C",
                check = "İç sıcaklık 32–35 °C",
                warning = "Sıcak paketleme yoğuşma ve ıslak kabuk yapar; tamamen soğumuş paketleme ise nem kaybettirir.",
                tMin = 30, tMax = 45, tLabel = "Soğuma", durKey = "coolMin"
            )
        )
        add(
            SeedStep(
                8, "Ölç, paketle, 0/24/48 saat testine ayır",
                body = "Pişmiş ekmeklerden birini tart, çapını ve yüksekliğini ölç. 3 adeti 0/24/48 saat testi için aynı tip poşete koy. Saklama: oda sıcaklığı 18–24 °C.",
                params = "Poşet: gıdaya uygun PE, ağzı sıkı kapalı",
                check = "Test ekmekleri etiketli (0 s / 24 s / 48 s)",
                warning = "Buzdolabına koyma: nişasta bayatlaması 0–5 °C'de en hızlıdır. 48 saatten uzun saklanacaksa soğuduktan hemen sonra dondur.",
                expected = "Ölçümler kaydedildi.",
                measure = "bakedWeight,diameterCm,heightCm,packaging,storage"
            )
        )
        add(
            SeedStep(
                8, "Kesme",
                body = "Kesmeyi ekmek tamamen soğuduktan sonra yap. Restorana gidecekse %90 kesip 'menteşe' bırakmak kurumayı azaltır. Kesik yüzü tavada tereyağıyla 30–60 sn mühürleyip tost testini yap.",
                check = "Kesitte ufalanma az, iç doku düzenli",
                expected = "Kesit fotoğrafı çekildi (cetvelli)."
            )
        )
    }

    // ------------------------------------------------------------------------------ AKALI
    val akali = SeedRecipe(
        code = "R-AK", prefix = "AK",
        name = "AKALI – deneysel (500 g un)",
        description = "Akali'ye yaklaşmayı hedefleyen yumurtasız, sütlü, tereyağlı 'açma tipi' burger ekmeği. Tangzhong + poolish destekli. TEST EDİLMEMİŞ deneysel reçete.",
        goal = "Pofidik, ağızda dağılan, hafif tatlı, buram buram tereyağı kokan, açık renkli ve yumurtasız ekmek; ertesi gün de yumuşak.",
        pieceG = 90.0,
        flourType = "Kruvasan/viennoiserie unu (hedef: protein %12,5–13,5, W 300–340, düşme sayısı 280–350 sn)",
        mixMethod = "Spiral/planet mikser: 1. hız 4 dk, tuz, 2. hız 4–6 dk; tereyağı 3–4 parçada; tam pencere. Hamur 24–26 °C.",
        fermentMethod = "Poolish %10 (önceki akşam, 1 sa oda + 12–16 sa 4 °C). Tangzhong %5 (1:5 süt). İlk fermantasyon 26 °C 45–60 dk, 30. dk katlama. Son mayalanma 28–30 °C, %75–80 nem, 70–100 dk.",
        bakeMethod = "Yumurta sürme yok. Fanlı 175–180 °C 12–14 dk (alt-üst 190–200 °C 13–15 dk). İç 92–94 °C. Çıkınca eritilmiş tereyağı.",
        profile = RecipeProfile(
            versionId = 0,
            purpose = "Akali ekmeğinin karakterine yaklaşmak: yorumlarda 'pofidik, tatlı, açma gibi ama yanık ve yumurtalı değil', 'ağızda dağılan', 'tereyağı buram buram' diye tarif edilen ekmek.",
            targetTexture = "Pamuksu, ince-orta düzenli gözenek; çok kısa ısırık; açık altın, mat-saten kabuk; belirgin tereyağı ve süt aroması; orta tatlılık; yumurta aroması yok.",
            techniques = "Tangzhong (unun %5'i, 1:5 süt, 65–70 °C) · Poolish (unun %10'u, %100 hidrasyon, soğuk bekleme) · Yüksek tereyağı (%18) · Süt tozu %3 · Pişirme sonrası tereyağı sürme",
            advantages = "Yumurtasız olduğu için 'yumurtalı' algı yok; tangzhong + poolish ertesi gün yumuşaklığını iki ayrı mekanizmayla destekler; tahmini etkin hidrasyon ≈ %63.",
            risks = "Yüksek yağ + yumurtasızlık: kesimde ufalanma ve zayıf sos taşıma (Akali'nin alt ekmeğinin ıslanıp dağıldığı yorumları var). Tangzhong fazla gelirse hamurumsu iç. Poolish uzun kalırsa ekşi tat.",
            evidence = "Akali'nin gerçek reçetesi kamuya açık değil. 'Yumurtasız' bilgisi tek bir blog yazarının personelden aktardığı beyana (n11 blog) dayanır; 'ekşi mayalı' ifadesi basın metinlerinde geçer. Bu reçete bir hipotezdir (AK-H1/H2) ve test edilmemiştir.",
            experimental = true
        ),
        ings = listOf(
            SeedIng("Un (tangzhong)", Cat.FLOUR, "Tangzhong", 25.0, priceKey = "UN_KRUVASAN"),
            SeedIng("Süt (tangzhong)", Cat.MILK, "Tangzhong", 125.0, priceKey = "SUT"),
            SeedIng("Un (poolish)", Cat.FLOUR, "Poolish", 50.0, priceKey = "UN_KRUVASAN"),
            SeedIng("Su (poolish)", Cat.WATER, "Poolish", 50.0, priceKey = "SU"),
            SeedIng("Maya (poolish)", Cat.YEAST, "Poolish", 0.25, priceKey = "MAYA"),
            SeedIng("Un (ana hamur)", Cat.FLOUR, "Ana hamur", 425.0, priceKey = "UN_KRUVASAN"),
            SeedIng("Süt (ana hamur)", Cat.MILK, "Ana hamur", 165.0, priceKey = "SUT"),
            SeedIng("Yağsız süt tozu", Cat.OTHER, "Ana hamur", 15.0, water = 4.0, priceKey = "SUT_TOZU"),
            SeedIng("Şeker", Cat.SUGAR, "Ana hamur", 50.0, priceKey = "SEKER"),
            SeedIng("Tuz", Cat.SALT, "Ana hamur", 9.0, priceKey = "TUZ"),
            SeedIng("Maya (ana hamur)", Cat.YEAST, "Ana hamur", 5.5, priceKey = "MAYA"),
            SeedIng("Tereyağı", Cat.BUTTER, "Ana hamur", 90.0, priceKey = "TEREYAGI"),
            SeedIng("Tereyağı (pişirme sonrası sürme)", Cat.BUTTER, "Yüzey (formül dışı)", 25.0, inFormula = false, priceKey = "TEREYAGI")
        ),
        steps = buildList {
            add(weighStep("Poolish ve tangzhong malzemelerini ayrı kaplara ayır."))
            add(equipStep("{pieces}"))
            add(SeedStep(
                2, "Poolish'i kur (önceki akşam)",
                body = "Poolish, unun bir kısmının önceden su ve çok az mayayla mayalandırıldığı sulu ön hamurdur; ekmeğe aroma, esneklik ve daha geç bayatlama kazandırır. {g:Su (poolish)} g suyu (≈20 °C) bir kaba al. {g:Maya (poolish)} g mayayı ekle: 0,01 g terazin yoksa 1 g mayayı 19 g suda çöz, bu karışımdan 5 g al (≈0,25 g maya) ve üzerine 45 g su ekle. Sonra {g:Un (poolish)} g unu ekleyip kuru un kalmayana kadar karıştır.",
                params = "%100 hidrasyon · Su ≈20 °C",
                check = "Topaksız, koyu krema kıvamı; kap kapalı",
                expected = "Oda sıcaklığında bekleme başladı.",
                tMin = 60, tMax = 60, tLabel = "Oda sıcaklığında", day = -1
            ))
            add(SeedStep(
                2, "Poolish'i buzdolabına al",
                body = "Kabı kapalı olarak 4 °C'de beklet. Üretim günü kullan.",
                params = "4 °C",
                check = "Yüzey kabarcıklı, hafif kubbeli; keskin asit kokusu yok",
                warning = "16 saati çok geçerse ekşilik artar; Akali profili için asit algısı istemiyoruz.",
                tMin = 720, tMax = 960, tLabel = "Soğuk bekleme", durKey = "poolishMin", day = -1
            ))
            add(SeedStep(
                2, "Tangzhong'u pişir",
                body = "Tangzhong, unun bir kısmının sütle önceden pişirilip jel yapılmasıdır; bu jel hamura daha çok su bağlar, ekmeği pamuk gibi yapar ve ertesi gün yumuşak tutar. Küçük bir tencerede {g:Un (tangzhong)} g unu {g:Süt (tangzhong)} g sütle topaksız çırp. Kısık ateşte sürekli karıştırarak 65–70 °C'ye getir. Termometre yoksa: çırpının bıraktığı iz kaybolmuyorsa (muhallebi kıvamı) ocaktan al.",
                params = "Oran 1:5 · Hedef 65–70 °C",
                check = "Parlak, topaksız jel; kaşıktan şerit gibi akar",
                warning = "Kaynatma: 80 °C üstünde jel sertleşir ve topaklanır.",
                expected = "Muhallebi kıvamında jel.",
                day = -1
            ))
            add(SeedStep(
                2, "Tangzhong'u soğut",
                body = "Streç filmi jelin yüzeyine temas edecek şekilde ört. ≤25 °C'ye soğut; aynı gün kullanmayacaksan 4 °C'de en fazla 24 saat sakla.",
                check = "Jel 25 °C veya altında",
                tMin = 30, tMax = 60, tLabel = "Soğuma", day = -1
            ))
            add(SeedStep(
                3, "Kuru karışım",
                body = "Kazana {g:Un (ana hamur)} g un, {g:Yağsız süt tozu} g süt tozu, {g:Şeker} g şeker ve {g:Maya (ana hamur)} g mayayı al, elle karıştır.",
                check = "Kuru malzemeler homojen",
                expected = "Tuz ve tereyağı henüz eklenmedi."
            ))
            add(SeedStep(
                3, "Sıvıları ekle – 1. hız",
                body = "Poolish'in tamamını, tangzhong'un tamamını ve {g:Süt (ana hamur)} g soğuk sütü (4–8 °C) ekle. 1. hızda karıştır.",
                params = "Süt 4–8 °C · 1. hız",
                check = "Kuru un kalmadı",
                warning = NO_MIXER,
                tMin = 4, tMax = 4, tLabel = "1. hız", durKey = "kneadMin"
            ))
            add(SeedStep(
                3, "Tuz – 2. hız",
                body = "{g:Tuz} g tuzu ekle ve 2. hızda yoğur.",
                params = "2. hız",
                check = "Kısmi pencere: ince zar oluşuyor ama kolay yırtılıyor",
                tMin = 4, tMax = 6, tLabel = "2. hız", durKey = "kneadMin"
            ))
            add(SeedStep(
                3, "Tereyağını ekle",
                body = "{g:Tereyağı} g tereyağını (14–16 °C: bükülür ama yağlanmaz) 3–4 parçada 1. hızda ekle. Her parça hamura girdikten sonra 2. hızda çalıştır. Zamanlayıcıyı her parça için yeniden başlatabilirsin.",
                params = "Tereyağı 14–16 °C · parça başına 2. hızda 2–4 dk",
                check = "Hamur kazandan temiz ayrılıyor, parlak",
                warning = "Hamur 27 °C'yi geçerse tereyağı yağlanır; kazanı 10 dk buzdolabına al.",
                tMin = 2, tMax = 4, tLabel = "Parça sonrası 2. hız", durKey = "kneadMin"
            ))
            add(SeedStep(
                3, "Pencere testi ve hamur sıcaklığı",
                body = "Ceviz büyüklüğünde hamuru ger: ince, yırtılmayan, ışık geçiren bir zar oluşmalı. Olmuyorsa 1–2 dk daha yoğur. Sonra hamurun ortasından sıcaklık ölç ve kaydet.",
                params = "Hedef hamur sıcaklığı 24–26 °C",
                check = "Tam pencere + 24–26 °C",
                warning = "27 °C üstü: hamuru 15–20 dk 4 °C'ye al; sonraki partide sütü 2–3 °C daha soğuk kullan (Hesaplayıcılar > Su sıcaklığı).",
                expected = "Yumuşak, ele az yapışan, parlak hamur.",
                measure = "doughTemp,butterStage"
            ))
            add(SeedStep(
                4, "Kaba al – ilk bekleme",
                body = "Hamuru toparlayıp hafif yağlı ölçekli kaba al, üstünü kapat. Başlangıç seviyesini işaretle.",
                params = "Ortam ≈26 °C",
                check = "Kap kapalı, seviye işaretli",
                tMin = 30, tMax = 30, tLabel = "Katlamaya kadar", durKey = "bulkMin"
            ))
            add(SeedStep(
                4, "Katla ve beklet",
                body = "Islak elle hamuru dört kenarından ortaya katla, ters çevir ve beklemeye devam et.",
                check = "Hacim %50–70 artmış (iki katı DEĞİL)",
                warning = "Bu hamurda ilk fermantasyon kısa tutulur; asıl kabarma son mayalanmada.",
                expected = "Hafif kabarmış, yumuşak hamur.",
                tMin = 15, tMax = 30, tLabel = "Katlama sonrası", durKey = "bulkMin", measure = "bulkRisePct"
            ))
            add(SeedStep(
                4, "Soğutma (isteğe bağlı)",
                body = "Tereyağlı hamuru şekillendirmek zorsa 4 °C'de dinlendir; hamur 14–18 °C'ye iner.",
                check = "Hamur ele yapışmıyor",
                tMin = 30, tMax = 60, tLabel = "4 °C", optional = true
            ))
            addAll(shapeSteps(10, 15, ""))
            add(SeedStep(
                6, "Son mayalandırma",
                body = "Tepsileri 28–30 °C ve %75–80 nemde mayalandır (kapalı fırın + içinde sıcak su dolu kap + ampul). Üstünü kurutmadan ört.",
                params = "28–30 °C · %75–80 nem",
                check = "Hacim 2,5–3 kat; parmak izi yavaşça geri doluyor",
                warning = "30 °C üstünde tereyağı hamurdan sızar. $PROOF_OVEN_WARN",
                expected = "Hafif sallanan, dolgun bezeler.",
                tMin = 70, tMax = 100, tLabel = "Son mayalanma", durKey = "proofMin", measure = "proofTemp,proofNote"
            ))
            add(SeedStep(
                7, "Fırını ısıt",
                body = "Fırını önceden ısıt; fırın termometresiyle gerçek sıcaklığı kontrol et. Bu adım son mayalanmanın son 20–25 dakikasıyla aynı anda yürür.",
                params = "Fanlı 175–180 °C · Fansız (alt-üst) 190–200 °C",
                check = "Fırın termometresi hedefi gösteriyor",
                tMin = 20, tMax = 25, tLabel = "Ön ısıtma", parallel = true, measure = "ovenType,ovenSetC,ovenMeasC"
            ))
            add(SeedStep(
                7, "Yüzey (yumurtasız)",
                body = "Yumurta SÜRME. İlk denemede fırça ile çok ince süt (süt:su 1:1) sür: yumurta görüntüsü vermeden daha eşit açık altın renk verir ve yüzeyi nemli tutar. 'Hiçbir şey sürmemek' sonraki denemede ayrı bir değişken olarak test edilebilir. Bir ekmeği pişirmeden önce tart.",
                check = "Yüzey ıslak değil, ince film",
                warning = "Yüzeyin kuruyup çatlaması genelde sürmekten değil, mayalanmada açıkta kalmaktan olur: son mayalanma örtülü ve nemli olmalı.",
                expected = "Mat-saten, açık renkli yüzey için hazır.",
                measure = "weightBefore"
            ))
            add(SeedStep(
                7, "Pişir",
                body = "Orta rafta pişir; yarı sürede tepsinin yönünü çevir. Renk açık altın olmalı.",
                params = "Fanlı 175–180 °C 12–14 dk · Alt-üst 190–200 °C 13–15 dk",
                check = "Açık altın renk (renk kartı 1–5 ölçeğinde 2), alt yüzey yanık değil",
                expected = "Hedef görünüm (tahmin): açık altın, mat-saten yüzey; parlaklık pişince sürülen tereyağından gelir. Kaynak: 'yanık ve yumurtalı değil', 'çok fazla pişmemesine karşın çiğ değil'.",
                warning = "Alt-üst fırında asıl risk ALT yüzey: ilk denemede 190 °C ile başla, tepsiyi orta rafa koy, altına boş ikinci tepsi koy. Renk hedefe ulaştı ama iç 92 °C değilse üstüne gevşek folyo ört; sonraki partide fırını 10 °C düşür, süreyi uzat.",
                tMin = 12, tMax = 14, tLabel = "Pişirme", durKey = "bakeMin"
            ))
            add(SeedStep(
                7, "İç sıcaklığı ölç",
                body = "Prob termometreyi bir ekmeğin yan tarafından ortasına sok. Aynı ekmeği fırından çıkınca tart.",
                params = "Hedef 92–94 °C",
                check = "92–94 °C",
                warning = "90 °C altı hamurumsu iç ve çökme; 96 °C üstü gereksiz kuruma.",
                measure = "internalTemp,weightAfter"
            ))
            addAll(coolSteps(true, "Tereyağı (pişirme sonrası sürme)"))
        }
    )

    // ------------------------------------------------------------------------------ ZULA
    val zula = SeedRecipe(
        code = "R-ZL", prefix = "ZL",
        name = "ZULA – deneysel (500 g un)",
        description = "Zula'ya yaklaşmayı hedefleyen tereyağlı 'yarı-brioche'. Yumurta + sarı, %13 şeker, %20 tereyağı, soğuk fermantasyon. TEST EDİLMEMİŞ deneysel reçete.",
        goal = "Hafif, havadar ama kısa ısırık ('poğaça gibi'), belirgin tatlılık, tereyağı kokusu, parlak altın-kahve cilalı yüzey.",
        pieceG = 90.0,
        flourType = "Kruvasan/viennoiserie unu (W 300–340) – %20 tereyağı ve soğuk fermantasyonu taşımalı",
        mixMethod = "1. hız 4 dk, tuz, 2. hız 6–8 dk; tereyağı 3–4 parçada; güçlü gelişim. Hamur 23–25 °C.",
        fermentMethod = "30 dk oda + 4 °C 12–16 saat. Son mayalanma 28 °C, %75–80 nem, 120–150 dk (soğuk hamur).",
        bakeMethod = "Sarı + süt cilası 2 kat (şekillendirme sonrası ve fırın öncesi). Fanlı 170–175 °C 11–13 dk (alt-üst 180–190 °C 12–14 dk). İç 92–94 °C.",
        profile = RecipeProfile(
            versionId = 0,
            purpose = "Zula ekmeğinin karakterine yaklaşmak: 'tereyağlı yarı brioche', 'poğaça gibi kıvam', 'çok şekerli', 'tereyağı kokan yumuşacık ekmek', Londra'da 'airy brioche bun'.",
            targetTexture = "Hafif ve havadar ama kısa ısırık; parlak altın-kahve kabuk; belirgin tatlılık; tereyağı kokusu; kesik yüzü tostlanınca çıtır.",
            techniques = "Tam yumurta %20 + sarı %4 · Şeker %13 · Tereyağı %20 · Soğuk fermantasyon 12–16 saat · Çift kat yumurta cilası",
            advantages = "Klasik brioche iş akışı; soğuk hamur şekillendirmeyi kolaylaştırır ve sabah erken teslimata uygun iş akışı sağlar. Sarı, 'poğaça gibi' kısa ısırığı destekler.",
            risks = "Tahmini etkin hidrasyon ≈ %51,6 (klasik brioche aralığı): Zula için bile 'a bit dry' eleştirisi var; ertesi gün kuruma riski en yüksek reçete. Bu yüzden ZL-002'de sıvı +%3 test edilecek. Yüksek şeker hızlı renk alır.",
            evidence = "Zula'nın reçetesi kamuya açık değil. 'Tereyağlı (yarı) brioche' ve günlük kendi üretim bilgisi basın/PR kaynaklarından; yumurta oranı brioche adlandırmasından çıkarım (ZL-H1). Test edilmemiştir.",
            experimental = true
        ),
        ings = listOf(
            SeedIng("Un", Cat.FLOUR, "Ana hamur", 500.0, priceKey = "UN_KRUVASAN"),
            SeedIng("Tam yumurta (kabuksuz)", Cat.EGG, "Ana hamur", 100.0, priceKey = "YUMURTA"),
            SeedIng("Yumurta sarısı", Cat.EGG, "Ana hamur", 20.0, water = 50.0, priceKey = "YUMURTA_SARISI"),
            SeedIng("Süt", Cat.MILK, "Ana hamur", 180.0, priceKey = "SUT"),
            SeedIng("Şeker", Cat.SUGAR, "Ana hamur", 65.0, priceKey = "SEKER"),
            SeedIng("Tereyağı", Cat.BUTTER, "Ana hamur", 100.0, priceKey = "TEREYAGI"),
            SeedIng("Yağsız süt tozu", Cat.OTHER, "Ana hamur", 15.0, water = 4.0, priceKey = "SUT_TOZU"),
            SeedIng("Tuz", Cat.SALT, "Ana hamur", 9.0, priceKey = "TUZ"),
            SeedIng("Maya", Cat.YEAST, "Ana hamur", 7.0, priceKey = "MAYA"),
            SeedIng("Yumurta sarısı (cila)", Cat.EGG, "Yüzey (formül dışı)", 18.0, water = 50.0, inFormula = false, priceKey = "YUMURTA_SARISI"),
            SeedIng("Süt (cila)", Cat.MILK, "Yüzey (formül dışı)", 15.0, inFormula = false, priceKey = "SUT")
        ),
        steps = buildList {
            add(weighStep("Yumurtayı kabuksuz tart: {g:Tam yumurta (kabuksuz)} g ≈ 2 orta yumurta; {g:Yumurta sarısı} g ≈ 1 sarı."))
            add(equipStep("{pieces}"))
            add(SeedStep(
                2, "Malzeme sıcaklıklarını ayarla",
                body = "Yumurta ve süt buzdolabından soğuk (4–8 °C) kullanılacak. Tereyağını 14–16 °C'ye getir: bükülür ama yağlanmaz.",
                params = "Yumurta/süt 4–8 °C · Tereyağı 14–16 °C",
                check = "Tereyağı bükülüyor, parmakta yağ bırakmıyor",
                warning = "Bu reçetede ön hamur ve tangzhong YOK; fermantasyon soğukta yapılır.",
                day = -1
            ))
            add(SeedStep(
                3, "Kuru karışım",
                body = "Kazana {g:Un} g un, {g:Yağsız süt tozu} g süt tozu, {g:Şeker} g şeker ve {g:Maya} g mayayı al, karıştır.",
                check = "Homojen kuru karışım", day = -1
            ))
            add(SeedStep(
                3, "Yumurta ve süt – 1. hız",
                body = "{g:Tam yumurta (kabuksuz)} g yumurta, {g:Yumurta sarısı} g sarı ve {g:Süt} g soğuk sütü ekle. 1. hızda karıştır.",
                params = "1. hız",
                check = "Kuru un kalmadı",
                warning = NO_MIXER,
                tMin = 4, tMax = 4, tLabel = "1. hız", durKey = "kneadMin", day = -1
            ))
            add(SeedStep(
                3, "Tuz – 2. hız",
                body = "{g:Tuz} g tuzu ekle; 2. hızda güçlü gelişime kadar yoğur.",
                params = "2. hız",
                check = "Kısmi-iyi pencere",
                tMin = 6, tMax = 8, tLabel = "2. hız", durKey = "kneadMin", day = -1
            ))
            add(SeedStep(
                3, "Tereyağını ekle",
                body = "{g:Tereyağı} g tereyağını 3–4 parçada 1. hızda ekle; her parçadan sonra 2. hızda çalıştır (zamanlayıcıyı her parça için yeniden başlat).",
                params = "Parça başına 2. hızda 2–4 dk",
                check = "Parlak, kazandan ayrılan hamur",
                warning = "Hamur 26 °C'yi geçerse 10 dk buzdolabına al.",
                tMin = 2, tMax = 4, tLabel = "Parça sonrası 2. hız", durKey = "kneadMin", day = -1
            ))
            add(SeedStep(
                3, "Pencere testi ve hamur sıcaklığı",
                body = "İnce, yırtılmayan pencere oluşmalı. Hamurun ortasından sıcaklık ölç ve kaydet.",
                params = "Hedef 23–25 °C",
                check = "Tam pencere + 23–25 °C",
                warning = "Soğuk fermantasyon yapılacağı için hamuru ılık bırakma.",
                measure = "doughTemp,butterStage", day = -1
            ))
            add(SeedStep(
                4, "Oda sıcaklığında başlat",
                body = "Hamuru yağlı kaba al, kapat ve oda sıcaklığında beklet.",
                check = "Kap kapalı",
                tMin = 30, tMax = 30, tLabel = "Oda sıcaklığı", durKey = "bulkMin", day = -1
            ))
            add(SeedStep(
                4, "Soğuk fermantasyon (gece)",
                body = "Kabı 4 °C buzdolabına al. Sabah doğrudan bölmeye geç.",
                params = "4 °C",
                check = "Hamur sertleşmiş, hafif kabarmış",
                warning = "16 saati geçme; asidite ve tatlı-ekşi profil artar.",
                tMin = 720, tMax = 960, tLabel = "4 °C", durKey = "bulkMin", day = -1, measure = "bulkRisePct"
            ))
            addAll(shapeSteps(15, 20, " Hamur soğukken böl; ön yuvarlamadan sonra daha uzun dinlenir."))
            add(SeedStep(
                5, "1. kat cila",
                body = "{g:Yumurta sarısı (cila)} g sarıyı {g:Süt (cila)} g süt ve bir tutam tuzla çırp. Şekillendirilmiş ekmeklere ilk katı ince sür. Kalanını kapalı olarak sakla.",
                check = "İnce, akmayan kat",
                expected = "Parlak altın-kahve yüzey için 1. kat."
            ))
            add(SeedStep(
                6, "Son mayalandırma (soğuk hamur)",
                body = "28 °C, %75–80 nemde mayalandır. Soğuk hamur olduğu için uzun sürer.",
                params = "28 °C · %75–80 nem",
                check = "Hacim 2,5–3 kat; parmak izi yavaş doluyor",
                warning = "30 °C üstünde tereyağı sızar. $PROOF_OVEN_WARN",
                tMin = 120, tMax = 150, tLabel = "Son mayalanma", durKey = "proofMin", measure = "proofTemp,proofNote"
            ))
            add(SeedStep(
                7, "Fırını ısıt",
                body = "Fırını önceden ısıt; fırın termometresiyle kontrol et. Son mayalanmanın son 20–25 dakikasıyla aynı anda yürür.",
                params = "Fanlı 170–175 °C · Fansız (alt-üst) 180–190 °C",
                check = "Fırın termometresi hedefi gösteriyor",
                tMin = 20, tMax = 25, tLabel = "Ön ısıtma", parallel = true, measure = "ovenType,ovenSetC,ovenMeasC"
            ))
            add(SeedStep(
                7, "2. kat cila",
                body = "Fırına vermeden hemen önce kalan cilayla ikinci katı sür. Bir ekmeği pişirmeden önce tart.",
                check = "Eşit, akıntısız kat",
                measure = "weightBefore"
            ))
            add(SeedStep(
                7, "Pişir",
                body = "Orta rafta pişir; yarı sürede tepsiyi çevir.",
                params = "Fanlı 170–175 °C 11–13 dk · Alt-üst 180–190 °C 12–14 dk",
                check = "Parlak altın-kahve renk (renk kartında 4)",
                expected = "Hedef görünüm (tahmin): çift kat cilayla parlak altın-kahve yüzey; Zula 'brioche' olarak tanıtılıyor.",
                warning = "Şeker %13: renk hızlı gelir; gerekirse sıcaklığı düşür.",
                tMin = 11, tMax = 13, tLabel = "Pişirme", durKey = "bakeMin"
            ))
            add(SeedStep(
                7, "İç sıcaklığı ölç",
                body = "Prob termometreyle ortadan ölç; aynı ekmeği çıkınca tart.",
                params = "Hedef 92–94 °C",
                check = "92–94 °C",
                measure = "internalTemp,weightAfter"
            ))
            addAll(coolSteps(false, ""))
        }
    )

    // ------------------------------------------------------------------------------ SIGNATURE
    val signature = SeedRecipe(
        code = "R-MX", prefix = "MX",
        name = "BRIOCHELAB SIGNATURE – deneysel (500 g un)",
        description = "Akali'nin yumuşak, kısa ısırığı ile Zula'nın tereyağlı brioche karakterini birleştiren hibrit. Tangzhong + poolish, az yumurta + sarı, %16 tereyağı. TEST EDİLMEMİŞ deneysel reçete.",
        goal = "Ertesi gün de yumuşak, pamuksu-lifli iç, tereyağı aroması, kesince dağılmayan ve sosu taşıyan ticari burger ekmeği.",
        pieceG = 100.0,
        flourType = "Kruvasan/viennoiserie unu (hedef: protein %12,5–13,5, W 300–340, düşme sayısı 280–350 sn)",
        mixMethod = "1. hız 4 dk, tuz, 2. hız 4–6 dk; tereyağı 3–4 parçada; tam pencere. Hamur 24–26 °C.",
        fermentMethod = "Poolish %10 (önceki akşam), tangzhong %5 (1:5). İlk fermantasyon 26 °C 45–60 dk. Son mayalanma 28–30 °C, %75–80 nem, 70–100 dk.",
        bakeMethod = "İnceltilmiş sarı-süt cilası tek kat. Fanlı 175–180 °C 12–13 dk (alt-üst 185–200 °C 13–14 dk). İç 92–94 °C.",
        profile = RecipeProfile(
            versionId = 0,
            purpose = "İki ürünün güçlü yanlarını birleştirmek ve ticari modelin en kritik şartı olan ertesi gün yumuşaklığını iki mekanizmayla (tangzhong + poolish) desteklemek.",
            targetTexture = "Pamuksu ama lifli, elastik iç; kesince dağılmayan yapı; orta parlak altın kabuk; belirgin tereyağı, yumurta algısı düşük; orta tatlılık.",
            techniques = "Tangzhong %5 (1:5 süt) · Poolish %10 · Tam yumurta %8 + sarı %6 · Şeker %11 · Tereyağı %16 · Süt tozu %3 · İnceltilmiş sarı-süt cilası",
            advantages = "Tahmini etkin hidrasyon ≈ %62,6; sarı (lesitin) kısa ısırık ve renk verir; %16 tereyağı ZL'ye göre daha düşük maliyetli ama aromatik. Araştırmanın 'en güçlü başlangıç' önerisi.",
            risks = "İki ön hazırlık (poolish + tangzhong) iş akışını uzatır. Tangzhong fazla gelirse hamurumsu iç; yumurta algısı istenmiyorsa sarıyı azaltmak gerekebilir.",
            evidence = "Özgün hibrit hipotez; Akali ve Zula'nın reçeteleri bilinmiyor. Tangzhong/Yudane'nin yumuşaklık ve bayatlama üzerindeki etkisi hakemli çalışmalarla desteklenir; bu reçetenin kendisi test edilmemiştir.",
            experimental = true
        ),
        ings = listOf(
            SeedIng("Un (tangzhong)", Cat.FLOUR, "Tangzhong", 25.0, priceKey = "UN_KRUVASAN"),
            SeedIng("Süt (tangzhong)", Cat.MILK, "Tangzhong", 125.0, priceKey = "SUT"),
            SeedIng("Un (poolish)", Cat.FLOUR, "Poolish", 50.0, priceKey = "UN_KRUVASAN"),
            SeedIng("Su (poolish)", Cat.WATER, "Poolish", 50.0, priceKey = "SU"),
            SeedIng("Maya (poolish)", Cat.YEAST, "Poolish", 0.25, priceKey = "MAYA"),
            SeedIng("Un (ana hamur)", Cat.FLOUR, "Ana hamur", 425.0, priceKey = "UN_KRUVASAN"),
            SeedIng("Süt (ana hamur)", Cat.MILK, "Ana hamur", 110.0, priceKey = "SUT"),
            SeedIng("Tam yumurta (kabuksuz)", Cat.EGG, "Ana hamur", 40.0, priceKey = "YUMURTA"),
            SeedIng("Yumurta sarısı", Cat.EGG, "Ana hamur", 30.0, water = 50.0, priceKey = "YUMURTA_SARISI"),
            SeedIng("Şeker", Cat.SUGAR, "Ana hamur", 55.0, priceKey = "SEKER"),
            SeedIng("Tereyağı", Cat.BUTTER, "Ana hamur", 80.0, priceKey = "TEREYAGI"),
            SeedIng("Yağsız süt tozu", Cat.OTHER, "Ana hamur", 15.0, water = 4.0, priceKey = "SUT_TOZU"),
            SeedIng("Tuz", Cat.SALT, "Ana hamur", 9.0, priceKey = "TUZ"),
            SeedIng("Maya (ana hamur)", Cat.YEAST, "Ana hamur", 5.5, priceKey = "MAYA"),
            SeedIng("Yumurta sarısı (cila)", Cat.EGG, "Yüzey (formül dışı)", 18.0, water = 50.0, inFormula = false, priceKey = "YUMURTA_SARISI"),
            SeedIng("Süt (cila)", Cat.MILK, "Yüzey (formül dışı)", 30.0, inFormula = false, priceKey = "SUT")
        ),
        steps = buildList {
            add(weighStep("Poolish ve tangzhong malzemelerini ayrı kaplara ayır. Yumurtayı kabuksuz tart: {g:Tam yumurta (kabuksuz)} g ≈ 1 küçük yumurta; {g:Yumurta sarısı} g ≈ 1,5–2 sarı."))
            add(equipStep("{pieces}"))
            add(SeedStep(
                2, "Poolish'i kur (önceki akşam)",
                body = "Poolish, unun bir kısmının önceden su ve çok az mayayla mayalandırıldığı sulu ön hamurdur; ekmeğe aroma, esneklik ve daha geç bayatlama kazandırır. {g:Su (poolish)} g suyu (≈20 °C) bir kaba al. {g:Maya (poolish)} g mayayı ekle: 0,01 g terazin yoksa 1 g mayayı 19 g suda çöz, bu karışımdan 5 g al (≈0,25 g maya) ve üzerine 45 g su ekle. Sonra {g:Un (poolish)} g unu ekleyip karıştır.",
                params = "%100 hidrasyon · Su ≈20 °C",
                check = "Topaksız, koyu krema kıvamı",
                tMin = 60, tMax = 60, tLabel = "Oda sıcaklığında", day = -1
            ))
            add(SeedStep(
                2, "Poolish'i buzdolabına al",
                body = "Kapalı kapta 4 °C'de beklet.",
                params = "4 °C",
                check = "Kabarcıklı, hafif kubbeli; keskin asit kokusu yok",
                tMin = 720, tMax = 960, tLabel = "Soğuk bekleme", durKey = "poolishMin", day = -1
            ))
            add(SeedStep(
                2, "Tangzhong'u pişir",
                body = "Tangzhong, unun bir kısmının sütle önceden pişirilip jel yapılmasıdır; bu jel hamura daha çok su bağlar, ekmeği pamuk gibi yapar ve ertesi gün yumuşak tutar. Küçük bir tencerede {g:Un (tangzhong)} g unu {g:Süt (tangzhong)} g sütle topaksız çırp. Kısık ateşte sürekli karıştırarak 65–70 °C'ye getir. Termometre yoksa: çırpının bıraktığı iz kaybolmuyorsa (muhallebi kıvamı) ocaktan al.",
                params = "Oran 1:5 · Hedef 65–70 °C",
                check = "Parlak, topaksız jel",
                warning = "Kaynatma (80 °C üstü topaklanır).",
                day = -1
            ))
            add(SeedStep(
                2, "Tangzhong'u soğut",
                body = "Streç film yüzeye temas edecek şekilde ört, ≤25 °C'ye soğut (4 °C'de en fazla 24 saat).",
                check = "Jel ≤25 °C",
                tMin = 30, tMax = 60, tLabel = "Soğuma", day = -1
            ))
            add(SeedStep(
                3, "Kuru karışım",
                body = "Kazana {g:Un (ana hamur)} g un, {g:Yağsız süt tozu} g süt tozu, {g:Şeker} g şeker ve {g:Maya (ana hamur)} g mayayı al, karıştır.",
                check = "Homojen kuru karışım"
            ))
            add(SeedStep(
                3, "Sıvılar ve yumurta – 1. hız",
                body = "Poolish'in ve tangzhong'un tamamını, {g:Tam yumurta (kabuksuz)} g yumurtayı, {g:Yumurta sarısı} g sarıyı ve {g:Süt (ana hamur)} g soğuk sütü ekle. 1. hızda karıştır.",
                params = "Süt ve yumurta 4–8 °C · 1. hız",
                check = "Kuru un kalmadı",
                warning = NO_MIXER,
                tMin = 4, tMax = 4, tLabel = "1. hız", durKey = "kneadMin"
            ))
            add(SeedStep(
                3, "Tuz – 2. hız",
                body = "{g:Tuz} g tuzu ekle, 2. hızda yoğur.",
                check = "Kısmi pencere",
                tMin = 4, tMax = 6, tLabel = "2. hız", durKey = "kneadMin"
            ))
            add(SeedStep(
                3, "Tereyağını ekle",
                body = "{g:Tereyağı} g tereyağını (14–16 °C) 3–4 parçada 1. hızda ekle; her parçadan sonra 2. hızda çalıştır.",
                params = "Parça başına 2. hızda 2–4 dk",
                check = "Parlak, kazandan ayrılan hamur",
                warning = "Hamur 27 °C'yi geçerse 10 dk buzdolabına al.",
                tMin = 2, tMax = 4, tLabel = "Parça sonrası 2. hız", durKey = "kneadMin"
            ))
            add(SeedStep(
                3, "Pencere testi ve hamur sıcaklığı",
                body = "İnce, yırtılmayan pencere; sonra hamurun ortasından sıcaklık ölç.",
                params = "Hedef 24–26 °C",
                check = "Tam pencere + 24–26 °C",
                warning = "27 °C üstü: 15–20 dk 4 °C; sonraki partide sütü daha soğuk kullan.",
                measure = "doughTemp,butterStage"
            ))
            add(SeedStep(
                4, "Kaba al – ilk bekleme",
                body = "Hamuru yağlı ölçekli kaba al, kapat, seviyeyi işaretle.",
                params = "Ortam ≈26 °C",
                tMin = 30, tMax = 30, tLabel = "Katlamaya kadar", durKey = "bulkMin"
            ))
            add(SeedStep(
                4, "Katla ve beklet",
                body = "Dört kenardan katla, ters çevir, beklemeye devam et.",
                check = "Hacim %50–70 artmış",
                tMin = 15, tMax = 30, tLabel = "Katlama sonrası", durKey = "bulkMin", measure = "bulkRisePct"
            ))
            add(SeedStep(
                4, "Soğutma (isteğe bağlı)",
                body = "Şekillendirme zorsa 4 °C'de dinlendir (hamur 14–18 °C).",
                tMin = 30, tMax = 60, tLabel = "4 °C", optional = true
            ))
            addAll(shapeSteps(10, 15, ""))
            add(SeedStep(
                6, "Son mayalandırma",
                body = "28–30 °C, %75–80 nemde mayalandır.",
                params = "28–30 °C · %75–80 nem",
                check = "Hacim 2,5–3 kat; parmak izi yavaş doluyor",
                warning = "30 °C üstünde tereyağı sızar. $PROOF_OVEN_WARN",
                tMin = 70, tMax = 100, tLabel = "Son mayalanma", durKey = "proofMin", measure = "proofTemp,proofNote"
            ))
            add(SeedStep(
                7, "Fırını ısıt",
                body = "Fırını önceden ısıt; termometreyle kontrol et. Son mayalanmayla aynı anda yürür.",
                params = "Fanlı 175–180 °C · Fansız (alt-üst) 185–200 °C",
                check = "Fırın hedef sıcaklıkta",
                tMin = 20, tMax = 25, tLabel = "Ön ısıtma", parallel = true, measure = "ovenType,ovenSetC,ovenMeasC"
            ))
            add(SeedStep(
                7, "Cila (tek kat)",
                body = "{g:Yumurta sarısı (cila)} g sarıyı {g:Süt (cila)} g sütle incelt (≈1:2) ve tek kat ince sür. Bir ekmeği pişirmeden önce tart.",
                check = "İnce, akmayan kat",
                expected = "Orta parlaklık, Zula kadar koyu değil.",
                measure = "weightBefore"
            ))
            add(SeedStep(
                7, "Pişir",
                body = "Orta rafta pişir; yarı sürede tepsiyi çevir.",
                params = "Fanlı 175–180 °C 12–13 dk · Alt-üst 185–200 °C 13–14 dk",
                check = "Altın renk (renk kartında 3), alt yüzey yanık değil",
                expected = "Hedef görünüm: orta parlak altın; Zula kadar koyu değil.",
                tMin = 12, tMax = 13, tLabel = "Pişirme", durKey = "bakeMin"
            ))
            add(SeedStep(
                7, "İç sıcaklığı ölç",
                body = "Prob termometreyle ortadan ölç; aynı ekmeği çıkınca tart. İstersen adet başına 1–1,5 g eritilmiş tereyağı sürebilirsin (isteğe bağlı).",
                params = "Hedef 92–94 °C",
                check = "92–94 °C",
                measure = "internalTemp,weightAfter"
            ))
            addAll(coolSteps(false, ""))
        }
    )

    val all: List<SeedRecipe> = listOf(akali, zula, signature)

    /** Bir sonraki denemede degistirilebilecek parametreler (deney planlama icin). */
    val nextParams: List<String> = listOf(
        "Tereyağı oranı", "Yumurta oranı", "Şeker oranı", "Sıvı oranı", "Tangzhong oranı", "Fermantasyon süresi",
        "Hamur sıcaklığı", "Pişirme sıcaklığı", "Un", "Parça gramajı", "Diğer"
    )
}
