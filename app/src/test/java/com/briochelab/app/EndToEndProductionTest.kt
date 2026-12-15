package com.briochelab.app

import android.Manifest
import android.app.AlarmManager
import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.os.Looper
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.room.Room
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.briochelab.app.calc.Fmt
import com.briochelab.app.calc.LabCalc
import com.briochelab.app.data.AppClock
import com.briochelab.app.data.AppDb
import com.briochelab.app.data.Experiment
import com.briochelab.app.data.Fields
import com.briochelab.app.data.Ingredient
import com.briochelab.app.data.ProtocolStep
import com.briochelab.app.data.Recipe
import com.briochelab.app.data.RecipeSnapshot
import com.briochelab.app.data.RecipeVersion
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import androidx.compose.ui.test.hasAnyAncestor
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowAlarmManager
import java.io.File
import java.io.FileOutputStream
import java.time.Duration

/**
 * AKALI recetesini uygulama arayuzu uzerinden bastan sona yurutur:
 * Ar-Ge ekrani -> recete -> uretimi baslat -> 8 asamanin tum adimlari (tartim, zamanlayicilar, olcumler)
 * -> uretimi bitir -> degerlendirme -> 0/24/48 saat -> karsilastirma.
 * Her adimda ekrandaki gramaj ve sure, veritabanindaki recete ile karsilastirilir; zamanlayicilarin
 * kaydettigi sureler denemeye dogru yazilmali. Telefon boyutunda ekran goruntuleri build/screenshots altina yazilir.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = "w393dp-h851dp-xxhdpi")
class EndToEndProductionTest {
    @get:Rule
    val rule = createEmptyComposeRule()

    private val ctx: Context = ApplicationProvider.getApplicationContext()
    private lateinit var scenario: ActivityScenario<MainActivity>
    private val shotDir = File("build/screenshots").also { it.mkdirs() }
    private val log = StringBuilder()

    private val numValues = mapOf(
        "flourProteinUsed" to 13.0, "ambientTemp" to 22.0, "doughTemp" to 25.4, "bulkRisePct" to 60.0, "pieceG" to 90.0,
        "proofTemp" to 29.0, "ovenSetC" to 178.0, "ovenMeasC" to 176.0, "weightBefore" to 90.2, "internalTemp" to 93.0,
        "weightAfter" to 80.4, "bakedWeight" to 80.4, "diameterCm" to 10.2, "heightCm" to 4.4
    )
    private val textValues = mapOf(
        "flourBrandUsed" to "Tellioğlu kruvasan", "butterStage" to "Gluten gelişince, 3 parça", "roundMethod" to "Avuç içi, sıkı",
        "trayLayout" to "2 tepsi 6+5", "proofNote" to "2,5 kat, sallanıyor", "ovenType" to "Fanlı", "packaging" to "PE poşet",
        "storage" to "Oda 21 °C"
    )

    @Before
    fun setUp() {
        AppDb.resetForTests()
        ctx.deleteDatabase("briochelab.db")
        AppClock.offsetMs = 0L
        shadowOf(ctx as Application).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        ShadowAlarmManager.setCanScheduleExactAlarms(true)
        // Eski kullanici verisi: Ar-Ge eklemesinden once var olan recete ve deneme
        val db = Room.databaseBuilder(ctx, AppDb::class.java, "briochelab.db").addMigrations(AppDb.MIGRATION_1_2).build()
        runBlocking {
            val rid = db.dao().insertRecipe(Recipe(code = "R-001", name = "Eski brioche", createdAt = 1000))
            val vid = db.dao().insertVersion(RecipeVersion(recipeId = rid, versionNo = 1, createdAt = 1000, targetPieceG = 85.0))
            db.dao().insertIngredient(Ingredient(versionId = vid, name = "Un", category = "UN", grams = 500.0))
            db.dao().insertExperiment(Experiment(code = "BL-2026-001", name = "Eski deneme", date = 2000, versionId = vid, createdAt = 2000))
        }
        db.close()
        scenario = ActivityScenario.launch(MainActivity::class.java)
    }

    @After
    fun tearDown() {
        File(shotDir, "e2e_log.txt").writeText(log.toString())
        scenario.close()
        AppDb.resetForTests()
        AppClock.offsetMs = 0L
    }

    private val dao get() = AppDb.get(ctx).dao()

    private fun waitTag(tag: String, timeout: Long = 20_000) {
        rule.waitUntil(timeout) { rule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty() }
    }

    private fun waitDb(timeout: Long = 20_000, cond: suspend () -> Boolean) {
        rule.waitUntil(timeout) { runBlocking { cond() } }
    }

    private fun node(tag: String): SemanticsNodeInteraction {
        waitTag(tag)
        return rule.onNodeWithTag(tag)
    }

    private fun clickTag(tag: String) {
        val n = node(tag)
        try {
            n.performScrollTo()
        } catch (e: Throwable) {
        }
        n.performClick()
        rule.waitForIdle()
    }

    /** Yatay kaydirmali satirdaki puan cipleri: dikey olarak ekran disinda kalabilir, tiklama anlamsal eylemle yapilir. */
    private fun clickChip(tag: String) {
        node(tag).performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick)
        rule.waitForIdle()
    }

    private fun shot(name: String) {
        rule.waitForIdle()
        try {
            // Robolectric (native grafik): pencere gorunumunu dogrudan bitmap'e ciz
            scenario.onActivity { act ->
                val v = act.window.decorView
                val bmp = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
                v.draw(android.graphics.Canvas(bmp))
                FileOutputStream(File(shotDir, "$name.png")).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
            }
        } catch (e: Throwable) {
            log.append("ekran görüntüsü alınamadı: ").append(name).append(" ").append(e.message).append('\n')
        }
    }

    private fun tick(seconds: Long = 1) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(seconds))
        rule.waitForIdle()
    }

    @Test
    fun akaliReceteBastanSonaUygulamaUzerinden() {
        // ---------------------------------------------------------------- 1. Receteler sekmesi ve recete
        waitDb { dao.recipeByCode("R-AK") != null }
        waitTag("recipe_R-AK")
        shot("00_receteler")
        clickTag("recipe_R-AK")
        waitTag("lab_title")
        val recipe = runBlocking { dao.recipeByCode("R-AK")!! }
        val version = runBlocking { dao.versionsOfOnce(recipe.id).first() }
        val ings = runBlocking { dao.ingredientsOfOnce(version.id) }
        val steps = runBlocking { dao.stepsOnce(version.id) }
        assertEquals(15, ings.size)
        rule.onAllNodesWithText("1.010 g", substring = true).fetchSemanticsNodes().let { assertTrue("toplam hamur görünmeli", it.isNotEmpty()) }
        rule.onAllNodesWithText("11 × 90 g", substring = true).fetchSemanticsNodes().let { assertTrue("adet görünmeli", it.isNotEmpty()) }
        shot("01_akali_recete")
        clickTag("toggle_steps")
        shot("02_akali_adimlar")

        // ---------------------------------------------------------------- 2. Uretimi baslat
        clickTag("start_run")
        waitTag("run_code")
        node("run_code").assertTextContains("AK-001", substring = true)
        val run = runBlocking { dao.activeRuns().first().first() }
        val expId = run.experimentId!!
        log.append("Üretim başladı: run=").append(run.id).append(" deneme=").append(expId).append('\n')
        node("stage_title").assertTextContains("Aşama 1/7", substring = true)
        shot("03_asama1_acik")

        val timedElapsed = HashMap<Long, Double>()
        val stages = steps.map { it.stage }.distinct().sorted()
        for (stage in stages) {
            node("stage_title").assertTextContains("Aşama $stage/", substring = true)
            if (stage == 2) {
                // Hizli not ve "Claude'a gonder"
                clickTag("quick_note")
                waitTag("quick_note_text")
                node("quick_note_text").performTextReplacement("Tuz yanlışlıkla kuru malzemeyle girdi")
                rule.waitForIdle()
                clickTag("quick_note_save")
                waitDb { dao.notesOnce(expId).any { it.body.contains("Tuz yanlışlıkla") && it.stage == 2 } }
                log.append("Hızlı not kaydedildi (aşama 2)\n")
                clickTag("share_claude")
                var shared: android.content.Intent? = null
                rule.waitUntil(10_000) {
                    scenario.onActivity { a -> if (shared == null) shared = shadowOf(a).nextStartedActivity }
                    shared != null
                }
                val inner = shared!!.getParcelableExtra<android.content.Intent>(android.content.Intent.EXTRA_INTENT)!!
                val text = inner.getStringExtra(android.content.Intent.EXTRA_TEXT)!!
                assertTrue("özet deneme kodunu içermeli", text.contains("AK-001"))
                assertTrue("özet aşamayı göstermeli", text.contains("Aşama 2/7"))
                assertTrue("özet notu içermeli", text.contains("Tuz yanlışlıkla"))
                assertTrue("özet poolish süresini içermeli", text.contains("Ölçülen süreler"))
                File(shotDir, "claude_ozet_uretim.txt").writeText(text)
            }
            for (s in steps.filter { it.stage == stage }) {
                runStep(s, ings, version, run.id, expId, timedElapsed)
            }
            shot("04_asama" + stage)
            if (stage != stages.last()) {
                clickTag("next_stage")
            }
        }

        // ---------------------------------------------------------------- 4. Uretimi bitir
        val done = runBlocking { dao.runItemsOnce(run.id).filter { it.done }.map { it.itemKey }.toSet() }
        for (stage in stages) assertTrue("aşama $stage tamamlanmalı", com.briochelab.app.ui.stageComplete(stage, steps, done))
        // Her malzeme bir adimin tartim listesinde gorundu ve isaretlendi
        assertEquals(ings.map { "ing:" + it.id }.toSet(), done.filter { it.startsWith("ing:") }.toSet())
        log.append("Tartım: ").append(ings.size).append(" malzemenin hepsi adım kartlarında işaretlendi\n")
        clickTag("finish_run")
        rule.waitUntil(10_000) { rule.onAllNodesWithText("Bitir").fetchSemanticsNodes().isNotEmpty() }
        rule.onNodeWithText("Bitir").performClick()
        waitDb { dao.runOnce(run.id)?.status == "DONE" }
        waitTag("score_softness_8")

        // ---------------------------------------------------------------- 5. Degerlendirme
        val scores = mapOf(
            "softness" to 8, "elasticity" to 7, "innerTexture" to 8, "crumb" to 7, "aroma" to 8, "butterTaste" to 9,
            "sweetness" to 6, "color" to 7, "slicing" to 6, "sauce" to 5
        )
        for ((k, v) in scores) clickChip("score_" + k + "_" + v)
        waitDb { dao.dumpEvaluations().firstOrNull { it.experimentId == expId }?.butterTaste == 9 }
        shot("05_degerlendirme")

        // ---------------------------------------------------------------- 6. 0/24/48 saat
        rule.onNodeWithText("0/24/48 s").performScrollTo().performClick()
        rule.waitForIdle()
        waitTag("st_w_0")
        fun fill(tag: String, v: String) {
            val n = node(tag)
            n.performScrollTo()
            n.performTextReplacement(v)
            rule.waitForIdle()
        }
        fill("st_amb_0", "21"); fill("st_w_0", "80,5"); fill("st_h_0", "44"); fill("st_l_0", "30"); fill("st_f_0", "42")
        clickChip("st_soft_0_9")
        fill("st_amb_24", "21"); fill("st_w_24", "79,6"); fill("st_h_24", "43"); fill("st_l_24", "31"); fill("st_f_24", "40")
        clickChip("st_soft_24_7")
        shot("06a_0_24_48_giris")
        rule.waitForIdle()
        log.append("0/24/48 kayıtları: ").append(runBlocking { dao.dumpStaling() }).append('\n')
        waitDb { dao.dumpStaling().count { it.experimentId == expId && it.softness != null } == 2 }
        rule.onAllNodesWithText("%1,12", substring = true).fetchSemanticsNodes().let { assertTrue("24. saat ağırlık kaybı %1,12 görünmeli", it.isNotEmpty()) }
        shot("06_0_24_48_saat")
        val finalSummary = runBlocking { com.briochelab.app.data.ClaudeShare.experimentSummary(com.briochelab.app.data.Repo(ctx, AppDb.get(ctx)), expId) }
        for (part in listOf("AK-001", "(bitti)", "Ölçülen süreler", "ÖLÇÜMLER", "PUANLAR", "0/24/48 SAAT", "NOTLAR", "REÇETE")) {
            assertTrue("son özet '$part' içermeli", finalSummary.contains(part))
        }
        File(shotDir, "claude_ozet_son.txt").writeText(finalSummary)

        // ---------------------------------------------------------------- 7. Karsilastirma
        // Yigin: Receteler > Recete > Deneme. Iki kez geri -> Receteler sekmesi
        scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        rule.waitForIdle()
        scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        rule.waitForIdle()
        clickTag("tab_Denemeler")
        waitTag("open_compare")
        rule.waitUntil(10_000) { rule.onAllNodesWithText("AK-001", substring = true).fetchSemanticsNodes().isNotEmpty() }
        shot("07_denemeler")
        clickTag("open_compare")
        waitTag("cmp_exp_AK-001")
        node("cmp_exp_AK-001").assertTextContains("Öncelik puanı", substring = true)
        shot("08_karsilastirma")

        // ---------------------------------------------------------------- 8. Veritabani dogrulamalari
        runBlocking {
            val e = dao.getExperiment(expId)!!
            assertEquals("AK-001", e.code)
            val ms = dao.measurementsOfOnce(expId).associateBy { it.fieldKey }
            for ((k, v) in numValues) {
                if (steps.any { it.measureKeys.split(",").map { x -> x.trim() }.contains(k) }) {
                    assertEquals(k, v, ms[k]?.numValue ?: Double.NaN, 1e-9)
                }
            }
            for ((k, v) in textValues) {
                if (steps.any { it.measureKeys.split(",").map { x -> x.trim() }.contains(k) }) assertEquals(k, v, ms[k]?.textValue)
            }
            // Zamanlayicilarin kaydettigi sureler = ekranda gecirilen sureler (ayni anahtarli adimlar toplanir)
            val byKey = HashMap<String, Double>()
            for (s in steps) {
                val el = timedElapsed[s.id] ?: continue
                if (s.durationKey.isNotBlank()) byKey[s.durationKey] = (byKey[s.durationKey] ?: 0.0) + el
            }
            for ((k, total) in byKey) {
                val got = ms[k]?.numValue
                assertNotNull(k, got)
                assertEquals(k, total, got!!, 0.3)
                log.append("Süre kaydı ").append(Fields.label(k)).append(": beklenen ").append(total).append(" dk, kaydedilen ").append(got).append(" dk\n")
            }
            // Zamanlayici sinirlari protokolle ayni
            for (t in dao.timersOnce(run.id)) {
                val s = steps.first { it.id == t.stepId }
                assertEquals(s.timerMin!! * 60_000L, t.endsAt - t.startedAt)
                assertEquals((s.timerMax ?: s.timerMin!!) * 60_000L, t.maxEndsAt - t.startedAt)
            }
            // Degismez recete kopyasi
            val snap = RecipeSnapshot.decode(e.recipeSnapshot)!!
            assertEquals(ings.map { it.name to it.grams }, snap.ings.map { it.name to it.grams })
            // Recete sonradan degisse bile gecmis deneme ayni kalir
            val butter = ings.first { it.name == "Tereyağı" }
            dao.updateIngredient(butter.copy(grams = 110.0))
            val snap2 = RecipeSnapshot.decode(dao.getExperiment(expId)!!.recipeSnapshot)!!
            assertEquals(90.0, snap2.ings.first { it.name == "Tereyağı" }.grams, 1e-9)
            dao.updateIngredient(butter)
            // Eski veriler korunur, kodlar karismaz
            assertEquals("Eski brioche", dao.recipeByCode("R-001")!!.name)
            assertNotNull(dao.dumpExperiments().firstOrNull { it.code == "BL-2026-001" })
            assertEquals(2, dao.dumpExperiments().size)
            assertEquals(2, dao.dumpStaling().count { it.experimentId == expId })
            val ev = dao.dumpEvaluations().first { it.experimentId == expId }
            for ((k, v) in scores) assertEquals(k, v, when (k) {
                "softness" -> ev.softness; "elasticity" -> ev.elasticity; "innerTexture" -> ev.innerTexture; "crumb" -> ev.crumb
                "aroma" -> ev.aroma; "butterTaste" -> ev.butterTaste; "sweetness" -> ev.sweetness; "color" -> ev.color
                "slicing" -> ev.slicing; else -> ev.sauce
            })
        }
        log.append("Uçtan uca test tamamlandı.\n")

        // ---------------------------------------------------------------- 9. Diger sekmeler ve eski veriler
        scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        rule.waitForIdle()
        clickTag("tab_Üretim")
        waitTag("labrecipe_AK")
        shot("09_uretim_sekmesi")
        clickTag("tab_Araçlar")
        waitTag("tile_Alışveriş listesi")
        shot("10_araclar")
        clickTag("tab_Reçeteler")
        rule.waitUntil(10_000) { rule.onAllNodesWithText("Eski brioche").fetchSemanticsNodes().isNotEmpty() }
        shot("11_receteler_son")
    }

    private fun runStep(s: ProtocolStep, ings: List<Ingredient>, v: RecipeVersion, runId: Long, expId: Long, timed: HashMap<Long, Double>) {
        val card = "step_" + s.id
        waitTag(card)
        // Kart kapaliysa ac (siradaki adim kendiliginden acik gelir)
        // Onceki adimin tamamlanmasi veritabanindan gelince siradaki kart kendiliginden acilir; bunu bekle
        val autoOpened = try {
            rule.waitUntil(4_000) { rule.onAllNodesWithTag("step_complete_" + s.id).fetchSemanticsNodes().isNotEmpty() }
            true
        } catch (e: Throwable) {
            false
        }
        if (!autoOpened) {
            log.append("  kart açıldı: ").append(s.title).append('\n')
            clickTag("step_head_" + s.id)
        }
        // Tartim listesi: adimda gereken her malzeme recetedeki gramajla gorunur ve isaretlenir
        for (i in com.briochelab.app.ui.stepIngredients(s, ings)) {
            val tag = "ing_" + i.id
            node(tag).assertTextContains(Fmt.num(i.grams, 2) + " g", substring = true)
            val already = runBlocking { dao.runItemsOnce(runId).any { it.itemKey == "ing:" + i.id && it.done } }
            if (!already) {
                clickTag(tag)
                waitDb { dao.runItemsOnce(runId).any { it.itemKey == "ing:" + i.id && it.done } }
            }
        }
        // Ekrandaki gramajlar recetedeki ile ayni mi?
        for (name in LabCalc.placeholderNames(s.body).distinct()) {
            val g = ings.first { it.name == name }.grams
            val txt = Fmt.num(g, 2) + " g"
            val found = rule.onAllNodes(hasText(txt, substring = true).and(hasAnyAncestor(hasTestTag(card))), useUnmergedTree = true).fetchSemanticsNodes()
            assertTrue(s.title + ": ekranda '" + name + " " + txt + "' yok", found.isNotEmpty())
        }
        val rendered = com.briochelab.app.ui.renderStep(s, ings, v)
        val dough = ings.filter { it.inFormula }.sumOf { it.grams }
        val res = LabCalc.render(s.body, ings.associate { it.name to it.grams }, LabCalc.split(dough, v.targetPieceG!!, v.lossPct), v.targetPieceG, dough)
        assertTrue(s.title + ": çözülmemiş yer tutucu " + res.missing, res.missing.isEmpty())
        val bodyShown = rule.onAllNodes(hasText(rendered.take(40), substring = true).and(hasAnyAncestor(hasTestTag(card))), useUnmergedTree = true).fetchSemanticsNodes()
        assertTrue(s.title + ": adım metni ekranda yok", rendered.isBlank() || bodyShown.isNotEmpty())
        if (s.optional) {
            log.append("Atlandı (isteğe bağlı): ").append(s.title).append('\n')
            return
        }
        // Zamanlayici
        val min = s.timerMin
        if (min != null) {
            val max = s.timerMax ?: min
            node("timer_range_" + s.id).assertTextContains(LabCalc.minutesText(min, max), substring = true)
            val before = runBlocking { dao.timersOnce(runId).size }
            clickTag("timer_start_" + s.id)
            waitDb { dao.timersOnce(runId).size == before + 1 }
            val t = runBlocking { dao.timersOnce(runId).last() }
            assertEquals(s.id, t.stepId)
            val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            rule.waitUntil(10_000) { am.nextAlarmClock != null }
            val next = am.nextAlarmClock
            assertNotNull("alarm kurulmalı: " + s.title, next)
            assertEquals(t.endsAt - AppClock.offsetMs, next!!.triggerTime)
            // Ust sinir icin ikinci alarm
            if (max > min) {
                rule.waitUntil(10_000) { shadowOf(am).scheduledAlarms.size == 2 }
                assertTrue("üst sınır alarmı kurulmalı", shadowOf(am).scheduledAlarms.any { it.triggerAtTime == t.maxEndsAt - AppClock.offsetMs })
            }
            val elapsed = if (max > min) (min + max) / 2.0 else min.toDouble()
            AppClock.offsetMs += (elapsed * 60_000).toLong()
            tick()
            tick()
            val expectText = if (max > min) "Kontrol et" else "Üst sınır"
            val live = rule.onAllNodes(hasTestTag("timer_text_" + s.id).and(hasText(expectText, substring = true))).fetchSemanticsNodes().isNotEmpty()
            if (!live) {
                // Robolectric'te ana dongu tiki gecikirse: asamadan cikip donerek ekrani yeniden ciz
                log.append("  (saniyelik tik testte gecikti; ekran yeniden çizilerek kontrol edildi)\n")
                val other = if (s.stage > 1) s.stage - 1 else s.stage + 1
                clickTag("stagechip_$other")
                clickTag("stagechip_" + s.stage)
            }
            node("timer_text_" + s.id).assertTextContains(expectText, substring = true)
            clickTag("timer_finish_" + s.id)
            waitDb { dao.timerOnce(t.id)?.stoppedAt != null }
            rule.waitUntil(10_000) { shadowOf(am).scheduledAlarms.isEmpty() }
            assertTrue("alarm iptal edilmeli", shadowOf(am).scheduledAlarms.isEmpty())
            timed[s.id] = elapsed
            if (s.durationKey.isNotBlank()) waitTag("timer_last_" + s.id)
            log.append("Zamanlayıcı ").append(s.title).append(": aralık ").append(LabCalc.minutesText(min, max)).append(", geçen ").append(elapsed).append(" dk\n")
        }
        // Olcumler
        for (k in s.measureKeys.split(",").map { it.trim() }.filter { it.isNotEmpty() }) {
            val tag = "measure_$k"
            val n = node(tag)
            n.performScrollTo()
            val f = Fields.get(k)!!
            val value = if (f.numeric) Fmt.edit(numValues[k]!!) else textValues[k]!!
            n.performTextReplacement(value)
            rule.waitForIdle()
            waitDb {
                val m = dao.measurementsOfOnce(expId).firstOrNull { it.fieldKey == k }
                if (f.numeric) m?.numValue == numValues[k] else m?.textValue == textValues[k]
            }
        }
        clickTag("step_complete_" + s.id)
        waitDb { dao.runItemsOnce(runId).any { it.itemKey == "step:" + s.id && it.done } }
        log.append("Tamamlandı: aşama ").append(s.stage).append(" · ").append(s.title).append('\n')
    }
}
