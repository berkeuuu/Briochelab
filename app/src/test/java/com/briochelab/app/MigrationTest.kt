package com.briochelab.app

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.briochelab.app.data.AppDb
import com.briochelab.app.data.ProtocolStep
import com.briochelab.app.data.RecipeProfile
import com.briochelab.app.data.Repo
import com.briochelab.app.data.Seeds
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Surum 1 veritabani (eski uygulamanin Room tarafindan uretilmis sema SQL'i, CI'dan alindi) olusturulur,
 * icine kayit yazilir ve surum 2'ye gocurulur. Room semayi dogrular; eski veriler aynen kalmalidir.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class MigrationTest {
    private val ctx: Context = ApplicationProvider.getApplicationContext()

    private fun createV1(name: String) {
        val f = ctx.getDatabasePath(name)
        f.parentFile?.mkdirs()
        if (f.exists()) f.delete()
        val db = SQLiteDatabase.openOrCreateDatabase(f, null)
        val sql = javaClass.classLoader!!.getResourceAsStream("db_v1_schema.sql")!!.bufferedReader().readLines().filter { it.isNotBlank() }
        for (s in sql) db.execSQL(s)
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '27c180d4b479faf3d83d120b2c484a33')")
        db.execSQL("INSERT INTO recipes (id, code, name, description, goal, notes, createdAt) VALUES (1, 'R-001', 'Eski brioche', 'açıklama', 'hedef', 'not', 1000)")
        db.execSQL("INSERT INTO recipe_versions (id, recipeId, versionNo, parentVersionId, createdAt, note, flourBrand, flourType, flourProtein, flourSpecs, yeastType, yeastBrand, mixMethod, fermentMethod, bakeMethod, expectedDoughG, targetPieceG, lossPct) VALUES (1, 1, 1, NULL, 1000, '', 'Baklavalık', '', 13.0, '', '', '', '', '', '', NULL, 85.0, NULL)")
        db.execSQL("INSERT INTO ingredients (id, versionId, name, category, grams, waterPercent, price, priceUnit, unitGrams, sortOrder) VALUES (1, 1, 'Un', 'UN', 500.0, NULL, 30.0, 'KG', NULL, 0)")
        db.execSQL("INSERT INTO ingredients (id, versionId, name, category, grams, waterPercent, price, priceUnit, unitGrams, sortOrder) VALUES (2, 1, 'Yumurta', 'YUMURTA', 100.0, NULL, NULL, 'KG', NULL, 1)")
        db.execSQL("INSERT INTO experiments (id, code, name, date, versionId, previousExperimentId, purpose, problem, hypothesis, expected, successCriteria, priority, notes, status, createdAt, completedAt, tags) VALUES (1, 'BL-2026-001', 'İlk deneme', 2000, 1, NULL, 'amaç', '', '', '', '', 1, 'not', 'COMPLETED', 2000, 3000, '')")
        db.execSQL("INSERT INTO process_measurements (id, experimentId, fieldKey, numValue, textValue, measured) VALUES (1, 1, 'doughTemp', 26.5, '', 1)")
        db.execSQL("INSERT INTO sensory_evaluations (id, experimentId, softness, crumb, aroma, volume, height, roundness, color, slicing, sauce, nextDaySoft, overall, day1Soft, goalMet, freeText, failures, nextSuggestion, updatedAt) VALUES (1, 1, 7, 6, 8, NULL, NULL, NULL, NULL, NULL, NULL, 5, 7, NULL, NULL, 'iyi', '', '', 3000)")
        db.execSQL("INSERT INTO checklist_items (id, experimentId, stage, text, status, comment, sortOrder) VALUES (1, 1, 1, 'Malzemeler tartıldı.', 1, '', 0)")
        db.version = 1
        db.close()
    }

    @Test fun v1denV2yeVeriKaybiOlmadanGecer() = runBlocking {
        createV1("mig.db")
        val db = Room.databaseBuilder(ctx, AppDb::class.java, "mig.db").addMigrations(AppDb.MIGRATION_1_2).allowMainThreadQueries().build()
        val dao = db.dao()
        // Eski kayitlar
        val r = dao.getRecipe(1)!!
        assertEquals("Eski brioche", r.name)
        assertEquals("", r.trialPrefix)
        val ings = dao.ingredientsOfOnce(1)
        assertEquals(2, ings.size)
        assertEquals(500.0, ings[0].grams, 1e-9)
        assertEquals(30.0, ings[0].price!!, 1e-9)
        assertTrue(ings.all { it.inFormula && it.component == "" && it.priceKey == "" })
        val e = dao.getExperiment(1)!!
        assertEquals("BL-2026-001", e.code)
        assertEquals("COMPLETED", e.status)
        assertEquals("", e.recipeSnapshot)
        assertEquals(26.5, dao.measurementsOfOnce(1).first().numValue!!, 1e-9)
        val ev = dao.dumpEvaluations().first()
        assertEquals(7, ev.softness)
        assertEquals(null, ev.elasticity)
        assertEquals("", ev.nextParam)
        assertEquals(1, dao.dumpChecklist().size)
        // Yeni tablolar calisiyor
        dao.upsertProfile(RecipeProfile(versionId = 1, purpose = "test"))
        dao.insertSteps(listOf(ProtocolStep(versionId = 1, stage = 1, stageTitle = "x", sortOrder = 0, title = "t", timerMin = 5, timerMax = 10)))
        assertEquals("test", dao.profileOnce(1)!!.purpose)
        assertEquals(10, dao.stepsOnce(1).first().timerMax)

        // Ilk acilis islemleri: Ar-Ge receteleri ve fiyatlar eklenir, eski veri degismez
        val repo = Repo(ctx, db)
        repo.ensureDefaults()
        for (sr in Seeds.all) assertNotNull(sr.code, dao.recipeByCode(sr.code))
        assertEquals(Seeds.prices.size, dao.pricesOnce().size)
        assertEquals("Eski brioche", dao.getRecipe(1)!!.name)
        assertEquals(1, dao.dumpExperiments().size)
        // Ikinci kez calistirmak cift kayit olusturmaz
        repo.ensureDefaults()
        assertEquals(4, dao.dumpRecipes().size)
        assertEquals(0, repo.installMissingSeeds())
        db.close()
    }

    @Test fun yedekYeniTablolarlaGidipGelir() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(ctx, AppDb::class.java).allowMainThreadQueries().build()
        val repo = Repo(ctx, db)
        repo.ensureDefaults()
        val json = repo.exportJson()
        val data = com.briochelab.app.data.BackupCodec.decode(json)
        assertEquals(3, data.profiles.size)
        assertEquals(db.dao().dumpSteps().size, data.steps.size)
        assertEquals(Seeds.prices.size, data.prices.size)
        val db2 = Room.inMemoryDatabaseBuilder(ctx, AppDb::class.java).allowMainThreadQueries().build()
        val repo2 = Repo(ctx, db2)
        repo2.restoreReplace(data)
        assertEquals(db.dao().dumpSteps().map { it.title }, db2.dao().dumpSteps().map { it.title })
        assertEquals(db.dao().dumpIngredients().map { it.grams }, db2.dao().dumpIngredients().map { it.grams })
        db.close()
        db2.close()
    }

    @Test fun eskiKurulumaSadeSurumEklenirEskiSurumDegismez() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(ctx, AppDb::class.java).allowMainThreadQueries().build()
        val dao = db.dao()
        val repo = Repo(ctx, db)
        // 1.1.0 kurulumu: receteler v1 olarak kurulu, v2 isareti yok
        val prefs = ctx.getSharedPreferences("briochelab", Context.MODE_PRIVATE)
        prefs.edit().putBoolean(Seeds.PREF_KEY, true).putBoolean(Seeds.PREF_KEY_V2, false).apply()
        for (sr in Seeds.all) repo.installSeed(sr)
        val ak = dao.recipeByCode("R-AK")!!
        dao.updateRecipe(ak.copy(name = Seeds.oldNames["R-AK"]!!))
        val zl = dao.recipeByCode("R-ZL")!!
        dao.updateRecipe(zl.copy(name = "Benim Zula"))
        val akV1 = dao.versionsOfOnce(ak.id).single()
        val v1Steps = dao.stepsOnce(akV1.id).map { it.title }
        val expId = dao.insertExperiment(com.briochelab.app.data.Experiment(code = "AK-001", name = "ilk", date = 1, versionId = akV1.id, createdAt = 1))

        repo.ensureDefaults()
        for (sr in Seeds.all) {
            val r = dao.recipeByCode(sr.code)!!
            val vs = dao.versionsOfOnce(r.id).sortedBy { it.versionNo }
            assertEquals(sr.code, 2, vs.size)
            assertEquals(Seeds.CURRENT_NOTE, vs.last().note)
            assertEquals(vs.first().id, vs.last().parentVersionId)
            assertEquals(sr.steps.size, dao.stepsOnce(vs.last().id).size)
            assertEquals(sr.ings.size, dao.ingredientsOfOnce(vs.last().id).size)
            assertTrue(dao.stepsOnce(vs.last().id).all { it.stageTitle.isNotBlank() })
        }
        assertEquals("Akali tipi (deneysel)", dao.recipeByCode("R-AK")!!.name)
        assertEquals("Benim Zula", dao.recipeByCode("R-ZL")!!.name)
        // Eski surum ve deneme aynen
        assertEquals(v1Steps, dao.stepsOnce(akV1.id).map { it.title })
        assertEquals(akV1.id, dao.getExperiment(expId)!!.versionId)
        // Tekrar calismaz
        repo.ensureDefaults()
        assertEquals(0, repo.upgradeSeeds())
        assertEquals(2, dao.versionsOfOnce(ak.id).size)
        db.close()
    }

    @Test fun surum12KurulumunaV3EklenirDenemelerKorunur() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(ctx, AppDb::class.java).allowMainThreadQueries().build()
        val dao = db.dao()
        val repo = Repo(ctx, db)
        val prefs = ctx.getSharedPreferences("briochelab", Context.MODE_PRIVATE)
        // 1.2.0 kurulumu: v1 + v2 var, v3 isareti yok
        prefs.edit().putBoolean(Seeds.PREF_KEY, true).putBoolean(Seeds.PREF_KEY_V2, true).putBoolean(Seeds.PREF_KEY_V3, false).apply()
        for (sr in Seeds.all) repo.installSeed(sr)
        val ak = dao.recipeByCode("R-AK")!!
        val v1 = dao.versionsOfOnce(ak.id).single()
        val v2id = dao.insertVersion(v1.copy(id = 0, versionNo = 2, parentVersionId = v1.id, note = Seeds.V2_NOTE))
        val expId = dao.insertExperiment(com.briochelab.app.data.Experiment(code = "AK-003", name = "üretim", date = 1, versionId = v2id, createdAt = 1))
        repo.ensureDefaults()
        val vs = dao.versionsOfOnce(ak.id).sortedBy { it.versionNo }
        assertEquals(3, vs.size)
        assertEquals(Seeds.CURRENT_NOTE, vs.last().note)
        assertEquals(v2id, vs.last().parentVersionId)
        assertEquals(v2id, dao.getExperiment(expId)!!.versionId)
        repo.ensureDefaults()
        assertEquals(3, dao.versionsOfOnce(ak.id).size)
        db.close()
    }
}
