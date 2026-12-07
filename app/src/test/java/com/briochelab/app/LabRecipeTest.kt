package com.briochelab.app

import com.briochelab.app.calc.CIng
import com.briochelab.app.calc.Calc
import com.briochelab.app.calc.Cat
import com.briochelab.app.calc.LabCalc
import com.briochelab.app.calc.StepTime
import com.briochelab.app.data.Fields
import com.briochelab.app.data.SeedRecipe
import com.briochelab.app.data.Seeds
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Ar-Ge receteleri: gramaj, firinci yuzdesi, protokol ve zamanlayici tutarliligi (bagimsiz hesapla). */
class LabRecipeTest {
    private fun cings(r: SeedRecipe) = r.ings.map { CIng(it.name, it.cat, it.grams, it.water, inFormula = it.inFormula) }
    private fun grams(r: SeedRecipe) = r.ings.associate { it.name to it.grams }
    private fun g(r: SeedRecipe, name: String) = r.ings.first { it.name == name }.grams

    @Test fun toplamlarArastirmanin500gKarsiligi() {
        // Arastirma (1000 g un): AK 2019,5 · ZL 1992 · MX 2039,5 -> yarisi
        val expected = mapOf("AK" to 1009.75, "ZL" to 996.0, "MX" to 1019.75)
        for (r in Seeds.all) {
            assertEquals(r.prefix, 500.0, Calc.flourTotal(cings(r)), 1e-9)
            assertEquals(r.prefix, expected[r.prefix]!!, Calc.totalWeight(cings(r)), 1e-9)
            // Toplam, satirlarin elle toplamina esit (cila haric, her gram bir kez)
            val manual = r.ings.filter { it.inFormula }.fold(0.0) { a, i -> a + i.grams }
            assertEquals(manual, Calc.totalWeight(cings(r)), 1e-9)
        }
    }

    @Test fun firinciYuzdeleriArastirmaTablosuyla() {
        fun pct(r: SeedRecipe, cat: String) = Calc.bakerPercent(r.ings.filter { it.inFormula && it.cat == cat }.sumOf { it.grams }, 500.0)!!
        val ak = Seeds.akali
        assertEquals(58.0, pct(ak, Cat.MILK), 1e-9)
        assertEquals(10.0, pct(ak, Cat.WATER), 1e-9)
        assertEquals(10.0, pct(ak, Cat.SUGAR), 1e-9)
        assertEquals(18.0, pct(ak, Cat.BUTTER), 1e-9)
        assertEquals(0.0, pct(ak, Cat.EGG), 1e-9)
        assertEquals(1.8, pct(ak, Cat.SALT), 1e-9)
        assertEquals(1.15, pct(ak, Cat.YEAST), 1e-9)
        val zl = Seeds.zula
        assertEquals(24.0, pct(zl, Cat.EGG), 1e-9)
        assertEquals(36.0, pct(zl, Cat.MILK), 1e-9)
        assertEquals(13.0, pct(zl, Cat.SUGAR), 1e-9)
        assertEquals(20.0, pct(zl, Cat.BUTTER), 1e-9)
        assertEquals(1.4, pct(zl, Cat.YEAST), 1e-9)
        val mx = Seeds.signature
        assertEquals(47.0, pct(mx, Cat.MILK), 1e-9)
        assertEquals(14.0, pct(mx, Cat.EGG), 1e-9)
        assertEquals(11.0, pct(mx, Cat.SUGAR), 1e-9)
        assertEquals(16.0, pct(mx, Cat.BUTTER), 1e-9)
    }

    @Test fun tangzhongVePoolishOranlari() {
        for (r in listOf(Seeds.akali, Seeds.signature)) {
            val tzF = g(r, "Un (tangzhong)")
            val tzM = g(r, "Süt (tangzhong)")
            assertEquals(5.0, tzM / tzF, 1e-9)
            assertEquals(5.0, tzF / 500.0 * 100.0, 1e-9)
            assertEquals(10.0, g(r, "Un (poolish)") / 500.0 * 100.0, 1e-9)
            assertEquals(100.0, g(r, "Su (poolish)") / g(r, "Un (poolish)") * 100.0, 1e-9)
            // Seyreltme talimati: 1 g maya / 20 g cozelti, 5 g alinir -> 0,25 g maya; su 4,75 + 45 = 49,75 g
            assertEquals(g(r, "Maya (poolish)"), 1.0 / 20.0 * 5.0, 1e-9)
            assertEquals(g(r, "Su (poolish)"), 5.0 - 0.25 + 45.0, 0.5)
            val tz = LabCalc.tangzhong(500.0, 5.0, 5.0)!!
            assertEquals(tzF, tz.first, 1e-9)
            assertEquals(tzM, tz.second, 1e-9)
        }
    }

    @Test fun etkinHidrasyonArastirmaylaUyumlu() {
        val exp = mapOf("AK" to 63.0, "ZL" to 51.5, "MX" to 62.5)
        for (r in Seeds.all) {
            val st = LabCalc.stats(cings(r), Cat.defaultWater)
            assertTrue(st.waterComplete)
            assertEquals(r.prefix, exp[r.prefix]!!, st.waterPct!!, 0.6)
        }
    }

    @Test fun adetHesabi() {
        val exp = mapOf("AK" to 11, "ZL" to 11, "MX" to 10)
        for (r in Seeds.all) {
            val sp = LabCalc.split(Calc.totalWeight(cings(r)), r.pieceG, null)!!
            assertEquals(r.prefix, exp[r.prefix], sp.whole)
            assertTrue(sp.remnantG >= 0.0 && sp.remnantG < r.pieceG)
        }
    }

    private fun texts(s: com.briochelab.app.data.SeedStep) = listOf(s.body, s.params, s.check, s.warning, s.expected)

    @Test fun tumYerTutucularCozulurVeTumMalzemelerKullanilir() {
        for (r in Seeds.all) {
            val gm = grams(r)
            val split = LabCalc.split(Calc.totalWeight(cings(r)), r.pieceG, null)
            val used = HashSet<String>()
            for (s in r.steps) for (t in texts(s)) {
                val res = LabCalc.render(t, gm, split, r.pieceG, Calc.totalWeight(cings(r)))
                assertTrue(r.prefix + " / " + s.title + " eksik: " + res.missing, res.missing.isEmpty())
                assertTrue(!res.text.contains("{"))
                used.addAll(res.usedNames)
            }
            for (i in r.ings) assertTrue(r.prefix + ": '" + i.name + "' hiçbir adımda geçmiyor", i.name in used)
        }
    }

    @Test fun asamalarSiraliBosluksuzVeAdli() {
        val count = mapOf("AK" to 7, "ZL" to 6, "MX" to 7)
        for (r in Seeds.all) {
            assertEquals(r.prefix, (1..count[r.prefix]!!).toSet(), r.steps.map { it.stage }.toSet())
            val stages = r.steps.map { it.stage }
            assertEquals(r.prefix, stages.sorted(), stages)
            for (st in stages.distinct()) assertTrue(r.prefix + " aşama $st adsız", !r.stages[st].isNullOrBlank())
            // Onceki aksam adimlari en basta ve bitisik
            val days = r.steps.map { it.day }
            assertEquals(r.prefix, days.sortedBy { it }, days)
        }
    }

    @Test fun herMalzemeBirAdimdaTartilir() {
        for (r in Seeds.all) {
            val comps = r.ings.map { it.comp }.toSet()
            val weighed = HashSet<String>()
            for (s in r.steps) {
                val lc = LabCalc.listComponents(s.body)
                for (c in lc) assertTrue(r.prefix + " / " + s.title + ": bilinmeyen bileşen " + c, c in comps)
                weighed.addAll(r.ings.filter { it.comp in lc || it.name in LabCalc.placeholderNames(s.body) }.map { it.name })
                // Liste etiketi ekrana yazi olarak cikmaz
                assertTrue(!LabCalc.render(s.body, grams(r), null, r.pieceG, null).text.contains("liste:"))
            }
            for (i in r.ings) assertTrue(r.prefix + ": " + i.name + " hiçbir adımda tartılmıyor", i.name in weighed)
        }
    }

    private val dkRange = Regex("(\\d+)\\s*[–-]\\s*(\\d+)\\s*dk")
    private val dkOne = Regex("(\\d+)\\s*dk")

    @Test fun zamanlayicilarMetinleUyumlu() {
        for (r in Seeds.all) for (s in r.steps) {
            if (s.tMin == null) {
                assertNull(s.tMax)
                assertTrue(s.durKey.isEmpty())
                continue
            }
            val max = s.tMax!!
            val tMin: Int = s.tMin!!
            assertTrue(tMin > 0 && tMin <= max)
            // Parametre satirinda bir sure yaziyorsa ilk sure zamanlayiciyla ayni olmali
            val m = dkRange.find(s.params)
            if (m != null) {
                assertEquals(r.prefix + " " + s.title, tMin, m.groupValues[1].toInt())
                assertEquals(r.prefix + " " + s.title, max, m.groupValues[2].toInt())
            }
            // Govde metnindeki her dakika degeri zamanlayici araliginda olmali
            for (x in dkOne.findAll(s.body)) {
                val v = x.groupValues[1].toInt()
                assertTrue(r.prefix + " " + s.title + ": " + v, v in tMin..max)
            }
        }
    }

    @Test fun olcumAlanlariTanimli() {
        for (r in Seeds.all) for (s in r.steps) {
            for (k in s.measure.split(",").map { it.trim() }.filter { it.isNotEmpty() }) assertNotNull(k, Fields.get(k))
            if (s.durKey.isNotEmpty()) assertNotNull(s.durKey, Fields.get(s.durKey))
        }
    }

    @Test fun protokolSureleriBagimsizHesapla() {
        // AK uretim gunu (paralel on isitma haric, istege bagli 4 °C dahil):
        // min 4+4+2+30+15+30+10+70+12+30 = 207 · max 4+6+4+30+30+60+15+100+14+45 = 308
        // onceki aksam: poolish 60 + buzdolabi 720..960 = 780..1020 (tangzhong sogumasi poolish beklerken, paralel)
        val t = LabCalc.timeTotals(Seeds.akali.steps.map { StepTime(it.tMin, it.tMax, it.day, it.parallel, it.optional) })
        assertEquals(780, t.prevMin)
        assertEquals(1020, t.prevMax)
        assertEquals(207, t.dayMin)
        assertEquals(308, t.dayMax)
    }

    @Test fun pisirmeAdimlariArastirmaDegerleri() {
        fun bake(r: SeedRecipe) = r.steps.first { it.durKey == "bakeMin" }
        assertEquals(12, bake(Seeds.akali).tMin); assertEquals(14, bake(Seeds.akali).tMax)
        assertEquals(11, bake(Seeds.zula).tMin); assertEquals(13, bake(Seeds.zula).tMax)
        assertEquals(12, bake(Seeds.signature).tMin); assertEquals(13, bake(Seeds.signature).tMax)
        assertTrue(bake(Seeds.akali).params.contains("175–180 °C"))
        assertTrue(bake(Seeds.zula).params.contains("170–175 °C"))
        for (r in Seeds.all) {
            val proof = r.steps.first { it.durKey == "proofMin" }
            assertTrue(proof.params.contains("%75–80"))
            val inner = r.steps.first { it.measure.contains("internalTemp") }
            assertTrue(inner.params.contains("92–94 °C"))
        }
        // Akali yumurtasiz: hicbir formul satiri yumurta degil
        assertTrue(Seeds.akali.ings.none { it.cat == Cat.EGG })
    }
}
