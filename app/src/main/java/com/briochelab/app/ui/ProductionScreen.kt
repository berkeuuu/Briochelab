package com.briochelab.app.ui

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.WindowManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.core.content.ContextCompat
import com.briochelab.app.calc.Fmt
import com.briochelab.app.calc.LabCalc
import com.briochelab.app.calc.PieceSplit
import com.briochelab.app.data.AppClock
import com.briochelab.app.data.Experiment
import com.briochelab.app.data.Fields
import com.briochelab.app.data.Ingredient
import com.briochelab.app.data.Logic
import com.briochelab.app.data.ProcessMeasurement
import com.briochelab.app.data.Production
import com.briochelab.app.data.ProductionRun
import com.briochelab.app.data.ProtocolStep
import com.briochelab.app.data.Recipe
import com.briochelab.app.data.RecipeVersion
import com.briochelab.app.data.RunItem
import com.briochelab.app.data.RunTimer
import com.briochelab.app.data.Seeds
import com.briochelab.app.data.Util
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

val DoneTint = Color(0xFFE8F5E9)

/**
 * Ana is parcacigi Handler'i ile saniyelik tik. Coroutine 'delay' yerine Handler kullanilir; boylece
 * test ortaminda (Robolectric) bekleyen gelecek gorevler 'mesgul' sayilmaz.
 */
@Composable
fun rememberTicker(active: Boolean): Long {
    var now by remember { mutableLongStateOf(AppClock.now()) }
    DisposableEffect(active) {
        val h = Handler(Looper.getMainLooper())
        val r = object : Runnable {
            override fun run() {
                now = AppClock.now()
                if (active) h.postDelayed(this, 1000L)
            }
        }
        if (active) h.postDelayed(r, 1000L)
        onDispose { h.removeCallbacks(r) }
    }
    // Yeniden cizimde de guncel saat kullanilir (tik gecikse bile geri kalmaz).
    return maxOf(now, AppClock.now())
}

@Composable
private fun KeepScreenOn() {
    val ctx = LocalContext.current
    DisposableEffect(Unit) {
        val w = (ctx as? Activity)?.window
        w?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose { w?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }
}

/** Bir adimin uretim tamamlanma durumu. */
fun stageComplete(stage: Int, steps: List<ProtocolStep>, done: Set<String>, ings: List<Ingredient>): Boolean {
    val req = steps.filter { it.stage == stage && !it.optional }
    val stepsOk = req.all { ("step:" + it.id) in done }
    val ingsOk = stage != 1 || ings.all { ("ing:" + it.id) in done }
    return stepsOk && ingsOk
}

@Composable
fun ProductionScreen(runId: Long) {
    val repo = LocalRepo.current
    val nav = LocalNav.current
    val dao = repo.dao
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val saver = rememberAutoSaver()
    val prod = remember { Production(ctx.applicationContext, repo) }
    val run by rememberFlow<ProductionRun?>(null, runId) { dao.run(runId) }
    val vid = run?.versionId
    val eid = run?.experimentId
    val version by rememberFlow<RecipeVersion?>(null, vid) { if (vid == null) flowOf(null) else dao.version(vid) }
    val ings by rememberFlow(emptyList<Ingredient>(), vid) { if (vid == null) flowOf(emptyList()) else dao.ingredientsOf(vid) }
    val steps by rememberFlow(emptyList<ProtocolStep>(), vid) { if (vid == null) flowOf(emptyList()) else dao.stepsOf(vid) }
    val items by rememberFlow(emptyList<RunItem>(), runId) { dao.runItems(runId) }
    val timers by rememberFlow(emptyList<RunTimer>(), runId) { dao.timersOf(runId) }
    val exp by rememberFlow<Experiment?>(null, eid) { if (eid == null) flowOf(null) else dao.experiment(eid) }
    val ms by rememberFlow(emptyList<ProcessMeasurement>(), eid) { if (eid == null) flowOf(emptyList()) else dao.measurementsOf(eid) }
    val recipes by rememberFlow(emptyList<Recipe>()) { dao.recipes() }
    var stage by remember(runId) { mutableStateOf<Int?>(null) }
    var askFinish by remember { mutableStateOf(false) }
    val notifPerm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    KeepScreenOn()
    val r = run
    val v = version
    if (r == null || v == null || steps.isEmpty()) {
        Page { Text("Yükleniyor…") }
        return
    }
    LaunchedEffect(r.id) { if (stage == null) stage = r.currentStage }
    val cur = stage ?: r.currentStage
    val done = items.filter { it.done }.map { it.itemKey }.toSet()
    val running = timers.filter { it.stoppedAt == null }
    val now = rememberTicker(running.isNotEmpty())
    val grams = ings.associate { it.name to it.grams }
    val dough = ings.filter { it.inFormula }.sumOf { it.grams }
    val split = v.targetPieceG?.let { LabCalc.split(dough, it, v.lossPct) }
    val recipe = recipes.firstOrNull { it.id == v.recipeId }
    val stages = (1..8).filter { s -> steps.any { it.stage == s } }
    val msMap = ms.associateBy { it.fieldKey }

    fun go(s: Int) {
        stage = s
        scope.launch { prod.setStage(runId, s) }
    }

    fun toggle(key: String, value: Boolean) {
        saver.save { prod.setItem(runId, key, value) }
    }

    Column(Modifier.fillMaxSize()) {
        // ------------------------------------------------------------ baslik ve asama seridi
        Column(Modifier.fillMaxWidth().background(BrownLight).padding(horizontal = 12.dp, vertical = 6.dp)) {
            Text((exp?.code ?: "") + " · " + (recipe?.name ?: ""), fontWeight = FontWeight.Bold, color = Brown, fontSize = 15.sp, maxLines = 1, modifier = Modifier.testTag("run_code"))
            Row(Modifier.horizontalScroll(rememberScrollState()).padding(top = 4.dp)) {
                for (s in stages) {
                    val ok = stageComplete(s, steps, done, ings)
                    val bg = when {
                        s == cur -> Brown
                        ok -> Color(0xFF3B7D3B)
                        else -> Color.White
                    }
                    Box(
                        Modifier.padding(end = 4.dp).size(38.dp).clip(RoundedCornerShape(19.dp)).background(bg).clickable { go(s) }.testTag("stagechip_$s"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (ok && s != cur) "✓" else s.toString(), color = if (s == cur || ok) Color.White else Brown, fontWeight = FontWeight.Bold)
                    }
                }
            }
            if (running.isNotEmpty()) {
                for (t in running) {
                    val st = steps.firstOrNull { it.id == t.stepId }
                    val left = t.endsAt - now
                    Text(
                        "⏱ " + t.label + " (aşama " + (st?.stage ?: "?") + "): " + (if (left > 0) "kontrol " + LabCalc.clock(left) else "SÜRE DOLDU " + LabCalc.clock(left)),
                        fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (left > 0) CalcInk else Color(0xFFB00020),
                        modifier = Modifier.clickable { if (st != null) go(st.stage) }
                    )
                }
            }
        }

        // ------------------------------------------------------------ asama icerigi
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState(), enabled = true).padding(12.dp)) {
            val stSteps = steps.filter { it.stage == cur }
            Text("Aşama $cur – " + (stSteps.firstOrNull()?.stageTitle ?: Seeds.stageTitles[cur] ?: ""), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Brown, modifier = Modifier.testTag("stage_title"))
            if (stSteps.any { it.dayOffset < 0 }) Text("Önceki gün yapılır", fontSize = 13.sp, color = CalcInk)
            if (cur == 1) {
                SectionTitle("Tart ve işaretle")
                for ((comp, list) in ings.groupBy { it.component.ifBlank { "Hamur" } }) {
                    Text(comp, fontWeight = FontWeight.Bold, color = Brown, modifier = Modifier.padding(top = 6.dp))
                    for (i in list) {
                        val key = "ing:" + i.id
                        val on = key in done
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 2.dp).clip(RoundedCornerShape(8.dp)).background(if (on) DoneTint else Color.White)
                                .clickable { toggle(key, !on) }.padding(6.dp).testTag("ing_" + i.id),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(checked = on, onCheckedChange = { toggle(key, it) })
                            Text(i.name + (if (!i.inFormula) " (formül dışı)" else ""), fontSize = 16.sp, modifier = Modifier.weight(1f))
                            Text(Fmt.num(i.grams, 2) + " g", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Brown)
                        }
                    }
                }
            }
            for (s in stSteps) {
                StepCard(
                    s, done, grams, split, v.targetPieceG, dough, timers.filter { it.stepId == s.id }, now, msMap, eid,
                    onDone = { value -> toggle("step:" + s.id, value) },
                    onStart = {
                        if (Build.VERSION.SDK_INT >= 33 &&
                            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                        ) {
                            try {
                                notifPerm.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } catch (e: Exception) {
                            }
                        }
                        scope.launch { prod.startTimer(runId, s) }
                    },
                    onFinish = { t -> scope.launch { prod.finishTimer(t, s) } },
                    onCancel = { t -> scope.launch { prod.cancelTimer(t) } },
                    onMeasure = { key, text, numeric -> if (eid != null) saver.save { repo.setMeasurement(eid, key, text, numeric, true) } }
                )
            }
            Spacer8()
        }

        // ------------------------------------------------------------ alt gezinme
        Row(Modifier.fillMaxWidth().background(Color.White).padding(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val idx = stages.indexOf(cur)
            OutlinedButton(
                enabled = idx > 0,
                onClick = { go(stages[idx - 1]) },
                modifier = Modifier.weight(1f).height(56.dp).testTag("prev_stage")
            ) { Text("◀ Önceki", fontSize = 16.sp) }
            if (idx < stages.size - 1) {
                val ok = stageComplete(cur, steps, done, ings)
                Button(
                    onClick = { go(stages[idx + 1]) },
                    colors = if (ok) ButtonDefaults.buttonColors() else ButtonDefaults.buttonColors(containerColor = Color(0xFF9E8A74)),
                    modifier = Modifier.weight(1f).height(56.dp).testTag("next_stage")
                ) { Text(if (ok) "Sonraki ▶" else "Sonraki ⚠ ▶", fontSize = 16.sp, maxLines = 1) }
            } else {
                Button(onClick = { askFinish = true }, modifier = Modifier.weight(1f).height(56.dp).testTag("finish_run")) {
                    Text("Üretimi bitir", fontSize = 16.sp)
                }
            }
        }
    }

    if (askFinish) {
        val missing = stages.filter { !stageComplete(it, steps, done, ings) }
        ConfirmDialog(
            title = "Üretim bitirilsin mi?",
            text = (if (missing.isEmpty()) "Tüm aşamalar tamamlandı." else "Tamamlanmamış aşamalar: " + missing.joinToString(", ") + ". Yine de bitirebilirsin.") +
                " Ardından değerlendirme ve 0/24/48 saat testi açılır.",
            confirmLabel = "Bitir",
            onConfirm = {
                askFinish = false
                scope.launch {
                    prod.finish(runId)
                    if (eid != null) nav.replace(Screen.ExperimentDetail(eid, 5)) else nav.pop()
                }
            },
            onDismiss = { askFinish = false }
        )
    }
}

@Composable
private fun StepCard(
    s: ProtocolStep,
    done: Set<String>,
    grams: Map<String, Double>,
    split: PieceSplit?,
    pieceG: Double?,
    dough: Double,
    timers: List<RunTimer>,
    now: Long,
    ms: Map<String, ProcessMeasurement>,
    expId: Long?,
    onDone: (Boolean) -> Unit,
    onStart: () -> Unit,
    onFinish: (RunTimer) -> Unit,
    onCancel: (RunTimer) -> Unit,
    onMeasure: (String, String, Boolean) -> Unit
) {
    val isDone = ("step:" + s.id) in done
    fun r(t: String) = LabCalc.render(t, grams, split, pieceG, dough).text
    CardBox(tint = if (isDone) DoneTint else null, modifier = Modifier.testTag("step_" + s.id)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = isDone, onCheckedChange = { onDone(it) }, modifier = Modifier.testTag("step_done_" + s.id))
            Text(s.title + (if (s.optional) " (isteğe bağlı)" else ""), fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        }
        val used = LabCalc.placeholderNames(s.body).distinct()
        if (used.isNotEmpty()) {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Color(0xFFFFF7EC)).padding(8.dp)) {
                for (n in used) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(n, fontSize = 15.sp, modifier = Modifier.weight(1f))
                        Text(grams[n]?.let { Fmt.num(it, 2) + " g" } ?: "? g", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Brown)
                    }
                }
            }
        }
        if (s.body.isNotBlank()) Text(r(s.body), fontSize = 16.sp, modifier = Modifier.padding(top = 6.dp))
        if (s.params.isNotBlank()) Text("⚙ " + r(s.params), fontSize = 14.sp, color = CalcInk, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 4.dp))
        if (s.checkText.isNotBlank()) Text("✔ Kontrol: " + r(s.checkText), fontSize = 14.sp, modifier = Modifier.padding(top = 4.dp))
        if (s.expected.isNotBlank()) Text("Beklenen: " + r(s.expected), fontSize = 13.sp, color = Color(0xFF555555), modifier = Modifier.padding(top = 2.dp))
        if (s.warning.isNotBlank()) Warn("⚠ " + r(s.warning))

        if (s.timerMin != null) {
            val range = LabCalc.minutesText(s.timerMin, s.timerMax)
            Text("Süre aralığı: " + range + (if (s.timerLabel.isNotBlank()) " · " + s.timerLabel else ""), fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp).testTag("timer_range_" + s.id))
            Hint("Süre bir rehberdir; asıl karar yukarıdaki fiziksel kontrole göre verilir.")
            val active = timers.firstOrNull { it.stoppedAt == null }
            val last = timers.filter { it.stoppedAt != null }.maxByOrNull { it.stoppedAt ?: 0L }
            if (active != null) {
                val toMin = active.endsAt - now
                val toMax = active.maxEndsAt - now
                val (txt, col) = when {
                    toMin > 0 -> Pair("Kontrol zamanına " + LabCalc.clock(toMin), CalcInk)
                    toMax > 0 -> Pair("Kontrol et! Üst sınıra " + LabCalc.clock(toMax), Color(0xFF8A5A00))
                    else -> Pair("Üst sınır aşıldı " + LabCalc.clock(toMax), Color(0xFFB00020))
                }
                Text(txt, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = col, modifier = Modifier.testTag("timer_text_" + s.id))
                Text("Geçen: " + LabCalc.clock(now - active.startedAt).removePrefix("+"), fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { onFinish(active) }, modifier = Modifier.weight(1f).height(52.dp).testTag("timer_finish_" + s.id)) { Text("Bitti – süreyi kaydet") }
                    OutlinedButton(onClick = { onCancel(active) }, modifier = Modifier.height(52.dp)) { Text("İptal") }
                }
            } else {
                if (last != null) {
                    val min = ((last.stoppedAt ?: last.startedAt) - last.startedAt) / 60000.0
                    Text("Son ölçülen süre: " + Fmt.num(min, 1) + " dk" + (if (s.durationKey.isNotBlank()) " (kaydedildi: " + (Fields.get(s.durationKey)?.label ?: s.durationKey) + ")" else ""), fontSize = 13.sp, color = CalcInk, modifier = Modifier.testTag("timer_last_" + s.id))
                }
                Button(onClick = onStart, modifier = Modifier.fillMaxWidth().height(52.dp).testTag("timer_start_" + s.id)) {
                    Text(if (last == null) "Zamanlayıcıyı başlat" else "Zamanlayıcıyı yeniden başlat", fontSize = 16.sp)
                }
            }
        }

        if (s.measureKeys.isNotBlank() && expId != null) {
            Text("Bu adımda kaydet", fontSize = 12.sp, color = Color(0xFF6B6B6B), modifier = Modifier.padding(top = 6.dp))
            for (k in s.measureKeys.split(",").map { it.trim() }.filter { it.isNotEmpty() }) {
                val f = Fields.get(k) ?: continue
                val m = ms[k]
                if (f.numeric) {
                    NumberEdit(f.label, m?.numValue, { v -> onMeasure(k, Fmt.edit(v), true) }, suffix = f.unit, stateKey = Pair(s.id, k), modifier = Modifier.testTag("measure_$k"))
                } else {
                    TextEdit(f.label, m?.textValue ?: "", { v -> onMeasure(k, v, false) }, stateKey = Pair(s.id, k), modifier = Modifier.testTag("measure_$k"))
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 6.dp)) {
            if (!isDone) {
                Button(onClick = { onDone(true) }, modifier = Modifier.fillMaxWidth().height(52.dp).testTag("step_complete_" + s.id)) {
                    Text("Adımı tamamla ✓", fontSize = 16.sp)
                }
            } else {
                OutlinedButton(onClick = { onDone(false) }, modifier = Modifier.fillMaxWidth()) { Text("Tamamlandı – geri al") }
            }
        }
    }
}

/** Uretim oturumundaki bir adimin metninin hazir hali (test ve onizleme icin). */
fun renderStep(s: ProtocolStep, ings: List<Ingredient>, v: RecipeVersion): String {
    val grams = ings.associate { it.name to it.grams }
    val dough = ings.filter { it.inFormula }.sumOf { it.grams }
    val split = v.targetPieceG?.let { LabCalc.split(dough, it, v.lossPct) }
    return LabCalc.render(s.body, grams, split, v.targetPieceG, dough).text
}
