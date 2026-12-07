package com.briochelab.app.calc

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

/** Recete ozet oranlari (hepsi toplam una gore, firinci yuzdesi). */
data class RecipeStats(
    val flour: Double,
    val dough: Double,
    val butterPct: Double?,
    val sugarPct: Double?,
    val eggPct: Double?,
    val milkPct: Double?,
    val waterPct: Double?,
    val waterComplete: Boolean
)

data class PieceSplit(val whole: Int, val remnantG: Double, val theoretical: Double)

data class PortionCost(
    val portionG: Double,
    /** Bu kadar hamurun hammadde maliyeti (karistirma/bolme kaybi dahil). */
    val doughCost: Double,
    /** Pisirme kaybi sonrasi beklenen ekmek agirligi. */
    val bakedG: Double,
    /** Uretim firesi hesaba katilmis, satilabilir adet basi hammadde maliyeti. */
    val sellableCost: Double
)

data class StalingResult(val deformPct: Double?, val recoveryPct: Double?, val weightLossPct: Double?)

data class RenderResult(val text: String, val missing: List<String>, val usedNames: List<String>)

data class TimeTotals(val prevMin: Int, val prevMax: Int, val dayMin: Int, val dayMax: Int)

/** Uretim adimi icin hesaplamaya yeten en kucuk bilgi (veritabanindan bagimsiz). */
data class StepTime(val timerMin: Int?, val timerMax: Int?, val dayOffset: Int, val parallel: Boolean, val optional: Boolean)

object LabCalc {
    private val MC = MathContext.DECIMAL64

    private fun pct(part: Double, flour: Double): Double? =
        if (flour <= 0.0) null else BigDecimal.valueOf(part).multiply(BigDecimal(100)).divide(BigDecimal.valueOf(flour), MC).toDouble()

    fun stats(ings: List<CIng>, waterDefaults: Map<String, Double?>): RecipeStats {
        val f = ings.filter { it.inFormula && Calc.valid(it.grams) }
        val flour = Calc.flourTotal(f)
        fun sum(cat: String) = f.filter { it.category == cat }.sumOf { it.grams }
        val w = Calc.estimatedWater(f, waterDefaults)
        return RecipeStats(
            flour = flour,
            dough = Calc.totalWeight(f),
            butterPct = pct(sum(Cat.BUTTER), flour),
            sugarPct = pct(sum(Cat.SUGAR), flour),
            eggPct = pct(sum(Cat.EGG), flour),
            milkPct = pct(sum(Cat.MILK), flour),
            waterPct = w.pct,
            waterComplete = w.complete
        )
    }

    /** Hamuru tam parcalara boler; fire yuzdesi (karistirma/kase kaybi) bilinmiyorsa 0 alinir. */
    fun split(doughG: Double, pieceG: Double, lossPct: Double?): PieceSplit? {
        if (!Calc.valid(doughG) || !Calc.valid(pieceG) || pieceG <= 0.0) return null
        val loss = lossPct ?: 0.0
        if (loss < 0.0 || loss >= 100.0) return null
        val usable = doughG * (1.0 - loss / 100.0)
        val theo = usable / pieceG
        val whole = Math.floor(theo + 1e-9).toInt()
        val rem = Calc.round(usable - whole * pieceG, 2)
        return PieceSplit(whole, rem, theo)
    }

    /**
     * Porsiyon maliyeti. doughMaterialCost = partideki formul malzemelerinin toplam maliyeti,
     * doughG = toplam hamur. handlingLossPct: kase/bolme kaybi, bakeLossPct: pisirme kaybi, scrapPct: uretim firesi.
     */
    fun portionCost(
        doughMaterialCost: Double,
        doughG: Double,
        portionG: Double,
        handlingLossPct: Double,
        bakeLossPct: Double,
        scrapPct: Double,
        extraPerPiece: Double = 0.0
    ): PortionCost? {
        if (doughG <= 0.0 || portionG <= 0.0) return null
        if (handlingLossPct !in 0.0..99.0 || bakeLossPct !in 0.0..99.0 || scrapPct !in 0.0..99.0) return null
        val perG = doughMaterialCost / doughG
        val dough = perG * portionG / (1.0 - handlingLossPct / 100.0)
        val baked = portionG * (1.0 - bakeLossPct / 100.0)
        val sellable = (dough + extraPerPiece) / (1.0 - scrapPct / 100.0)
        return PortionCost(portionG, Calc.round(dough, 4), Calc.round(baked, 2), Calc.round(sellable, 4))
    }

    /**
     * Su (sivi) sicakligi: hedef hamur sicakligi x carpan - (un + ortam + surtunme [+ on hamur]).
     * Carpan on hamur yoksa 3, varsa 4. Yaklasik bir firinci kuralidir.
     */
    fun liquidTemp(targetDough: Double, flourT: Double, roomT: Double, friction: Double, prefermentT: Double?): Double {
        val n = if (prefermentT == null) 3 else 4
        val others = flourT + roomT + friction + (prefermentT ?: 0.0)
        return Calc.round(targetDough * n - others, 1)
    }

    /** Bir denemenin olcumlerinden mikserin surtunme katsayisini geri hesaplar. */
    fun friction(measuredDough: Double, flourT: Double, roomT: Double, liquidT: Double, prefermentT: Double?): Double {
        val n = if (prefermentT == null) 3 else 4
        return Calc.round(measuredDough * n - (flourT + roomT + liquidT + (prefermentT ?: 0.0)), 1)
    }

    /** Tangzhong: toplam unun yuzde kaci haslanacak ve hangi oranda sivi ile. Donus: (un, sivi). */
    fun tangzhong(totalFlour: Double, pctOfFlour: Double, liquidRatio: Double): Pair<Double, Double>? {
        if (totalFlour <= 0.0 || pctOfFlour <= 0.0 || pctOfFlour >= 50.0 || liquidRatio <= 0.0) return null
        val f = Calc.round(totalFlour * pctOfFlour / 100.0, 1)
        return Pair(f, Calc.round(f * liquidRatio, 1))
    }

    fun staling(base: Double?, weightNow: Double?, height: Double?, loaded: Double?, after: Double?): StalingResult {
        val deform = if (height != null && loaded != null && height > 0.0 && loaded <= height) Calc.round((height - loaded) / height * 100.0, 1) else null
        val rec = if (height != null && loaded != null && after != null && height > loaded) Calc.round((after - loaded) / (height - loaded) * 100.0, 1) else null
        val loss = if (base != null && weightNow != null && base > 0.0) Calc.round((base - weightNow) / base * 100.0, 2) else null
        return StalingResult(deform, rec, loss)
    }

    /**
     * Kullanicinin onceligine gore agirlikli puan (1-10 olcegi): ertesi gun yumusaklik 5, lifli yapi 4,
     * tereyagi aromasi 3, kesilebilirlik 2, sos dayanimi 1. Eksik olcutler agirliktan duser.
     */
    val priorityWeights: List<Pair<String, Int>> = listOf(
        "soft24" to 5, "crumb" to 4, "butterTaste" to 3, "slicing" to 2, "sauce" to 1
    )

    fun priorityScore(scores: Map<String, Int?>): Pair<Double?, Int> {
        var sum = 0.0
        var w = 0
        var n = 0
        for ((k, weight) in priorityWeights) {
            val v = scores[k] ?: continue
            sum += v * weight
            w += weight
            n++
        }
        return Pair(if (w == 0) null else Calc.round(sum / w, 2), n)
    }

    private val placeholder = Regex("\\{g:([^}]+)\\}")
    private val token = Regex("\\{(pieces|piece|dough|remnant)\\}")
    private val listTag = Regex("\\{liste:([^}]+)\\}")

    /** {liste:Bilesen} etiketleri: o bilesenin tum malzemeleri adim kartinda tartim listesi olarak gosterilir ("*" = hepsi). */
    fun listComponents(text: String): List<String> = listTag.findAll(text).map { it.groupValues[1].trim() }.toList()

    /**
     * Adim metnindeki {g:Ad} yer tutucularini guncel gramajla, {pieces} {piece} {dough} {remnant}
     * degerlerini bolme hesabiyla doldurur. Bulunamayan ad "?" olarak birakilir ve missing listesine eklenir.
     */
    fun render(text: String, grams: Map<String, Double>, split: PieceSplit?, pieceG: Double?, doughG: Double?): RenderResult {
        val missing = ArrayList<String>()
        val used = ArrayList<String>()
        val clean = listTag.replace(text, "").replace(Regex("  +"), " ").trim()
        var out = placeholder.replace(clean) { m ->
            val name = m.groupValues[1].trim()
            val g = grams[name]
            if (g == null) {
                missing.add(name)
                "?"
            } else {
                used.add(name)
                Fmt.num(g, 2)
            }
        }
        out = token.replace(out) { m ->
            when (m.groupValues[1]) {
                "pieces" -> split?.whole?.toString() ?: "?"
                "piece" -> if (pieceG == null) "?" else Fmt.num(pieceG, 1)
                "dough" -> if (doughG == null) "?" else Fmt.num(doughG, 1)
                else -> if (split == null) "?" else Fmt.num(split.remnantG, 1)
            }.also { if (it == "?") missing.add(m.groupValues[1]) }
        }
        return RenderResult(out, missing, used)
    }

    fun placeholderNames(text: String): List<String> = placeholder.findAll(text).map { it.groupValues[1].trim() }.toList()

    /** Protokol sureleri: onceki gun ve uretim gunu, paralel adimlar haric, istege bagli adimlar dahil. */
    fun timeTotals(steps: List<StepTime>): TimeTotals {
        var pMin = 0
        var pMax = 0
        var dMin = 0
        var dMax = 0
        for (s in steps) {
            if (s.parallel) continue
            val a = s.timerMin ?: continue
            val b = s.timerMax ?: a
            if (s.dayOffset < 0) {
                pMin += a; pMax += b
            } else {
                dMin += a; dMax += b
            }
        }
        return TimeTotals(pMin, pMax, dMin, dMax)
    }

    fun clock(ms: Long): String {
        val neg = ms < 0
        val t = Math.abs(ms) / 1000
        val h = t / 3600
        val m = (t % 3600) / 60
        val s = t % 60
        val body = if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
        return if (neg) "+$body" else body
    }

    fun minutesText(min: Int?, max: Int?): String {
        if (min == null) return ""
        val b = max ?: min
        fun one(x: Int): String = if (x >= 120 && x % 60 == 0) (x / 60).toString() + " sa" else if (x >= 120) (x / 60).toString() + " sa " + (x % 60) + " dk" else "$x dk"
        return if (b == min) one(min) else one(min) + " – " + one(b)
    }

    fun round1(x: Double): Double = BigDecimal.valueOf(x).setScale(1, RoundingMode.HALF_UP).toDouble()
}
