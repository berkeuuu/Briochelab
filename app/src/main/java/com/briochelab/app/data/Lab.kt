package com.briochelab.app.data

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import org.json.JSONArray
import org.json.JSONObject

/** Uygulama saati. Testlerde zaman ileri sarilabilsin diye tek noktadan okunur. */
object AppClock {
    @Volatile
    var offsetMs: Long = 0L
    fun now(): Long = System.currentTimeMillis() + offsetMs
}

/** Deneme anindaki recetenin degismez kopyasi. */
data class SnapIng(val name: String, val category: String, val component: String, val grams: Double, val inFormula: Boolean)

data class RecipeSnap(
    val recipeCode: String,
    val recipeName: String,
    val versionNo: Int,
    val takenAt: Long,
    val targetPieceG: Double?,
    val ings: List<SnapIng>
)

object RecipeSnapshot {
    fun encode(r: Recipe?, v: RecipeVersion, ings: List<Ingredient>, at: Long): String {
        val o = JSONObject()
        o.put("recipeCode", r?.code ?: "")
        o.put("recipeName", r?.name ?: "")
        o.put("versionNo", v.versionNo)
        o.put("takenAt", at)
        if (v.targetPieceG != null) o.put("targetPieceG", v.targetPieceG)
        val a = JSONArray()
        for (i in ings) {
            a.put(JSONObject().put("n", i.name).put("c", i.category).put("p", i.component).put("g", i.grams).put("f", i.inFormula))
        }
        o.put("ings", a)
        return o.toString()
    }

    fun decode(s: String): RecipeSnap? {
        if (s.isBlank()) return null
        return try {
            val o = JSONObject(s)
            val a = o.optJSONArray("ings") ?: JSONArray()
            val l = ArrayList<SnapIng>()
            for (k in 0 until a.length()) {
                val x = a.getJSONObject(k)
                l.add(SnapIng(x.optString("n"), x.optString("c"), x.optString("p"), x.optDouble("g", 0.0), x.optBoolean("f", true)))
            }
            RecipeSnap(
                o.optString("recipeCode"), o.optString("recipeName"), o.optInt("versionNo", 0), o.optLong("takenAt", 0L),
                if (o.has("targetPieceG")) o.optDouble("targetPieceG") else null, l
            )
        } catch (e: Exception) {
            null
        }
    }
}

/** Zamanlayici bitince telefon kilitliyken de bildirim/ses icin alarm kurar. */
object TimerAlarms {
    const val CHANNEL = "briochelab_timers"
    const val EXTRA_LABEL = "label"
    const val EXTRA_CHECK = "check"
    const val EXTRA_ID = "timerId"
    const val EXTRA_MAX = "isMax"

    /** Ust sinir alarmi ayri bir istek koduyla kurulur (alt sinir alarmi eski surumlerle ayni kodu kullanir). */
    private const val MAX_OFFSET = 500_000_000

    private fun intent(ctx: Context, timerId: Long, label: String, check: String = "", isMax: Boolean = false): PendingIntent {
        val i = Intent(ctx, TimerAlarmReceiver::class.java)
        i.putExtra(EXTRA_LABEL, label)
        i.putExtra(EXTRA_CHECK, check)
        i.putExtra(EXTRA_ID, timerId)
        i.putExtra(EXTRA_MAX, isMax)
        return PendingIntent.getBroadcast(
            ctx, timerId.toInt() + (if (isMax) MAX_OFFSET else 0), i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun schedule(ctx: Context, timerId: Long, atMs: Long, label: String, check: String = "", isMax: Boolean = false) {
        try {
            val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val pi = intent(ctx, timerId, label, check, isMax)
            // Uygulama saati (AppClock) testlerde ileri sarilabilir; alarm sistem saatine gore kurulur.
            val wall = atMs - AppClock.offsetMs
            val exactOk = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || am.canScheduleExactAlarms()
            if (exactOk) {
                am.setAlarmClock(AlarmManager.AlarmClockInfo(wall, pi), pi)
            } else {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, wall, pi)
            }
        } catch (e: Exception) {
            // Alarm kurulamasa da ekrandaki zamanlayici calismaya devam eder.
        }
    }

    fun cancel(ctx: Context, timerId: Long) {
        try {
            val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            am.cancel(intent(ctx, timerId, ""))
            am.cancel(intent(ctx, timerId, "", isMax = true))
        } catch (e: Exception) {
        }
    }

    fun ensureChannel(ctx: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (nm.getNotificationChannel(CHANNEL) == null) {
                val ch = NotificationChannel(CHANNEL, "Üretim zamanlayıcıları", NotificationManager.IMPORTANCE_HIGH)
                ch.description = "Hamur aşaması süreleri dolduğunda uyarır"
                nm.createNotificationChannel(ch)
            }
        }
    }
}

class TimerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val label = intent.getStringExtra(TimerAlarms.EXTRA_LABEL) ?: "Zamanlayıcı"
        val check = intent.getStringExtra(TimerAlarms.EXTRA_CHECK).orEmpty().replace(Regex("\\{[^}]*\\}"), "…")
        val isMax = intent.getBooleanExtra(TimerAlarms.EXTRA_MAX, false)
        val text = label + (if (isMax) ": ÜST SINIR doldu, hemen kontrol et." else ": kontrol zamanı.") +
            (if (check.isNotBlank()) " Kontrol: " + check else " Hamuru elle kontrol et.")
        val id = intent.getLongExtra(TimerAlarms.EXTRA_ID, 0L)
        TimerAlarms.ensureChannel(ctx)
        val open = ctx.packageManager.getLaunchIntentForPackage(ctx.packageName)
        val pi = if (open == null) null else PendingIntent.getActivity(ctx, 0, open, PendingIntent.FLAG_IMMUTABLE)
        val n = NotificationCompat.Builder(ctx, TimerAlarms.CHANNEL)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(if (isMax) "BriocheLab: üst sınır doldu" else "BriocheLab: kontrol zamanı")
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text + "\nSüre rehberdir; karar kontrole göre verilir."))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM))
            .setAutoCancel(true)
            .apply { if (pi != null) setContentIntent(pi) }
            .build()
        try {
            (ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).notify(id.toInt() + (if (isMax) 1_000_000 else 0), n)
        } catch (e: SecurityException) {
            // Bildirim izni verilmemis olabilir.
        }
    }
}

/** Uretim oturumu islemleri. */
class Production(private val ctx: Context, private val repo: Repo) {
    private val dao = repo.dao

    /** Surum icin deneme kaydi (AK-001 gibi) ve uretim oturumu acar. Donus: oturum kimligi. */
    suspend fun start(versionId: Long): Long = repo.tx {
        val v = dao.getVersion(versionId) ?: throw IllegalArgumentException("Sürüm yok")
        val r = dao.getRecipe(v.recipeId)
        val profile = dao.profileOnce(versionId)
        val now = AppClock.now()
        val expId = repo.createExperiment(
            Experiment(
                code = "", name = (r?.name ?: "Reçete") + " · üretim", date = now, versionId = versionId,
                purpose = profile?.purpose ?: "", hypothesis = profile?.techniques ?: "",
                successCriteria = "Öncelik: ertesi gün yumuşaklık, pamuksu-lifli iç, tereyağı aroması, kesince dağılmama, sos dayanımı.",
                status = "ACTIVE", createdAt = now, tags = "ar-ge"
            ),
            emptyList(), emptyMap()
        )
        dao.insertRun(ProductionRun(versionId = versionId, experimentId = expId, startedAt = now))
    }

    suspend fun setItem(runId: Long, key: String, done: Boolean) {
        dao.upsertRunItem(RunItem(runId, key, done, AppClock.now()))
    }

    suspend fun setStage(runId: Long, stage: Int) {
        val r = dao.runOnce(runId) ?: return
        dao.updateRun(r.copy(currentStage = stage))
    }

    suspend fun startTimer(runId: Long, step: ProtocolStep): RunTimer? {
        val min = step.timerMin ?: return null
        val max = step.timerMax ?: min
        val now = AppClock.now()
        val t = RunTimer(runId = runId, stepId = step.id, startedAt = now, endsAt = now + min * 60_000L,
            maxEndsAt = now + max * 60_000L, label = step.timerLabel.ifBlank { step.title })
        val id = dao.insertTimer(t)
        TimerAlarms.schedule(ctx, id, t.endsAt, t.label + " (" + step.title + ")", step.checkText)
        if (t.maxEndsAt > t.endsAt) TimerAlarms.schedule(ctx, id, t.maxEndsAt, t.label + " (" + step.title + ")", step.checkText, isMax = true)
        return t.copy(id = id)
    }

    /** Zamanlayiciyi bitirir; ayni olcum anahtarli adimlarin gecen sureleri toplanip denemeye yazilir. */
    suspend fun finishTimer(t: RunTimer, step: ProtocolStep?) {
        val now = AppClock.now()
        dao.updateTimer(t.copy(stoppedAt = now))
        TimerAlarms.cancel(ctx, t.id)
        val key = step?.durationKey ?: ""
        if (key.isBlank()) return
        val run = dao.runOnce(t.runId) ?: return
        val expId = run.experimentId ?: return
        val steps = dao.stepsOnce(run.versionId).filter { it.durationKey == key }.map { it.id }.toSet()
        val total = dao.timersOnce(t.runId).filter { it.stepId in steps && it.stoppedAt != null }
            .sumOf { (it.stoppedAt!! - it.startedAt) }
        val minutes = Math.round(total / 6000.0) / 10.0
        repo.setMeasurement(expId, key, com.briochelab.app.calc.Fmt.edit(minutes), true, true)
    }

    suspend fun cancelTimer(t: RunTimer) {
        TimerAlarms.cancel(ctx, t.id)
        dao.deleteTimer(t)
    }

    suspend fun finish(runId: Long) {
        val r = dao.runOnce(runId) ?: return
        for (t in dao.timersOnce(runId)) if (t.stoppedAt == null) TimerAlarms.cancel(ctx, t.id)
        dao.updateRun(r.copy(status = "DONE", finishedAt = AppClock.now()))
    }
}
