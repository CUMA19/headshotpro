package com.headshotpro.gaming.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.hardware.display.DisplayManager
import android.view.Display
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.headshotpro.gaming.data.AppDatabase
import com.headshotpro.gaming.data.RefreshRecord
import com.headshotpro.gaming.data.SavedEntry
import com.headshotpro.gaming.data.TrainingLog
import com.headshotpro.gaming.domain.*
import com.headshotpro.gaming.ui.theme.*
import java.text.DateFormat
import java.util.Date
import kotlin.math.hypot
import kotlin.math.roundToInt

enum class AppTier(val label: String, val rank: Int) {
    FREE("FREE", 0),
    VIP_PRO("VIP PRO", 1),
    VIP_ULTIMATE("VIP ULTIMATE", 2)
}

enum class AppLang(val code: String, val label: String, val rtl: Boolean) {
    TR("tr", "TR", false),
    EN("en", "EN", false),
    AR("ar", "AR", true)
}

enum class MainTab(val icon: ImageVector, val labelTr: String, val labelEn: String, val labelAr: String) {
    HOME(Icons.Default.Home, "Ana Sayfa", "Home", "الرئيسية"),
    SENS(Icons.Default.Tune, "Hassasiyet", "Sens", "الحساسية"),
    PROFILES(Icons.Default.GpsFixed, "Profiller", "Profiles", "الملفات"),
    WEAPONS(Icons.Default.Bolt, "Silahlar", "Weapons", "الأسلحة"),
    VIP(Icons.Default.WorkspacePremium, "VIP", "VIP", "VIP")
}

data class DeviceSpec(
    val brand: String,
    val model: String,
    val sizeInches: Double,
    val hz: Int,
    val tier: String,
    val baseDpi: Int,
    val minDpi: Int,
    val maxDpi: Int
)

data class HsProfile(
    val name: String,
    val useCase: String,
    val minTier: AppTier,
    val general: Int,
    val redDot: Int,
    val scope2x: Int,
    val scope4x: Int,
    val sniper: Int,
    val freeLook: Int,
    val fireBtn: Int,
    val minHz: Int
)

data class WeaponPreset(
    val name: String,
    val category: String,
    val minTier: AppTier,
    val general: Int,
    val redDot: Int,
    val fireBtn: Int,
    val style: String
)

private val DEVICE_LIST = listOf(
    DeviceSpec("Xiaomi", "Redmi Note 8", 6.3, 60, "B", 392, 420, 470),
    DeviceSpec("Xiaomi", "14T Pro", 6.67, 144, "S+", 411, 445, 500),
    DeviceSpec("Redmi", "Note 13 Pro 5G", 6.67, 120, "A", 392, 430, 490),
    DeviceSpec("POCO", "X6 Pro", 6.67, 120, "S", 411, 440, 500),
    DeviceSpec("Samsung", "Galaxy S24 Ultra", 6.8, 120, "S+", 411, 450, 510),
    DeviceSpec("Samsung", "Galaxy A55 5G", 6.6, 120, "A", 392, 430, 480),
    DeviceSpec("OPPO", "Reno12 Pro", 6.7, 120, "A", 392, 425, 475),
    DeviceSpec("Vivo", "V40", 6.78, 120, "A", 400, 430, 480),
    DeviceSpec("Realme", "GT 6", 6.78, 120, "S", 411, 445, 500),
    DeviceSpec("Huawei", "Pura 70", 6.6, 120, "S", 392, 430, 485),
    DeviceSpec("Honor", "200 Pro", 6.78, 120, "S", 400, 435, 490),
    DeviceSpec("Tecno", "Camon 30 Pro", 6.78, 144, "A", 392, 425, 475),
    DeviceSpec("Infinix", "GT 20 Pro", 6.78, 144, "A", 392, 430, 485),
    DeviceSpec("OnePlus", "12", 6.82, 120, "S+", 411, 450, 510),
    DeviceSpec("Motorola", "Edge 50 Pro", 6.7, 144, "S", 400, 435, 490),
    DeviceSpec("Google Pixel", "9 Pro", 6.3, 120, "S", 411, 440, 495)
)

private val HS_PROFILES = listOf(
    HsProfile("Balanced Aim", "Genel / All-Round", AppTier.FREE, 165, 148, 132, 118, 86, 120, 52, 60),
    HsProfile("Precision Aim", "Taktik / Tactical", AppTier.FREE, 155, 140, 125, 115, 90, 105, 54, 60),
    HsProfile("Close Range", "Yakın Mesafe", AppTier.VIP_PRO, 192, 174, 142, 124, 82, 145, 44, 60),
    HsProfile("Long Range", "Uzak Mesafe", AppTier.VIP_PRO, 158, 138, 130, 122, 98, 110, 55, 60),
    HsProfile("One Tap", "M1887 / Deagle", AppTier.VIP_PRO, 196, 182, 145, 128, 88, 150, 43, 60),
    HsProfile("Ultra Drag", "Dikey Drag", AppTier.VIP_PRO, 198, 186, 152, 134, 92, 155, 42, 90),
    HsProfile("Pro Aim", "3-4 Parmak Claw", AppTier.VIP_ULTIMATE, 188, 170, 148, 130, 96, 140, 45, 90),
    HsProfile("Ultimate Headshot", "Maksimum Kontrol", AppTier.VIP_ULTIMATE, 195, 180, 155, 138, 95, 160, 44, 60)
)

private val WEAPONS = listOf(
    WeaponPreset("MP40", "SMG", AppTier.FREE, 192, 176, 44, "Fast Short Drag"),
    WeaponPreset("AK", "Assault Rifle", AppTier.FREE, 168, 152, 52, "Burst Drag"),
    WeaponPreset("SCAR", "Assault Rifle", AppTier.FREE, 170, 154, 50, "Smooth Vertical"),
    WeaponPreset("UMP", "SMG", AppTier.FREE, 186, 168, 46, "Mid-Close Drag"),
    WeaponPreset("M1887", "Shotgun", AppTier.VIP_PRO, 198, 184, 43, "J-Shape One Tap"),
    WeaponPreset("Desert Eagle", "Pistol", AppTier.VIP_PRO, 196, 180, 42, "Flick Up"),
    WeaponPreset("Woodpecker", "Assault Rifle", AppTier.VIP_PRO, 172, 158, 52, "Controlled Tap"),
    WeaponPreset("AWM", "Sniper", AppTier.VIP_ULTIMATE, 142, 124, 56, "Quick Scope")
)

private val LocalLang = staticCompositionLocalOf { AppLang.TR }

// ---- Yenileme (Beğenmedim, Yenile) ayarları ----

/** Ücretsiz pakette ilk öneriye ek olarak gösterilen hazır öneri sayısı. */
private const val FREE_ALTERNATIVES = 2

/** Geri Al ile en fazla kaç adım geriye dönülebileceği. */
private const val MAX_UNDO = 30

/** Profil ve silah kartlarında ilk değere ek olarak kaç farklı öneri olduğu. */
private fun presetAlternatives(tier: AppTier): Int = when (tier) {
    AppTier.FREE -> FREE_ALTERNATIVES
    AppTier.VIP_PRO -> 5
    AppTier.VIP_ULTIMATE -> SensitivityRefresher.MAX_ALTERNATIVES
}

private fun HsProfile.refreshed(step: Int): HsProfile {
    if (step <= 0) return this
    val base = SensitivityResult(general, redDot, scope2x, scope4x, sniper, freeLook, fireBtn, "", 0, 0)
    val r = SensitivityRefresher.alternatives(base, step).last()
    return copy(
        general = r.general, redDot = r.redDot, scope2x = r.scope2x, scope4x = r.scope4x,
        sniper = r.sniperScope, freeLook = r.freeLook, fireBtn = r.fireButtonSizePct
    )
}

private fun WeaponPreset.refreshed(step: Int): WeaponPreset {
    if (step <= 0) return this
    val base = SensitivityResult(general, redDot, redDot, redDot, 90, redDot, fireBtn, "", 0, 0)
    val r = SensitivityRefresher.alternatives(base, step).last()
    return copy(general = r.general, redDot = r.redDot, fireBtn = r.fireButtonSizePct)
}

private val StepsSaver = listSaver<List<SensitivityResult>, Any>(
    save = { list ->
        list.flatMap {
            listOf<Any>(
                it.general, it.redDot, it.scope2x, it.scope4x, it.sniperScope, it.freeLook,
                it.fireButtonSizePct, it.fireButtonPlacement, it.dpiDeltaMin, it.dpiDeltaMax
            )
        }
    },
    restore = { flat ->
        flat.chunked(10).map {
            SensitivityResult(
                it[0] as Int, it[1] as Int, it[2] as Int, it[3] as Int, it[4] as Int, it[5] as Int,
                it[6] as Int, it[7] as String, it[8] as Int, it[9] as Int
            )
        }
    }
)

private val LocksSaver = listSaver<Map<SensField, Int>, Int>(
    save = { m -> m.flatMap { listOf(it.key.ordinal, it.value) } },
    restore = { flat -> flat.chunked(2).associate { SensField.entries[it[0]] to it[1] } }
)

private fun tierAccent(tier: AppTier): Color = when (tier) {
    AppTier.FREE -> CardBorder
    AppTier.VIP_PRO -> CrimsonAccent
    AppTier.VIP_ULTIMATE -> VipGold
}

private fun tierCardColor(tier: AppTier): Color = when (tier) {
    AppTier.FREE -> SmokedCard
    AppTier.VIP_PRO -> ProCard
    AppTier.VIP_ULTIMATE -> UltimateCard
}

private fun pick(lang: AppLang, tr: String, en: String, ar: String): String = when (lang) {
    AppLang.TR -> tr
    AppLang.EN -> en
    AppLang.AR -> ar
}

@Composable
private fun t(tr: String, en: String, ar: String): String = pick(LocalLang.current, tr, en, ar)

@Composable
private fun placementText(p: String): String = when {
    p.startsWith("Lower") -> t("Sağ alt (yukarı sürüklemeye yer kalır)", p, "أسفل اليمين (مساحة للسحب إلى الأعلى)")
    p.startsWith("Mid") -> t("Sağ orta-alt (sabit dokunuş)", p, "وسط أسفل اليمين (ضغط ثابت)")
    else -> t("Sağ alt, başparmak hizası", p, "أسفل اليمين على مستوى الإبهام")
}

@Composable
private fun useCaseText(p: HsProfile): String = when (p.name) {
    "Balanced Aim" -> t("Genel", "All-Round", "عام")
    "Precision Aim" -> t("Taktik", "Tactical", "تكتيكي")
    "Close Range" -> t("Yakın Mesafe", "Close Range", "مسافة قريبة")
    "Long Range" -> t("Uzak Mesafe", "Long Range", "مسافة بعيدة")
    "Ultra Drag" -> t("Dikey Drag", "Vertical Drag", "سحب عمودي")
    "Pro Aim" -> t("3-4 Parmak Claw", "3-4 Finger Claw", "3-4 أصابع")
    "Ultimate Headshot" -> t("Maksimum Kontrol", "Maximum Control", "أقصى تحكم")
    else -> p.useCase
}

private fun findDevice(name: String): DeviceSpec? = DEVICE_LIST.find {
    val full = "${it.brand} ${it.model}"
    name.equals(full, ignoreCase = true) || name.endsWith(" $full", ignoreCase = true)
}

private fun deviceFromScreen(ctx: Context, name: String): DeviceSpec {
    val dm = ctx.resources.displayMetrics
    val display = (ctx.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager).getDisplay(Display.DEFAULT_DISPLAY)
    val hz = display?.supportedModes?.maxOfOrNull { it.refreshRate }?.roundToInt() ?: 60
    val w = (display?.mode?.physicalWidth ?: dm.widthPixels) / dm.xdpi
    val h = (display?.mode?.physicalHeight ?: dm.heightPixels) / dm.ydpi
    val inches = (hypot(w, h) * 10).roundToInt() / 10.0
    return DeviceSpec(
        brand = name.substringBefore(" ").ifBlank { "Android" },
        model = name.substringAfter(" "),
        sizeInches = if (inches in 4.0..13.0) inches else 6.5,
        hz = hz,
        tier = if (hz >= 120) "A" else "B",
        baseDpi = 392,
        minDpi = 420,
        maxDpi = 470
    )
}

/** Dil ve cihaz seçimi gibi küçük tercihler. Kayıtlar veritabanındadır (AppDatabase). */
private class AppStore(ctx: Context) {
    private val prefs = ctx.getSharedPreferences("headshot_pro", Context.MODE_PRIVATE)

    fun lang(): AppLang = AppLang.entries.find { it.code == prefs.getString("lang", null) } ?: AppLang.TR
    fun setLang(l: AppLang) = prefs.edit().putString("lang", l.code).apply()

    fun device(): DeviceSpec? = DEVICE_LIST.find { it.model == prefs.getString("device", null) }
    fun setDevice(d: DeviceSpec) = prefs.edit().putString("device", d.model).apply()
}

private fun copyText(ctx: Context, lang: AppLang, label: String, text: String) {
    val cb = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cb.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(ctx, pick(lang, "Kopyalandı", "Copied", "تم النسخ") + ": $label", Toast.LENGTH_SHORT).show()
}

@Composable
fun HeadshotProApp(detectedDeviceName: String) {
    val ctx = LocalContext.current
    val store = remember { AppStore(ctx) }
    val db = remember { AppDatabase.get(ctx) }
    var tab by rememberSaveable { mutableStateOf(MainTab.HOME) }
    var lang by remember { mutableStateOf(store.lang()) }
    var activeTier by rememberSaveable { mutableStateOf(AppTier.VIP_ULTIMATE) }
    var showDevicePicker by remember { mutableStateOf(false) }

    val initialDevice = remember(detectedDeviceName) {
        store.device() ?: findDevice(detectedDeviceName) ?: deviceFromScreen(ctx, detectedDeviceName)
    }
    var selectedDevice by remember { mutableStateOf(initialDevice) }

    // Sensitivity Engine State
    var playstyle by rememberSaveable { mutableStateOf(Playstyle.ONE_TAP) }
    var rangePref by rememberSaveable { mutableStateOf(RangePref.CLOSE) }
    var aimIssue by rememberSaveable { mutableStateOf(AimIssue.NONE) }
    var fingers by rememberSaveable { mutableIntStateOf(2) }
    var currentGeneral by rememberSaveable { mutableFloatStateOf(165f) }
    var currentDpi by rememberSaveable { mutableFloatStateOf(selectedDevice.baseDpi.toFloat()) }

    val savedList = remember { mutableStateListOf<SavedEntry>().apply { addAll(db.savedSettings()) } }
    val trainingLogs = remember { mutableStateListOf<TrainingLog>().apply { addAll(db.trainingLogs()) } }
    val refreshHistory = remember { mutableStateListOf<RefreshRecord>().apply { addAll(db.refreshHistory()) } }
    val onSaveFailed: () -> Unit = {
        Toast.makeText(ctx, pick(lang, "Kaydedilemedi. Telefonda boş yer olmayabilir.", "Could not save. Storage may be full.", "تعذّر الحفظ. قد تكون الذاكرة ممتلئة."), Toast.LENGTH_LONG).show()
    }

    // Hesaplanan ilk öneri. Ekranda görünen değer aşağıdaki sensResult'tur.
    val baseResult = remember(selectedDevice, playstyle, rangePref, aimIssue, fingers, currentGeneral) {
        SensitivityCalculator.compute(
            refreshRateHz = selectedDevice.hz,
            screenSizeInches = selectedDevice.sizeInches,
            playstyle = playstyle,
            hudFingers = fingers,
            rangePref = rangePref,
            aimIssue = aimIssue,
            currentGeneral = currentGeneral.roundToInt(),
            maxLimit = 200
        )
    }

    // Yenileme: her basış bir adım ekler, Geri Al son adımı siler.
    // Cihaz, oyun tarzı veya paket değişince öneriler baştan başlar.
    var refreshSteps by rememberSaveable(
        selectedDevice, playstyle, rangePref, aimIssue, fingers, currentGeneral, activeTier,
        stateSaver = StepsSaver
    ) { mutableStateOf(emptyList()) }
    var lockedValues by rememberSaveable(activeTier, stateSaver = LocksSaver) { mutableStateOf(emptyMap()) }
    var refreshGoal by rememberSaveable { mutableStateOf(RefreshGoal.MIXED) }
    var refreshStrength by rememberSaveable { mutableStateOf(RefreshStrength.MEDIUM) }
    var presetSteps by rememberSaveable { mutableStateOf(mapOf<String, Int>()) }

    val sensResult = (refreshSteps.lastOrNull() ?: baseResult).withValues(lockedValues)
    val previousResult = if (refreshSteps.isEmpty()) null
        else (refreshSteps.getOrNull(refreshSteps.size - 2) ?: baseResult).withValues(lockedValues)

    val recordRefresh: (SensitivityResult) -> Unit = { shown ->
        db.addRefresh("${selectedDevice.model} • $playstyle", shown)?.let {
            refreshHistory.add(0, it)
            if (refreshHistory.size > AppDatabase.MAX_HISTORY) refreshHistory.removeAt(refreshHistory.lastIndex)
        }
    }
    val onRefresh: () -> Unit = {
        if (activeTier == AppTier.FREE) {
            val alternatives = SensitivityRefresher.alternatives(baseResult, FREE_ALTERNATIVES)
            refreshSteps = if (refreshSteps.size < alternatives.size) refreshSteps + alternatives[refreshSteps.size] else emptyList()
            recordRefresh(refreshSteps.lastOrNull() ?: baseResult)
        } else {
            val next = SensitivityRefresher.next(
                base = baseResult,
                current = sensResult,
                goal = refreshGoal,
                strength = if (activeTier == AppTier.VIP_ULTIMATE) refreshStrength else RefreshStrength.MEDIUM,
                locked = lockedValues.keys
            )
            if (next != null) {
                refreshSteps = (refreshSteps + next).takeLast(MAX_UNDO)
                recordRefresh(next)
            } else {
                val msg = if (lockedValues.size == SensField.entries.size) {
                    pick(lang, "Tüm değerler kilitli. Önce birinin kilidini aç.", "Everything is locked. Unlock a value first.", "كل القيم مقفلة. افتح قفل إحداها أولاً.")
                } else {
                    pick(lang, "Bu yönde son sınıra geldin. Başka bir seçenek dene.", "You reached the limit. Try another option.", "وصلت إلى الحد الأقصى. جرّب خياراً آخر.")
                }
                Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()
            }
        }
    }
    val onRefreshPreset: (String) -> Unit = { key ->
        presetSteps = presetSteps + (key to ((presetSteps[key] ?: 0) + 1) % (presetAlternatives(activeTier) + 1))
    }

    val dir = if (lang.rtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(LocalLayoutDirection provides dir, LocalLang provides lang) {
        Scaffold(
            containerColor = ObsidianBlack,
            topBar = {
                TopBrandBar(
                    lang = lang,
                    tier = activeTier,
                    onLangCycle = {
                        lang = when (lang) {
                            AppLang.TR -> AppLang.EN
                            AppLang.EN -> AppLang.AR
                            AppLang.AR -> AppLang.TR
                        }
                        store.setLang(lang)
                    },
                    onTierClick = { tab = MainTab.VIP }
                )
            },
            bottomBar = {
                NavigationBar(containerColor = CharcoalSurface, tonalElevation = 0.dp) {
                    MainTab.entries.forEach { item ->
                        val title = when (lang) {
                            AppLang.TR -> item.labelTr
                            AppLang.EN -> item.labelEn
                            AppLang.AR -> item.labelAr
                        }
                        NavigationBarItem(
                            selected = tab == item,
                            onClick = { tab = item },
                            icon = {
                                Icon(
                                    item.icon,
                                    contentDescription = title,
                                    tint = if (tab == item) {
                                        if (item == MainTab.VIP) VipGoldBright else CrimsonGlow
                                    } else TextMuted
                                )
                            },
                            label = {
                                Text(
                                    title,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = if (tab == item) TextPrimary else TextMuted
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = SmokedCard
                            )
                        )
                    }
                }
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianBlack)
                    .padding(padding)
            ) {
                when (tab) {
                    MainTab.HOME -> DashboardScreen(
                        device = selectedDevice,
                        result = sensResult,
                        savedCount = savedList.size,
                        logs = trainingLogs,
                        onOpenDevices = { showDevicePicker = true },
                        onGoTab = { tab = it },
                        onRefresh = onRefresh,
                        onAddLog = { hs, acc, note ->
                            val log = db.addTrainingLog(hs, acc, note)
                            if (log == null) onSaveFailed() else {
                                trainingLogs.add(0, log)
                                Toast.makeText(ctx, pick(lang, "Test sonucu kaydedildi!", "Test result saved!", "تم حفظ نتيجة الاختبار!"), Toast.LENGTH_SHORT).show()
                            }
                        },
                        onCopyAll = {
                            val txt = "HEADSHOT PRO (${selectedDevice.model})\nGeneral: ${sensResult.general}\nRed Dot: ${sensResult.redDot}\n2X: ${sensResult.scope2x}\n4X: ${sensResult.scope4x}\nSniper: ${sensResult.sniperScope}\nFree Look: ${sensResult.freeLook}\nFire Button: %${sensResult.fireButtonSizePct}\nDPI: ${selectedDevice.minDpi}-${selectedDevice.maxDpi}"
                            copyText(ctx, lang, pick(lang, "Tüm Ayarlar", "All Settings", "كل الإعدادات"), txt)
                        }
                    )
                    MainTab.SENS -> SensitivityScreen(
                        device = selectedDevice,
                        result = sensResult,
                        previous = previousResult,
                        tier = activeTier,
                        stepCount = refreshSteps.size,
                        goal = refreshGoal,
                        strength = refreshStrength,
                        locked = lockedValues.keys,
                        onRefresh = onRefresh,
                        onUndo = { refreshSteps = refreshSteps.dropLast(1) },
                        onGoal = { refreshGoal = it },
                        onStrength = { refreshStrength = it },
                        onToggleLock = { f ->
                            lockedValues = if (f in lockedValues) lockedValues - f else lockedValues + (f to sensResult.valueOf(f))
                        },
                        onUpgrade = { tab = MainTab.VIP },
                        playstyle = playstyle,
                        rangePref = rangePref,
                        aimIssue = aimIssue,
                        fingers = fingers,
                        currentGeneral = currentGeneral,
                        currentDpi = currentDpi,
                        onPlaystyle = { playstyle = it },
                        onRange = { rangePref = it },
                        onIssue = { aimIssue = it },
                        onFingers = { fingers = it },
                        onCurrentGeneral = { currentGeneral = it },
                        onCurrentDpi = { currentDpi = it },
                        onSave = {
                            val entry = db.addSaved("${selectedDevice.model} • $playstyle", sensResult, currentDpi.roundToInt())
                            if (entry == null) onSaveFailed() else {
                                savedList.add(0, entry)
                                Toast.makeText(ctx, pick(lang, "Profil kaydedildi!", "Profile saved!", "تم حفظ الملف!"), Toast.LENGTH_SHORT).show()
                            }
                        },
                        onCopy = {
                            val txt = "G:${sensResult.general} RD:${sensResult.redDot} 2X:${sensResult.scope2x} 4X:${sensResult.scope4x} S:${sensResult.sniperScope} FL:${sensResult.freeLook} FireBtn:%${sensResult.fireButtonSizePct}"
                            copyText(ctx, lang, pick(lang, "Hassasiyet", "Sensitivity", "الحساسية"), txt)
                        }
                    )
                    MainTab.PROFILES -> ProfilesScreen(
                        activeTier = activeTier,
                        steps = presetSteps,
                        onRefreshProfile = { onRefreshPreset("p:${it.name}") },
                        onUpgrade = { tab = MainTab.VIP },
                        onCopyProfile = { p ->
                            val txt = "${p.name} — G:${p.general} RD:${p.redDot} 2X:${p.scope2x} 4X:${p.scope4x} S:${p.sniper} FL:${p.freeLook} FireBtn:%${p.fireBtn}"
                            copyText(ctx, lang, p.name, txt)
                        }
                    )
                    MainTab.WEAPONS -> WeaponsScreen(
                        activeTier = activeTier,
                        steps = presetSteps,
                        onRefreshWeapon = { onRefreshPreset("w:${it.name}") },
                        onUpgrade = { tab = MainTab.VIP },
                        onCopyWeapon = { w ->
                            copyText(ctx, lang, w.name, "${w.name} — G:${w.general} RD:${w.redDot} FireBtn:%${w.fireBtn}")
                        }
                    )
                    MainTab.VIP -> VipScreen(
                        activeTier = activeTier,
                        savedList = savedList,
                        onDelete = {
                            if (db.deleteSaved(it.id)) savedList.remove(it)
                        },
                        history = refreshHistory,
                        onCopyHistory = { h ->
                            val x = h.result
                            copyText(ctx, lang, h.title, "G:${x.general} RD:${x.redDot} 2X:${x.scope2x} 4X:${x.scope4x} S:${x.sniperScope} FL:${x.freeLook} FireBtn:%${x.fireButtonSizePct}")
                        },
                        onClearHistory = { if (db.clearRefreshHistory()) refreshHistory.clear() },
                        onSelectTier = {
                            activeTier = it
                            presetSteps = emptyMap()
                            Toast.makeText(ctx, "${it.label} " + pick(lang, "önizleme aktif!", "preview active!", "معاينة مفعّلة!"), Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }

        if (showDevicePicker) {
            AlertDialog(
                onDismissRequest = { showDevicePicker = false },
                containerColor = CharcoalSurface,
                title = { Text(t("Cihaz Seç (${DEVICE_LIST.size} Model)", "Select Device (${DEVICE_LIST.size})", "اختر الجهاز (${DEVICE_LIST.size})"), color = TextPrimary, fontWeight = FontWeight.Bold) },
                text = {
                    LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                        items(DEVICE_LIST) { dev ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedDevice = dev
                                        store.setDevice(dev)
                                        currentDpi = dev.baseDpi.toFloat()
                                        showDevicePicker = false
                                    }
                                    .padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("${dev.brand} ${dev.model}", color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                    Text("${dev.sizeInches}\" • ${dev.hz}Hz • DPI ${dev.minDpi}-${dev.maxDpi}", color = TextMuted, fontSize = 11.sp)
                                }
                                Text(dev.tier, color = VipGoldBright, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            HorizontalDivider(color = CardBorder)
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showDevicePicker = false }) {
                        Text(t("Kapat", "Close", "إغلاق"), color = CrimsonGlow)
                    }
                }
            )
        }
    }
}

@Composable
private fun TopBrandBar(
    lang: AppLang,
    tier: AppTier,
    onLangCycle: () -> Unit,
    onTierClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CharcoalSurface)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Brush.linearGradient(listOf(CrimsonAccent, Color(0xFF4A0509)))),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.GpsFixed, contentDescription = null, tint = VipGoldBright, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text("HEADSHOT PRO", color = TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, letterSpacing = 1.sp)
                Text("PRECISION IS EVERYTHING", color = VipGold, fontSize = 9.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(
                color = SmokedCard,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier.clickable { onLangCycle() }
            ) {
                Text(lang.label, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp))
            }
            Surface(
                color = if (tier == AppTier.FREE) SmokedCard else Color(0xFF2B220B),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, if (tier == AppTier.FREE) CardBorder else VipGold),
                modifier = Modifier.clickable { onTierClick() }
            ) {
                Text(
                    if (tier == AppTier.VIP_ULTIMATE) "ULTIMATE" else tier.label,
                    color = if (tier == AppTier.FREE) TextMuted else VipGoldBright,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun DashboardScreen(
    device: DeviceSpec,
    result: SensitivityResult,
    savedCount: Int,
    logs: List<TrainingLog>,
    onOpenDevices: () -> Unit,
    onGoTab: (MainTab) -> Unit,
    onRefresh: () -> Unit,
    onAddLog: (Int, Int, String) -> Unit,
    onCopyAll: () -> Unit
) {
    var hsInput by remember { mutableStateOf("52") }
    var accInput by remember { mutableStateOf("44") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        // Active Device Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SmokedCard),
                border = BorderStroke(1.dp, CrimsonAccent.copy(alpha = 0.65f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().clickable { onOpenDevices() }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(t("AKTİF CİHAZ • DEĞİŞTİRMEK İÇİN DOKUN", "ACTIVE DEVICE • TAP TO CHANGE", "الجهاز النشط • اضغط للتغيير"), color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(2.dp))
                            Text("${device.brand} ${device.model}", color = TextPrimary, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                            Text("${device.sizeInches}\" • ${device.hz}Hz • ${t("Sınıf", "Class", "الفئة")} ${device.tier} • ${t("Güvenli DPI", "Safe DPI", "DPI آمن")} ${device.minDpi}-${device.maxDpi}", color = VipGold, fontSize = 11.sp)
                        }
                        Box(
                            modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFF2B0E11)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.PhoneAndroid, contentDescription = null, tint = CrimsonGlow)
                        }
                    }
                }
            }
        }

        // KPI Row
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiMiniCard("GENERAL", "${result.general}", CrimsonGlow, Modifier.weight(1f))
                KpiMiniCard("RED DOT", "${result.redDot}", TextPrimary, Modifier.weight(1f))
                KpiMiniCard(t("ATEŞ TUŞU", "FIRE BTN", "زر الإطلاق"), "%${result.fireButtonSizePct}", VipGoldBright, Modifier.weight(1f))
            }
        }

        // Full Calculated Preview
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SmokedCard),
                border = BorderStroke(1.dp, CardBorder),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(t("HAZIR AYAR ÖZETİ", "SETTINGS SUMMARY", "ملخص الإعدادات"), color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(t("Kayıtlı: $savedCount", "Saved: $savedCount", "المحفوظ: $savedCount"), color = TextMuted, fontSize = 11.sp)
                            TextButton(onClick = onRefresh, contentPadding = PaddingValues(horizontal = 8.dp)) {
                                Icon(Icons.Default.Refresh, contentDescription = null, tint = VipGoldBright, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(t("Yenile", "Refresh", "تحديث"), color = VipGoldBright, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    SensBar("General", result.general)
                    SensBar("Red Dot", result.redDot)
                    SensBar("2X Scope", result.scope2x)
                    SensBar("4X Scope", result.scope4x)
                    SensBar("Sniper Scope", result.sniperScope)
                    SensBar("Free Look", result.freeLook)
                    Spacer(Modifier.height(4.dp))
                    Text(t("Yerleşim", "Placement", "الموضع") + ": " + placementText(result.fireButtonPlacement), color = VipGold, fontSize = 11.sp)
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onCopyAll,
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonAccent),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(t("Tümünü Kopyala", "Copy All", "نسخ الكل"), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = { onGoTab(MainTab.SENS) },
                            border = BorderStroke(1.dp, VipGold),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(t("Kişiselleştir", "Customize", "تخصيص"), color = VipGoldBright, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Quick Tools Grid
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickActionCard(t("Headshot Profilleri", "Headshot Profiles", "ملفات الهيدشوت"), t("8 Özel Profil", "8 Special Profiles", "8 ملفات خاصة"), Icons.Default.GpsFixed, Modifier.weight(1f)) { onGoTab(MainTab.PROFILES) }
                QuickActionCard(t("Silah Merkezi", "Weapon Center", "مركز الأسلحة"), "MP40, M1887, AWM", Icons.Default.Bolt, Modifier.weight(1f)) { onGoTab(MainTab.WEAPONS) }
            }
        }

        // Manual Training Log
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SmokedCard),
                border = BorderStroke(1.dp, CardBorder),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(t("ANTRENMAN TEST GÜNLÜĞÜ (MANUEL)", "TRAINING TEST LOG (MANUAL)", "سجل اختبار التدريب (يدوي)"), color = VipGoldBright, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = hsInput,
                            onValueChange = { hsInput = it.filter(Char::isDigit).take(3) },
                            label = { Text("HS %", fontSize = 11.sp) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = accInput,
                            onValueChange = { accInput = it.filter(Char::isDigit).take(3) },
                            label = { Text(t("İsabet %", "Accuracy %", "الدقة %"), fontSize = 11.sp) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                onAddLog((hsInput.toIntOrNull() ?: 0).coerceIn(0, 100), (accInput.toIntOrNull() ?: 0).coerceIn(0, 100), device.model)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = VipGold),
                            modifier = Modifier.align(Alignment.CenterVertically)
                        ) {
                            Text(t("Ekle", "Add", "إضافة"), color = ObsidianBlack, fontWeight = FontWeight.Bold)
                        }
                    }
                    logs.take(3).forEach { log ->
                        Text("• HS %${log.hsPct} | ${t("İsabet", "Accuracy", "الدقة")} %${log.accPct} — ${log.note}", color = TextMuted, fontSize = 11.sp)
                    }
                }
            }
        }

        item {
            Text(
                t("Bağımsız yardımcı araçtır. Garena'nın resmi uygulaması değildir. Aimbot veya hile içermez.", "Independent helper tool. Not an official Garena app. Contains no aimbot or cheats.", "أداة مساعدة مستقلة. ليست تطبيقاً رسمياً من Garena. لا تحتوي على غش."),
                color = TextMuted,
                fontSize = 10.sp,
                modifier = Modifier.padding(vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun SensitivityScreen(
    device: DeviceSpec,
    result: SensitivityResult,
    previous: SensitivityResult?,
    tier: AppTier,
    stepCount: Int,
    goal: RefreshGoal,
    strength: RefreshStrength,
    locked: Set<SensField>,
    onRefresh: () -> Unit,
    onUndo: () -> Unit,
    onGoal: (RefreshGoal) -> Unit,
    onStrength: (RefreshStrength) -> Unit,
    onToggleLock: (SensField) -> Unit,
    onUpgrade: () -> Unit,
    playstyle: Playstyle,
    rangePref: RangePref,
    aimIssue: AimIssue,
    fingers: Int,
    currentGeneral: Float,
    currentDpi: Float,
    onPlaystyle: (Playstyle) -> Unit,
    onRange: (RangePref) -> Unit,
    onIssue: (AimIssue) -> Unit,
    onFingers: (Int) -> Unit,
    onCurrentGeneral: (Float) -> Unit,
    onCurrentDpi: (Float) -> Unit,
    onSave: () -> Unit,
    onCopy: () -> Unit
) {
    val recDpi = ((device.minDpi + device.maxDpi) / 2)
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        item {
            Text(t("HASSASİYET & DPI MERKEZİ", "SENSITIVITY & DPI CENTER", "مركز الحساسية و DPI"), color = TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            Text("${device.brand} ${device.model} • ${device.hz}Hz", color = VipGold, fontSize = 12.sp)
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = SmokedCard), border = BorderStroke(1.dp, CardBorder), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(t("Oyun Tarzı", "Playstyle", "أسلوب اللعب"), color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf(Playstyle.ONE_TAP to "One Tap", Playstyle.RUSHER to "Rush", Playstyle.BALANCED to t("Dengeli", "Balanced", "متوازن"), Playstyle.SNIPER to "Sniper").forEach { (ps, lbl) ->
                            ChipToggle(lbl, playstyle == ps, Modifier.weight(1f)) { onPlaystyle(ps) }
                        }
                    }

                    Text(t("Parmak Düzeni", "Finger Layout", "عدد الأصابع"), color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(2, 3, 4).forEach { f ->
                            ChipToggle(t("$f Parmak", "$f Fingers", "$f أصابع"), fingers == f, Modifier.weight(1f)) { onFingers(f) }
                        }
                    }

                    Text(t("Mesafe Tercihi", "Range", "المسافة"), color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(RangePref.CLOSE to t("Yakın", "Close", "قريبة"), RangePref.MID to t("Orta", "Mid", "متوسطة"), RangePref.LONG to t("Uzak", "Long", "بعيدة")).forEach { (r, lbl) ->
                            ChipToggle(lbl, rangePref == r, Modifier.weight(1f)) { onRange(r) }
                        }
                    }

                    Text(t("Nişan Sorunu", "Aim Issue", "مشكلة التصويب"), color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(AimIssue.NONE to t("Normal", "Normal", "عادي"), AimIssue.UNDERSHOOT to t("Göğüste", "Too Low", "منخفض"), AimIssue.OVERSHOOT to t("Üstte", "Too High", "مرتفع"), AimIssue.JITTER to t("Titreme", "Shaky", "اهتزاز")).forEach { (ai, lbl) ->
                            ChipToggle(lbl, aimIssue == ai, Modifier.weight(1f)) { onIssue(ai) }
                        }
                    }

                    Text(t("Mevcut General: ${currentGeneral.roundToInt()}", "Current General: ${currentGeneral.roundToInt()}", "General الحالي: ${currentGeneral.roundToInt()}"), color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Slider(
                        value = currentGeneral,
                        onValueChange = onCurrentGeneral,
                        valueRange = 50f..200f,
                        colors = SliderDefaults.colors(thumbColor = CrimsonGlow, activeTrackColor = CrimsonAccent)
                    )

                    Text("${t("Mevcut DPI (En Küçük Genişlik dp)", "Current DPI (Smallest Width dp)", "DPI الحالي (أصغر عرض dp)")}: ${currentDpi.roundToInt()} • ${t("Öneri", "Suggested", "المقترح")}: $recDpi (${device.minDpi}-${device.maxDpi})", color = VipGold, fontSize = 11.sp)
                    Slider(
                        value = currentDpi,
                        onValueChange = onCurrentDpi,
                        valueRange = 320f..600f,
                        colors = SliderDefaults.colors(thumbColor = VipGoldBright, activeTrackColor = VipGold)
                    )
                }
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = SmokedCard), border = BorderStroke(1.dp, VipGold.copy(alpha = 0.7f)), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(t("HESAPLANAN SONUÇ", "CALCULATED RESULT", "النتيجة المحسوبة"), color = VipGoldBright, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    val showChange = tier != AppTier.FREE
                    val canLock = tier == AppTier.VIP_ULTIMATE
                    listOf(
                        "General" to SensField.GENERAL,
                        "Red Dot" to SensField.RED_DOT,
                        "2X Scope" to SensField.SCOPE_2X,
                        "4X Scope" to SensField.SCOPE_4X,
                        "Sniper Scope" to SensField.SNIPER,
                        "Free Look" to SensField.FREE_LOOK
                    ).forEach { (label, field) ->
                        val value = result.valueOf(field)
                        SensBar(
                            label = label,
                            value = value,
                            change = if (showChange && previous != null) value - previous.valueOf(field) else 0,
                            locked = field in locked,
                            onToggleLock = if (canLock) ({ onToggleLock(field) }) else null
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Surface(color = Color(0xFF2B220B), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${t("Ateş Tuşu Boyutu", "Fire Button Size", "حجم زر الإطلاق")}: %${result.fireButtonSizePct}", color = VipGoldBright, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                                Text(placementText(result.fireButtonPlacement), color = TextPrimary, fontSize = 11.sp)
                            }
                            if (canLock) {
                                LockButton(SensField.FIRE_BUTTON in locked) { onToggleLock(SensField.FIRE_BUTTON) }
                            }
                        }
                    }
                    RefreshPanel(
                        tier = tier,
                        stepCount = stepCount,
                        goal = goal,
                        strength = strength,
                        onRefresh = onRefresh,
                        onUndo = onUndo,
                        onGoal = onGoal,
                        onStrength = onStrength,
                        onUpgrade = onUpgrade
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                        Button(onClick = onSave, colors = ButtonDefaults.buttonColors(containerColor = CrimsonAccent), modifier = Modifier.weight(1f)) {
                            Text(t("Kaydet", "Save", "حفظ"), fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(onClick = onCopy, border = BorderStroke(1.dp, VipGold), modifier = Modifier.weight(1f)) {
                            Text(t("Kopyala", "Copy", "نسخ"), color = VipGoldBright, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Text(
                t("Güvenlik Notu: Android 'En küçük genişlik (dp)' ayarı ekran arayüzünü küçültür. Uygulama sistem ayarlarını değiştirmez.", "Safety note: Android's 'Smallest width (dp)' setting shrinks the interface. This app never changes system settings.", "ملاحظة: إعداد 'أصغر عرض (dp)' في أندرويد يصغّر الواجهة. التطبيق لا يغيّر إعدادات النظام."),
                color = TextMuted, fontSize = 10.sp
            )
        }
    }
}

/** "Beğenmedim, Yenile" bölümü. Her pakette farklı çalışır. */
@Composable
private fun RefreshPanel(
    tier: AppTier,
    stepCount: Int,
    goal: RefreshGoal,
    strength: RefreshStrength,
    onRefresh: () -> Unit,
    onUndo: () -> Unit,
    onGoal: (RefreshGoal) -> Unit,
    onStrength: (RefreshStrength) -> Unit,
    onUpgrade: () -> Unit
) {
    val isFree = tier == AppTier.FREE
    val isUltimate = tier == AppTier.VIP_ULTIMATE
    Surface(
        color = if (isFree) CharcoalSurface else tierCardColor(tier),
        border = BorderStroke(1.dp, tierAccent(tier)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(t("BEĞENMEDİN Mİ?", "DON'T LIKE IT?", "لم تعجبك؟"), color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                if (isFree) {
                    Text("${t("Öneri", "Option", "اقتراح")} ${stepCount + 1}/${FREE_ALTERNATIVES + 1}", color = TextMuted, fontSize = 11.sp)
                } else {
                    TierBadge(tier)
                }
            }

            if (!isFree) {
                Text(t("Nasıl değişsin?", "How should it change?", "كيف تريد التغيير؟"), color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        RefreshGoal.MIXED to t("Karışık", "Mixed", "منوّع"),
                        RefreshGoal.FASTER to t("Hızlı", "Faster", "أسرع"),
                        RefreshGoal.SLOWER to t("Yavaş", "Slower", "أبطأ"),
                        RefreshGoal.STEADIER to t("Sabit", "Steadier", "أثبت")
                    ).forEach { (g, lbl) ->
                        ChipToggle(lbl, goal == g, Modifier.weight(1f)) { onGoal(g) }
                    }
                }
            }

            if (isUltimate) {
                Text(t("Ne kadar değişsin?", "How much?", "ما مقدار التغيير؟"), color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        RefreshStrength.SMALL to t("Az", "A little", "قليلاً"),
                        RefreshStrength.MEDIUM to t("Orta", "Medium", "متوسط"),
                        RefreshStrength.LARGE to t("Çok", "A lot", "كثيراً")
                    ).forEach { (st, lbl) ->
                        ChipToggle(lbl, strength == st, Modifier.weight(1f)) { onStrength(st) }
                    }
                }
                Text(
                    t("Beğendiğin değerin yanındaki kilide dokun. O değer aynı kalır, sadece diğerleri yenilenir.", "Tap the lock next to a value you like. It stays the same and only the others refresh.", "اضغط على القفل بجانب القيمة التي تعجبك. تبقى كما هي ويتغيّر الباقي فقط."),
                    color = VipGold, fontSize = 11.sp
                )
            }

            Button(
                onClick = onRefresh,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isUltimate) VipGold else CrimsonAccent,
                    contentColor = if (isUltimate) ObsidianBlack else Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(t("Beğenmedim, Yenile", "Refresh", "لم تعجبني، غيّرها"), fontWeight = FontWeight.Bold)
            }
            if (!isFree) {
                OutlinedButton(
                    onClick = onUndo,
                    enabled = stepCount > 0,
                    border = BorderStroke(1.dp, if (stepCount > 0) tierAccent(tier) else CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val undoColor = if (stepCount > 0) TextPrimary else TextMuted
                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null, tint = undoColor, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(t("Geri Al", "Undo", "تراجع"), color = undoColor, fontWeight = FontWeight.Bold)
                }
            }

            if (!isUltimate) {
                Text(
                    if (isFree) t("VIP PRO: hızlı / yavaş / sabit seç, geri al. ULTIMATE: beğendiğin değeri kilitle.", "VIP PRO: choose faster / slower / steadier, undo. ULTIMATE: lock the values you like.", "VIP PRO: اختر أسرع / أبطأ / أثبت مع التراجع. ULTIMATE: ثبّت القيم التي تعجبك.")
                    else t("ULTIMATE ile beğendiğin değeri kilitle, sadece diğerlerini yenile.", "With ULTIMATE, lock the values you like and refresh only the rest.", "مع ULTIMATE ثبّت القيم التي تعجبك وغيّر الباقي فقط."),
                    color = VipGold,
                    fontSize = 11.sp,
                    modifier = Modifier.fillMaxWidth().clickable { onUpgrade() }.padding(vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun TierBadge(tier: AppTier) {
    Surface(
        color = when (tier) {
            AppTier.FREE -> Color(0xFF262632)
            AppTier.VIP_PRO -> Color(0xFF3A0E13)
            AppTier.VIP_ULTIMATE -> VipGold
        },
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            val textColor = when (tier) {
                AppTier.FREE -> TextMuted
                AppTier.VIP_PRO -> ProBadgeText
                AppTier.VIP_ULTIMATE -> ObsidianBlack
            }
            if (tier != AppTier.FREE) {
                Icon(
                    if (tier == AppTier.VIP_ULTIMATE) Icons.Default.WorkspacePremium else Icons.Default.Bolt,
                    contentDescription = null,
                    tint = textColor,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(Modifier.width(3.dp))
            }
            Text(
                if (tier == AppTier.VIP_ULTIMATE) "ULTIMATE" else tier.label,
                color = textColor,
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
private fun LockButton(locked: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.size(36.dp)) {
        Icon(
            if (locked) Icons.Default.Lock else Icons.Default.LockOpen,
            contentDescription = if (locked) t("Kilidi aç", "Unlock", "فتح القفل") else t("Kilitle", "Lock", "قفل"),
            tint = if (locked) VipGoldBright else TextMuted,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun ProfilesScreen(
    activeTier: AppTier,
    steps: Map<String, Int>,
    onRefreshProfile: (HsProfile) -> Unit,
    onUpgrade: () -> Unit,
    onCopyProfile: (HsProfile) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        item {
            Text(t("HEADSHOT PROFILLERİ (8)", "HEADSHOT PROFILES (8)", "ملفات الهيدشوت (8)"), color = TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            Text(t("Hilesiz, cihaz uyumlu drag & kontrol kalibrasyonları", "Cheat-free drag & control presets", "إعدادات سحب وتحكم بدون غش"), color = TextMuted, fontSize = 12.sp)
        }
        items(HS_PROFILES) { original ->
            val step = steps["p:${original.name}"] ?: 0
            val p = original.refreshed(step)
            val unlocked = activeTier.rank >= p.minTier.rank
            Card(
                colors = CardDefaults.cardColors(containerColor = tierCardColor(p.minTier)),
                border = BorderStroke(if (p.minTier == AppTier.VIP_ULTIMATE) 2.dp else 1.dp, tierAccent(p.minTier)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(p.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("${useCaseText(p)} • ${t("Öneri", "Suggested", "المقترح")} ${p.minHz}Hz+", color = TextMuted, fontSize = 11.sp)
                        }
                        TierBadge(p.minTier)
                    }
                    Spacer(Modifier.height(8.dp))
                    if (unlocked) {
                        Text("G:${p.general}  •  RD:${p.redDot}  •  2X:${p.scope2x}  •  4X:${p.scope4x}  •  S:${p.sniper}  •  FL:${p.freeLook}", color = CrimsonGlow, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${t("Ateş Tuşu", "Fire Button", "زر الإطلاق")}: %${p.fireBtn}", color = VipGoldBright, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TextButton(onClick = { onRefreshProfile(original) }, contentPadding = PaddingValues(horizontal = 8.dp)) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, tint = VipGoldBright, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("${t("Yenile", "Refresh", "تحديث")} ${step + 1}/${presetAlternatives(activeTier) + 1}", color = VipGoldBright, fontSize = 12.sp)
                                }
                                TextButton(onClick = { onCopyProfile(p) }, contentPadding = PaddingValues(horizontal = 8.dp)) {
                                    Text(t("Kopyala", "Copy", "نسخ"), color = TextPrimary, fontSize = 12.sp)
                                }
                            }
                        }
                    } else {
                        TextButton(onClick = onUpgrade) {
                            Text("🔒 ${t("Kilidi aç", "Unlock", "فتح القفل")} (${p.minTier.label})", color = VipGoldBright, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeaponsScreen(
    activeTier: AppTier,
    steps: Map<String, Int>,
    onRefreshWeapon: (WeaponPreset) -> Unit,
    onUpgrade: () -> Unit,
    onCopyWeapon: (WeaponPreset) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        item {
            Text(t("SİLAH MERKEZİ", "WEAPON CENTER", "مركز الأسلحة"), color = TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            Text("SMG • Shotgun • Assault Rifle • Sniper • Pistol", color = TextMuted, fontSize = 12.sp)
        }
        items(WEAPONS) { original ->
            val step = steps["w:${original.name}"] ?: 0
            val w = original.refreshed(step)
            val unlocked = activeTier.rank >= w.minTier.rank
            Card(
                colors = CardDefaults.cardColors(containerColor = tierCardColor(w.minTier)),
                border = BorderStroke(if (w.minTier == AppTier.VIP_ULTIMATE) 2.dp else 1.dp, tierAccent(w.minTier)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${w.name}  (${w.category})", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(w.style, color = TextMuted, fontSize = 11.sp)
                            if (w.minTier != AppTier.FREE) {
                                Spacer(Modifier.width(8.dp))
                                TierBadge(w.minTier)
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        if (unlocked) {
                            Text("General: ${w.general} • Red Dot: ${w.redDot} • ${t("Ateş Tuşu", "Fire Button", "زر الإطلاق")}: %${w.fireBtn}", color = VipGoldBright, fontSize = 12.sp)
                        } else {
                            Text("🔒 ${w.minTier.label} ${t("gerekli", "required", "مطلوب")}", color = CrimsonGlow, fontSize = 11.sp)
                        }
                    }
                    if (unlocked) {
                        IconButton(onClick = { onRefreshWeapon(original) }) {
                            Icon(Icons.Default.Refresh, contentDescription = t("Yenile", "Refresh", "تحديث"), tint = VipGoldBright)
                        }
                        IconButton(onClick = { onCopyWeapon(w) }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = t("Kopyala", "Copy", "نسخ"), tint = TextPrimary)
                        }
                    } else {
                        TextButton(onClick = onUpgrade) { Text(t("Aç", "Unlock", "فتح"), color = VipGoldBright) }
                    }
                }
            }
        }
    }
}

@Composable
private fun VipScreen(
    activeTier: AppTier,
    savedList: List<SavedEntry>,
    onDelete: (SavedEntry) -> Unit,
    history: List<RefreshRecord>,
    onCopyHistory: (RefreshRecord) -> Unit,
    onClearHistory: () -> Unit,
    onSelectTier: (AppTier) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        item {
            Text(t("ÜYELİK & KAYDEDİLENLER", "MEMBERSHIP & SAVED", "العضوية والمحفوظات"), color = TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            Text(t("Test için paketler arası anlık geçiş yapabilirsin", "You can switch plans freely for testing", "يمكنك التبديل بين الباقات للتجربة"), color = TextMuted, fontSize = 12.sp)
        }
        item {
            TierCard("FREE", "$0", t("Temel hassasiyet, 2 profil, 4 silah, 3 hazır öneri", "Basic sensitivity, 2 profiles, 4 weapons, 3 ready options", "حساسية أساسية، ملفان، 4 أسلحة، 3 اقتراحات جاهزة"), activeTier == AppTier.FREE, CardBorder) { onSelectTier(AppTier.FREE) }
        }
        item {
            TierCard("VIP PRO", "$2.99 / ${t("ay", "mo", "شهر")}", t("6 gelişmiş profil, 7 silah, hızlı / yavaş / sabit seçerek yenileme, geri alma", "6 profiles, 7 weapons, faster / slower / steadier refresh, undo", "6 ملفات، 7 أسلحة، تحديث أسرع / أبطأ / أثبت، مع التراجع"), activeTier == AppTier.VIP_PRO, CrimsonAccent) { onSelectTier(AppTier.VIP_PRO) }
        }
        item {
            TierCard("VIP ULTIMATE", "$4.99 / ${t("ay", "mo", "شهر")}", t("Tüm 8 profil, 8 silah, beğendiğin değeri kilitleme, değişim miktarını seçme, profil başına 12 öneri", "All 8 profiles, 8 weapons, lock the values you like, choose how much to change, 12 options per profile", "كل الملفات الثمانية، 8 أسلحة، تثبيت القيم، اختيار مقدار التغيير، 12 اقتراحاً لكل ملف"), activeTier == AppTier.VIP_ULTIMATE, VipGold) { onSelectTier(AppTier.VIP_ULTIMATE) }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = SmokedCard), border = BorderStroke(1.dp, CardBorder), shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(t("KAYDEDİLMİŞ AYARLAR (${savedList.size})", "SAVED SETTINGS (${savedList.size})", "الإعدادات المحفوظة (${savedList.size})"), color = VipGoldBright, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(Modifier.height(6.dp))
                    if (savedList.isEmpty()) {
                        Text(t("Henüz kaydedilen profil yok. Hassasiyet sekmesinden kaydedebilirsin.", "Nothing saved yet. Save from the Sens tab.", "لا يوجد شيء محفوظ بعد. احفظ من تبويب الحساسية."), color = TextMuted, fontSize = 12.sp)
                    } else {
                        savedList.forEach { s ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("• ${s.name}: G:${s.result.general} RD:${s.result.redDot} Fire:%${s.result.fireButtonSizePct} DPI:${s.dpi}", color = TextPrimary, fontSize = 12.sp, modifier = Modifier.weight(1f))
                                IconButton(onClick = { onDelete(s) }) {
                                    Icon(Icons.Default.Delete, contentDescription = t("Sil", "Delete", "حذف"), tint = TextMuted, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
        item { RefreshHistoryCard(history, onCopyHistory, onClearHistory) }
    }
}

@Composable
private fun RefreshHistoryCard(history: List<RefreshRecord>, onCopy: (RefreshRecord) -> Unit, onClear: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = SmokedCard), border = BorderStroke(1.dp, CardBorder), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(t("YENİLEME GEÇMİŞİ (${history.size})", "REFRESH HISTORY (${history.size})", "سجل التحديث (${history.size})"), color = VipGoldBright, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                if (history.isNotEmpty()) {
                    TextButton(onClick = onClear, contentPadding = PaddingValues(horizontal = 8.dp)) {
                        Text(t("Temizle", "Clear", "مسح"), color = TextMuted, fontSize = 12.sp)
                    }
                }
            }
            if (history.isEmpty()) {
                Text(t("Yenile butonuna basınca gelen öneriler burada birikir.", "Options you get from Refresh are listed here.", "تظهر هنا الاقتراحات التي تحصل عليها عند التحديث."), color = TextMuted, fontSize = 12.sp)
            } else {
                val dateFormat = remember { DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT) }
                history.forEach { h ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("G:${h.result.general} RD:${h.result.redDot} 2X:${h.result.scope2x} 4X:${h.result.scope4x} S:${h.result.sniperScope} FL:${h.result.freeLook} Fire:%${h.result.fireButtonSizePct}", color = TextPrimary, fontSize = 12.sp)
                            Text("${h.title} • ${dateFormat.format(Date(h.createdAt))}", color = TextMuted, fontSize = 10.sp)
                        }
                        IconButton(onClick = { onCopy(h) }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = t("Kopyala", "Copy", "نسخ"), tint = TextMuted, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TierCard(title: String, price: String, desc: String, active: Boolean, border: Color, onClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SmokedCard),
        border = BorderStroke(if (active) 2.dp else 1.dp, if (active) border else CardBorder),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().clickable { onClick() }
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = if (title.contains("ULTIMATE")) VipGoldBright else TextPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                Text(desc, color = TextMuted, fontSize = 11.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(price, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(if (active) t("AKTİF", "ACTIVE", "نشط") else t("Seç", "Select", "اختر"), color = if (active) SuccessGreen else VipGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun KpiMiniCard(label: String, value: String, color: Color, modifier: Modifier) {
    Card(colors = CardDefaults.cardColors(containerColor = SmokedCard), border = BorderStroke(1.dp, CardBorder), shape = RoundedCornerShape(14.dp), modifier = modifier) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Text(value, color = color, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun QuickActionCard(title: String, sub: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = SmokedCard), border = BorderStroke(1.dp, CardBorder), shape = RoundedCornerShape(14.dp), modifier = modifier.clickable { onClick() }) {
        Column(modifier = Modifier.padding(14.dp)) {
            Icon(icon, contentDescription = null, tint = CrimsonGlow, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(6.dp))
            Text(title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(sub, color = TextMuted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun SensBar(
    label: String,
    value: Int,
    change: Int = 0,
    locked: Boolean = false,
    onToggleLock: (() -> Unit)? = null
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(label, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (change != 0) {
                    Text(if (change > 0) "▲$change" else "▼${-change}", color = if (change > 0) SuccessGreen else VipGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(8.dp))
                }
                Text("$value / 200", color = if (locked) VipGoldBright else CrimsonGlow, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                if (onToggleLock != null) LockButton(locked, onToggleLock)
            }
        }
        Spacer(Modifier.height(3.dp))
        LinearProgressIndicator(
            progress = { (value / 200f).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
            color = CrimsonAccent,
            trackColor = Color(0xFF262632)
        )
    }
}

@Composable
private fun ChipToggle(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        color = if (selected) CrimsonAccent else CharcoalSurface,
        border = BorderStroke(1.dp, if (selected) CrimsonGlow else CardBorder),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier.clickable { onClick() }
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)) {
            Text(label, color = if (selected) Color.White else TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
