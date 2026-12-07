package com.briochelab.app.data

/**
 * Alisveris listesi. Fiyatlar 07.12.2026'da elle kontrol edildi; otomatik guncellenmez.
 * "verified" = urun sayfasinda veya ureticinin satis sitesinde fiyat goruldu.
 */
data class ShopItem(
    val cat: String,
    val name: String,
    val brand: String,
    val pack: String,
    val priceText: String,
    /** Toplama katilacak tutar (TL). null = fiyat bilinmiyor, toplama katilmaz. */
    val priceTl: Double?,
    val url: String,
    val why: String,
    val usedFor: String,
    val alternative: String,
    val required: Boolean,
    val verification: String,
    val equipment: Boolean = false,
    val ifMissing: Boolean = false,
    /** Kullanici elinde oldugunu belirtti; toplama katilmaz. */
    val owned: Boolean = false
)

object Shopping {
    const val CHECKED = "07.12.2026"

    val items: List<ShopItem> = listOf(
        // ---------------------------------------------------------------- A: kesinlikle gerekli
        ShopItem(
            "A", "Kruvasan unu 5×1 kg", "Tellioğlu", "5 × 1 kg", "520,00 TL (KDV dahil)", 520.0,
            "https://esatis.telliogludegirmen.com/5li-kruvasan-unu-5x1kg",
            "Araştırma, %18–20 tereyağını taşıyacak güçlü ama enzimce dengeli bir un öneriyor (hedef W 300–340, düşme sayısı 280–350 sn). Baklavalık unların düşme sayısı yüksek (ör. bir üretici föyünde min. 450 sn) – yumuşak bun için ideal değil. 3 reçetelik bir deneme turu ≈1,5 kg un harcar.",
            "Tüm reçetelerde un (ana hamur, poolish, tangzhong)",
            "Trendyol'da 1 kg paket (görülen 141 TL) veya Özbal kruvasan unu (protein 13, W 320; 50 kg). Elindeki baklavalık unla devam edersen AK-006 (malt) testini erkene al.",
            true,
            "Üreticinin resmi satış sitesinde fiyat görüldü ($CHECKED). Protein ≈13 g/100 g (besin değeri); W ve düşme sayısı yayımlanmamış – satıcıdan iste."
        ),
        ShopItem(
            "A", "Yağsız süt tozu 500 g", "Kalipso Milkkar", "500 g", "289,80 TL (sepette; liste 322,00 TL)", 289.80,
            "https://www.idefix.com/kalipso-milkkar-yagsiz-sut-tozu-500-gr-p-14968400",
            "Kabuk rengi, süt aroması ve ertesi gün yumuşaklığı için (%3). Bir deneme turunda 45 g kullanılır; paket ≈11 tur yeter.",
            "Üç reçetede de yağsız süt tozu",
            "Herhangi bir %100 yağsız inek sütü tozu (içinde şeker/bitkisel yağ olmasın).",
            true,
            "idefix ürün sayfasında fiyat görüldü ($CHECKED)."
        ),
        ShopItem(
            "A", "İnstant kuru maya 9'lu (90 g)", "Pakmaya", "9 × 10 g", "≈74,50 TL (cimri listesi)", 74.50,
            "https://www.migros.com.tr/pakmaya-9lu-instant-maya-90-g-p-4ce8bd",
            "Bir turda ≈19 g maya gerekir; küçük paketler taze kalır. %12–13 şekerli ZL için ozmotolerant 'Gold' maya ideal, ancak Pakmaya Gold yurt dışı pazarına üretiliyor; perakendede bulunamazsa normal instant kullan (ZL'de oran zaten %1,4).",
            "Poolish ve ana hamur mayası",
            "Pakmaya Instant 500 g (cimri'de 2'li ≈383 TL) – açılınca buzdolabında kapalı sakla.",
            true,
            "Ürün sayfası bulundu; fiyat sayfada görüntülenemedi, cimri listesindeki değer yazıldı ($CHECKED) – mağazada kontrol et."
        ),
        ShopItem(
            "A", "Tuzsuz tereyağı %82 – 1 kg", "Sütaş (dilimli, tuz eklenmemiş)", "1 kg", "≈690–800 TL (fiyat doğrulanamadı)", 690.33,
            "https://www.migros.com.tr/sutas-tereyagi-dilimli-1000-g-p-b7422b",
            "Ürünün kimliği tereyağı: bir turda ≈320 g (formül + sürme). Hep aynı markayı kullan; markalar su ve aroma bakımından değişir.",
            "Ana hamur tereyağı, AK'de pişirme sonrası sürme",
            "Yörsan 1 kg veya Gürata 500 g tuzsuz (%82). 'Sürülebilir'/margarinli karışımları alma.",
            true,
            "Migros ürün sayfası doğrulandı (tuzsuz, %82 süt yağı); fiyat sayfada görünmüyor. Toplama TZOB Kasım 2026 ortalaması (690,33 TL/kg) eklendi."
        ),
        ShopItem(
            "A", "Tam yağlı süt, yumurta, toz şeker, tuz", "Market (marka sabit tut)", "Süt 2 L · yumurta 10'lu", "Fiyatlar doğrulanmadı", null,
            "",
            "Temel malzemeler. Bir turda ≈0,9 kg süt, 4–5 yumurta, ≈170 g şeker, 27 g tuz.",
            "Tüm reçeteler",
            "—",
            true,
            "Ürün bağlantısı eklenmedi (her markette bulunur). Uygulamadaki fiyat listesinde süt ve yumurta varsayımdır – kendi fişinle güncelle."
        ),
        ShopItem(
            "A", "Dijital prob termometre (−50…300 °C)", "ThermoPro TP15H", "1 adet", "Fiyat doğrulanamadı", null,
            "https://www.mediamarkt.com.tr/tr/product/_thermopro-tp15h-dijital-ipx6-su-gecirmez-3-saniyede-hizli-olcum-gida-termometresi-172581241.html",
            "Hamur sıcaklığı (24–26 °C) ve ekmek iç sıcaklığı (92–94 °C) bu iki sayı ölçülmeden yapılan deneme karşılaştırılamaz. ±0,5 °C doğruluk yeterli.",
            "Tangzhong 65–70 °C, hamur sıcaklığı, iç sıcaklık",
            "Herhangi bir ±1 °C prob termometre (ör. SGS TP-101, n11'de ≈130 TL görüldü – doğrulanmadı).",
            true,
            "Ürün sayfası ve teknik özellikler (±0,5 °C, 3–4 sn) görüldü; fiyat okunamadı. Elindeki termometre yalnızca lazerli (kızılötesi) ise hamur ve ekmek içini ölçemez – o durumda prob termometre gerekir.",
            equipment = true, ifMissing = true, owned = true
        ),
        ShopItem(
            "A", "Hassas terazi 0,01 g / 500 g", "Farissu", "1 adet", "336,42 TL (sepette; liste 378 TL)", 336.42,
            "https://www.idefix.com/001g-hassasiyetli-dijital-hassas-terazi-500-gram-kapasiteli-kuyumcu-terazisi-p-22793608",
            "Maya (0,25 g / 5,5 g / 7 g) ve tuz (9 g) için 1 g'lık mutfak terazisi yeterli değil; %10'luk maya hatası fermantasyonu ciddi değiştirir.",
            "Maya, tuz",
            "Koçtaş 'Ultra Hassas 0.01 Mini Terazi 500 g' (1.100 TL görüldü). Yoksa poolish mayası için seyreltme yöntemini kullan (adımda yazıyor).",
            true,
            "Elinde var (kuyumcu hassas terazisi, kullanıcı belirtti). Bağlantı yedek olarak duruyor.",
            equipment = true, ifMissing = true, owned = true
        ),
        ShopItem(
            "A", "Mutfak terazisi 1 g / 5 kg", "Elindeki", "—", "—", null,
            "",
            "Un, süt ve hamur bölme (90–100 g ± 1 g) için.",
            "Tüm tartımlar",
            "Herhangi bir 1 g hassasiyetli dijital mutfak terazisi.",
            true,
            "Elinde yoksa al; bağlantı eklenmedi.",
            equipment = true, ifMissing = true
        ),
        // ---------------------------------------------------------------- B: kaliteyi artiran
        ShopItem(
            "B", "Fırın içi termometre", "Texta OVT01 (50–300 °C, paslanmaz)", "1 adet", "511,75 TL (sepette; liste 575 TL)", 511.75,
            "https://www.idefix.com/texta-ovt01-metal-firin-termometresi-300c-p-4718741",
            "Ev fırınlarının gösterdiği ile gerçek sıcaklık 10–20 °C farklı olabilir; şekerli hamurda bu fark rengi ve kurumayı değiştirir.",
            "Pişirme aşaması",
            "TFA 14.1004.60 (Koçtaş 975 TL görüldü).",
            false,
            "Elinde var (kullanıcı belirtti). Bağlantı yedek olarak duruyor.",
            equipment = true, owned = true
        ),
        ShopItem(
            "B", "Stand (planet) mikser", "Elinde yoksa", "—", "—", null, "",
            "%16–20 tereyağlı hamurda tam pencere testine elle ulaşmak zor ve uzun sürer; sonuçların tekrarlanabilirliğini en çok bu etkiler.",
            "Ana hamur ve gluten gelişimi",
            "Elle 'slap & fold' (15–25 dk).",
            false,
            "Elinde var (kullanıcı belirtti).",
            equipment = true, ifMissing = true, owned = true
        ),
        ShopItem(
            "B", "Ölçekli şeffaf fermantasyon kabı (2–3 L)", "Herhangi", "1 adet", "—", null, "",
            "İlk fermantasyonda %50–70 hacim artışını gözle ölçmek için.", "İlk fermantasyon", "Düz kenarlı kap + bant ile işaret.",
            false, "Bağlantı eklenmedi.", equipment = true, ifMissing = true
        ),
        ShopItem(
            "B", "Hamur kazıyıcı, silikon fırça, yağlı kağıt", "Herhangi", "—", "—", null, "",
            "Bölme, cila/tereyağı sürme ve tepsi.", "Bölme, yüzey, pişirme", "—",
            false, "Bağlantı eklenmedi.", equipment = true, ifMissing = true
        ),
        ShopItem(
            "B", "Dijital kumpas (150 mm)", "Herhangi", "1 adet", "—", null, "",
            "Çap, yükseklik ve 0/24/48 saat sıkıştırma testindeki yükseklik ölçümleri için (500 g ağırlıkla).",
            "Kalite kontrol", "Cetvel (daha az hassas).",
            false, "Bağlantı eklenmedi.", equipment = true
        ),
        // ---------------------------------------------------------------- C: profesyonel uretim
        ShopItem(
            "C", "Hamburger ekmeği unu 25 kg", "Özmen Bagira", "25 kg", "1.235,00 TL (idefix marka listesi)", 1235.0,
            "https://www.ozmenun.com/urunler/ustalik-serisi/hamburger-ekmek-un-bagira",
            "Burger ekmeği için üretilmiş un (protein min. %12,5). Ticari geçişte kruvasan unuyla karşılaştırmalı test edilmeli.",
            "Ticari üretim unu adayı",
            "Özmen Glosa kruvasan unu 25 kg (idefix 1.375 TL), Tellioğlu kruvasan 25 kg (1.622 TL, resmi site).",
            false,
            "Bağlantı üreticinin ürün/teknik sayfası; fiyat idefix marka sayfasındaki listede görüldü ($CHECKED). W/düşme sayısı yayımlanmamış."
        ),
        ShopItem(
            "C", "Spiral yoğurucu 50 kg (çift devirli, 380 V)", "Empero SH.02 vb.", "1 adet", "≈128.784 TL (Kasım 2026 araştırması)", 128784.0, "",
            "Günlük 500+ ekmek: 55 kg hamur ≈ 2 parti.", "Ticari yoğurma", "Boğaziçi ≈231.318 TL, Çağdaş HS 70 T ≈300.336 TL (KDV dahil).",
            false, "Önceki araştırma raporundan; bu oturumda yeniden doğrulanmadı.", equipment = true
        ),
        ShopItem(
            "C", "Hamur bölme-yuvarlama makinesi 30 bölmeli (40–130 g)", "Daub DR 30", "1 adet", "≈297.000–552.000 TL + KDV", null, "",
            "±1 g tutarlı porsiyon, büyük zaman kazancı.", "Bölme ve yuvarlama", "Vitella otomatik 30 × 40–135 g (≈609.000–873.000 TL).",
            false, "Önceki araştırma raporundan; satıcılar arası fark çok büyük, pazarlık payı var.", equipment = true
        ),
        ShopItem(
            "C", "Döner konveksiyonlu fırın 10 tepsi + mayalandırma kabini", "Fimak Rokon 10", "1 set", "≈352.701 TL + KDV", null, "",
            "Sefer başına ≈150 ekmek; kabin 28–30 °C / %75–80 nemi sağlar (asıl darboğaz kabin).", "Mayalanma ve pişirme", "Empero GDKF-10 ≈415.000–457.000 TL.",
            false, "Önceki araştırma raporundan; bu oturumda yeniden doğrulanmadı.", equipment = true
        )
    )

    fun requiredTotal(equipment: Boolean): Double =
        items.filter { it.cat == "A" && it.equipment == equipment && !it.owned }.mapNotNull { it.priceTl }.sum()

    fun unpricedRequired(): List<String> = items.filter { it.cat == "A" && it.priceTl == null && !it.owned }.map { it.name }
}
