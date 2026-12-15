package com.briochelab.app.data

import android.content.Context
import android.content.Intent
import com.briochelab.app.calc.Fmt
import com.briochelab.app.calc.LabCalc

/**
 * "Claude'a gönder": deneme ve üretim durumunu düz metin özet olarak hazırlar ve Android paylaş menüsünü açar.
 * Hiçbir şey internete kendiliğinden gitmez; kullanıcı paylaşılacak uygulamayı kendisi seçer.
 */
object ClaudeShare {

    private fun mins(ms: Long): String = Fmt.num(ms / 60000.0, 1) + " dk"

    /** Deneme özeti. now: şimdiki zaman (çalışan zamanlayıcılar için). */
    suspend fun experimentSummary(repo: Repo, expId: Long, now: Long = AppClock.now()): String {
        val dao = repo.dao
        val e = dao.getExperiment(expId) ?: return "Deneme bulunamadı."
        val v = e.versionId?.let { dao.getVersion(it) }
        val r = v?.let { dao.getRecipe(it.recipeId) }
        val ings = v?.let { dao.ingredientsOfOnce(it.id) } ?: emptyList()
        val steps = v?.let { dao.stepsOnce(it.id) } ?: emptyList()
        val run = dao.runOfExperimentOnce(expId)
        val sb = StringBuilder()
        sb.append("BriocheLab özeti (Claude için)\n")
        sb.append("Deneme: ").append(e.code).append(" · ").append(r?.name ?: e.name)
        if (v != null) sb.append(" · sürüm v").append(v.versionNo)
        sb.append('\n')
        sb.append("Başlangıç: ").append(Util.dateTime(e.date)).append(" · Özet zamanı: ").append(Util.dateTime(now)).append('\n')
        sb.append("Durum: ").append(Util.statusLabel(e.status)).append('\n')

        // Üretim durumu
        if (run != null && steps.isNotEmpty()) {
            val items = dao.runItemsOnce(run.id).filter { it.done }.map { it.itemKey }.toSet()
            val stages = steps.map { it.stage }.distinct().sorted()
            val doneSteps = steps.count { ("step:" + it.id) in items }
            val curTitle = steps.firstOrNull { it.stage == run.currentStage }?.stageTitle ?: ""
            sb.append("\nÜRETİM ").append(if (run.status == "ACTIVE") "(devam ediyor)" else "(bitti)").append('\n')
            sb.append("Aşama ").append(stages.indexOf(run.currentStage) + 1).append('/').append(stages.size)
                .append(" · ").append(curTitle).append(" · tamamlanan adım ").append(doneSteps).append('/').append(steps.size).append('\n')
            val grams = ings.associate { it.name to it.grams }
            fun rr(t: String) = LabCalc.render(t, grams, null, v?.targetPieceG, null).text
            val next = steps.firstOrNull { ("step:" + it.id) !in items && !it.optional }
            if (run.status == "ACTIVE" && next != null) {
                sb.append("Sıradaki adım: ").append(next.title).append('\n')
                if (next.params.isNotBlank()) sb.append("  Hedef: ").append(rr(next.params)).append('\n')
                if (next.checkText.isNotBlank()) sb.append("  Kontrol: ").append(rr(next.checkText)).append('\n')
            }
            val timers = dao.timersOnce(run.id)
            val running = timers.filter { it.stoppedAt == null }
            if (running.isNotEmpty()) {
                sb.append("Çalışan zamanlayıcılar:\n")
                for (t in running) {
                    val st = steps.firstOrNull { it.id == t.stepId }
                    val state = when {
                        now < t.endsAt -> "kontrol zamanına " + mins(t.endsAt - now)
                        now < t.maxEndsAt -> "KONTROL ZAMANI, üst sınıra " + mins(t.maxEndsAt - now)
                        else -> "ÜST SINIR AŞILDI (+" + mins(now - t.maxEndsAt) + ")"
                    }
                    sb.append("  • ").append(st?.title ?: t.label).append(": geçen ").append(mins(now - t.startedAt))
                        .append(" (rehber ").append(LabCalc.minutesText(st?.timerMin, st?.timerMax)).append(") · ").append(state).append('\n')
                    if (st != null && st.checkText.isNotBlank()) sb.append("    Kontrol: ").append(rr(st.checkText)).append('\n')
                }
            }
            val stopped = timers.filter { it.stoppedAt != null }
            if (stopped.isNotEmpty()) {
                sb.append("Ölçülen süreler:\n")
                for ((sid, list) in stopped.groupBy { it.stepId }) {
                    val st = steps.firstOrNull { it.id == sid }
                    val total = list.sumOf { (it.stoppedAt ?: it.startedAt) - it.startedAt }
                    sb.append("  • ").append(st?.title ?: list.first().label).append(": ").append(mins(total))
                    if (list.size > 1) sb.append(" (").append(list.size).append(" sefer)")
                    sb.append(" · rehber ").append(LabCalc.minutesText(st?.timerMin, st?.timerMax)).append('\n')
                }
            }
        }

        // Ölçümler
        val ms = dao.measurementsOfOnce(expId)
        if (ms.isNotEmpty()) {
            sb.append("\nÖLÇÜMLER\n")
            for (m in ms) {
                val f = Fields.get(m.fieldKey)
                val value = m.numValue?.let { Fmt.num(it, 2) + (f?.unit?.let { u -> if (u.isBlank()) "" else " $u" } ?: "") } ?: m.textValue
                if (value.isBlank()) continue
                sb.append("  • ").append(f?.label ?: m.fieldKey).append(": ").append(value).append(if (!m.measured) " (tahmin)" else "").append('\n')
            }
        }

        // Puanlar
        val ev = dao.evaluationOnce(expId)
        if (ev != null) {
            val scored = Criteria.all.mapNotNull { c -> ev.score(c.key)?.let { c.label + " " + it } }
            if (scored.isNotEmpty()) sb.append("\nPUANLAR (1–10)\n  ").append(scored.joinToString(" · ")).append('\n')
            if (ev.failures.isNotBlank()) sb.append("  Sorunlar: ").append(ev.failures).append('\n')
            if (ev.freeText.isNotBlank()) sb.append("  Yorum: ").append(ev.freeText).append('\n')
            if (ev.nextParam.isNotBlank()) sb.append("  Sonraki parametre: ").append(ev.nextParam).append('\n')
            if (ev.nextSuggestion.isNotBlank()) sb.append("  Sonraki deneme önerisi: ").append(ev.nextSuggestion).append('\n')
        }

        // Bayatlama
        val stl = dao.stalingOnce(expId)
        if (stl.isNotEmpty()) {
            sb.append("\n0/24/48 SAAT TESTİ\n")
            for (c in stl) {
                sb.append("  • ").append(c.hourMark).append(" s: ")
                val parts = buildList {
                    c.weightG?.let { add("ağırlık " + Fmt.num(it, 1) + " g") }
                    c.heightMm?.let { add("yükseklik " + Fmt.num(it, 1) + " mm") }
                    c.softness?.let { add("yumuşaklık " + it + "/10") }
                    if (c.storage.isNotBlank()) add(c.storage)
                    if (c.visual.isNotBlank()) add(c.visual)
                }
                sb.append(parts.joinToString(" · ")).append('\n')
            }
        }

        // Notlar
        val notes = dao.notesOnce(expId)
        if (e.notes.isNotBlank() || notes.isNotEmpty()) {
            sb.append("\nNOTLAR\n")
            if (e.notes.isNotBlank()) sb.append("  ").append(e.notes).append('\n')
            for (n in notes) {
                sb.append("  • ").append(Util.dateTime(n.createdAt))
                if (n.title.isNotBlank()) sb.append(" [").append(n.title).append(']')
                sb.append(": ").append(n.body).append('\n')
            }
        }

        // Reçete
        if (ings.isNotEmpty()) {
            sb.append("\nREÇETE (bu sürüm)\n")
            for ((comp, list) in ings.groupBy { it.component.ifBlank { "Hamur" } }) {
                sb.append("  ").append(comp).append(": ")
                sb.append(list.joinToString(", ") { it.name + " " + Fmt.num(it.grams, 2) + " g" }).append('\n')
            }
            v?.targetPieceG?.let { sb.append("  Parça: ").append(Fmt.num(it, 0)).append(" g\n") }
        }
        return sb.toString().trimEnd()
    }

    /** Android paylaş menüsünü açar (Claude uygulamasını kullanıcı seçer). */
    fun share(ctx: Context, text: String) {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "BriocheLab özeti")
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(send, "Claude'a gönder").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            ctx.startActivity(chooser)
        } catch (e: Exception) {
            // Paylaşacak uygulama yoksa sessizce geç.
        }
    }
}
