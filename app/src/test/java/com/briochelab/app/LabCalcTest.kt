package com.briochelab.app

import com.briochelab.app.calc.CIng
import com.briochelab.app.calc.Calc
import com.briochelab.app.calc.Cat
import com.briochelab.app.calc.ExtraCosts
import com.briochelab.app.calc.LabCalc
import com.briochelab.app.data.Ingredient
import com.briochelab.app.data.Logic
import com.briochelab.app.data.PriceEntry
import com.briochelab.app.data.Seeds
import com.briochelab.app.data.Shopping
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LabCalcTest {
    @Test fun formulDisiSatirHamuraKatilmazAmaMaliyeteKatilir() {
        val l = listOf(
            CIng("Un", Cat.FLOUR, 500.0, price = 100.0),
            CIng("Tereyağı", Cat.BUTTER, 90.0, price = 700.0),
            CIng("Sürme", Cat.BUTTER, 25.0, price = 700.0, inFormula = false)
        )
        assertEquals(590.0, Calc.totalWeight(l), 1e-9)
        assertEquals(500.0, Calc.flourTotal(l), 1e-9)
        // 0,5*100 + 0,09*700 + 0,025*700 = 50 + 63 + 17,5
        assertEquals(130.5, Calc.cost(l, null, ExtraCosts()).materialTotal!!, 1e-9)
    }

    @Test fun fiyatListesiYedegi() {
        val i = Ingredient(1, 1, "Yumurta", Cat.EGG, 100.0, priceKey = "YUMURTA")
        val p = mapOf("YUMURTA" to PriceEntry("YUMURTA", "Yumurta", 6.0, "ADET", 50.0))
        val c = Logic.toCIng(i, p)
        assertEquals(12.0, Calc.lineCost(c)!!, 1e-9)
        // Satirda fiyat varsa liste kullanilmaz
        val own = Logic.toCIng(i.copy(price = 10.0, priceUnit = "ADET", unitGrams = 50.0), p)
        assertEquals(20.0, Calc.lineCost(own)!!, 1e-9)
    }

    @Test fun porsiyonMaliyeti() {
        // 1000 g hamur 200 TL -> 0,2 TL/g. 110 g porsiyon, %2 kase kaybi: 22/0,98 = 22,4490
        val pc = LabCalc.portionCost(200.0, 1000.0, 110.0, 2.0, 11.0, 3.0)!!
        assertEquals(22.449, pc.doughCost, 1e-3)
        assertEquals(97.9, pc.bakedG, 1e-9)
        assertEquals(22.449 / 0.97, pc.sellableCost, 1e-3)
        assertNull(LabCalc.portionCost(200.0, 0.0, 110.0, 2.0, 11.0, 3.0))
    }

    @Test fun arastirmaMaliyetOrnegiTekrarlanir() {
        // Rapor: AK-001 1000 g un partisi 218,06 TL (un 40, sut 40/L, sut tozu 300, seker 59,12, tuz 20, maya 400, tereyagi 750)
        val price = mapOf(Cat.FLOUR to 40.0, Cat.MILK to 40.0, Cat.WATER to 0.0, Cat.SUGAR to 59.12, Cat.SALT to 20.0, Cat.YEAST to 400.0, Cat.BUTTER to 750.0, Cat.OTHER to 300.0)
        val l = Seeds.akali.ings.filter { it.inFormula }.map { CIng(it.name, it.cat, it.grams * 2, price = price[it.cat]) }
        val total = Calc.cost(l, null, ExtraCosts()).materialTotal!!
        // Bagimsiz hesap: 40 + 23,2 + 9 + 5,912 + 0,36 + 4,6 + 135 = 218,072 (rapor sekeri 5,9 yuvarlayip 218,06 yazmis)
        assertEquals(218.072, total, 1e-9)
        // 110 g porsiyon: 218,06 / 2019,5 * 110 = 11,88 TL (rapordaki deger)
        assertEquals(11.88, total / 2019.5 * 110.0, 0.005)
    }

    @Test fun sivisicakligiVeSurtunme() {
        // 25*3 - (20+22+12) = 21
        assertEquals(21.0, LabCalc.liquidTemp(25.0, 20.0, 22.0, 12.0, null), 1e-9)
        // on hamurla: 25*4 - (20+22+12+18) = 28
        assertEquals(28.0, LabCalc.liquidTemp(25.0, 20.0, 22.0, 12.0, 18.0), 1e-9)
        assertEquals(12.0, LabCalc.friction(25.0, 20.0, 22.0, 21.0, null), 1e-9)
    }

    @Test fun bayatlamaOlcumleri() {
        val r = LabCalc.staling(80.5, 79.6, 44.0, 30.0, 42.0)
        assertEquals(31.8, r.deformPct!!, 1e-9) // (44-30)/44
        assertEquals(85.7, r.recoveryPct!!, 1e-9) // (42-30)/(44-30)
        assertEquals(1.12, r.weightLossPct!!, 1e-9)
    }

    @Test fun oncelikPuani() {
        val (s, n) = LabCalc.priorityScore(mapOf("soft24" to 8, "crumb" to 6, "butterTaste" to null, "slicing" to 10, "sauce" to 4))
        // (8*5 + 6*4 + 10*2 + 4*1) / (5+4+2+1) = 88/12
        assertEquals(88.0 / 12.0, s!!, 0.01)
        assertEquals(4, n)
        assertNull(LabCalc.priorityScore(emptyMap()).first)
    }

    @Test fun yerTutucuEksikseIsaretlenir() {
        val r = LabCalc.render("{g:Un} g un ve {g:Yok} g", mapOf("Un" to 425.0), null, null, null)
        assertEquals("425 g un ve ? g", r.text)
        assertEquals(listOf("Yok"), r.missing)
    }

    @Test fun sureMetni() {
        assertEquals("45 dk – 60 dk", LabCalc.minutesText(45, 60))
        assertEquals("12 sa – 16 sa", LabCalc.minutesText(720, 960))
        assertEquals("4 dk", LabCalc.minutesText(4, 4))
        assertEquals("02:05", LabCalc.clock(125_000))
        assertEquals("+01:00", LabCalc.clock(-60_000))
    }

    @Test fun alisverisToplamiElindekileriSaymaz() {
        val eq = Shopping.requiredTotal(true)
        // Mikser, prob termometre, firin termometresi ve hassas terazi elinde: fiyatli zorunlu ekipman kalmadi
        assertEquals(0.0, eq, 1e-9)
        assertTrue(Shopping.items.filter { it.owned }.map { it.name }.containsAll(listOf("Stand (planet) mikser", "Fırın içi termometre", "Hassas terazi 0,01 g / 500 g")))
        // Malzemeler: un 520 + sut tozu 289,80 + maya 74,50 + tereyagi 690,33
        assertEquals(1574.63, Shopping.requiredTotal(false), 1e-6)
        assertTrue(Shopping.items.filter { it.url.isNotBlank() }.all { it.url.startsWith("https://") })
    }
}
