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
    val stages: Map<Int, String>,
    val profile: RecipeProfile,
    val ings: List<SeedIng>,
    val steps: List<SeedStep>
)

object Seeds {
    const val PREF_KEY = "arge_seed_v1"

    /** v1.2: sadelestirilmis protokol; mevcut kurulumlara yeni surum olarak eklenir (eski surum ve denemeler korunur). */
    const val PREF_KEY_V2 = "arge_seed_v2"
    const val V2_NOTE = "Sadeleştirilmiş protokol (uygulama 1.2): akşam/sabah ayrımı, adım içinde tartım listesi, fırın ısıtma mayalanmanın içinde, iki tepsi pişirme notu. Gramajlar v1 ile aynı; Akali'ye yüzey için 10 g süt + 10 g su eklendi."

    /** v1.3: AK-003 deneyiminden gelen netlestirmeler. Mevcut kurulumlara yine yeni surum olarak eklenir. */
    const val PREF_KEY_V3 = "arge_seed_v3"
    const val V3_NOTE = "Protokol netleştirmeleri (uygulama 1.3, AK-003 deneyimi): poolish seviyesi ve hazır olma belirtileri, tuz erken girerse ne yapılır, tereyağı ekleme ve toparlanmayan hamur, pencere testi nasıl yapılır, son mayalanma alarmı 55. dakikada + parmak testi (hedef 2–2,5 kat), iç sıcaklık 92 °C altıysa fırına geri. Gramajlar değişmedi."

    /** En guncel hazir protokolun surum notu. */
    const val CURRENT_NOTE = V3_NOTE

    /** v1 adlari: kullanici adini degistirmediyse yeni ada gecilir. */
    val oldNames: Map<String, String> = mapOf(
        "R-AK" to "AKALI – deneysel (500 g un)",
        "R-ZL" to "ZULA – deneysel (500 g un)",
        "R-MX" to "BRIOCHELAB SIGNATURE – deneysel (500 g un)"
    )

    /** Adimda asama adi kayitli degilse kullanilan genel adlar. */
    val stageTitles: Map<Int, String> = mapOf(
        1 to "Hazırlık",
        2 to "Hamur",
        3 to "İlk mayalanma",
        4 to "Şekillendirme",
        5 to "Son mayalanma",
        6 to "Pişirme",
        7 to "Soğutma ve test",
        8 to "Soğutma ve test"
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

    // ------------------------------------------------------------------------------ Asama adlari
    /** Poolish + tangzhong'lu receteler (Akali, Signature). */
    val stagesPreferment: Map<Int, String> = mapOf(
        1 to "Önceki akşam: poolish ve tangzhong",
        2 to "Hamur",
        3 to "İlk mayalanma",
        4 to "Şekillendirme",
        5 to "Son mayalanma",
        6 to "Pişirme",
        7 to "Soğutma ve test"
    )

    /** Hamuru akşamdan yoğrulup gece buzdolabında bekleyen recete (Zula). */
    val stagesCold: Map<Int, String> = mapOf(
        1 to "Önceki akşam: hamur",
        2 to "Gece: soğuk mayalanma",
        3 to "Sabah: şekillendirme",
        4 to "Son mayalanma",
        5 to "Pişirme",
        6 to "Soğutma ve test"
    )

    // ------------------------------------------------------------------------------ Ortak adimlar
    private const val MIXER_NOTE = "Ev tipi mikserde hamur kancasıyla en yüksek hızı kullanma. Motor çok ısınırsa 2–3 dakika dinlendir."

    private fun poolishSteps() = listOf(
        SeedStep(
            1, "Akşam malzemelerini tart",
            body = "{liste:Poolish}{liste:Tangzhong}Bu akşam yalnızca poolish ve tangzhong malzemeleri gerekiyor. Mayayı 0,01 g hassas terazide tart. Ana hamuru yarın tartacaksın.",
            check = "Listedeki beş malzeme tartıldı ve işaretlendi",
            measure = "flourBrandUsed,flourProteinUsed",
            day = -1
        ),
        SeedStep(
            1, "Poolish'i karıştır",
            body = "Poolish; unun küçük bir kısmının su ve çok az mayayla bir gece önceden mayalandırılmasıdır. Ekmeğe aroma ve esneklik verir, bayatlamayı geciktirir. Bir kaba {g:Su (poolish)} g su (≈20 °C) koy, {g:Maya (poolish)} g mayayı içinde erit. {g:Un (poolish)} g unu ekleyip kuru un kalmayana kadar karıştır. Kapağı kapat.",
            params = "Su ≈20 °C · un:su 1:1",
            check = "Topaksız, koyu krema kıvamı; kap kapalı",
            tMin = 60, tMax = 60, tLabel = "Oda sıcaklığında", day = -1
        ),
        SeedStep(
            1, "Tangzhong'u pişir (poolish beklerken)",
            body = "Tangzhong; unun bir kısmını sütle pişirip jel yapmaktır. Jel daha çok su tutar; ekmek daha yumuşak olur ve geç bayatlar. Küçük bir tencerede {g:Un (tangzhong)} g unu {g:Süt (tangzhong)} g soğuk sütle topaksız çırp. Kısık ateşte sürekli karıştır; koyulaşıp muhallebi kıvamına gelince ocaktan al.",
            params = "Un:süt 1:5 · Hedef 65–70 °C",
            check = "Parlak, topaksız jel; çırpının izi kaybolmuyor",
            warning = "Kaynatma. 80 °C'nin üstünde jel sertleşir ve topaklanır.",
            day = -1
        ),
        SeedStep(
            1, "Tangzhong'u soğut",
            body = "Streç filmi jelin yüzeyine değecek şekilde ört; kabuk tutmasın. Oda sıcaklığına inmesini bekle.",
            check = "Jel ılık değil (25 °C veya altı), üstü filmli",
            tMin = 30, tMax = 60, tLabel = "Soğuma", day = -1, parallel = true
        ),
        SeedStep(
            1, "İkisini de buzdolabına koy",
            body = "Poolish'in oda sıcaklığındaki bekleme süresi dolunca poolish'in seviyesini kabın dışına kalemle çiz. Sonra poolish'i ve tangzhong'u kapalı olarak buzdolabına (≈4 °C) koy. Yarın hamura kadar orada kalırlar.",
            params = "≈4 °C",
            check = "Poolish: çizginin belirgin üstüne kabarmış, yüzey baştan sona kabarcıklı, ortası hafif kubbeli; kaşıkla kaldırınca lifli ve havalı; hafif bira/yoğurt kokusu. Tangzhong: ekşi koku ve küf yok, jöle kıvamında (üstte birkaç damla su normal).",
            warning = "Az kabarcık varsa dolapta bekletme: kapalı kapta oda sıcaklığında (24–28 °C) beklet, yarım saatte bir bak; kabarcıklanınca kullan. Ortası çökmüş ve kenarda seviyenin üstünde iz kalmışsa tepe noktasını geçmiştir; yine kullan ama not et. 16 saati çok geçerse ekşilik artar. Tangzhong en fazla 24 saat saklanır.",
            tMin = 720, tMax = 960, tLabel = "Buzdolabında", durKey = "poolishMin", day = -1
        )
    )

    private fun morningPrep(extra: String) = SeedStep(
        2, "Sabah hazırlığı ve tartım",
        body = "{liste:Ana hamur}Poolish'i ve tangzhong'u buzdolabından çıkar. Ana hamur malzemelerini tart ve işaretle. Tereyağını küp küp kes, 14–16 °C'ye gelsin: bükülür ama ele yağ bırakmaz. $extra",
        params = "Hamurun yoğurma sonu hedefi 24–26 °C",
        check = "Ana hamur malzemeleri tartıldı; tereyağı bükülüyor ama yağlanmıyor",
        warning = "Süt sıcaklığı (başlangıç varsayımı): mutfak 22 °C'nin altındaysa sütü oda sıcaklığında, üstündeyse buzdolabı soğuğunda kullan. Poolish ve tangzhong soğuk geldiği için hamur kolay ısınmaz. Yoğurma sonunda ölç; sonraki partide Araçlar > Hesaplayıcılar > Su/süt sıcaklığı ile ayarla.",
        measure = "ambientTemp"
    )

    private fun kneadSteps(stage: Int, liquidsTitle: String, liquidsBody: String, saltMin: Int, saltMax: Int, tempTarget: String, hot: Double, day: Int) = listOf(
        SeedStep(
            stage, "Kuru malzemeleri karıştır",
            body = "Mikser kazanına {g:UN} g un, {g:Yağsız süt tozu} g süt tozu, {g:Şeker} g şeker ve {g:MAYA} g mayayı koy; kaşıkla karıştır. Tuz ve tereyağı sonra girecek.",
            check = "Homojen kuru karışım",
            day = day
        ),
        SeedStep(
            stage, liquidsTitle,
            body = "$liquidsBody Kancayla düşük hızda karıştır.",
            params = "Düşük hız · 4 dk",
            check = "Kuru un kalmadı, hamur toparlandı",
            warning = MIXER_NOTE,
            tMin = 4, tMax = 4, tLabel = "Düşük hız", durKey = "kneadMin", day = day
        ),
        SeedStep(
            stage, "Tuzu ekle, orta hızda yoğur",
            body = "{g:Tuz} g tuzu ekle; orta hıza çık ve yoğur.",
            params = "Orta hız · $saltMin–$saltMax dk",
            check = "Hamur kazandan ayrılmaya başladı; ince zar oluşuyor ama kolay yırtılıyor (bu aşamada tam pencere beklenmez). Zar hiç oluşmuyorsa, kalın ve pütürlüyse 2–3 dakika daha yoğur; en fazla 5 dakika ekle.",
            warning = "Tuz yanlışlıkla kuru malzemeyle girdiyse sorun değil: burada tuz koyma, sadece yoğur. Glüten biraz geç gelişir; süreye değil kontrole bak. Kazanın dibi yoğrulmuyorsa ara ara durdurup kenarları spatulayla sıyır.",
            tMin = saltMin, tMax = saltMax, tLabel = "Orta hız", durKey = "kneadMin", day = day
        ),
        SeedStep(
            stage, "Tereyağını 3–4 seferde ekle",
            body = "{g:Tereyağı} g tereyağını 3–4 seferde ekle. Her seferde zamanlayıcıyı tereyağını koyunca başlat (düşük hızda yedirme süresi dahil): önce düşük hızda tereyağı görünmez olana kadar (yaklaşık 1 dakika), sonra orta hızda hamur yeniden kazandan ayrılana kadar çalıştır. Hamur bir önceki parçayı tamamen yutmadan yenisini ekleme. Süreler toplanıp kaydedilir.",
            params = "Sefer başına 2–4 dk (rehber)",
            check = "Hamur parlak ve kazandan temiz ayrılıyor",
            warning = "Tereyağı girince hamurun bir süre dağılıp duvara sıvanması normaldir. Toparlanmıyorsa mikseri durdur, sıcaklığı ölç: " + com.briochelab.app.calc.Fmt.num(hot, 0) + " °C'nin üstündeyse kazanı 10–15 dakika buzdolabına al; altındaysa duvarları spatulayla sıyırıp devam et. Un ekleme. Kalan tereyağı yumuşadıysa birkaç dakika buzdolabına koy.",
            tMin = 2, tMax = 4, tLabel = "Orta hız (sefer başına)", durKey = "kneadMin", day = day
        ),
        SeedStep(
            stage, "Pencere testi ve hamur sıcaklığı",
            body = "Ceviz büyüklüğünde bir parça al, parmaklarını hafifçe yağla. İki elinle yavaşça, döndürerek her yönden ger; hızlı çekme. Işığa tut: yırtılmadan incelen, parmaklarının gölgesini gösteren bir zar olmalı. Olmuyorsa 1–2 dakika daha yoğur. Sonra termometreyi hamurun ortasına sokup sıcaklığı kaydet. Pencere tamsa yoğurmayı bırak; fazlası yalnızca hamuru ısıtır.",
            params = "Hedef hamur sıcaklığı $tempTarget",
            check = "Tam pencere + $tempTarget",
            warning = "Hedefin üstündeyse hamuru 15–20 dakika buzdolabına al; sonraki partide sütü daha soğuk kullan. Altındaysa ilk mayalanma biraz uzar.",
            expected = "Yumuşak, parlak, ele az yapışan hamur.",
            measure = "doughTemp,butterStage", day = day
        )
    )

    private fun bulkSteps() = listOf(
        SeedStep(
            3, "Kaba al",
            body = "Hamuru toparla, hafif yağlanmış kaba koy, kapağını kapat. Hamurun seviyesini kabın dışına kalemle işaretle.",
            params = "Ortam 24–26 °C",
            check = "Kap kapalı, seviye işaretli",
            warning = "Mutfak soğuksa kabı kapalı fırına koy ve yalnız lambasını yak; fırın termometresiyle 30 °C'yi geçmediğini kontrol et. Hamur 26 °C ve üstünde çıktıysa kabı tezgahta bırak.",
            tMin = 30, tMax = 30, tLabel = "Katlamaya kadar", durKey = "bulkMin"
        ),
        SeedStep(
            3, "Katla ve beklet",
            body = "Islak elle hamurun dört kenarını sırayla ortaya katla, ters çevir, kapağı kapat.",
            check = "Hacim %50–70 arttı (iki katına çıkmadı)",
            warning = "Bu hamurda asıl kabarma son mayalanmada olur; burayı uzatma.",
            tMin = 15, tMax = 30, tLabel = "Katlamadan sonra", durKey = "bulkMin", measure = "bulkRisePct"
        ),
        SeedStep(
            3, "Soğutma (isteğe bağlı)",
            body = "Hamur yapışıp şekil vermek zorsa kabı buzdolabına koy; hamur soğuyunca kolay şekillenir.",
            check = "Hamur ele yapışmıyor",
            tMin = 30, tMax = 60, tLabel = "Buzdolabında", optional = true
        )
    )

    private fun shapeSteps(stage: Int, benchMin: Int, benchMax: Int, coldNote: String) = listOf(
        SeedStep(
            stage, "Böl ve tart",
            body = "Hamurun tamamını tart (hesaplanan ≈ {dough} g). {piece} g'lık parçalara böl: {pieces} adet çıkar, kalan ≈ {remnant} g. Kaba yapışan hamur yüzünden son parça birkaç gram eksik kalabilir.$coldNote",
            params = "Parça {piece} g ± 1 g",
            check = "Her parça tartıldı",
            measure = "pieceG"
        ),
        SeedStep(
            stage, "Ön yuvarla ve dinlendir",
            body = "Parçaları gevşek top yap, üstünü örtüp dinlendir.",
            check = "Hamur gevşedi; bastırınca yırtılmıyor",
            tMin = benchMin, tMax = benchMax, tLabel = "Dinlenme"
        ),
        SeedStep(
            stage, "Son yuvarlama ve tepsiye dizme",
            body = "Her topu gergin yüzeyli yuvarla, dikişi alta al ve avuçla 8–8,5 cm çapa bastır. {pieces} ekmeği yağlı kağıt serili 2 tepsiye bölüştür; aralarında en az 4–5 cm boşluk kalsın.",
            params = "Çap 8–8,5 cm",
            check = "Pürüzsüz yüzey, dikiş altta, eşit çap",
            measure = "roundMethod,trayLayout"
        )
    )

    private fun proofSteps(stage: Int, temp: String, min: Int, max: Int, extra: String, ovenParams: String) = listOf(
        SeedStep(
            stage, "Son mayalandırma",
            body = "Tepsileri kapalı fırına koy: fırın kapalı, yalnız lambası açık; alt rafa bir kap kaynar su koy. Ekmeklerin üstünü yağlanmış streçle gevşekçe ört.$extra Zamanlayıcı rehberdir: alarmdan sonra 10 dakikada bir parmak testi yap.",
            params = "$temp · %75–80 nem",
            check = "Hacim 2–2,5 katı; parmakla hafif bastırınca iz yavaşça ve yarısına kadar geri doluyor. İz hızla geri geliyorsa bekle; hiç geri gelmiyorsa mayalanma tamam ya da geçmiş: hemen pişir.",
            warning = "30 °C'nin üstünde tereyağı hamurdan sızar; fırın termometresiyle kontrol et. Üstü açık kalırsa yüzey kurur, pişerken çatlar. Fazla mayalandıysa: ekmekleri serin yere al, fırını hemen ısıt, yüzeye sürmeyi çok nazik yap ya da atla, tepsiyi sarsma.",
            expected = "Hafifçe sallanan, dolgun ekmekler.",
            tMin = min, tMax = max, tLabel = "Son mayalanma", durKey = "proofMin", measure = "proofTemp,proofNote"
        ),
        SeedStep(
            stage, "Fırını ısıt (mayalanma bitmeden)",
            body = "Fırının ısınması 20–25 dk sürer. Parmak testinde iz hâlâ hızlı geri gelirken (yani bitmeye yaklaşık 25 dk kala) ekmekleri örtülü halde fırından çıkar, su kabını da al ve fırını ısıtmaya başla. Fırın termometresiyle gerçek sıcaklığı kontrol et.",
            params = ovenParams,
            check = "Fırın termometresi hedefi gösteriyor",
            tMin = 20, tMax = 25, tLabel = "Ön ısıtma", parallel = true, measure = "ovenType,ovenSetC,ovenMeasC"
        )
    )

    private fun bakeStep(stage: Int, params: String, min: Int, max: Int, check: String, expected: String, warning: String) = SeedStep(
        stage, "Pişir",
        body = "Fanlı fırında iki tepsiyi aynı anda pişirebilirsin (2. ve 4. raf); ilk 7 dakika kapağı açma, sonra tepsilerin rafını ve yönünü değiştir. Alt-üst ısıtmada tek tepsiyi orta rafta pişir; ikinci tepsi sırasını beklerken örtülü olarak serin bir yerde dursun. Renk tek başına yetmez: çıkarmadan önce iç sıcaklığa bak.",
        params = params,
        check = check,
        expected = expected,
        warning = warning,
        tMin = min, tMax = max, tLabel = "Pişirme", durKey = "bakeMin"
    )

    private fun internalStep(stage: Int) = SeedStep(
        stage, "İç sıcaklığı ölç ve tart",
        body = "Tepsiyi çıkar. Termometreyi önceden tarttığın ekmeğin yanından tam ortasına sok, sonra aynı ekmeği yeniden tart. 92 °C'nin altındaysa ekmekleri fırına geri koy, 2 dakika daha pişir ve tekrar ölç.",
        params = "Hedef 92–94 °C",
        check = "İç sıcaklık 92–94 °C",
        warning = "92 °C'nin altı ağızda hamurlaşan iç ve çökme demektir. Isırınca hamurlaşma hissedersen önce bu ölçüme bak. 96 °C'nin üstü gereksiz kurutur.",
        measure = "internalTemp,weightAfter"
    )

    private fun coolSteps(stage: Int) = listOf(
        SeedStep(
            stage, "Tel ızgarada soğut",
            body = "Ekmekleri hemen tepsiden alıp tel ızgaraya koy; cereyansız yerde soğut.",
            params = "Paketleme için iç sıcaklık 32–35 °C",
            check = "İç sıcaklık 32–35 °C",
            warning = "Sıcak paketlenirse poşet terler, kabuk ıslanır. Tamamen soğuyup uzun süre açıkta kalırsa nem kaybeder.",
            tMin = 30, tMax = 45, tLabel = "Soğuma", durKey = "coolMin"
        ),
        SeedStep(
            stage, "Ölç ve 0/24/48 saat testine ayır",
            body = "Bir ekmeği tart; çapını ve yüksekliğini ölç. 3 ekmeği aynı tip poşetlere koyup 0 s / 24 s / 48 s diye etiketle ve oda sıcaklığında (18–24 °C) sakla. Ölçümleri deneyin '0/24/48 s' sekmesine gir.",
            params = "Gıdaya uygun PE poşet, ağzı sıkı kapalı",
            check = "Test ekmekleri etiketli",
            warning = "Buzdolabına koyma: ekmek 0–5 °C'de en hızlı bayatlar. 48 saatten uzun saklanacaksa soğuduktan hemen sonra dondur.",
            measure = "bakedWeight,diameterCm,heightCm,packaging,storage"
        ),
        SeedStep(
            stage, "Kesim ve tost testi",
            body = "Paketlemediğin bir ekmeği tamamen soğuyunca kes. Restorana gidecek ekmeklerde %90 kesip bir kenarını bağlı bırakmak kurumayı azaltır. Kesik yüzü tavada tereyağıyla 30–60 saniye kızart; dağılıp dağılmadığına bak. Kesitin cetvelli fotoğrafını çek.",
            check = "Kesitte ufalanma az, iç doku düzenli"
        )
    )

    // ------------------------------------------------------------------------------ AKALI
    val akali = SeedRecipe(
        code = "R-AK", prefix = "AK",
        name = "Akali tipi (deneysel)",
        description = "Akali'ye yaklaşmayı hedefleyen yumurtasız, sütlü, tereyağlı 'açma tipi' burger ekmeği. Tangzhong + poolish destekli. Test edilmemiş deneysel reçete.",
        goal = "Pofidik, ağızda dağılan, hafif tatlı, buram buram tereyağı kokan, açık renkli ve yumurtasız ekmek; ertesi gün de yumuşak.",
        pieceG = 90.0,
        flourType = "Kruvasan/viennoiserie unu (hedef: protein %12,5–13,5, W 300–340, düşme sayısı 280–350 sn)",
        mixMethod = "Stand mikser: düşük hız 4 dk, tuz, orta hız 4–6 dk; tereyağı 3–4 seferde; tam pencere. Hamur 24–26 °C.",
        fermentMethod = "Poolish %10 (önceki akşam, 1 sa oda + 12–16 sa 4 °C). Tangzhong %5 (1:5 süt). İlk mayalanma 24–26 °C 45–60 dk, 30. dk katlama. Son mayalanma 28–30 °C, %75–80 nem, 55–100 dk (alarmdan sonra 10 dakikada bir parmak testi).",
        bakeMethod = "Yumurta yok; çok ince süt-su sürme. Fanlı 175–180 °C 12–14 dk (alt-üst 190–200 °C 13–15 dk). İç 92–94 °C. Çıkınca eritilmiş tereyağı.",
        stages = stagesPreferment,
        profile = RecipeProfile(
            versionId = 0,
            purpose = "Akali ekmeğinin karakterine yaklaşmak: yorumlarda 'pofidik, tatlı, açma gibi ama yanık ve yumurtalı değil', 'ağızda dağılan', 'tereyağı buram buram' diye tarif edilen ekmek.",
            targetTexture = "Pamuksu, ince-orta düzenli gözenek; çok kısa ısırık; açık altın, mat-saten kabuk; belirgin tereyağı ve süt aroması; orta tatlılık; yumurta aroması yok.",
            techniques = "Tangzhong (unun %5'i, 1:5 süt, 65–70 °C) · Poolish (unun %10'u, %100 hidrasyon, soğuk bekleme) · Yüksek tereyağı (%18) · Süt tozu %3 · Pişince tereyağı sürme",
            advantages = "Yumurtasız olduğu için 'yumurtalı' algı yok; tangzhong + poolish ertesi gün yumuşaklığını iki ayrı yolla destekler; tahmini etkin hidrasyon ≈ %63.",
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
            SeedIng("Süt (yüzey)", Cat.MILK, "Yüzey (formül dışı)", 10.0, inFormula = false, priceKey = "SUT"),
            SeedIng("Su (yüzey)", Cat.WATER, "Yüzey (formül dışı)", 10.0, inFormula = false, priceKey = "SU"),
            SeedIng("Tereyağı (pişince sürme)", Cat.BUTTER, "Yüzey (formül dışı)", 25.0, inFormula = false, priceKey = "TEREYAGI")
        ),
        steps = buildList {
            addAll(poolishSteps())
            add(morningPrep(""))
            addAll(
                kneadSteps(
                    2, "Poolish, tangzhong ve sütü ekle",
                    "Poolish'in ve tangzhong'un tamamını, {g:Süt (ana hamur)} g sütü kazana ekle.",
                    4, 6, "24–26 °C", 27.0, 0
                ).map { it.copy(body = it.body.replace("{g:UN}", "{g:Un (ana hamur)}").replace("{g:MAYA}", "{g:Maya (ana hamur)}")) }
            )
            addAll(bulkSteps())
            addAll(shapeSteps(4, 10, 15, ""))
            addAll(proofSteps(5, "28–30 °C", 55, 100, "", "Fanlı 175–180 °C · Alt-üst 190–200 °C"))
            add(SeedStep(
                6, "Yüzeye süt-su sür (yumurta yok)",
                body = "{g:Süt (yüzey)} g süt ile {g:Su (yüzey)} g suyu karıştır; yumuşak fırçayla çok ince sür. Yumurta sürme: Akali'nin yüzeyi yumurtalı görünmüyor. Bir ekmeği fırına girmeden tart; iç sıcaklığı bu ekmekte ölçeceksin.",
                check = "Yüzey ıslak değil, ince film",
                warning = "Hiçbir şey sürmemek ayrı bir değişkendir; sonraki bir denemede tek başına test et.",
                measure = "weightBefore"
            ))
            add(bakeStep(
                6, "Fanlı 175–180 °C 12–14 dk · Alt-üst 190–200 °C 13–15 dk", 12, 14,
                "Açık altın renk (renk kartında 2); alt yüzey yanık değil",
                "Hedef görünüm (tahmin): açık altın, mat-saten yüzey; parlaklık pişince sürülen tereyağından gelir.",
                "Alt-üst ısıtmada asıl risk alt yüzeydir: ilk denemede 190 °C ile başla ve tepsinin altına boş bir tepsi koy. Renk geldi ama süre bitmediyse üstüne gevşekçe folyo ört."
            ))
            add(internalStep(6))
            add(SeedStep(
                6, "Pişince tereyağı sür",
                body = "{g:Tereyağı (pişince sürme)} g tereyağını erit. Fırından çıkar çıkmaz ekmeklere paylaştırarak sür (adet başına ≈2 g).",
                check = "Yüzey ince ve eşit yağlı, akıntı yok",
                expected = "Saten parlaklık, tereyağı kokusu."
            ))
            addAll(coolSteps(7))
        }
    )

    // ------------------------------------------------------------------------------ ZULA
    val zula = SeedRecipe(
        code = "R-ZL", prefix = "ZL",
        name = "Zula tipi (deneysel)",
        description = "Zula'ya yaklaşmayı hedefleyen tereyağlı 'yarı-brioche'. Yumurta + sarı, %13 şeker, %20 tereyağı, gece boyu soğuk mayalanma. Test edilmemiş deneysel reçete.",
        goal = "Hafif, havadar ama kısa ısırık ('poğaça gibi'), belirgin tatlılık, tereyağı kokusu, parlak altın-kahve cilalı yüzey.",
        pieceG = 90.0,
        flourType = "Kruvasan/viennoiserie unu (W 300–340) – %20 tereyağı ve soğuk mayalanmayı taşımalı",
        mixMethod = "Stand mikser: düşük hız 4 dk, tuz, orta hız 6–8 dk; tereyağı 3–4 seferde; güçlü gelişim. Hamur 23–25 °C.",
        fermentMethod = "30 dk oda + 4 °C 12–16 saat. Son mayalanma 28 °C, %75–80 nem, 120–150 dk (soğuk hamur).",
        bakeMethod = "Sarı + süt cilası 2 kat (şekillendirince ve fırından hemen önce). Fanlı 170–175 °C 11–13 dk (alt-üst 180–190 °C 12–14 dk). İç 92–94 °C.",
        stages = stagesCold,
        profile = RecipeProfile(
            versionId = 0,
            purpose = "Zula ekmeğinin karakterine yaklaşmak: 'tereyağlı yarı brioche', 'poğaça gibi kıvam', 'çok şekerli', 'tereyağı kokan yumuşacık ekmek', Londra'da 'airy brioche bun'.",
            targetTexture = "Hafif ve havadar ama kısa ısırık; parlak altın-kahve kabuk; belirgin tatlılık; tereyağı kokusu; kesik yüzü tostlanınca çıtır.",
            techniques = "Tam yumurta %20 + sarı %4 · Şeker %13 · Tereyağı %20 · Soğuk mayalanma 12–16 saat · Çift kat yumurta cilası",
            advantages = "Klasik brioche iş akışı; soğuk hamur kolay şekillenir ve sabah erken teslimata uygundur. Sarı, 'poğaça gibi' kısa ısırığı destekler.",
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
            SeedIng("Yumurta sarısı (cila)", Cat.EGG, "Cila (formül dışı)", 18.0, water = 50.0, inFormula = false, priceKey = "YUMURTA_SARISI"),
            SeedIng("Süt (cila)", Cat.MILK, "Cila (formül dışı)", 15.0, inFormula = false, priceKey = "SUT")
        ),
        steps = buildList {
            add(SeedStep(
                1, "Hamur malzemelerini tart",
                body = "{liste:Ana hamur}Yumurtayı kabuksuz tart: {g:Tam yumurta (kabuksuz)} g ≈ 2 orta yumurta, {g:Yumurta sarısı} g ≈ 1 sarı. Yumurta ve süt buzdolabı soğuğunda kalsın. Tereyağını küp kes, 14–16 °C'ye gelsin: bükülür ama ele yağ bırakmaz.",
                params = "Yumurta ve süt 4–8 °C · Tereyağı 14–16 °C",
                check = "Malzemeler tartıldı; tereyağı bükülüyor ama yağlanmıyor",
                warning = "Bu reçetede poolish ve tangzhong yok; tadı gece boyu buzdolabında mayalanma verir.",
                measure = "flourBrandUsed,flourProteinUsed,ambientTemp",
                day = -1
            ))
            addAll(
                kneadSteps(
                    1, "Yumurta ve sütü ekle",
                    "{g:Tam yumurta (kabuksuz)} g yumurtayı, {g:Yumurta sarısı} g sarıyı ve {g:Süt} g soğuk sütü ekle.",
                    6, 8, "23–25 °C", 26.0, -1
                ).map { it.copy(body = it.body.replace("{g:UN}", "{g:Un}").replace("{g:MAYA}", "{g:Maya}")) }
            )
            add(SeedStep(
                2, "Oda sıcaklığında başlat",
                body = "Hamuru hafif yağlı kaba al, kapağını kapat ve oda sıcaklığında beklet.",
                check = "Kap kapalı",
                tMin = 30, tMax = 30, tLabel = "Oda sıcaklığı", durKey = "bulkMin", day = -1
            ))
            add(SeedStep(
                2, "Buzdolabına koy (gece)",
                body = "Kabı buzdolabına (≈4 °C) koy. Sabah doğrudan bölmeye geç.",
                params = "≈4 °C",
                check = "Sabah: hamur sertleşmiş ve hafif kabarmış",
                warning = "16 saati geçme; ekşilik artar.",
                tMin = 720, tMax = 960, tLabel = "Buzdolabında", durKey = "bulkMin", day = -1, measure = "bulkRisePct"
            ))
            addAll(shapeSteps(3, 15, 20, " Hamur soğukken kolay bölünür; ön yuvarlamadan sonra biraz daha uzun dinlenir."))
            add(SeedStep(
                3, "Cilanın 1. katı",
                body = "{liste:Cila (formül dışı)}{g:Yumurta sarısı (cila)} g sarıyı {g:Süt (cila)} g süt ve bir tutam tuzla çırp. Ekmeklere ilk katı ince sür. Kalanını kapalı olarak buzdolabında sakla; ikinci kat fırından hemen önce.",
                check = "İnce, akmayan kat"
            ))
            addAll(proofSteps(4, "28 °C", 120, 150, " Hamur soğuk olduğu için mayalanma uzun sürer.", "Fanlı 170–175 °C · Alt-üst 180–190 °C"))
            add(SeedStep(
                5, "Cilanın 2. katı",
                body = "Fırına vermeden hemen önce kalan cilayla ikinci katı sür. Bir ekmeği fırına girmeden tart; iç sıcaklığı bu ekmekte ölçeceksin.",
                check = "Eşit, akıntısız kat",
                measure = "weightBefore"
            ))
            add(bakeStep(
                5, "Fanlı 170–175 °C 11–13 dk · Alt-üst 180–190 °C 12–14 dk", 11, 13,
                "Parlak altın-kahve renk (renk kartında 4)",
                "Hedef görünüm (tahmin): çift kat cilayla parlak altın-kahve yüzey.",
                "Şeker %13 olduğu için renk hızlı gelir. Renk tamam ama süre bitmediyse üstüne gevşekçe folyo ört; sonraki partide sıcaklığı 10 °C düşür."
            ))
            add(internalStep(5))
            addAll(coolSteps(6))
        }
    )

    // ------------------------------------------------------------------------------ SIGNATURE
    val signature = SeedRecipe(
        code = "R-MX", prefix = "MX",
        name = "BriocheLab Signature (deneysel)",
        description = "Akali'nin yumuşak, kısa ısırığı ile Zula'nın tereyağlı brioche karakterini birleştiren hibrit. Tangzhong + poolish, az yumurta + sarı, %16 tereyağı. Test edilmemiş deneysel reçete.",
        goal = "Ertesi gün de yumuşak, pamuksu-lifli iç, tereyağı aroması, kesince dağılmayan ve sosu taşıyan ticari burger ekmeği.",
        pieceG = 100.0,
        flourType = "Kruvasan/viennoiserie unu (hedef: protein %12,5–13,5, W 300–340, düşme sayısı 280–350 sn)",
        mixMethod = "Stand mikser: düşük hız 4 dk, tuz, orta hız 4–6 dk; tereyağı 3–4 seferde; tam pencere. Hamur 24–26 °C.",
        fermentMethod = "Poolish %10 (önceki akşam), tangzhong %5 (1:5). İlk mayalanma 24–26 °C 45–60 dk. Son mayalanma 28–30 °C, %75–80 nem, 55–100 dk (alarmdan sonra 10 dakikada bir parmak testi).",
        bakeMethod = "İnceltilmiş sarı-süt cilası tek kat. Fanlı 175–180 °C 12–13 dk (alt-üst 185–200 °C 13–14 dk). İç 92–94 °C.",
        stages = stagesPreferment,
        profile = RecipeProfile(
            versionId = 0,
            purpose = "İki ürünün güçlü yanlarını birleştirmek ve ticari modelin en kritik şartı olan ertesi gün yumuşaklığını iki yolla (tangzhong + poolish) desteklemek.",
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
            SeedIng("Yumurta sarısı (cila)", Cat.EGG, "Cila (formül dışı)", 18.0, water = 50.0, inFormula = false, priceKey = "YUMURTA_SARISI"),
            SeedIng("Süt (cila)", Cat.MILK, "Cila (formül dışı)", 30.0, inFormula = false, priceKey = "SUT")
        ),
        steps = buildList {
            addAll(poolishSteps())
            add(morningPrep("Yumurtayı kabuksuz tart: {g:Tam yumurta (kabuksuz)} g ≈ 1 küçük yumurta, {g:Yumurta sarısı} g ≈ 1,5–2 sarı."))
            addAll(
                kneadSteps(
                    2, "Poolish, tangzhong, yumurta ve sütü ekle",
                    "Poolish'in ve tangzhong'un tamamını, {g:Tam yumurta (kabuksuz)} g yumurtayı, {g:Yumurta sarısı} g sarıyı ve {g:Süt (ana hamur)} g sütü kazana ekle.",
                    4, 6, "24–26 °C", 27.0, 0
                ).map { it.copy(body = it.body.replace("{g:UN}", "{g:Un (ana hamur)}").replace("{g:MAYA}", "{g:Maya (ana hamur)}")) }
            )
            addAll(bulkSteps())
            addAll(shapeSteps(4, 10, 15, ""))
            addAll(proofSteps(5, "28–30 °C", 55, 100, "", "Fanlı 175–180 °C · Alt-üst 185–200 °C"))
            add(SeedStep(
                6, "Cila (tek kat)",
                body = "{liste:Cila (formül dışı)}{g:Yumurta sarısı (cila)} g sarıyı {g:Süt (cila)} g sütle çırparak incelt ve tek kat ince sür. Bir ekmeği fırına girmeden tart; iç sıcaklığı bu ekmekte ölçeceksin.",
                check = "İnce, akmayan kat",
                expected = "Orta parlaklık; Zula kadar koyu değil.",
                measure = "weightBefore"
            ))
            add(bakeStep(
                6, "Fanlı 175–180 °C 12–13 dk · Alt-üst 185–200 °C 13–14 dk", 12, 13,
                "Altın renk (renk kartında 3); alt yüzey yanık değil",
                "Hedef görünüm: orta parlak altın; Zula kadar koyu değil.",
                "Alt-üst ısıtmada tepsinin altına boş bir tepsi koy. Renk tamam ama süre bitmediyse üstüne gevşekçe folyo ört."
            ))
            add(internalStep(6))
            add(SeedStep(
                6, "Tereyağı sürme (isteğe bağlı)",
                body = "İstersen fırından çıkar çıkmaz adet başına 1–1,5 g eritilmiş tereyağı sür. İlk denemede sürmeden bırakıp farkı not etmek daha öğretici.",
                optional = true
            ))
            addAll(coolSteps(7))
        }
    )

    val all: List<SeedRecipe> = listOf(akali, zula, signature)

    /** Bir sonraki denemede degistirilebilecek parametreler (deney planlama icin). */
    val nextParams: List<String> = listOf(
        "Tereyağı oranı", "Yumurta oranı", "Şeker oranı", "Sıvı oranı", "Tangzhong oranı", "Fermantasyon süresi",
        "Hamur sıcaklığı", "Pişirme sıcaklığı", "Un", "Parça gramajı", "Diğer"
    )
}
