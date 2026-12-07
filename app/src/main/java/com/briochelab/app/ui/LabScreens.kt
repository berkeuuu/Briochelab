package com.briochelab.app.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.briochelab.app.calc.CIng
import com.briochelab.app.calc.Calc
import com.briochelab.app.calc.Fmt
import com.briochelab.app.calc.LabCalc
import com.briochelab.app.calc.StepTime
import com.briochelab.app.data.AppClock
import com.briochelab.app.data.Criteria
import com.briochelab.app.data.Experiment
import com.briochelab.app.data.Ingredient
import com.briochelab.app.data.IngredientProperty
import com.briochelab.app.data.Logic
import com.briochelab.app.data.PriceEntry
import com.briochelab.app.data.ProcessMeasurement
import com.briochelab.app.data.ProductionRun
import com.briochelab.app.data.ProtocolStep
import com.briochelab.app.data.Recipe
import com.briochelab.app.data.RecipeProfile
import com.briochelab.app.data.RecipeVersion
import com.briochelab.app.data.SensoryEvaluation
import com.briochelab.app.data.Shopping
import com.briochelab.app.data.StalingCheck
import com.briochelab.app.data.Util
import com.briochelab.app.data.score
import kotlinx.coroutines.launch

/** Ar-Ge recetesi olarak gosterilen receteler: deneme oneki veya protokolu olanlar. */
fun isLabRecipe(r: Recipe, versions: List<RecipeVersion>, profiles: List<RecipeProfile>): Boolean {
    if (r.trialPrefix.isNotBlank()) return true
    val vids = versions.filter { it.recipeId == r.id }.map { it.id }.toSet()
    return profiles.any { it.versionId in vids }
}

fun latestVersion(r: Recipe, versions: List<RecipeVersion>): RecipeVersion? =
    versions.filter { it.recipeId == r.id }.maxByOrNull { it.versionNo }

fun stepTimes(steps: List<ProtocolStep>): List<StepTime> =
    steps.map { StepTime(it.timerMin, it.timerMax, it.dayOffset, it.parallel, it.optional) }

fun timeText(steps: List<ProtocolStep>): String {
    val t = LabCalc.timeTotals(stepTimes(steps))
    val day = "Üretim günü " + LabCalc.minutesText(t.dayMin, t.dayMax)
    return if (t.prevMax > 0) "Önceki gün " + LabCalc.minutesText(t.prevMin, t.prevMax) + " (çoğu bekleme) · " + day else day
}

// =============================================================================================
// Ar-Ge ana ekrani
// =============================================================================================

@Composable
fun LabHomeScreen() {
    val repo = LocalRepo.current
    val nav = LocalNav.current
    val dao = repo.dao
    val scope = rememberCoroutineScope()
    val recipes by rememberFlow(emptyList<Recipe>()) { dao.recipes() }
    val versions by rememberFlow(emptyList<RecipeVersion>()) { dao.allVersions() }
    val profiles by rememberFlow(emptyList<RecipeProfile>()) { dao.allProfiles() }
    val ings by rememberFlow(emptyList<Ingredient>()) { dao.allIngredients() }
    val runs by rememberFlow(emptyList<ProductionRun>()) { dao.activeRuns() }
    val exps by rememberFlow(emptyList<Experiment>()) { dao.experiments() }
    var msg by remember { mutableStateOf<String?>(null) }

    Page {
        CardBox(tint = WarnTint) {
            Text("Deneysel reçeteler", fontWeight = FontWeight.Bold, color = Brown)
            BodyText("Akali, Zula ve Signature reçeteleri araştırmaya dayanan hipotezlerdir; henüz test edilmedi. Gerçek reçeteler kamuya açık değil. Her denemeyi kaydet, sonuçlara göre sürüm oluştur.")
        }
        if (runs.isNotEmpty()) {
            SectionTitle("Devam eden üretim")
            for (r in runs) {
                val e = exps.firstOrNull { it.id == r.experimentId }
                ClickableCard(onClick = { nav.push(Screen.Production(r.id)) }, tint = BrownLight, modifier = Modifier.testTag("run_" + r.id)) {
                    Text((e?.code ?: "Üretim") + " · aşama " + r.currentStage + "/8", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text("Başlangıç: " + Util.dateTime(r.startedAt), fontSize = 13.sp)
                }
            }
        }
        SectionTitle("Ar-Ge reçeteleri (500 g un)")
        val lab = recipes.filter { isLabRecipe(it, versions, profiles) }.sortedBy { it.code }
        if (lab.isEmpty()) Hint("Ar-Ge reçetesi yok. Aşağıdaki düğmeyle Akali / Zula / Signature reçetelerini ekleyebilirsin.")
        for (r in lab) {
            val v = latestVersion(r, versions) ?: continue
            val vi = ings.filter { it.versionId == v.id }.map { Logic.toCIng(it) }
            val st = LabCalc.stats(vi, com.briochelab.app.calc.Cat.defaultWater)
            val sp = v.targetPieceG?.let { LabCalc.split(st.dough, it, v.lossPct) }
            ClickableCard(onClick = { nav.push(Screen.LabRecipe(v.id)) }, modifier = Modifier.testTag("labrecipe_" + r.trialPrefix)) {
                Text(r.name, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Brown)
                Text(r.code + " · v" + v.versionNo + (if (r.trialPrefix.isNotBlank()) " · deneme kodu " + r.trialPrefix + "-NNN" else ""), fontSize = 12.sp)
                Text(
                    "Hamur " + Fmt.num(st.dough, 2) + " g · " + (sp?.whole?.toString() ?: "—") + " adet × " + Fmt.num(v.targetPieceG, 0) +
                        " g · tereyağı " + Fmt.pct(st.butterPct, 0) + " · şeker " + Fmt.pct(st.sugarPct, 0) + " · yumurta " + Fmt.pct(st.eggPct, 0),
                    fontSize = 13.sp, color = CalcInk
                )
            }
        }
        SectionTitle("Araçlar")
        val tiles = listOf(
            Triple<String, String, () -> Unit>("Alışveriş listesi", "Alınması gerekenler, bağlantılar, toplam maliyet", { nav.push(Screen.Shopping) }),
            Triple<String, String, () -> Unit>("Ar-Ge karşılaştırma", "Reçeteler ve denemeler, öncelikli puan, grafikler", { nav.push(Screen.LabCompare) }),
            Triple<String, String, () -> Unit>("Hesaplayıcılar", "Su sıcaklığı, tangzhong, porsiyon, pişirme kaybı", { nav.push(Screen.Calculators) }),
            Triple<String, String, () -> Unit>("Fiyat listesi", "Malzeme fiyatlarını elle güncelle", { nav.push(Screen.Prices) })
        )
        for (t in tiles) {
            ClickableCard(onClick = t.third, modifier = Modifier.testTag("tile_" + t.first)) {
                Text(t.first, fontWeight = FontWeight.Bold, color = Brown, fontSize = 16.sp)
                Text(t.second, fontSize = 13.sp)
            }
        }
        Spacer8()
        OutlinedButton(onClick = {
            scope.launch {
                val n = repo.installMissingSeeds()
                msg = if (n == 0) "Akali, Zula ve Signature reçeteleri zaten mevcut." else "$n reçete eklendi."
            }
        }, modifier = Modifier.fillMaxWidth()) { Text("Eksik Ar-Ge reçetelerini ekle") }
        Spacer8()
    }
    val m = msg
    if (m != null) MessageDialog("Ar-Ge reçeteleri", m) { msg = null }
}

// =============================================================================================
// Ar-Ge recete detayi
// =============================================================================================

@Composable
fun BigIngredientRow(name: String, grams: Double, pct: Double?, note: String? = null) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(name, fontSize = 16.sp)
            if (note != null) Text(note, fontSize = 11.sp, color = Color(0xFF6B6B6B))
        }
        Text(Fmt.num(grams, 2) + " g", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Brown)
        Text(if (pct == null) "" else "  " + Fmt.pct(pct, 2), fontSize = 12.sp, color = CalcInk, modifier = Modifier.width(64.dp))
    }
}

@Composable
fun LabRecipeScreen(versionId: Long) {
    val repo = LocalRepo.current
    val nav = LocalNav.current
    val dao = repo.dao
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current
    val version by rememberFlow<RecipeVersion?>(null, versionId) { dao.version(versionId) }
    val recipes by rememberFlow(emptyList<Recipe>()) { dao.recipes() }
    val ings by rememberFlow(emptyList<Ingredient>(), versionId) { dao.ingredientsOf(versionId) }
    val steps by rememberFlow(emptyList<ProtocolStep>(), versionId) { dao.stepsOf(versionId) }
    val profile by rememberFlow<RecipeProfile?>(null, versionId) { dao.profileOf(versionId) }
    val prices by rememberFlow(emptyList<PriceEntry>()) { dao.prices() }
    val props by rememberFlow(emptyList<IngredientProperty>()) { dao.properties() }
    val runs by rememberFlow(emptyList<ProductionRun>()) { dao.activeRuns() }
    val exps by rememberFlow(emptyList<Experiment>()) { dao.experiments() }
    var handling by remember { mutableStateOf<Double?>(2.0) }
    var bakeLoss by remember { mutableStateOf<Double?>(11.0) }
    var scrap by remember { mutableStateOf<Double?>(3.0) }
    var showSteps by remember { mutableStateOf(false) }
    var copyAsk by remember { mutableStateOf(false) }
    var starting by remember { mutableStateOf(false) }

    val v = version
    if (v == null) {
        Page { Text("Yükleniyor…") }
        return
    }
    val r = recipes.firstOrNull { it.id == v.recipeId }
    val priceMap = prices.associateBy { it.key }
    val defaults = Logic.waterDefaults(props)
    val cings: List<CIng> = ings.map { Logic.toCIng(it, priceMap) }
    val st = LabCalc.stats(cings, defaults)
    val split = v.targetPieceG?.let { LabCalc.split(st.dough, it, v.lossPct) }
    val active = runs.firstOrNull { it.versionId == versionId }
    val myExps = exps.filter { it.versionId == versionId }

    Page {
        Text(r?.name ?: "Reçete", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Brown, modifier = Modifier.testTag("lab_title"))
        Text((r?.code ?: "") + " · sürüm v" + v.versionNo + " · " + Util.date(v.createdAt), fontSize = 12.sp)
        if (profile?.experimental != false) {
            Box(Modifier.padding(vertical = 4.dp).clip(RoundedCornerShape(6.dp)).background(WarnTint).padding(horizontal = 8.dp, vertical = 3.dp)) {
                Text("DENEYSEL · TEST EDİLMEDİ", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF6B4A00))
            }
        }
        if (active != null) {
            Button(onClick = { nav.push(Screen.Production(active.id)) }, modifier = Modifier.fillMaxWidth().height(56.dp).testTag("continue_run")) {
                Text("Devam eden üretime dön", fontSize = 17.sp)
            }
        } else {
            Button(
                enabled = !starting && steps.isNotEmpty(),
                onClick = {
                    starting = true
                    scope.launch {
                        val id = com.briochelab.app.data.Production(ctx.applicationContext, repo).start(versionId)
                        starting = false
                        nav.push(Screen.Production(id))
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp).testTag("start_run")
            ) { Text("Üretimi başlat (yeni deneme " + (r?.trialPrefix?.ifBlank { "BL" } ?: "BL") + "-…)", fontSize = 17.sp) }
            if (steps.isEmpty()) Hint("Bu sürümde üretim protokolü yok.")
        }

        SectionTitle("Özet")
        CalcRow("Toplam hamur (formül)", Fmt.num(st.dough, 2) + " g", "Cila ve pişirme sonrası sürme hariç.")
        CalcRow("Toplam un (%100)", Fmt.num(st.flour, 2) + " g", "Tangzhong ve poolish unu dahil; her gram bir kez sayılır.")
        CalcRow(
            "Adet", if (split == null) "—" else split.whole.toString() + " adet × " + Fmt.num(v.targetPieceG, 0) + " g",
            if (split == null) null else "Teorik " + Fmt.num(split.theoretical, 2) + " · kalan " + Fmt.num(split.remnantG, 1) + " g" +
                (if (v.lossPct == null) " · kase/bolme kaybı girilmedi (%0)" else "")
        )
        val pg = v.targetPieceG
        if (pg != null) {
            CalcRow("Beklenen pişmiş ağırlık", Fmt.num(pg * 0.88, 1) + "–" + Fmt.num(pg * 0.90, 1) + " g", "Tahmini %10–12 pişirme kaybıyla; kendi ölçümünle doğrula.")
        }
        CalcRow("Tereyağı / şeker / yumurta", Fmt.pct(st.butterPct, 1) + " / " + Fmt.pct(st.sugarPct, 1) + " / " + Fmt.pct(st.eggPct, 1))
        CalcRow("Süt / tahmini etkin hidrasyon", Fmt.pct(st.milkPct, 1) + " / " + Fmt.pct(st.waterPct, 1), if (st.waterComplete) "Süt %87, yumurta %75, sarı %50, tereyağı %16 su varsayımıyla." else "Bazı malzemelerin su oranı bilinmiyor.")
        if (steps.isNotEmpty()) CalcRow("Süre", timeText(steps))

        SectionTitle("Malzemeler")
        val groups = ings.groupBy { it.component.ifBlank { "Hamur" } }
        for ((comp, list) in groups) {
            CardBox(tint = if (list.all { !it.inFormula }) Color(0xFFF4F4F4) else null) {
                Text(comp, fontWeight = FontWeight.Bold, color = Brown, fontSize = 15.sp)
                for (i in list) {
                    BigIngredientRow(
                        i.name, i.grams, if (i.inFormula) Calc.bakerPercent(i.grams, st.flour) else null,
                        if (!i.inFormula) "Formül dışı (maliyete dahil)" else if (i.category == com.briochelab.app.calc.Cat.EGG && i.name.contains("Tam")) "≈ " + Fmt.num(i.grams / 50.0, 1) + " orta yumurta (kabuksuz ≈50 g)" else null
                    )
                }
            }
        }

        val p = profile
        if (p != null) {
            SectionTitle("Reçetenin amacı ve hedefi")
            InfoLine("Geliştirme amacı", p.purpose)
            InfoLine("Hedef doku ve aroma", p.targetTexture)
            InfoLine("Kullanılan teknikler", p.techniques)
            InfoLine("Beklenen avantajlar", p.advantages)
            InfoLine("Olası riskler", p.risks)
            InfoLine("Kanıt düzeyi", p.evidence)
        }

        SectionTitle("Üretim protokolü (" + steps.size + " adım)")
        OutlinedButton(onClick = { showSteps = !showSteps }, modifier = Modifier.fillMaxWidth()) {
            Text(if (showSteps) "Adımları gizle" else "Adımları önizle")
        }
        if (showSteps) {
            for ((stage, list) in steps.groupBy { it.stage }) {
                Text("Aşama " + stage + " – " + list.first().stageTitle, fontWeight = FontWeight.Bold, color = Brown, modifier = Modifier.padding(top = 6.dp))
                for (s in list) {
                    Text("• " + s.title + (if (s.timerMin != null) "  (" + LabCalc.minutesText(s.timerMin, s.timerMax) + ")" else "") +
                        (if (s.dayOffset < 0) " · önceki gün" else "") + (if (s.optional) " · isteğe bağlı" else ""), fontSize = 13.sp)
                }
            }
        }

        SectionTitle("Maliyet (bu parti, 500 g un)")
        val cost = Calc.cost(cings, null, com.briochelab.app.calc.ExtraCosts())
        val formulaCost = Calc.cost(cings.filter { it.inFormula }, null, com.briochelab.app.calc.ExtraCosts())
        val surface = if (cost.materialTotal != null && formulaCost.materialTotal != null) cost.materialTotal - formulaCost.materialTotal else null
        if (cost.materialTotal == null) Warn("Fiyatı bilinmeyen: " + cost.missingPrices.joinToString(", ") + ". Fiyat listesinden ekle.")
        CalcRow("Partinin hammadde maliyeti", Fmt.tl(cost.materialTotal), "Cila/sürme dahil. Bilinen kısım: " + Fmt.tl(cost.materialPartial))
        CalcRow("1 adet (" + Fmt.num(v.targetPieceG, 0) + " g)", if (split == null || cost.materialTotal == null || split.whole == 0) "—" else Fmt.tl(cost.materialTotal / split.whole))
        NumberEdit("Kase/bölme kaybı", handling, { handling = it }, suffix = "%", max = 50.0, stateKey = "h$versionId")
        NumberEdit("Pişirme kaybı (tahmin; ölçünce güncelle)", bakeLoss, { bakeLoss = it }, suffix = "%", max = 50.0, stateKey = "b$versionId")
        NumberEdit("Üretim firesi", scrap, { scrap = it }, suffix = "%", max = 50.0, stateKey = "s$versionId")
        val fc = formulaCost.materialTotal
        if (fc != null) {
            val perPieceSurface = if (surface != null && split != null && split.whole > 0) surface / split.whole else 0.0
            for (portion in listOf(100.0, 110.0, 120.0)) {
                val pc = LabCalc.portionCost(fc, st.dough, portion, handling ?: 0.0, bakeLoss ?: 0.0, scrap ?: 0.0, perPieceSurface)
                if (pc != null) {
                    CalcRow(
                        Fmt.num(portion, 0) + " g hamur porsiyon", Fmt.tl(pc.sellableCost),
                        "Hamur maliyeti " + Fmt.tl(pc.doughCost) + " · pişmiş ≈ " + Fmt.num(pc.bakedG, 1) + " g · fire dahil satılabilir adet başı (yalnızca hammadde)"
                    )
                }
            }
        }
        val used = ings.mapNotNull { priceMap[it.priceKey] }.distinctBy { it.key }
        if (used.isNotEmpty()) {
            Text("Kullanılan fiyatlar", fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 6.dp))
            for (pe in used) {
                Text("• " + pe.label + ": " + (if (pe.price == null) "—" else Fmt.num(pe.price, 2) + (if (pe.unit == "ADET") " TL/adet" else " TL/kg")) +
                    " · " + pe.source + (if (pe.checkedAt != null) " · kontrol " + Util.date(pe.checkedAt) else " · tarih yok"), fontSize = 12.sp)
            }
            TextButton(onClick = { nav.push(Screen.Prices) }) { Text("Fiyatları güncelle") }
        }
        Hint("İşçilik ve enerji için: Hesaplayıcılar > Birim maliyet. Fiyatlar otomatik güncellenmez.")

        SectionTitle("Bu sürümle yapılan denemeler (" + myExps.size + ")")
        for (e in myExps) {
            ClickableCard(onClick = { nav.push(Screen.ExperimentDetail(e.id)) }) {
                Text(expTitle(e), fontWeight = FontWeight.Bold)
                Text(Util.date(e.date) + " · " + Util.statusLabel(e.status), fontSize = 12.sp)
            }
        }

        SectionTitle("Sürüm işlemleri")
        OutlinedButton(onClick = { nav.push(Screen.VersionEdit(versionId)) }, modifier = Modifier.fillMaxWidth()) { Text("Malzemeleri / sürümü düzenle") }
        OutlinedButton(onClick = { r?.let { nav.push(Screen.RecipeDetail(it.id)) } }, modifier = Modifier.fillMaxWidth()) { Text("Sürümler ve yeni sürüme kopyalama") }
        OutlinedButton(onClick = { copyAsk = true }, modifier = Modifier.fillMaxWidth()) { Text("Bu sürümü yeni bir reçeteye kopyala") }
        Spacer8()
    }

    if (copyAsk) {
        var name by remember { mutableStateOf((r?.name ?: "Reçete") + " – kendi sürümüm") }
        var prefix by remember { mutableStateOf("") }
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { copyAsk = false },
            title = { Text("Yeni reçeteye kopyala") },
            text = {
                Column {
                    TextEdit("Yeni reçete adı", name, { name = it })
                    TextEdit("Deneme kodu öneki (ör. BL2)", prefix, { prefix = it })
                    Hint("Malzemeler, protokol adımları ve açıklamalar kopyalanır. Eski reçete ve denemeleri değişmez.")
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    copyAsk = false
                    scope.launch {
                        val rid = repo.copyToNewRecipe(versionId, name, prefix)
                        if (rid != null) nav.push(Screen.RecipeDetail(rid))
                    }
                }) { Text("Kopyala") }
            },
            dismissButton = { TextButton(onClick = { copyAsk = false }) { Text("Vazgeç") } }
        )
    }
}

@Composable
fun InfoLine(title: String, body: String) {
    if (body.isBlank()) return
    Text(title, fontSize = 12.sp, color = Color(0xFF6B6B6B), modifier = Modifier.padding(top = 4.dp))
    Text(body, fontSize = 15.sp)
}

// =============================================================================================
// Alisveris listesi
// =============================================================================================

@Composable
fun ShoppingScreen() {
    val repo = LocalRepo.current
    val dao = repo.dao
    val ctx = LocalContext.current
    val recipes by rememberFlow(emptyList<Recipe>()) { dao.recipes() }
    val versions by rememberFlow(emptyList<RecipeVersion>()) { dao.allVersions() }
    val ings by rememberFlow(emptyList<Ingredient>()) { dao.allIngredients() }

    Page {
        Hint("Fiyatlar " + Shopping.CHECKED + " tarihinde elle kontrol edildi; otomatik güncellenmez. Bağlantıyı açıp güncel fiyatı kontrol et. 'Elinde yoksa' yazan ekipmanı zaten varsa alma.")
        SectionTitle("Ortak malzeme ihtiyacı (3 reçeteden birer parti)")
        val lab = recipes.filter { it.trialPrefix in listOf("AK", "ZL", "MX") }
        val vids = lab.mapNotNull { latestVersion(it, versions)?.id }.toSet()
        val need = ings.filter { it.versionId in vids }.groupBy { it.priceKey.ifBlank { it.name } }
        if (need.isEmpty()) Hint("Ar-Ge reçeteleri bulunamadı.")
        for ((key, list) in need.toSortedMap()) {
            val label = when (key) {
                "UN_KRUVASAN" -> "Un"
                "SUT" -> "Süt"
                "SU" -> "Su"
                "MAYA" -> "Maya"
                "SUT_TOZU" -> "Yağsız süt tozu"
                "TEREYAGI" -> "Tereyağı"
                "SEKER" -> "Şeker"
                "TUZ" -> "Tuz"
                "YUMURTA" -> "Tam yumurta (kabuksuz)"
                "YUMURTA_SARISI" -> "Yumurta sarısı"
                else -> key
            }
            BigIngredientRow(label, list.sumOf { it.grams }, null, list.joinToString(", ") { lab.firstOrNull { r -> latestVersion(r, versions)?.id == it.versionId }?.trialPrefix ?: "" }.split(", ").distinct().joinToString(" + "))
        }
        Hint("Yumurta: tam yumurta + sarı ≈ 4–5 orta yumurta. Su ihmal edilebilir maliyettedir.")

        for (cat in listOf("A", "B", "C")) {
            SectionTitle(
                when (cat) {
                    "A" -> "A. Kesinlikle gerekli"
                    "B" -> "B. Kaliteyi artırır (ilk deneme için zorunlu değil)"
                    else -> "C. Profesyonel üretime geçerken"
                }
            )
            for (it in Shopping.items.filter { x -> x.cat == cat }) {
                CardBox(modifier = Modifier.testTag("shop_" + it.name)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(it.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Brown, modifier = Modifier.weight(1f))
                        Text(if (it.owned) "Elinde var ✓" else if (it.required) (if (it.ifMissing) "Elinde yoksa" else "Zorunlu") else "İsteğe bağlı", fontSize = 11.sp, color = if (it.owned) Color(0xFF3B7D3B) else CalcInk, fontWeight = if (it.owned) FontWeight.Bold else FontWeight.Normal)
                    }
                    Text(it.brand + " · " + it.pack, fontSize = 13.sp)
                    Text(it.priceText, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    InfoLine("Neden", it.why)
                    InfoLine("Reçetede", it.usedFor)
                    InfoLine("Alternatif", it.alternative)
                    Text("Doğrulama: " + it.verification, fontSize = 11.sp, color = Color(0xFF6B6B6B))
                    if (it.url.isNotBlank()) {
                        TextButton(onClick = {
                            try {
                                ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(it.url)))
                            } catch (e: Exception) {
                            }
                        }) { Text("Satın alma sayfasını aç") }
                    } else {
                        Text("Bağlantı yok", fontSize = 11.sp, color = Color(0xFF6B6B6B))
                    }
                }
            }
        }
        SectionTitle("Toplam (A kategorisi)")
        CalcRow("Malzemeler", Fmt.tl(Shopping.requiredTotal(false)), "Süt, yumurta, şeker, tuz hariç (fiyat doğrulanmadı). Tereyağı TZOB ortalamasıyla.")
        CalcRow("Ekipman (elinde yoksa)", Fmt.tl(Shopping.requiredTotal(true)), "Fiyatı bilinmeyen: " + Shopping.unpricedRequired().filter { n -> Shopping.items.first { it.name == n }.equipment }.joinToString(", "))
        Spacer8()
    }
}

// =============================================================================================
// 0 / 24 / 48 saat testi
// =============================================================================================

private val storageOptions = listOf("PE poşet, oda sıcaklığı", "Kapalı kap, oda sıcaklığı", "Kağıt torba, oda sıcaklığı", "Diğer")

@Composable
fun StalingScreen(expId: Long) {
    val repo = LocalRepo.current
    val dao = repo.dao
    val saver = rememberAutoSaver()
    val checks by rememberFlow<List<StalingCheck>?>(null, expId) { dao.stalingOf(expId) }
    val exp by rememberFlow<Experiment?>(null, expId) { dao.experiment(expId) }
    val list = checks
    if (list == null) {
        Page { Text("Yükleniyor…") }
        return
    }
    val byHour = remember(expId) { mutableStateOf(list.associateBy { it.hourMark }) }
    val local = byHour.value

    /** Guncel durumu cagri aninda okur; ardisik hizli degisiklikler birbirini ezmez. */
    fun upd(h: Int, f: (StalingCheck) -> StalingCheck) {
        val base = byHour.value[h] ?: StalingCheck(experimentId = expId, hourMark = h, measuredAt = AppClock.now())
        val n = f(base).let { if (it.storage.isBlank()) it.copy(storage = storageOptions[0]) else it }
        byHour.value = byHour.value + (h to n)
        saver.save { dao.upsertStaling(n) }
    }

    Page {
        Text((exp?.code ?: "") + " · 0/24/48 saat testi", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Brown)
        Hint("Aynı partiden 3 ekmek ayır. Hepsini aynı saklama yöntemi ve ortamda tut. Sıkıştırma: alt yarıyı düz zemine koy, üstüne düz plaka + 500 g ağırlık koy; 30 sn sonra yüksekliği ölç, ağırlığı kaldırıp 60 sn sonra tekrar ölç.")
        val base = local[0]
        for (h in listOf(0, 24, 48)) {
            val c = local[h] ?: StalingCheck(experimentId = expId, hourMark = h, measuredAt = AppClock.now())
            CardBox(modifier = Modifier.testTag("staling_$h")) {
                Text("$h. saat", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Brown)
                DropdownField("Saklama yöntemi", storageOptions, storageOptions.indexOf(c.storage).let { if (it < 0) 0 else it }, { i ->
                    upd(h) { x -> x.copy(storage = storageOptions[i], measuredAt = AppClock.now()) }
                })
                NumberEdit("Ortam sıcaklığı", c.ambientC, { upd(h) { x -> x.copy(ambientC = it) } }, suffix = "°C", stateKey = "a$h", modifier = Modifier.testTag("st_amb_$h"))
                NumberEdit("Ekmek ağırlığı", c.weightG, { upd(h) { x -> x.copy(weightG = it) } }, suffix = "g", stateKey = "w$h", modifier = Modifier.testTag("st_w_$h"))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Column(Modifier.weight(1f)) { NumberEdit("Yükseklik", c.heightMm, { upd(h) { x -> x.copy(heightMm = it) } }, suffix = "mm", stateKey = "h$h", modifier = Modifier.testTag("st_h_$h")) }
                    Column(Modifier.weight(1f)) { NumberEdit("Yük altında", c.loadedMm, { upd(h) { x -> x.copy(loadedMm = it) } }, suffix = "mm", stateKey = "l$h", modifier = Modifier.testTag("st_l_$h")) }
                    Column(Modifier.weight(1f)) { NumberEdit("60 sn sonra", c.afterMm, { upd(h) { x -> x.copy(afterMm = it) } }, suffix = "mm", stateKey = "f$h", modifier = Modifier.testTag("st_f_$h")) }
                }
                ScoreRow("Yumuşaklık (1–10)", c.softness, { upd(h) { x -> x.copy(softness = it) } }, tagKey = "st_soft_$h")
                TextEdit("Görsel/doku notu", c.visual, { upd(h) { x -> x.copy(visual = it) } }, stateKey = "v$h")
                val res = LabCalc.staling(base?.weightG, c.weightG, c.heightMm, c.loadedMm, c.afterMm)
                CalcRow("Sıkışma / geri dönüş", Fmt.pct(res.deformPct, 1) + " / " + Fmt.pct(res.recoveryPct, 1), "Geri dönüş ≥%85 hedef; <%70 hamurumsu iç belirtisi.")
                if (h > 0) {
                    CalcRow("0. saate göre ağırlık kaybı", Fmt.pct(res.weightLossPct, 2), "Hedef 24. saatte ≤%1,5", )
                    val b = base
                    if (b != null && local[h] != null) {
                        val sameStorage = b.storage == c.storage
                        val sameTemp = b.ambientC == null || c.ambientC == null || Math.abs(b.ambientC - c.ambientC) <= 2.0
                        if (!sameStorage || !sameTemp) Warn("Saklama koşulları 0. saatten farklı. Bu ölçüm 0. saatle doğrudan karşılaştırılmamalı.")
                    }
                }
            }
        }
        Warn("Gıda güvenliği: Bu test yumuşaklık içindir. Küf, ip (rope) veya bakteri her zaman gözle/kokuyla fark edilmez; görsel kontrol güvenlik garantisi değildir. Koruyucusuz ekmek oda sıcaklığında genelde 2–3 gün içinde tüketilmeli; daha uzun saklama gerekiyorsa soğuduktan hemen sonra dondur. Satış için raf ömrünü laboratuvarda doğrulat.")
        Spacer8()
    }
}

// =============================================================================================
// Ar-Ge karsilastirma
// =============================================================================================

@Composable
fun Bar(label: String, value: Double?, max: Double, text: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 12.sp, modifier = Modifier.width(90.dp), maxLines = 1)
        Box(Modifier.weight(1f).height(18.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFFEFE7DD))) {
            val f = if (value == null || max <= 0.0) 0f else (value / max).toFloat().coerceIn(0f, 1f)
            Box(Modifier.fillMaxWidth(f).height(18.dp).background(Brown))
        }
        Text(text, fontSize = 12.sp, modifier = Modifier.width(56.dp).padding(start = 4.dp))
    }
}

@Composable
fun LabCompareScreen() {
    val repo = LocalRepo.current
    val nav = LocalNav.current
    val dao = repo.dao
    val recipes by rememberFlow(emptyList<Recipe>()) { dao.recipes() }
    val versions by rememberFlow(emptyList<RecipeVersion>()) { dao.allVersions() }
    val profiles by rememberFlow(emptyList<RecipeProfile>()) { dao.allProfiles() }
    val ings by rememberFlow(emptyList<Ingredient>()) { dao.allIngredients() }
    val steps by rememberFlow(emptyList<ProtocolStep>()) { dao.allSteps() }
    val exps by rememberFlow(emptyList<Experiment>()) { dao.experiments() }
    val evals by rememberFlow(emptyList<SensoryEvaluation>()) { dao.allEvaluations() }
    val stal by rememberFlow(emptyList<StalingCheck>()) { dao.allStaling() }
    val ms by rememberFlow(emptyList<ProcessMeasurement>()) { dao.allMeasurements() }

    val lab = recipes.filter { isLabRecipe(it, versions, profiles) }.sortedBy { it.code }
    val evalBy = evals.associateBy { it.experimentId }

    fun soft24(e: Experiment): Int? = stal.firstOrNull { it.experimentId == e.id && it.hourMark == 24 }?.softness ?: evalBy[e.id]?.nextDaySoft

    fun prio(e: Experiment): Pair<Double?, Int> {
        val ev = evalBy[e.id]
        return LabCalc.priorityScore(
            mapOf("soft24" to soft24(e), "crumb" to ev?.crumb, "butterTaste" to ev?.butterTaste, "slicing" to ev?.slicing, "sauce" to ev?.sauce)
        )
    }

    Page {
        Hint("Sıralama yalnızca genel puana göre yapılmaz. Öncelik puanı ağırlıkları: ertesi gün yumuşaklık ×5, lifli yapı ×4, tereyağı tadı ×3, kesilebilirlik ×2, sos dayanımı ×1. Eksik ölçüt ağırlıktan düşer ve kaç ölçüt kullanıldığı gösterilir.")
        SectionTitle("Reçeteler")
        for (r in lab) {
            val v = latestVersion(r, versions) ?: continue
            val vi = ings.filter { it.versionId == v.id }.map { Logic.toCIng(it) }
            val st = LabCalc.stats(vi, com.briochelab.app.calc.Cat.defaultWater)
            val vs = steps.filter { it.versionId == v.id }
            val vexps = exps.filter { e -> versions.any { it.id == e.versionId && it.recipeId == r.id } }
            val baked = vexps.mapNotNull { e -> ms.firstOrNull { it.experimentId == e.id && it.fieldKey == "bakedWeight" }?.numValue }
            CardBox(modifier = Modifier.testTag("cmp_recipe_" + r.trialPrefix)) {
                Text(r.name, fontWeight = FontWeight.Bold, color = Brown)
                Text(
                    "Hamur " + Fmt.num(st.dough, 2) + " g · porsiyon " + Fmt.num(v.targetPieceG, 0) + " g · pişmiş " +
                        (if (baked.isEmpty()) "≈" + Fmt.num((v.targetPieceG ?: 0.0) * 0.89, 0) + " g (tahmin)" else Fmt.num(baked.average(), 1) + " g (ölçülen ort.)"),
                    fontSize = 13.sp
                )
                Text("Yağ (tereyağı) " + Fmt.pct(st.butterPct, 1) + " · şeker " + Fmt.pct(st.sugarPct, 1) + " · yumurta " + Fmt.pct(st.eggPct, 1) + " · sıvı (etkin) " + Fmt.pct(st.waterPct, 1), fontSize = 13.sp, color = CalcInk)
                if (vs.isNotEmpty()) Text(timeText(vs), fontSize = 12.sp)
                val ps = vexps.mapNotNull { prio(it).first }
                Text("Deneme: " + vexps.size + (if (ps.isEmpty()) " · öncelik puanı yok" else " · ort. öncelik puanı " + Fmt.num(ps.average(), 1) + "/10"), fontSize = 13.sp)
            }
        }
        SectionTitle("Grafik: tereyağı ve şeker (%)")
        for (r in lab) {
            val v = latestVersion(r, versions) ?: continue
            val st = LabCalc.stats(ings.filter { it.versionId == v.id }.map { Logic.toCIng(it) }, com.briochelab.app.calc.Cat.defaultWater)
            Bar(r.trialPrefix.ifBlank { r.code } + " yağ", st.butterPct, 25.0, Fmt.pct(st.butterPct, 0))
            Bar(r.trialPrefix.ifBlank { r.code } + " şeker", st.sugarPct, 25.0, Fmt.pct(st.sugarPct, 0))
        }

        SectionTitle("Denemeler")
        val labVids = lab.flatMap { r -> versions.filter { it.recipeId == r.id }.map { it.id } }.toSet()
        val labExps = exps.filter { it.versionId in labVids }.sortedByDescending { prio(it).first ?: -1.0 }
        if (labExps.isEmpty()) Hint("Henüz Ar-Ge denemesi yok. Bir reçetede 'Üretimi başlat' ile ilk denemeyi oluştur.")
        for (e in labExps) {
            val ev = evalBy[e.id]
            val (ps, n) = prio(e)
            ClickableCard(onClick = { nav.push(Screen.ExperimentDetail(e.id)) }, modifier = Modifier.testTag("cmp_exp_" + e.code)) {
                Text(expTitle(e), fontWeight = FontWeight.Bold)
                Text("Öncelik puanı: " + (if (ps == null) "—" else Fmt.num(ps, 1) + "/10") + " (" + n + "/5 ölçüt)", color = Brown, fontWeight = FontWeight.Medium)
                Text(
                    "Yumuşaklık " + scoreText(ev?.softness) + " · elastikiyet " + scoreText(ev?.elasticity) + " · aroma " + scoreText(ev?.aroma) +
                        " · 24 s yumuşaklık " + scoreText(soft24(e)), fontSize = 12.sp, color = CalcInk
                )
                Bar("24 s yumuşak", soft24(e)?.toDouble(), 10.0, scoreText(soft24(e)))
                Bar("Öncelik", ps, 10.0, if (ps == null) "—" else Fmt.num(ps, 1))
            }
        }
        if (labExps.size >= 2) {
            OutlinedButton(onClick = { nav.push(Screen.Compare(labExps.take(4).map { it.id })) }, modifier = Modifier.fillMaxWidth()) {
                Text("Ayrıntılı yan yana karşılaştırma (en fazla 4)")
            }
        }
        val crit = Criteria.all.size
        Hint("Tüm ölçütler (" + crit + ") deney ekranındaki Değerlendirme sekmesinde puanlanır.")
        Spacer8()
    }
}

// =============================================================================================
// Hesaplayicilar
// =============================================================================================

@Composable
fun CalculatorsScreen() {
    var target by remember { mutableStateOf<Double?>(25.0) }
    var flourT by remember { mutableStateOf<Double?>(null) }
    var roomT by remember { mutableStateOf<Double?>(null) }
    var friction by remember { mutableStateOf<Double?>(12.0) }
    var prefT by remember { mutableStateOf<Double?>(null) }
    var measured by remember { mutableStateOf<Double?>(null) }
    var liquidUsed by remember { mutableStateOf<Double?>(null) }
    var tzFlour by remember { mutableStateOf<Double?>(500.0) }
    var tzPct by remember { mutableStateOf<Double?>(5.0) }
    var tzRatio by remember { mutableStateOf<Double?>(5.0) }
    var dough by remember { mutableStateOf<Double?>(null) }
    var piece by remember { mutableStateOf<Double?>(90.0) }
    var loss by remember { mutableStateOf<Double?>(null) }
    var before by remember { mutableStateOf<Double?>(null) }
    var after by remember { mutableStateOf<Double?>(null) }
    var bpFlour by remember { mutableStateOf<Double?>(500.0) }
    var bpIng by remember { mutableStateOf<Double?>(null) }
    var unitMat by remember { mutableStateOf<Double?>(null) }
    var labor by remember { mutableStateOf<Double?>(null) }
    var energy by remember { mutableStateOf<Double?>(null) }
    var count by remember { mutableStateOf<Double?>(null) }

    Page {
        SectionTitle("Su / süt sıcaklığı")
        Hint("Hamurun hedef sıcaklığına ulaşmak için kullanacağın sütün/suyun sıcaklığı. Ön hamur (poolish) varsa onun sıcaklığını da gir. Sürtünme: mikserin hamuru ısıtması (başlangıç 12 °C; kendi değerini aşağıdan hesapla).")
        NumberEdit("Hedef hamur sıcaklığı", target, { target = it }, suffix = "°C", stateKey = "c1")
        NumberEdit("Un sıcaklığı", flourT, { flourT = it }, suffix = "°C", stateKey = "c2")
        NumberEdit("Ortam sıcaklığı", roomT, { roomT = it }, suffix = "°C", stateKey = "c3")
        NumberEdit("Mikser sürtünme etkisi", friction, { friction = it }, suffix = "°C", stateKey = "c4")
        NumberEdit("Ön hamur sıcaklığı (yoksa boş)", prefT, { prefT = it }, suffix = "°C", stateKey = "c5")
        val t = target
        val f = flourT
        val rm = roomT
        val fr = friction
        if (t != null && f != null && rm != null && fr != null) {
            val w = LabCalc.liquidTemp(t, f, rm, fr, prefT)
            CalcRow("Kullanılacak sıvı sıcaklığı", Fmt.num(w, 1) + " °C", if (w < 2.0) "Çok düşük: sütü buzdolabından soğuk kullan ve gerekirse un/kazanı soğut." else "Yaklaşık bir fırıncı kuralıdır; denemelerle kalibre et.")
        }
        Text("Sürtünme etkisini hesapla", fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 6.dp))
        NumberEdit("Ölçülen hamur sıcaklığı", measured, { measured = it }, suffix = "°C", stateKey = "c6")
        NumberEdit("Kullanılan sıvının sıcaklığı", liquidUsed, { liquidUsed = it }, suffix = "°C", stateKey = "c7")
        val ms = measured
        val lu = liquidUsed
        if (ms != null && f != null && rm != null && lu != null) {
            CalcRow("Mikserinin sürtünme etkisi", Fmt.num(LabCalc.friction(ms, f, rm, lu, prefT), 1) + " °C", "Bu değeri yukarıdaki kutuya yaz.")
        }

        SectionTitle("Tangzhong")
        NumberEdit("Toplam un (reçetenin %100'ü)", tzFlour, { tzFlour = it }, suffix = "g", stateKey = "t1")
        NumberEdit("Haşlanacak un oranı", tzPct, { tzPct = it }, suffix = "%", max = 49.0, stateKey = "t2")
        NumberEdit("Sıvı oranı (1 : x)", tzRatio, { tzRatio = it }, stateKey = "t3")
        val tz = LabCalc.tangzhong(tzFlour ?: 0.0, tzPct ?: 0.0, tzRatio ?: 0.0)
        if (tz != null) {
            CalcRow("Tangzhong", Fmt.num(tz.first, 1) + " g un + " + Fmt.num(tz.second, 1) + " g süt", "Bu un ve süt reçetenin toplamından düşülür; iki kez sayılmaz. Ana hamur unu = " + Fmt.num((tzFlour ?: 0.0) - tz.first, 1) + " g.")
        }

        SectionTitle("Porsiyon / adet")
        NumberEdit("Toplam hamur", dough, { dough = it }, suffix = "g", stateKey = "p1")
        NumberEdit("Parça gramajı", piece, { piece = it }, suffix = "g", stateKey = "p2")
        NumberEdit("Kase/bölme kaybı (boşsa %0)", loss, { loss = it }, suffix = "%", max = 50.0, stateKey = "p3")
        val dg = dough
        val pc = piece
        if (dg != null && pc != null) {
            val sp = LabCalc.split(dg, pc, loss)
            if (sp != null) CalcRow("Adet", sp.whole.toString() + " adet", "Teorik " + Fmt.num(sp.theoretical, 2) + " · kalan " + Fmt.num(sp.remnantG, 1) + " g")
        }

        SectionTitle("Pişirme kaybı")
        NumberEdit("Pişirme öncesi parça", before, { before = it }, suffix = "g", stateKey = "k1")
        NumberEdit("Pişirme sonrası (soğuk)", after, { after = it }, suffix = "g", stateKey = "k2")
        val b = before
        val a = after
        if (b != null && a != null && b > 0.0) CalcRow("Pişirme kaybı", Fmt.pct((b - a) / b * 100.0, 2), "Hedef aralık yaklaşık %10–12.")

        SectionTitle("Fırıncı yüzdesi")
        NumberEdit("Toplam un", bpFlour, { bpFlour = it }, suffix = "g", stateKey = "b1")
        NumberEdit("Malzeme", bpIng, { bpIng = it }, suffix = "g", stateKey = "b2")
        val bp = Calc.bakerPercent(bpIng ?: -1.0, bpFlour ?: 0.0)
        CalcRow("Fırıncı yüzdesi", Fmt.pct(bp, 2))

        SectionTitle("Birim maliyet (işçilik ve enerji dahil)")
        NumberEdit("Adet başı hammadde", unitMat, { unitMat = it }, suffix = "₺", stateKey = "m1")
        NumberEdit("Günlük işçilik", labor, { labor = it }, suffix = "₺", stateKey = "m2")
        NumberEdit("Günlük enerji", energy, { energy = it }, suffix = "₺", stateKey = "m3")
        NumberEdit("Günlük satılabilir adet", count, { count = it }, suffix = "adet", stateKey = "m4")
        val um = unitMat
        val cnt = count
        if (um != null && cnt != null && cnt > 0.0) {
            CalcRow("Birim maliyet", Fmt.tl(um + ((labor ?: 0.0) + (energy ?: 0.0)) / cnt), "Kira ve genel gider hariç. Örnek: 2 kişi × 2.500 TL ve 225 TL enerjiyle 500 adette ≈ +10,45 TL/adet.")
        }
        Spacer8()
    }
}

// =============================================================================================
// Fiyat listesi
// =============================================================================================

@Composable
fun PricesScreen() {
    val repo = LocalRepo.current
    val dao = repo.dao
    val saver = rememberAutoSaver()
    val prices by rememberFlow<List<PriceEntry>?>(null) { dao.prices() }
    val list = prices
    Page {
        Hint("Fiyatı değiştirdiğinde kontrol tarihi bugüne güncellenir. Reçete satırında ayrı fiyat girilmişse o fiyat önceliklidir.")
        if (list == null) {
            Text("Yükleniyor…")
            return@Page
        }
        for (p in list) {
            CardBox {
                Text(p.label, fontWeight = FontWeight.Bold, color = Brown)
                NumberEdit(if (p.unit == "ADET") "Fiyat (adet, ≈" + Fmt.num(p.unitGrams, 0) + " g)" else "Fiyat", p.price, { v ->
                    saver.save { dao.upsertPrice(p.copy(price = v, checkedAt = AppClock.now(), source = "Elle girildi")) }
                }, suffix = if (p.unit == "ADET") "₺/adet" else "₺/kg", stateKey = p.key)
                Text("Kaynak: " + p.source + (if (p.checkedAt != null) " · kontrol " + Util.date(p.checkedAt) else " · tarih yok"), fontSize = 12.sp)
                if (p.note.isNotBlank()) Text(p.note, fontSize = 11.sp, color = Color(0xFF6B6B6B))
            }
        }
        Spacer8()
    }
}
