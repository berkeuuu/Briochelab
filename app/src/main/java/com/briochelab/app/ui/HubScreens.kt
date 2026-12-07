package com.briochelab.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.briochelab.app.calc.Fmt
import com.briochelab.app.calc.LabCalc
import com.briochelab.app.data.Experiment
import com.briochelab.app.data.Ingredient
import com.briochelab.app.data.Logic
import com.briochelab.app.data.ProductionRun
import com.briochelab.app.data.ProtocolStep
import com.briochelab.app.data.Recipe
import com.briochelab.app.data.RecipeVersion
import com.briochelab.app.data.RunTimer
import com.briochelab.app.data.Util
import kotlinx.coroutines.launch

/** Reçete kartinda tek satirlik ozet: adet, gramaj, yag/seker/yumurta. */
fun recipeSummary(v: RecipeVersion?, ings: List<Ingredient>): String? {
    if (v == null) return null
    val vi = ings.filter { it.versionId == v.id }
    if (vi.none { it.grams > 0.0 }) return null
    val st = LabCalc.stats(vi.map { Logic.toCIng(it) }, com.briochelab.app.calc.Cat.defaultWater)
    val sp = v.targetPieceG?.let { LabCalc.split(st.dough, it, v.lossPct) }
    val head = if (sp != null) sp.whole.toString() + " × " + Fmt.num(v.targetPieceG, 0) + " g" else "Hamur " + Fmt.num(st.dough, 0) + " g"
    return head + " · tereyağı " + Fmt.pct(st.butterPct, 0) + " · şeker " + Fmt.pct(st.sugarPct, 0) + " · yumurta " + Fmt.pct(st.eggPct, 0)
}

// =============================================================================================
// Reçeteler sekmesi
// =============================================================================================

@Composable
fun RecipesScreen() {
    val repo = LocalRepo.current
    val nav = LocalNav.current
    val dao = repo.dao
    val scope = rememberCoroutineScope()
    val recipes by rememberFlow(emptyList<Recipe>()) { dao.recipes() }
    val versions by rememberFlow(emptyList<RecipeVersion>()) { dao.allVersions() }
    val ings by rememberFlow(emptyList<Ingredient>()) { dao.allIngredients() }
    val steps by rememberFlow(emptyList<ProtocolStep>()) { dao.allSteps() }
    val runs by rememberFlow(emptyList<ProductionRun>()) { dao.activeRuns() }
    var q by remember { mutableStateOf("") }
    var showNew by remember { mutableStateOf(false) }
    val withSteps = steps.map { it.versionId }.toSet()

    Page {
        if (runs.isNotEmpty()) {
            ClickableCard(onClick = { nav.tab(Screen.ProductionHub) }, tint = BrownLight, modifier = Modifier.testTag("goto_runs")) {
                Text("Devam eden üretim: " + runs.size, fontWeight = FontWeight.Bold, color = Brown)
                Text("Üretim sekmesine git ▶", fontSize = 13.sp)
            }
        }
        if (recipes.size > 6) TextEdit("Reçete ara", "", { q = it })
        val shown = recipes.filter {
            q.isBlank() || it.name.contains(q, ignoreCase = true) || it.code.contains(q, ignoreCase = true) || it.description.contains(q, ignoreCase = true)
        }.sortedWith(compareBy<Recipe>({ r -> if (versions.any { it.recipeId == r.id && it.id in withSteps }) 0 else 1 }, { it.code }))
        if (recipes.isEmpty()) {
            CardBox(tint = BrownLight) {
                Text("Henüz reçete yok", fontWeight = FontWeight.Bold)
                BodyText("Aşağıdan yeni reçete oluştur ya da Araçlar > 'Hazır Ar-Ge reçetelerini ekle' ile Akali, Zula ve Signature reçetelerini yükle.")
            }
        }
        for (r in shown) {
            val v = latestVersion(r, versions)
            val guided = v != null && v.id in withSteps
            ClickableCard(
                onClick = { if (v != null) nav.push(Screen.LabRecipe(v.id)) else nav.push(Screen.RecipeDetail(r.id)) },
                modifier = Modifier.testTag("recipe_" + r.code)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(r.name, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Brown, modifier = Modifier.weight(1f))
                    if (v != null) Text("v" + v.versionNo, fontSize = 12.sp, color = Color(0xFF6B6B6B))
                }
                val sum = recipeSummary(v, ings)
                Text(sum ?: "Malzeme gramajları girilmedi", fontSize = 13.sp, color = if (sum == null) Color(0xFF6B6B6B) else CalcInk)
                Text(if (guided) "✓ Adım adım üretim · zamanlayıcılı" else "Serbest reçete (adım protokolü yok)", fontSize = 12.sp, color = if (guided) Color(0xFF3B7D3B) else Color(0xFF6B6B6B))
            }
        }
        Spacer8()
        OutlinedButton(onClick = { showNew = true }, modifier = Modifier.fillMaxWidth().testTag("new_recipe")) { Text("+ Yeni reçete") }
        Spacer8()
    }

    if (showNew) {
        var n by remember { mutableStateOf("") }
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showNew = false },
            title = { Text("Yeni reçete") },
            text = {
                Column {
                    TextEdit("Reçete adı", n, { n = it })
                    Hint("Un, su, süt, yumurta, tereyağı, şeker, tuz ve maya satırları boş gelir; gramajları sonra girersin. Var olan bir reçeteden başlamak için o reçetede 'Kopyala'yı kullan.")
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    showNew = false
                    scope.launch {
                        val id = repo.createRecipe(n, "", "")
                        nav.push(Screen.RecipeDetail(id))
                    }
                }) { Text("Oluştur") }
            },
            dismissButton = { androidx.compose.material3.TextButton(onClick = { showNew = false }) { Text("Vazgeç") } }
        )
    }
}

// =============================================================================================
// Üretim sekmesi
// =============================================================================================

@Composable
fun ProductionHubScreen() {
    val repo = LocalRepo.current
    val nav = LocalNav.current
    val dao = repo.dao
    val runs by rememberFlow(emptyList<ProductionRun>()) { dao.activeRuns() }
    val recipes by rememberFlow(emptyList<Recipe>()) { dao.recipes() }
    val versions by rememberFlow(emptyList<RecipeVersion>()) { dao.allVersions() }
    val steps by rememberFlow(emptyList<ProtocolStep>()) { dao.allSteps() }
    val exps by rememberFlow(emptyList<Experiment>()) { dao.experiments() }
    val ings by rememberFlow(emptyList<Ingredient>()) { dao.allIngredients() }

    Page {
        if (runs.isNotEmpty()) {
            SectionTitle("Devam eden")
            for (r in runs) RunCard(r, exps.firstOrNull { it.id == r.experimentId }, recipes, versions, steps.filter { it.versionId == r.versionId })
        }
        SectionTitle(if (runs.isEmpty()) "Üretime başla" else "Yeni üretim")
        Hint("Reçeteyi seç, ayrıntılarına bak ve 'Üretimi başlat'a dokun. Her üretim otomatik olarak yeni bir deneme kaydı (ör. AK-002) açar.")
        val withSteps = steps.map { it.versionId }.toSet()
        val guided = recipes.mapNotNull { r -> latestVersion(r, versions)?.takeIf { it.id in withSteps }?.let { r to it } }.sortedBy { it.first.code }
        if (guided.isEmpty()) Hint("Adım adım protokolü olan reçete yok. Araçlar > 'Hazır Ar-Ge reçetelerini ekle'.")
        for ((r, v) in guided) {
            ClickableCard(onClick = { nav.push(Screen.LabRecipe(v.id)) }, modifier = Modifier.testTag("labrecipe_" + r.trialPrefix)) {
                Text(r.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Brown)
                Text(timeText(steps.filter { it.versionId == v.id }), fontSize = 12.sp)
                recipeSummary(v, ings)?.let { Text(it, fontSize = 12.sp, color = CalcInk) }
            }
        }
        Spacer8()
        Hint("Protokolü olmayan bir reçeteyle elle kayıt tutmak için: Denemeler > Yeni deneme.")
    }
}

@Composable
private fun RunCard(r: ProductionRun, e: Experiment?, recipes: List<Recipe>, versions: List<RecipeVersion>, steps: List<ProtocolStep>) {
    val nav = LocalNav.current
    val dao = LocalRepo.current.dao
    val timers by rememberFlow(emptyList<RunTimer>(), r.id) { dao.timersOf(r.id) }
    val running = timers.filter { it.stoppedAt == null }
    val now = rememberTicker(running.isNotEmpty())
    val v = versions.firstOrNull { it.id == r.versionId }
    val recipe = v?.let { vv -> recipes.firstOrNull { it.id == vv.recipeId } }
    val stages = steps.map { it.stage }.distinct().sorted()
    val title = steps.firstOrNull { it.stage == r.currentStage }?.stageTitle ?: ""
    ClickableCard(onClick = { nav.push(Screen.Production(r.id)) }, tint = BrownLight, modifier = Modifier.testTag("run_" + r.id)) {
        Text((e?.code ?: "Üretim") + " · " + (recipe?.name ?: ""), fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Brown)
        Text("Aşama " + (stages.indexOf(r.currentStage) + 1).coerceAtLeast(1) + "/" + stages.size.coerceAtLeast(1) + " – " + title, fontSize = 14.sp)
        for (t in running) {
            val left = t.endsAt - now
            Text(
                "⏱ " + t.label + ": " + (if (left > 0) LabCalc.clock(left) + " kaldı" else "süre doldu, kontrol et"),
                fontWeight = FontWeight.Bold, color = if (left > 0) CalcInk else Color(0xFFB00020), fontSize = 14.sp
            )
        }
        Text("Başlangıç: " + Util.dateTime(r.startedAt), fontSize = 12.sp, color = Color(0xFF6B6B6B))
    }
}

// =============================================================================================
// Araçlar sekmesi
// =============================================================================================

@Composable
fun ToolsScreen() {
    val repo = LocalRepo.current
    val nav = LocalNav.current
    val scope = rememberCoroutineScope()
    var msg by remember { mutableStateOf<String?>(null) }
    Page {
        val tiles = listOf(
            Triple<String, String, Screen>("Alışveriş listesi", "Ne alınacak, nereden, kaça", Screen.Shopping),
            Triple<String, String, Screen>("Hesaplayıcılar", "Süt sıcaklığı, tangzhong, adet, pişirme kaybı, birim maliyet", Screen.Calculators),
            Triple<String, String, Screen>("Fiyat listesi", "Malzeme fiyatlarını güncelle", Screen.Prices),
            Triple<String, String, Screen>("Bilgi Merkezi", "Kısa teknik açıklamalar", Screen.Info),
            Triple<String, String, Screen>("Yedekleme ve Ayarlar", "JSON/CSV yedek, geri yükleme", Screen.Settings)
        )
        for (t in tiles) {
            ClickableCard(onClick = { nav.push(t.third) }, modifier = Modifier.testTag("tile_" + t.first)) {
                Text(t.first, fontWeight = FontWeight.Bold, color = Brown, fontSize = 16.sp)
                Text(t.second, fontSize = 13.sp)
            }
        }
        Spacer8()
        OutlinedButton(onClick = {
            scope.launch {
                val n = repo.installMissingSeeds()
                msg = if (n == 0) "Akali, Zula ve Signature reçeteleri zaten var." else "$n reçete eklendi."
            }
        }, modifier = Modifier.fillMaxWidth()) { Text("Hazır Ar-Ge reçetelerini ekle") }
        Hint("Kayıtlar yalnızca bu telefonda saklanır. Uygulama silinirse kaybolur; Yedekleme'den düzenli yedek al.")
    }
    val m = msg
    if (m != null) MessageDialog("Ar-Ge reçeteleri", m) { msg = null }
}
