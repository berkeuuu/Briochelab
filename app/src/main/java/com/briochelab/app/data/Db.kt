package com.briochelab.app.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface BDao {
    // ---- Receteler ----
    @Query("SELECT * FROM recipes ORDER BY createdAt DESC, id DESC")
    fun recipes(): Flow<List<Recipe>>

    @Query("SELECT * FROM recipes WHERE id = :id")
    suspend fun getRecipe(id: Long): Recipe?

    @Insert
    suspend fun insertRecipe(r: Recipe): Long

    @Update
    suspend fun updateRecipe(r: Recipe)

    @Delete
    suspend fun deleteRecipe(r: Recipe)

    // ---- Surumler ----
    @Query("SELECT * FROM recipe_versions ORDER BY recipeId, versionNo")
    fun allVersions(): Flow<List<RecipeVersion>>

    @Query("SELECT * FROM recipe_versions WHERE recipeId = :recipeId ORDER BY versionNo")
    fun versionsOf(recipeId: Long): Flow<List<RecipeVersion>>

    @Query("SELECT * FROM recipe_versions WHERE recipeId = :recipeId ORDER BY versionNo")
    suspend fun versionsOfOnce(recipeId: Long): List<RecipeVersion>

    @Query("SELECT * FROM recipe_versions WHERE id = :id")
    suspend fun getVersion(id: Long): RecipeVersion?

    @Query("SELECT * FROM recipe_versions WHERE id = :id")
    fun version(id: Long): Flow<RecipeVersion?>

    @Insert
    suspend fun insertVersion(v: RecipeVersion): Long

    @Update
    suspend fun updateVersion(v: RecipeVersion)

    // ---- Malzemeler ----
    @Query("SELECT * FROM ingredients WHERE versionId = :versionId ORDER BY sortOrder, id")
    fun ingredientsOf(versionId: Long): Flow<List<Ingredient>>

    @Query("SELECT * FROM ingredients WHERE versionId = :versionId ORDER BY sortOrder, id")
    suspend fun ingredientsOfOnce(versionId: Long): List<Ingredient>

    @Query("SELECT * FROM ingredients ORDER BY versionId, sortOrder, id")
    fun allIngredients(): Flow<List<Ingredient>>

    @Insert
    suspend fun insertIngredient(i: Ingredient): Long

    @Update
    suspend fun updateIngredient(i: Ingredient)

    @Delete
    suspend fun deleteIngredient(i: Ingredient)

    @Query("DELETE FROM ingredients WHERE versionId = :versionId")
    suspend fun deleteIngredientsOf(versionId: Long)

    // ---- Su orani tablosu ----
    @Query("SELECT * FROM ingredient_properties")
    fun properties(): Flow<List<IngredientProperty>>

    @Query("SELECT * FROM ingredient_properties")
    suspend fun propertiesOnce(): List<IngredientProperty>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProperty(p: IngredientProperty)

    // ---- Maliyet ----
    @Query("SELECT * FROM cost_records WHERE versionId = :versionId")
    fun costOf(versionId: Long): Flow<CostRecord?>

    @Query("SELECT * FROM cost_records WHERE versionId = :versionId")
    suspend fun costOnce(versionId: Long): CostRecord?

    @Query("SELECT * FROM cost_records")
    fun allCosts(): Flow<List<CostRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCost(c: CostRecord)

    // ---- Deneyler ----
    @Query("SELECT * FROM experiments ORDER BY date DESC, id DESC")
    fun experiments(): Flow<List<Experiment>>

    @Query("SELECT * FROM experiments WHERE id = :id")
    fun experiment(id: Long): Flow<Experiment?>

    @Query("SELECT * FROM experiments WHERE id = :id")
    suspend fun getExperiment(id: Long): Experiment?

    @Query("SELECT * FROM experiments WHERE versionId = :versionId")
    suspend fun experimentsOfVersion(versionId: Long): List<Experiment>

    @Query("SELECT COUNT(*) FROM experiments WHERE versionId = :versionId")
    fun experimentCountForVersion(versionId: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM experiments WHERE versionId = :versionId")
    suspend fun experimentCountForVersionOnce(versionId: Long): Int

    @Query("SELECT code FROM experiments WHERE code LIKE :prefix || '%'")
    suspend fun codesWithPrefix(prefix: String): List<String>

    @Insert
    suspend fun insertExperiment(e: Experiment): Long

    @Update
    suspend fun updateExperiment(e: Experiment)

    @Delete
    suspend fun deleteExperiment(e: Experiment)

    // ---- Degisen degiskenler ----
    @Query("SELECT * FROM experiment_variables WHERE experimentId = :expId ORDER BY id")
    fun variablesOf(expId: Long): Flow<List<ExperimentVariable>>

    @Query("SELECT * FROM experiment_variables ORDER BY id")
    fun allVariables(): Flow<List<ExperimentVariable>>

    @Insert
    suspend fun insertVariable(v: ExperimentVariable): Long

    @Delete
    suspend fun deleteVariable(v: ExperimentVariable)

    // ---- Olcumler ----
    @Query("SELECT * FROM process_measurements WHERE experimentId = :expId")
    fun measurementsOf(expId: Long): Flow<List<ProcessMeasurement>>

    @Query("SELECT * FROM process_measurements WHERE experimentId = :expId")
    suspend fun measurementsOfOnce(expId: Long): List<ProcessMeasurement>

    @Query("SELECT * FROM process_measurements")
    fun allMeasurements(): Flow<List<ProcessMeasurement>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMeasurement(m: ProcessMeasurement)

    @Query("DELETE FROM process_measurements WHERE experimentId = :expId AND fieldKey = :key")
    suspend fun deleteMeasurement(expId: Long, key: String)

    // ---- Kontrol listesi ----
    @Query("SELECT * FROM checklist_items WHERE experimentId = :expId ORDER BY stage, sortOrder, id")
    fun checklistOf(expId: Long): Flow<List<ChecklistItem>>

    @Query("SELECT * FROM checklist_items")
    fun allChecklist(): Flow<List<ChecklistItem>>

    @Insert
    suspend fun insertChecklistItems(items: List<ChecklistItem>)

    @Update
    suspend fun updateChecklistItem(i: ChecklistItem)

    // ---- Notlar ----
    @Query("SELECT * FROM experiment_notes WHERE experimentId = :expId ORDER BY createdAt DESC, id DESC")
    fun notesOf(expId: Long): Flow<List<ExperimentNote>>

    @Query("SELECT * FROM experiment_notes")
    fun allNotes(): Flow<List<ExperimentNote>>

    @Insert
    suspend fun insertNote(n: ExperimentNote): Long

    @Update
    suspend fun updateNote(n: ExperimentNote)

    @Delete
    suspend fun deleteNote(n: ExperimentNote)

    // ---- Fotograflar ----
    @Query("SELECT * FROM experiment_photos WHERE experimentId = :expId ORDER BY createdAt, id")
    fun photosOfExperiment(expId: Long): Flow<List<ExperimentPhoto>>

    @Query("SELECT * FROM experiment_photos WHERE versionId = :versionId ORDER BY createdAt, id")
    fun photosOfVersion(versionId: Long): Flow<List<ExperimentPhoto>>

    @Query("SELECT * FROM experiment_photos")
    fun allPhotos(): Flow<List<ExperimentPhoto>>

    @Insert
    suspend fun insertPhoto(p: ExperimentPhoto): Long

    @Delete
    suspend fun deletePhoto(p: ExperimentPhoto)

    // ---- Degerlendirme ----
    @Query("SELECT * FROM sensory_evaluations WHERE experimentId = :expId")
    fun evaluationOf(expId: Long): Flow<SensoryEvaluation?>

    @Query("SELECT * FROM sensory_evaluations")
    fun allEvaluations(): Flow<List<SensoryEvaluation>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEvaluation(e: SensoryEvaluation)

    // ---- Oneriler ----
    @Query("SELECT * FROM experiment_recommendations WHERE experimentId = :expId")
    fun recsOf(expId: Long): Flow<List<ExperimentRecommendation>>

    @Query("SELECT * FROM experiment_recommendations")
    fun allRecs(): Flow<List<ExperimentRecommendation>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRec(r: ExperimentRecommendation)

    // ---- Yedek bilgisi ----
    @Insert
    suspend fun insertBackupMeta(b: BackupMetadata): Long

    @Query("SELECT * FROM backup_metadata ORDER BY createdAt DESC")
    fun backups(): Flow<List<BackupMetadata>>

    // ---- Yedekleme: tum tablolari bir kerede okuma / yazma ----
    @Query("SELECT * FROM recipes") suspend fun dumpRecipes(): List<Recipe>
    @Query("SELECT * FROM recipe_versions") suspend fun dumpVersions(): List<RecipeVersion>
    @Query("SELECT * FROM ingredients") suspend fun dumpIngredients(): List<Ingredient>
    @Query("SELECT * FROM ingredient_properties") suspend fun dumpProperties(): List<IngredientProperty>
    @Query("SELECT * FROM cost_records") suspend fun dumpCosts(): List<CostRecord>
    @Query("SELECT * FROM experiments") suspend fun dumpExperiments(): List<Experiment>
    @Query("SELECT * FROM experiment_variables") suspend fun dumpVariables(): List<ExperimentVariable>
    @Query("SELECT * FROM process_measurements") suspend fun dumpMeasurements(): List<ProcessMeasurement>
    @Query("SELECT * FROM checklist_items") suspend fun dumpChecklist(): List<ChecklistItem>
    @Query("SELECT * FROM experiment_notes") suspend fun dumpNotes(): List<ExperimentNote>
    @Query("SELECT * FROM experiment_photos") suspend fun dumpPhotos(): List<ExperimentPhoto>
    @Query("SELECT * FROM sensory_evaluations") suspend fun dumpEvaluations(): List<SensoryEvaluation>
    @Query("SELECT * FROM experiment_recommendations") suspend fun dumpRecs(): List<ExperimentRecommendation>

    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putRecipes(l: List<Recipe>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putVersions(l: List<RecipeVersion>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putIngredients(l: List<Ingredient>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putProperties(l: List<IngredientProperty>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putCosts(l: List<CostRecord>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putExperiments(l: List<Experiment>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putVariables(l: List<ExperimentVariable>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putMeasurements(l: List<ProcessMeasurement>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putChecklist(l: List<ChecklistItem>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putNotes(l: List<ExperimentNote>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putPhotos(l: List<ExperimentPhoto>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putEvaluations(l: List<SensoryEvaluation>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putRecs(l: List<ExperimentRecommendation>)

    @Query("DELETE FROM recipes") suspend fun clearRecipes()
    @Query("DELETE FROM experiments") suspend fun clearExperiments()
    @Query("DELETE FROM experiment_photos") suspend fun clearPhotos()
    @Query("DELETE FROM ingredient_properties") suspend fun clearProperties()

    // ---- Ar-Ge: profil, protokol, uretim ----
    @Query("SELECT * FROM recipe_profiles WHERE versionId = :versionId")
    fun profileOf(versionId: Long): Flow<RecipeProfile?>

    @Query("SELECT * FROM recipe_profiles WHERE versionId = :versionId")
    suspend fun profileOnce(versionId: Long): RecipeProfile?

    @Query("SELECT * FROM recipe_profiles")
    fun allProfiles(): Flow<List<RecipeProfile>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(p: RecipeProfile)

    @Query("SELECT * FROM protocol_steps WHERE versionId = :versionId ORDER BY stage, sortOrder, id")
    fun stepsOf(versionId: Long): Flow<List<ProtocolStep>>

    @Query("SELECT * FROM protocol_steps WHERE versionId = :versionId ORDER BY stage, sortOrder, id")
    suspend fun stepsOnce(versionId: Long): List<ProtocolStep>

    @Query("SELECT * FROM protocol_steps ORDER BY versionId, stage, sortOrder, id")
    fun allSteps(): Flow<List<ProtocolStep>>

    @Insert
    suspend fun insertSteps(l: List<ProtocolStep>)

    @Query("SELECT * FROM production_runs WHERE id = :id")
    fun run(id: Long): Flow<ProductionRun?>

    @Query("SELECT * FROM production_runs WHERE id = :id")
    suspend fun runOnce(id: Long): ProductionRun?

    @Query("SELECT * FROM production_runs WHERE status = 'ACTIVE' ORDER BY startedAt DESC")
    fun activeRuns(): Flow<List<ProductionRun>>

    @Query("SELECT * FROM production_runs WHERE experimentId = :expId ORDER BY startedAt DESC LIMIT 1")
    fun runOfExperiment(expId: Long): Flow<ProductionRun?>

    @Query("SELECT * FROM production_runs WHERE experimentId = :expId ORDER BY startedAt DESC LIMIT 1")
    suspend fun runOfExperimentOnce(expId: Long): ProductionRun?

    @Query("SELECT * FROM sensory_evaluations WHERE experimentId = :expId LIMIT 1")
    suspend fun evaluationOnce(expId: Long): SensoryEvaluation?

    @Query("SELECT * FROM staling_checks WHERE experimentId = :expId ORDER BY hourMark")
    suspend fun stalingOnce(expId: Long): List<StalingCheck>

    @Query("SELECT * FROM experiment_notes WHERE experimentId = :expId ORDER BY createdAt")
    suspend fun notesOnce(expId: Long): List<ExperimentNote>

    @Insert
    suspend fun insertRun(r: ProductionRun): Long

    @Update
    suspend fun updateRun(r: ProductionRun)

    @Query("SELECT * FROM run_items WHERE runId = :runId")
    fun runItems(runId: Long): Flow<List<RunItem>>

    @Query("SELECT * FROM run_items WHERE runId = :runId")
    suspend fun runItemsOnce(runId: Long): List<RunItem>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRunItem(i: RunItem)

    @Query("SELECT * FROM run_timers WHERE runId = :runId ORDER BY startedAt")
    fun timersOf(runId: Long): Flow<List<RunTimer>>

    @Query("SELECT * FROM run_timers WHERE runId = :runId ORDER BY startedAt")
    suspend fun timersOnce(runId: Long): List<RunTimer>

    @Query("SELECT * FROM run_timers WHERE id = :id")
    suspend fun timerOnce(id: Long): RunTimer?

    @Insert
    suspend fun insertTimer(t: RunTimer): Long

    @Update
    suspend fun updateTimer(t: RunTimer)

    @Delete
    suspend fun deleteTimer(t: RunTimer)

    // ---- 0/24/48 saat testi ----
    @Query("SELECT * FROM staling_checks WHERE experimentId = :expId ORDER BY hourMark")
    fun stalingOf(expId: Long): Flow<List<StalingCheck>>

    @Query("SELECT * FROM staling_checks")
    fun allStaling(): Flow<List<StalingCheck>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStaling(c: StalingCheck)

    // ---- Fiyat listesi ----
    @Query("SELECT * FROM prices ORDER BY label")
    fun prices(): Flow<List<PriceEntry>>

    @Query("SELECT * FROM prices")
    suspend fun pricesOnce(): List<PriceEntry>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPrice(p: PriceEntry)

    @Query("SELECT * FROM recipes WHERE code = :code LIMIT 1")
    suspend fun recipeByCode(code: String): Recipe?

    @Query("SELECT * FROM recipe_profiles") suspend fun dumpProfiles(): List<RecipeProfile>
    @Query("SELECT * FROM protocol_steps") suspend fun dumpSteps(): List<ProtocolStep>
    @Query("SELECT * FROM staling_checks") suspend fun dumpStaling(): List<StalingCheck>
    @Query("SELECT * FROM prices") suspend fun dumpPrices(): List<PriceEntry>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putProfiles(l: List<RecipeProfile>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putSteps(l: List<ProtocolStep>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putStaling(l: List<StalingCheck>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun putPrices(l: List<PriceEntry>)
    @Query("DELETE FROM prices") suspend fun clearPrices()
}


@Database(
    entities = [
        Recipe::class, RecipeVersion::class, Ingredient::class, IngredientProperty::class, CostRecord::class,
        Experiment::class, ExperimentVariable::class, ProcessMeasurement::class, ChecklistItem::class,
        ExperimentNote::class, ExperimentPhoto::class, SensoryEvaluation::class, ExperimentRecommendation::class,
        BackupMetadata::class, RecipeProfile::class, ProtocolStep::class, ProductionRun::class, RunItem::class,
        RunTimer::class, StalingCheck::class, PriceEntry::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDb : RoomDatabase() {
    abstract fun dao(): BDao

    companion object {
        @Volatile
        private var inst: AppDb? = null

        /**
         * Surum 1 -> 2: yalnizca yeni sutun ve tablo ekler. Mevcut kayitlara dokunmaz; eski satirlar
         * yeni sutunlarda varsayilan degerleri alir.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                for (sql in MIGRATION_1_2_SQL) db.execSQL(sql)
            }
        }

        val MIGRATION_1_2_SQL: List<String> = listOf(
            "ALTER TABLE `recipes` ADD COLUMN `trialPrefix` TEXT NOT NULL DEFAULT ''",
            "ALTER TABLE `ingredients` ADD COLUMN `component` TEXT NOT NULL DEFAULT ''",
            "ALTER TABLE `ingredients` ADD COLUMN `inFormula` INTEGER NOT NULL DEFAULT 1",
            "ALTER TABLE `ingredients` ADD COLUMN `priceKey` TEXT NOT NULL DEFAULT ''",
            "ALTER TABLE `experiments` ADD COLUMN `recipeSnapshot` TEXT NOT NULL DEFAULT ''",
            "ALTER TABLE `sensory_evaluations` ADD COLUMN `elasticity` INTEGER",
            "ALTER TABLE `sensory_evaluations` ADD COLUMN `butterTaste` INTEGER",
            "ALTER TABLE `sensory_evaluations` ADD COLUMN `sweetness` INTEGER",
            "ALTER TABLE `sensory_evaluations` ADD COLUMN `innerTexture` INTEGER",
            "ALTER TABLE `sensory_evaluations` ADD COLUMN `nextParam` TEXT NOT NULL DEFAULT ''",
            "CREATE TABLE IF NOT EXISTS `recipe_profiles` (`versionId` INTEGER NOT NULL, `purpose` TEXT NOT NULL, `targetTexture` TEXT NOT NULL, `techniques` TEXT NOT NULL, `advantages` TEXT NOT NULL, `risks` TEXT NOT NULL, `evidence` TEXT NOT NULL, `experimental` INTEGER NOT NULL, PRIMARY KEY(`versionId`), FOREIGN KEY(`versionId`) REFERENCES `recipe_versions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
            "CREATE TABLE IF NOT EXISTS `protocol_steps` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `versionId` INTEGER NOT NULL, `stage` INTEGER NOT NULL, `stageTitle` TEXT NOT NULL, `sortOrder` INTEGER NOT NULL, `title` TEXT NOT NULL, `body` TEXT NOT NULL, `params` TEXT NOT NULL, `checkText` TEXT NOT NULL, `warning` TEXT NOT NULL, `expected` TEXT NOT NULL, `timerMin` INTEGER, `timerMax` INTEGER, `timerLabel` TEXT NOT NULL, `measureKeys` TEXT NOT NULL, `durationKey` TEXT NOT NULL, `dayOffset` INTEGER NOT NULL, `parallel` INTEGER NOT NULL, `optional` INTEGER NOT NULL, FOREIGN KEY(`versionId`) REFERENCES `recipe_versions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
            "CREATE INDEX IF NOT EXISTS `index_protocol_steps_versionId` ON `protocol_steps` (`versionId`)",
            "CREATE TABLE IF NOT EXISTS `production_runs` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `versionId` INTEGER NOT NULL, `experimentId` INTEGER, `startedAt` INTEGER NOT NULL, `finishedAt` INTEGER, `status` TEXT NOT NULL, `currentStage` INTEGER NOT NULL)",
            "CREATE INDEX IF NOT EXISTS `index_production_runs_versionId` ON `production_runs` (`versionId`)",
            "CREATE TABLE IF NOT EXISTS `run_items` (`runId` INTEGER NOT NULL, `itemKey` TEXT NOT NULL, `done` INTEGER NOT NULL, `at` INTEGER NOT NULL, PRIMARY KEY(`runId`, `itemKey`), FOREIGN KEY(`runId`) REFERENCES `production_runs`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
            "CREATE TABLE IF NOT EXISTS `run_timers` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `runId` INTEGER NOT NULL, `stepId` INTEGER NOT NULL, `startedAt` INTEGER NOT NULL, `endsAt` INTEGER NOT NULL, `maxEndsAt` INTEGER NOT NULL, `stoppedAt` INTEGER, `label` TEXT NOT NULL, FOREIGN KEY(`runId`) REFERENCES `production_runs`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
            "CREATE INDEX IF NOT EXISTS `index_run_timers_runId` ON `run_timers` (`runId`)",
            "CREATE TABLE IF NOT EXISTS `staling_checks` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `experimentId` INTEGER NOT NULL, `hourMark` INTEGER NOT NULL, `measuredAt` INTEGER NOT NULL, `storage` TEXT NOT NULL, `ambientC` REAL, `weightG` REAL, `heightMm` REAL, `loadedMm` REAL, `afterMm` REAL, `softness` INTEGER, `visual` TEXT NOT NULL, FOREIGN KEY(`experimentId`) REFERENCES `experiments`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
            "CREATE UNIQUE INDEX IF NOT EXISTS `index_staling_checks_experimentId_hourMark` ON `staling_checks` (`experimentId`, `hourMark`)",
            "CREATE TABLE IF NOT EXISTS `prices` (`key` TEXT NOT NULL, `label` TEXT NOT NULL, `price` REAL, `unit` TEXT NOT NULL, `unitGrams` REAL, `source` TEXT NOT NULL, `checkedAt` INTEGER, `note` TEXT NOT NULL, PRIMARY KEY(`key`))"
        )

        /** Yalnizca testler icin: tekil ornegi kapatip sifirlar. */
        fun resetForTests() {
            synchronized(this) {
                inst?.close()
                inst = null
            }
        }

        fun get(ctx: Context): AppDb {
            val cur = inst
            if (cur != null) return cur
            return synchronized(this) {
                val again = inst
                if (again != null) again
                else {
                    val created = Room.databaseBuilder(ctx.applicationContext, AppDb::class.java, "briochelab.db")
                        .addMigrations(MIGRATION_1_2)
                        .build()
                    inst = created
                    created
                }
            }
        }
    }
}
