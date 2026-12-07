package com.briochelab.app.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "recipes")
data class Recipe(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val code: String,
    val name: String,
    val description: String = "",
    val goal: String = "",
    val notes: String = "",
    val createdAt: Long,
    /** Deneme kodu oneki (ornegin "AK" -> AK-001). Bos ise BL-YIL-NNN kullanilir. */
    val trialPrefix: String = ""
)

@Entity(
    tableName = "recipe_versions",
    foreignKeys = [ForeignKey(entity = Recipe::class, parentColumns = ["id"], childColumns = ["recipeId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("recipeId")]
)
data class RecipeVersion(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val recipeId: Long,
    val versionNo: Int,
    val parentVersionId: Long? = null,
    val createdAt: Long,
    val note: String = "",
    val flourBrand: String = "",
    val flourType: String = "",
    val flourProtein: Double? = null,
    val flourSpecs: String = "",
    val yeastType: String = "",
    val yeastBrand: String = "",
    val mixMethod: String = "",
    val fermentMethod: String = "",
    val bakeMethod: String = "",
    val expectedDoughG: Double? = null,
    val targetPieceG: Double? = null,
    val lossPct: Double? = null
)

@Entity(
    tableName = "ingredients",
    foreignKeys = [ForeignKey(entity = RecipeVersion::class, parentColumns = ["id"], childColumns = ["versionId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("versionId")]
)
data class Ingredient(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val versionId: Long,
    val name: String,
    val category: String,
    val grams: Double,
    val waterPercent: Double? = null,
    val price: Double? = null,
    val priceUnit: String = "KG",
    val unitGrams: Double? = null,
    val sortOrder: Int = 0,
    /** Hamurdaki bolumu: "Tangzhong", "Poolish", "Ana hamur", "Yüzey" vb. Bos = belirtilmemis. */
    val component: String = "",
    /** false ise malzeme hamur formulune dahil degildir (cila, pisirme sonrasi surme). Maliyete dahildir. */
    val inFormula: Boolean = true,
    /** Ortak fiyat listesindeki anahtar. Satirda fiyat yoksa buradan alinir. */
    val priceKey: String = ""
)

/** Kategori bazli, kullanici tarafindan duzenlenebilir su orani tablosu. */
@Entity(tableName = "ingredient_properties")
data class IngredientProperty(
    @PrimaryKey val category: String,
    val waterPercent: Double?
)

@Entity(
    tableName = "cost_records",
    foreignKeys = [ForeignKey(entity = RecipeVersion::class, parentColumns = ["id"], childColumns = ["versionId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index(value = ["versionId"], unique = true)]
)
data class CostRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val versionId: Long,
    val packagingPerPiece: Double? = null,
    val energyTotal: Double? = null,
    val laborTotal: Double? = null,
    val otherTotal: Double? = null,
    val salePrice: Double? = null
)

@Entity(
    tableName = "experiments",
    indices = [Index(value = ["code"], unique = true), Index("versionId")]
)
data class Experiment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val code: String,
    val name: String,
    val date: Long,
    val versionId: Long? = null,
    val previousExperimentId: Long? = null,
    val purpose: String = "",
    val problem: String = "",
    val hypothesis: String = "",
    val expected: String = "",
    val successCriteria: String = "",
    val priority: Int = 1,
    val notes: String = "",
    val status: String = "ACTIVE",
    val createdAt: Long,
    val completedAt: Long? = null,
    val tags: String = "",
    /** Deneme olusturuldugu andaki recete ve gramajlarin degismez kopyasi (JSON). */
    val recipeSnapshot: String = ""
)

@Entity(
    tableName = "experiment_variables",
    foreignKeys = [ForeignKey(entity = Experiment::class, parentColumns = ["id"], childColumns = ["experimentId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("experimentId")]
)
data class ExperimentVariable(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val experimentId: Long,
    val label: String,
    val oldValue: String = "",
    val newValue: String = ""
)

@Entity(
    tableName = "process_measurements",
    foreignKeys = [ForeignKey(entity = Experiment::class, parentColumns = ["id"], childColumns = ["experimentId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index(value = ["experimentId", "fieldKey"], unique = true)]
)
data class ProcessMeasurement(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val experimentId: Long,
    val fieldKey: String,
    val numValue: Double? = null,
    val textValue: String = "",
    /** true = olculdu, false = tahmin / plan. */
    val measured: Boolean = true
)

@Entity(
    tableName = "checklist_items",
    foreignKeys = [ForeignKey(entity = Experiment::class, parentColumns = ["id"], childColumns = ["experimentId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("experimentId")]
)
data class ChecklistItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val experimentId: Long,
    val stage: Int,
    val text: String,
    /** 0 bekliyor, 1 tamamlandi, 2 atlandi, 3 ilgili degil */
    val status: Int = 0,
    val comment: String = "",
    val sortOrder: Int = 0
)

@Entity(
    tableName = "experiment_notes",
    foreignKeys = [ForeignKey(entity = Experiment::class, parentColumns = ["id"], childColumns = ["experimentId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("experimentId")]
)
data class ExperimentNote(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val experimentId: Long,
    val stage: Int = 0,
    val title: String = "",
    val tags: String = "",
    val body: String,
    val createdAt: Long,
    val updatedAt: Long? = null
)

/** Fotograf deneye veya recete surumune baglanir. dosya adi uygulamanin photos klasorune gore tutulur. */
@Entity(tableName = "experiment_photos", indices = [Index("experimentId"), Index("versionId")])
data class ExperimentPhoto(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val experimentId: Long? = null,
    val versionId: Long? = null,
    val slot: String = "",
    val fileName: String,
    val caption: String = "",
    val createdAt: Long
)

@Entity(
    tableName = "sensory_evaluations",
    foreignKeys = [ForeignKey(entity = Experiment::class, parentColumns = ["id"], childColumns = ["experimentId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index(value = ["experimentId"], unique = true)]
)
data class SensoryEvaluation(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val experimentId: Long,
    val softness: Int? = null,
    val crumb: Int? = null,
    val aroma: Int? = null,
    val volume: Int? = null,
    val height: Int? = null,
    val roundness: Int? = null,
    val color: Int? = null,
    val slicing: Int? = null,
    val sauce: Int? = null,
    val nextDaySoft: Int? = null,
    val overall: Int? = null,
    val day1Soft: Int? = null,
    /** null belirsiz, 1 ulasildi, 0 ulasilamadi */
    val goalMet: Int? = null,
    val freeText: String = "",
    val failures: String = "",
    val nextSuggestion: String = "",
    val updatedAt: Long,
    val elasticity: Int? = null,
    val butterTaste: Int? = null,
    val sweetness: Int? = null,
    val innerTexture: Int? = null,
    /** Bir sonraki denemede degistirilecek parametre. */
    val nextParam: String = ""
)

@Entity(
    tableName = "experiment_recommendations",
    foreignKeys = [ForeignKey(entity = Experiment::class, parentColumns = ["id"], childColumns = ["experimentId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index(value = ["experimentId", "ruleKey"], unique = true)]
)
data class ExperimentRecommendation(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val experimentId: Long,
    val ruleKey: String,
    /** 0 yeni, 1 kabul, 2 reddedildi, 3 kendi plani */
    val status: Int = 0,
    val userPlan: String = "",
    val updatedAt: Long
)

@Entity(tableName = "backup_metadata")
data class BackupMetadata(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val createdAt: Long,
    val kind: String,
    val appVersion: String,
    val schemaVersion: Int,
    val itemCount: Int
)

/** Ar-Ge recete surumunun aciklayici bilgileri (amac, doku hedefi, teknikler, riskler). */
@Entity(
    tableName = "recipe_profiles",
    foreignKeys = [ForeignKey(entity = RecipeVersion::class, parentColumns = ["id"], childColumns = ["versionId"], onDelete = ForeignKey.CASCADE)]
)
data class RecipeProfile(
    @PrimaryKey val versionId: Long,
    val purpose: String = "",
    val targetTexture: String = "",
    val techniques: String = "",
    val advantages: String = "",
    val risks: String = "",
    val evidence: String = "",
    val experimental: Boolean = true
)

/**
 * Uretim protokolunun bir alt adimi. Metinlerdeki {g:Malzeme adi} yer tutuculari, gosterimde
 * surumun guncel gramajlariyla doldurulur; boylece adimlar ve malzeme listesi hep ayni sayilari gosterir.
 */
@Entity(
    tableName = "protocol_steps",
    foreignKeys = [ForeignKey(entity = RecipeVersion::class, parentColumns = ["id"], childColumns = ["versionId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("versionId")]
)
data class ProtocolStep(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val versionId: Long,
    val stage: Int,
    val stageTitle: String,
    val sortOrder: Int,
    val title: String,
    val body: String = "",
    val params: String = "",
    val checkText: String = "",
    val warning: String = "",
    val expected: String = "",
    /** Zamanlayici alt ve ust siniri (dakika). Ikisi de null ise zamanlayici yok. */
    val timerMin: Int? = null,
    val timerMax: Int? = null,
    val timerLabel: String = "",
    /** Bu adimda hizli girilecek olcum alanlari (Fields anahtarlari, virgulle). */
    val measureKeys: String = "",
    /** Zamanlayici bitince gecen surenin yazilacagi olcum alani (ayni anahtarli adimlarin sureleri toplanir). */
    val durationKey: String = "",
    /** -1 = onceki gun, 0 = uretim gunu. */
    val dayOffset: Int = 0,
    /** true ise baska bir adimla ayni anda yurur (toplam sureye eklenmez). */
    val parallel: Boolean = false,
    val optional: Boolean = false
)

/** Mutfakta yurutulen bir uretim oturumu. Ilerleme veritabaninda tutulur; ekrandan cikinca kaybolmaz. */
@Entity(tableName = "production_runs", indices = [Index("versionId")])
data class ProductionRun(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val versionId: Long,
    val experimentId: Long? = null,
    val startedAt: Long,
    val finishedAt: Long? = null,
    /** ACTIVE, DONE, CANCELLED */
    val status: String = "ACTIVE",
    val currentStage: Int = 1
)

/** Oturumdaki isaretler: "step:<id>" tamamlanan adim, "ing:<id>" tartilan malzeme. */
@Entity(
    tableName = "run_items",
    primaryKeys = ["runId", "itemKey"],
    foreignKeys = [ForeignKey(entity = ProductionRun::class, parentColumns = ["id"], childColumns = ["runId"], onDelete = ForeignKey.CASCADE)]
)
data class RunItem(
    val runId: Long,
    val itemKey: String,
    val done: Boolean,
    val at: Long
)

/** Calisan veya biten zamanlayici. Kalan sure duvar saatinden hesaplanir; uygulama kapansa da dogru kalir. */
@Entity(
    tableName = "run_timers",
    foreignKeys = [ForeignKey(entity = ProductionRun::class, parentColumns = ["id"], childColumns = ["runId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("runId")]
)
data class RunTimer(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val runId: Long,
    val stepId: Long,
    val startedAt: Long,
    val endsAt: Long,
    val maxEndsAt: Long,
    val stoppedAt: Long? = null,
    val label: String = ""
)

/** 0 / 24 / 48 saat bayatlama olcumu (ayni partiden ayrilan ekmekler). */
@Entity(
    tableName = "staling_checks",
    foreignKeys = [ForeignKey(entity = Experiment::class, parentColumns = ["id"], childColumns = ["experimentId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index(value = ["experimentId", "hourMark"], unique = true)]
)
data class StalingCheck(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val experimentId: Long,
    val hourMark: Int,
    val measuredAt: Long,
    val storage: String = "",
    val ambientC: Double? = null,
    val weightG: Double? = null,
    val heightMm: Double? = null,
    val loadedMm: Double? = null,
    val afterMm: Double? = null,
    val softness: Int? = null,
    val visual: String = ""
)

/** Ortak, elle guncellenen fiyat listesi. Kaynak ve kontrol tarihi her fiyatla birlikte tutulur. */
@Entity(tableName = "prices")
data class PriceEntry(
    @PrimaryKey val key: String,
    val label: String,
    /** KG biriminde TL/kg, ADET biriminde TL/adet. */
    val price: Double? = null,
    val unit: String = "KG",
    val unitGrams: Double? = null,
    val source: String = "",
    val checkedAt: Long? = null,
    val note: String = ""
)
