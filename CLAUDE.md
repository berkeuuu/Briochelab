# BriocheLab: Claude için proje notları

Bu dosya, claude.ai'deki uzun bir sohbetin özetidir (Aralık 2026). Claude Code bu depoda her açıldığında bu dosyayı okur.

## Kullanıcı
- Berk, Bandırma'da yaşıyor. Şu an kurye; amacı bu işten çıkmak.
- Kodlama bilmiyor. Telefonu Android.
- Türkçe, samimi ve doğrudan konuşulmasını istiyor. Gereksiz övgü ve uzun girişlerden hoşlanmıyor.
- Hatalı düşündüğünde açıkça söylenmesini istiyor. Tahminler ile doğrulanmış bilgiler ayrı tutulmalı.
- Bir işi "bitti" saymadan önce doğrulama bekliyor: test reçetesi uygulama içinde baştan sona yürütülmeli.

## İşin amacı
- Bandırma'daki burger restoranlarına her gün taze **tereyağlı burger ekmeği (brioche tipi)** satmak.
- Örnek alınan ekmekler: İstanbul'daki **Akali** ve **Zula**.
  - Akali: yumurtasız (tek kaynağa dayanan bir iddia), pofidik, ağızda dağılan, tereyağı kokulu, açık renkli.
  - Zula: tereyağlı yarı-brioche, poğaça gibi kısa ısırık, tatlı, parlak cilalı.
  - İkisinin de gerçek reçetesi kamuya açık değil. Uygulamadaki reçeteler **hipotezdir** ve "deneysel, test edilmedi" olarak işaretlidir.
- Ticari açıdan en kritik özellik: ekmeğin **ertesi gün de yumuşak** kalması.

## Reçeteler
500 g una göre ölçeklidir; ayrıntılar `app/src/main/java/com/briochelab/app/data/Seeds.kt` içinde.

| Kod | Öneki | Adet | Öne çıkan özellikler |
|---|---|---|---|
| R-AK, Akali tipi | AK | 11 × 90 g | Yumurtasız; tangzhong %5 (1:5 süt); poolish %10; tereyağı %18; şeker %10; süt tozu %3; yüzeye süt-su; pişince tereyağı sürme |
| R-ZL, Zula tipi | ZL | 11 × 90 g | Yumurta %20 + sarı %4; şeker %13; tereyağı %20; 12–16 saat 4 °C soğuk mayalanma; çift kat sarı-süt cilası |
| R-MX, BriocheLab Signature | MX | 10 × 100 g | Hibrit: tangzhong + poolish; yumurta %8 + sarı %6; tereyağı %16; şeker %11 |

- **Protokol v2 (uygulama 1.2):**
  - Akşam ve sabah ayrıldı. Tartım listesi ilgili adımın içinde (`{liste:Bilesen}` etiketi).
  - "Fırını ısıt" adımı mayalanma aşamasının içinde (bitmeye 25 dk kala).
  - İki tepsi notu var: fanlıda ikisi birlikte, alt-üstte tek tepsi.
  - Ev stand mikserine göre "düşük hız / orta hız" yazılır.
- **Pişirme (Akali):** fanlı 175–180 °C 12–14 dk, alt-üst 190–200 °C 13–15 dk; iç sıcaklık 92–94 °C.
- **Henüz doğrulanmamış:** Süt sıcaklığı önerisi bir başlangıç varsayımıdır. Mutfak 22 °C'nin altındaysa süt oda sıcaklığında kullanılır; hedef hamur sıcaklığı 24–26 °C.

## Malzeme ve ekipman kararları
- **Un:** Tellioğlu Kruvasan Unu (1 kg, barkod 8691533126088).
  - Etikette: protein (kuru maddede) en az %13, kül (kuru maddede) en fazla %0,50, askorbik asit.
  - W değeri, düşme sayısı ve glüten oranı etikette yok.
  - Tellioğlu'nun ihracat kataloğunda kruvasan unu, baklava/tatlı hamuru unuyla aynı grupta geçiyor. Kullanıcının önceki denemede kullandığı %13 proteinli baklavalık unla protein açısından benzer. Yani sonuçtaki farkı büyük ölçüde yöntem belirleyecek.
- **Hedef un değerleri:** protein %12,5–13,5, W 300–340, P/L 0,5–0,8 (tahmin), düşme sayısı 280–350 sn, kül en fazla %0,55.
- **Tellioğlu'ya mail:** 9 Aralık 2026'da tellioglu@tellioglu.com.tr adresine gönderildi. Teknik değerler, burger ekmeği için un önerisi, 25 kg çuval fiyatı ve Bandırma'ya teslimat soruldu. **Cevap bekleniyor.** Gelirse değerler yukarıdaki hedeflerle karşılaştırılacak. Telefon: 0266 246 14 50.
- **Süt tozu:** Milkkar yağsız süt tozu, %100 yağsız inek sütü, püskürtülerek kurutulmuş. Uygun.
  - Coffee-mate süt tozunun yerine **kullanılmaz**. İçinde glikoz şurubu ve hidrojenize palm yağı var, protein sadece %2,1. Kabuğu hızlı kızartır.
- **Kullanıcının ekipmanı:** stand mikser, prob termometre, fırın termometresi, 0,01 g kuyumcu terazisi, fanlı ev fırını.

## Uygulama
- **Teknik yapı:** Kotlin, Jetpack Compose (Material3), Room 2.6.1 (KSP), minSdk 24, compileSdk 34. Sürüm 1.3.0 (versionCode 4).
- **Navigasyon:** 4 alt sekme: Reçeteler / Üretim / Denemeler / Araçlar (`ui/AppRoot.kt`, `ui/HubScreens.kt`).
- **Reçete ekranı:** `ui/LabScreens.kt`. Ayrıntılar katlanır bölümlerde (`Collapsible`). Üstte sürümler arası geçiş düğmeleri (v1, v2) var.
- **Üretim ekranı:** `ui/ProductionScreen.kt`.
  - Adım kartları katlanır; tamamlanmamış ilk adım açık gelir.
  - Zamanlayıcılar duvar saatine bağlı (`RunTimer` + AlarmManager); kaydedilen süreler denemeye yazılır.
- **Claude'a gönder (1.3):** Üretim ekranı başlığında ve deneme ekranında. `data/ClaudeShare.kt` deneme ve üretim durumunu düz metin özet yapar, Android paylaş menüsünü açar. Kullanıcı bunu claude.ai sohbetine yapıştırır.
- **Hızlı not (1.3):** Üretim başlığındaki "✎ Not"; `ExperimentNote` olarak aşama ve adım adıyla kaydedilir.
- **Zamanlayıcı bildirimi (1.3):** Bildirimde adımın "Kontrol" metni var. Üst sınır için ikinci bir alarm kurulur (istek kodu + 500.000.000). Üst şerit üç durum gösterir: kontrol zamanına / KONTROL ZAMANI / ÜST SINIR AŞILDI.
- **Deneme kayıtları:**
  - Kodlar AK-001 biçiminde.
  - Reçetenin o anki hali deneme içinde ayrıca saklanır (snapshot).
  - Puanlar 1–10.
  - 0/24/48 saat bayatlama testi var.
- **Veri güvenliği kuralları (bozma):**
  - Room migration'ları yalnızca ekleme yapar (v1→v2).
  - Hazır reçete güncellemeleri mevcut kurulumlara **yeni sürüm** olarak eklenir (`Repo.upgradeSeedsToV2`, `Seeds.PREF_KEY_V2`). Eski sürüm, devam eden üretim ve denemeler değişmez.
  - Kullanıcı reçete adını değiştirdiyse ad korunur.
  - Bir protokol değişikliği daha gerekirse aynı yöntemle ilerle: yeni bir pref anahtarı, yeni bir sürüm notu ve `Seeds.CURRENT_NOTE`. `Repo.upgradeSeeds()`, eski kurulumlara en güncel protokolü tek bir yeni sürüm olarak ekler. Şu an v3 (1.3) geçerli.
- **Tüm Room işlemleri:** `Repo.tx { }` (IO dispatcher) üzerinden yapılır.

## Derleme ve test (CI)
- Yerelde Gradle çalışmayabilir. Derleme ve testler GitHub Actions'ta yapılır (`.github/workflows/build.yml`).
- Ana dal dışında elle başlatma: `gh workflow run build.yml --ref <dal>`.
- CI çıktıları ayrı dallara itilir:
  - APK: `ci-apk`
  - Ekran görüntüleri ve test XML'leri: `ci-ekran-goruntuleri`
  - Almak için: `git clone --depth 1 -b <dal> ...`
- Ana dala her push'tan sonra APK "latest" sürüm sayfasına yüklenir.
- **Testler:** `app/src/test/`, Robolectric + Compose UI, toplam 44 test.
  - `EndToEndProductionTest`: Akali'yi uygulama üzerinden baştan sona yürütür. Gramaj, aşama ve zamanlayıcı uyumunu kontrol eder, ekran görüntüsü alır.
  - `LabRecipeTest`: reçete tutarlılığı.
  - `MigrationTest`: veri korunması ve seed güncellemesi.
- **Bilinen durum:** E2E testi bir kez Compose ölçüm sırasında takıldı (`MeasureAndLayoutDelegate`); yeniden çalıştırınca geçti.
- **Kural:** Değişiklikten sonra E2E testi yeşil olmadan ve ekran görüntülerine bakılmadan iş bitti sayılmaz.

## Deneme geçmişi
- **AK-003 (14–15 Aralık 2026, Akali v2):**
  - Poolish 12 saatte az kabarcıklıydı; oda sıcaklığında bekletildi.
  - Tuz yanlışlıkla kuru malzemeyle girdi. Glüten geç gelişti, tuz adımında fazladan yoğuruldu.
  - Tereyağı girince hamur duvara sıvandı. Sonunda tam pencere oldu, hamur 26 °C.
  - Son mayalanmada hacim 2–3 kat oldu, parmak izi geri gelmedi; fazla mayalanmış olabilir. Fanlı 175 °C'de pişirildi.
  - Sonuç: renk tam istenen gibi, form fena değil, yumuşaklık ve lezzet çok iyi. Sorun: ısırınca ağızda hamurlaşma.
  - Uygulama verisi (15.12 özeti):
    - Ölçümler: iç sıcaklık **96,8 °C**; pişirme fanlı 175 °C (ölçülen 175) 13,7 dk; parça 90 g → pişince 82 g (pişirme kaybı ≈ %8,9).
    - Ekmekler **kalıpta** pişirildi.
    - Süreler: son mayalanma **98 dk**; ilk mayalanma 65,6 dk (%50 kabarma); toplam yoğurma **30,8 dk** (tuz 11,1, tereyağı 15,5); ön ısıtma yalnızca 13,1 dk; soğuma 64,7 dk; poolish 862,5 dk; ortam 25,3 °C.
  - **Değerlendirme:**
    - Az pişme elendi (iç sıcaklık 96,8 °C).
    - En güçlü aday fazla mayalanma: 98 dk, parmak izi geri gelmedi.
    - Kalıp ve tangzhong nemi tutuyor; düşük pişirme kaybı bunu destekliyor.
    - Uzun yoğurma ikincil bir şüphe.
  - **Sonraki deneme (AK-004), aynı reçete ve aynı kalıplarla:**
    - Son mayalanma 55. dakikadan itibaren parmak testiyle bitirilecek (hedef 2–2,5 kat).
    - Fırın tam 20–25 dk ısıtılacak.
    - Tuz doğru yerde girecek (yoğurma kısalır).
    - Hamurlaşma sürerse bir sonraki değişken: tangzhong 25 g → 15 g un.
- **v3 metinleri bu deneyimden yazıldı.** Son mayalanma alarmı 55. dakikada çalar, hedef 2–2,5 kat.

## Sıradaki işler
- Sıradaki: AK-004 (yukarıdaki plan). Sonuçlar ve puanlar gelince bir sonraki değişkene karar verilecek. Uygulamada "sonraki parametre" önerileri var.
- Tellioğlu'nun cevabını değerlendir; gerekirse başka un seçenekleri araştır.
- **Fikir (yapılmadı):** "Saat kaçta hazır olsun?" diye sorup geriye doğru zaman planı çıkaran bir özellik (BakePlanner benzeri).
- Üretim oturumları ve zamanlayıcılar JSON yedeğe dahil değil. Denemeler, reçeteler ve fiyatlar dahil.
