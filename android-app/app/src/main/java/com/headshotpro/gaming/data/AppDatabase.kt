package com.headshotpro.gaming.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.headshotpro.gaming.domain.SensitivityResult
import org.json.JSONArray
import org.json.JSONObject

/** "Kaydet" ile saklanan hassasiyet ayarı. */
data class SavedEntry(
    val name: String,
    val result: SensitivityResult,
    val dpi: Int,
    val id: Long = 0,
    val createdAt: Long = 0
)

/** Elle girilen antrenman test sonucu. */
data class TrainingLog(
    val hsPct: Int,
    val accPct: Int,
    val note: String,
    val id: Long = 0,
    val createdAt: Long = 0
)

/** "Beğenmedim, Yenile" ile gelen her yeni öneri. */
data class RefreshRecord(
    val title: String,
    val result: SensitivityResult,
    val id: Long = 0,
    val createdAt: Long = 0
)

/**
 * Uygulamanın telefondaki veritabanı (SQLite). İnternet gerektirmez, veriler telefondan çıkmaz.
 */
class AppDatabase private constructor(private val appContext: Context) :
    SQLiteOpenHelper(appContext, FILE_NAME, null, VERSION) {

    override fun onConfigure(db: SQLiteDatabase) {
        db.enableWriteAheadLogging()
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE saved_settings (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, $RESULT_SCHEMA, dpi INTEGER NOT NULL, created_at INTEGER NOT NULL)")
        db.execSQL("CREATE TABLE training_logs (id INTEGER PRIMARY KEY AUTOINCREMENT, hs_pct INTEGER NOT NULL, acc_pct INTEGER NOT NULL, note TEXT NOT NULL, created_at INTEGER NOT NULL)")
        db.execSQL("CREATE TABLE refresh_history (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, $RESULT_SCHEMA, created_at INTEGER NOT NULL)")
        importOldData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Henüz tek sürüm var. Yeni tablo veya sütun eklenince burada, veri silinmeden eklenmeli.
    }

    // ---- Kayıtlı ayarlar ----

    fun savedSettings(): List<SavedEntry> = readAll("saved_settings", null) { c ->
        SavedEntry(c.text("name"), c.result(), c.int("dpi"), c.long("id"), c.long("created_at"))
    }

    /** Kaydedilemezse null döner. */
    fun addSaved(name: String, result: SensitivityResult, dpi: Int): SavedEntry? {
        val now = System.currentTimeMillis()
        val id = insert("saved_settings", savedValues(name, result, dpi, now))
        return if (id < 0) null else SavedEntry(name, result, dpi, id, now)
    }

    fun deleteSaved(id: Long): Boolean = runCatching {
        writableDatabase.delete("saved_settings", "id = ?", arrayOf(id.toString())) > 0
    }.getOrDefault(false)

    // ---- Antrenman günlüğü ----

    fun trainingLogs(): List<TrainingLog> = readAll("training_logs", MAX_LOGS) { c ->
        TrainingLog(c.int("hs_pct"), c.int("acc_pct"), c.text("note"), c.long("id"), c.long("created_at"))
    }

    fun addTrainingLog(hsPct: Int, accPct: Int, note: String): TrainingLog? {
        val now = System.currentTimeMillis()
        val id = insert("training_logs", logValues(hsPct, accPct, note, now))
        if (id < 0) return null
        keepNewest("training_logs", MAX_LOGS)
        return TrainingLog(hsPct, accPct, note, id, now)
    }

    // ---- Yenileme geçmişi ----

    fun refreshHistory(): List<RefreshRecord> = readAll("refresh_history", MAX_HISTORY) { c ->
        RefreshRecord(c.text("title"), c.result(), c.long("id"), c.long("created_at"))
    }

    fun addRefresh(title: String, result: SensitivityResult): RefreshRecord? {
        val now = System.currentTimeMillis()
        val values = resultValues(result).apply {
            put("title", title)
            put("created_at", now)
        }
        val id = insert("refresh_history", values)
        if (id < 0) return null
        keepNewest("refresh_history", MAX_HISTORY)
        return RefreshRecord(title, result, id, now)
    }

    fun clearRefreshHistory(): Boolean = runCatching {
        writableDatabase.delete("refresh_history", null, null)
        true
    }.getOrDefault(false)

    // ---- Yardımcılar ----

    private fun insert(table: String, values: ContentValues): Long =
        runCatching { writableDatabase.insert(table, null, values) }.getOrDefault(-1L)

    private fun keepNewest(table: String, count: Int) {
        runCatching {
            writableDatabase.execSQL("DELETE FROM $table WHERE id NOT IN (SELECT id FROM $table ORDER BY id DESC LIMIT $count)")
        }
    }

    private fun <T> readAll(table: String, limit: Int?, map: (Cursor) -> T): List<T> = runCatching {
        val out = ArrayList<T>()
        readableDatabase.query(table, null, null, null, null, null, "id DESC", limit?.toString()).use { c ->
            while (c.moveToNext()) out.add(map(c))
        }
        out
    }.getOrDefault(ArrayList())

    private fun savedValues(name: String, r: SensitivityResult, dpi: Int, at: Long) = resultValues(r).apply {
        put("name", name)
        put("dpi", dpi)
        put("created_at", at)
    }

    private fun logValues(hsPct: Int, accPct: Int, note: String, at: Long) = ContentValues().apply {
        put("hs_pct", hsPct)
        put("acc_pct", accPct)
        put("note", note)
        put("created_at", at)
    }

    private fun resultValues(r: SensitivityResult) = ContentValues().apply {
        put("general", r.general)
        put("red_dot", r.redDot)
        put("scope_2x", r.scope2x)
        put("scope_4x", r.scope4x)
        put("sniper", r.sniperScope)
        put("free_look", r.freeLook)
        put("fire_button", r.fireButtonSizePct)
        put("fire_placement", r.fireButtonPlacement)
        put("dpi_min", r.dpiDeltaMin)
        put("dpi_max", r.dpiDeltaMax)
    }

    private fun Cursor.int(column: String) = getInt(getColumnIndexOrThrow(column))
    private fun Cursor.long(column: String) = getLong(getColumnIndexOrThrow(column))
    private fun Cursor.text(column: String) = getString(getColumnIndexOrThrow(column))

    private fun Cursor.result() = SensitivityResult(
        general = int("general"),
        redDot = int("red_dot"),
        scope2x = int("scope_2x"),
        scope4x = int("scope_4x"),
        sniperScope = int("sniper"),
        freeLook = int("free_look"),
        fireButtonSizePct = int("fire_button"),
        fireButtonPlacement = text("fire_placement"),
        dpiDeltaMin = int("dpi_min"),
        dpiDeltaMax = int("dpi_max")
    )

    /** 1.2.0 ve öncesinde kayıtlar ayar dosyasında tutuluyordu. Veritabanı ilk kurulurken bir kez aktarılır. */
    private fun importOldData(db: SQLiteDatabase) {
        val prefs = appContext.getSharedPreferences(OLD_PREFS, Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        // Eski listede en yeni kayıt baştaydı; sıra bozulmasın diye sondan başa eklenir.
        oldRows(prefs.getString("saved", null)).asReversed().forEach { o ->
            runCatching {
                val r = SensitivityResult(
                    general = o.getInt("g"),
                    redDot = o.getInt("rd"),
                    scope2x = o.getInt("s2"),
                    scope4x = o.getInt("s4"),
                    sniperScope = o.getInt("sn"),
                    freeLook = o.getInt("fl"),
                    fireButtonSizePct = o.getInt("fb"),
                    fireButtonPlacement = o.getString("fp"),
                    dpiDeltaMin = o.getInt("d1"),
                    dpiDeltaMax = o.getInt("d2")
                )
                db.insert("saved_settings", null, savedValues(o.getString("name"), r, o.getInt("dpi"), now))
            }
        }
        oldRows(prefs.getString("logs", null)).asReversed().forEach { o ->
            db.insert("training_logs", null, logValues(o.optInt("hs"), o.optInt("acc"), o.optString("note"), now))
        }
    }

    private fun oldRows(json: String?): List<JSONObject> = runCatching {
        val a = JSONArray(json ?: "[]")
        (0 until a.length()).map { a.getJSONObject(it) }
    }.getOrDefault(emptyList())

    companion object {
        private const val FILE_NAME = "headshot_pro.db"
        private const val VERSION = 1
        private const val OLD_PREFS = "headshot_pro"
        const val MAX_LOGS = 200
        const val MAX_HISTORY = 20

        private const val RESULT_SCHEMA =
            "general INTEGER NOT NULL, red_dot INTEGER NOT NULL, scope_2x INTEGER NOT NULL, scope_4x INTEGER NOT NULL, " +
                "sniper INTEGER NOT NULL, free_look INTEGER NOT NULL, fire_button INTEGER NOT NULL, fire_placement TEXT NOT NULL, " +
                "dpi_min INTEGER NOT NULL, dpi_max INTEGER NOT NULL"

        @Volatile
        private var instance: AppDatabase? = null

        /** Uygulama boyunca tek bağlantı kullanılır. */
        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: AppDatabase(context.applicationContext).also { instance = it }
        }
    }
}
