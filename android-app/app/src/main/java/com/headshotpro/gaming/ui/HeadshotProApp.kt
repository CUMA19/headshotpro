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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.headshotpro.gaming.domain.*
import com.headshotpro.gaming.ui.theme.*
import kotlin.math.hypot
import kotlin.math.roundToInt
import org.json.JSONArray
import org.json.JSONObject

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

data class SavedEntry(
    val name: String,
    val result: SensitivityResult,
    val dpi: Int
)

data class TrainingLog(
    val hsPct: Int,
    val accPct: Int,
    val note: String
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

private class AppStore(ctx: Context) {
    private val prefs = ctx.getSharedPreferences("headshot_pro", Context.MODE_PRIVATE)

    fun lang(): AppLang = AppLang.entries.find { it.code == prefs.getString("lang", null) } ?: AppLang.TR
    fun setLang(l: AppLang) = prefs.edit().putString("lang", l.code).apply()

    fun device(): DeviceSpec? = DEVICE_LIST.find { it.model == prefs.getString("device", null) }
    fun setDevice(d: DeviceSpec) = prefs.edit().putString("device", d.model).apply()

    private fun rows(key: String): List<JSONObject> = runCatching {
        val a = JSONArray(prefs.getString(key, "[]"))
        (0 until a.length()).map { a.getJSONObject(it) }
    }.getOrDefault(emptyList())

    private fun put(key: String, rows: List<JSONObject>) =
        prefs.edit().putString(key, JSONArray(rows).toString()).apply()

    fun saved(): List<SavedEntry> = rows("saved").mapNotNull { o ->
        runCatching {
            SavedEntry(
                o.getString("name"),
                SensitivityResult(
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
                ),
                o.getInt("dpi")
            )
        }.getOrNull()
    }

    fun setSaved(list: List<SavedEntry>) = put("saved", list.map {
        val x = it.result
        JSONObject().put("name", it.name).put("dpi", it.dpi)
            .put("g", x.general).put("rd", x.redDot).put("s2", x.scope2x).put("s4", x.scope4x)
            .put("sn", x.sniperScope).put("fl", x.freeLook).put("fb", x.fireButtonSizePct)
            .put("fp", x.fireButtonPlacement).put("d1", x.dpiDeltaMin).put("d2", x.dpiDeltaMax)
    })

    fun logs(): List<TrainingLog> = rows("logs").map {
        TrainingLog(it.optInt("hs"), it.optInt("acc"), it.optString("note"))
    }

    fun setLogs(list: List<TrainingLog>) = put("logs", list.take(50).map {
        JSONObject().put("hs", it.hsPct).put("acc", it.accPct).put("note", it.note)
    })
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

    val savedList = remember { mutableStateListOf<SavedEntry>().apply { addAll(store.saved()) } }
    val trainingLogs = remember { mutableStateListOf<TrainingLog>().apply { addAll(store.logs()) } }

    val sensResult = remember(selectedDevice, playstyle, rangePref, aimIssue, fingers, currentGeneral) {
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
                        onAddLog = { hs, acc, note ->
                            trainingLogs.add(0, TrainingLog(hs, acc, note))
                            store.setLogs(trainingLogs)
                            Toast.makeText(ctx, pick(lang, "Test sonucu kaydedildi!", "Test result saved!", "تم حفظ نتيجة الاختبار!"), Toast.LENGTH_SHORT).show()
                        },
                        onCopyAll = {
                            val txt = "HEADSHOT PRO (${selectedDevice.model})\nGeneral: ${sensResult.general}\nRed Dot: ${sensResult.redDot}\n2X: ${sensResult.scope2x}\n4X: ${sensResult.scope4x}\nSniper: ${sensResult.sniperScope}\nFree Look: ${sensResult.freeLook}\nFire Button: %${sensResult.fireButtonSizePct}\nDPI: ${selectedDevice.minDpi}-${selectedDevice.maxDpi}"
                            copyText(ctx, lang, pick(lang, "Tüm Ayarlar", "All Settings", "كل الإعدادات"), txt)
                        }
                    )
                    MainTab.SENS -> SensitivityScreen(
                        device = selectedDevice,
                        result = sensResult,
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
                            savedList.add(0, SavedEntry("${selectedDevice.model} • $playstyle", sensResult, currentDpi.roundToInt()))
                            store.setSaved(savedList)
                            Toast.makeText(ctx, pick(lang, "Profil kaydedildi!", "Profile saved!", "تم حفظ الملف!"), Toast.LENGTH_SHORT).show()
                        },
                        onCopy = {
                            val txt = "G:${sensResult.general} RD:${sensResult.redDot} 2X:${sensResult.scope2x} 4X:${sensResult.scope4x} S:${sensResult.sniperScope} FL:${sensResult.freeLook} FireBtn:%${sensResult.fireButtonSizePct}"
                            copyText(ctx, lang, pick(lang, "Hassasiyet", "Sensitivity", "الحساسية"), txt)
                        }
                    )
                    MainTab.PROFILES -> ProfilesScreen(
                        activeTier = activeTier,
                        onUpgrade = { tab = MainTab.VIP },
                        onCopyProfile = { p ->
                            val txt = "${p.name} — G:${p.general} RD:${p.redDot} 2X:${p.scope2x} 4X:${p.scope4x} S:${p.sniper} FL:${p.freeLook} FireBtn:%${p.fireBtn}"
                            copyText(ctx, lang, p.name, txt)
                        }
                    )
                    MainTab.WEAPONS -> WeaponsScreen(
                        activeTier = activeTier,
                        onUpgrade = { tab = MainTab.VIP },
                        onCopyWeapon = { w ->
                            copyText(ctx, lang, w.name, "${w.name} — G:${w.general} RD:${w.redDot} FireBtn:%${w.fireBtn}")
                        }
                    )
                    MainTab.VIP -> VipScreen(
                        activeTier = activeTier,
                        savedList = savedList,
                        onDelete = {
                            savedList.remove(it)
                            store.setSaved(savedList)
                        },
                        onSelectTier = {
                            activeTier = it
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
                        Text(t("Kayıtlı: $savedCount", "Saved: $savedCount", "المحفوظ: $savedCount"), color = TextMuted, fontSize = 11.sp)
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
                    SensBar("General", result.general)
                    SensBar("Red Dot", result.redDot)
                    SensBar("2X Scope", result.scope2x)
                    SensBar("4X Scope", result.scope4x)
                    SensBar("Sniper Scope", result.sniperScope)
                    SensBar("Free Look", result.freeLook)
                    Spacer(Modifier.height(4.dp))
                    Surface(color = Color(0xFF2B220B), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("${t("Ateş Tuşu Boyutu", "Fire Button Size", "حجم زر الإطلاق")}: %${result.fireButtonSizePct}", color = VipGoldBright, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                            Text(placementText(result.fireButtonPlacement), color = TextPrimary, fontSize = 11.sp)
                        }
                    }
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

@Composable
private fun ProfilesScreen(
    activeTier: AppTier,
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
        items(HS_PROFILES) { p ->
            val unlocked = activeTier.rank >= p.minTier.rank
            Card(
                colors = CardDefaults.cardColors(containerColor = SmokedCard),
                border = BorderStroke(1.dp, if (p.minTier == AppTier.VIP_ULTIMATE) VipGold else CardBorder),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(p.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("${useCaseText(p)} • ${t("Öneri", "Suggested", "المقترح")} ${p.minHz}Hz+", color = TextMuted, fontSize = 11.sp)
                        }
                        Surface(
                            color = if (p.minTier == AppTier.FREE) Color(0xFF262632) else Color(0xFF2B220B),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                if (p.minTier == AppTier.VIP_ULTIMATE) "ULTIMATE" else p.minTier.label,
                                color = if (p.minTier == AppTier.FREE) TextMuted else VipGoldBright,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    if (unlocked) {
                        Text("G:${p.general}  •  RD:${p.redDot}  •  2X:${p.scope2x}  •  4X:${p.scope4x}  •  S:${p.sniper}  •  FL:${p.freeLook}", color = CrimsonGlow, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${t("Ateş Tuşu", "Fire Button", "زر الإطلاق")}: %${p.fireBtn}", color = VipGoldBright, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            TextButton(onClick = { onCopyProfile(p) }) {
                                Text(t("Kopyala", "Copy", "نسخ"), color = TextPrimary, fontSize = 12.sp)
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
        items(WEAPONS) { w ->
            val unlocked = activeTier.rank >= w.minTier.rank
            Card(colors = CardDefaults.cardColors(containerColor = SmokedCard), border = BorderStroke(1.dp, CardBorder), shape = RoundedCornerShape(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${w.name}  (${w.category})", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(w.style, color = TextMuted, fontSize = 11.sp)
                        Spacer(Modifier.height(4.dp))
                        if (unlocked) {
                            Text("General: ${w.general} • Red Dot: ${w.redDot} • ${t("Ateş Tuşu", "Fire Button", "زر الإطلاق")}: %${w.fireBtn}", color = VipGoldBright, fontSize = 12.sp)
                        } else {
                            Text("🔒 ${w.minTier.label} ${t("gerekli", "required", "مطلوب")}", color = CrimsonGlow, fontSize = 11.sp)
                        }
                    }
                    if (unlocked) {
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
            TierCard("FREE", "$0", t("Temel hassasiyet, 2 profil, 4 silah", "Basic sensitivity, 2 profiles, 4 weapons", "حساسية أساسية، ملفان، 4 أسلحة"), activeTier == AppTier.FREE, CardBorder) { onSelectTier(AppTier.FREE) }
        }
        item {
            TierCard("VIP PRO", "$2.99 / ${t("ay", "mo", "شهر")}", t("6 gelişmiş profil, 7 silah, DPI önerileri, reklamsız", "6 profiles, 7 weapons, DPI tips, no ads", "6 ملفات، 7 أسلحة، نصائح DPI، بدون إعلانات"), activeTier == AppTier.VIP_PRO, CrimsonAccent) { onSelectTier(AppTier.VIP_PRO) }
        }
        item {
            TierCard("VIP ULTIMATE", "$4.99 / ${t("ay", "mo", "شهر")}", t("Tüm 8 profil, kişiselleştirilmiş motor, AWM Pro, sınırsız kayıt", "All 8 profiles, custom engine, AWM Pro, unlimited saves", "كل الملفات الثمانية، محرك مخصص، AWM Pro، حفظ غير محدود"), activeTier == AppTier.VIP_ULTIMATE, VipGold) { onSelectTier(AppTier.VIP_ULTIMATE) }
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
private fun SensBar(label: String, value: Int) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Text("$value / 200", color = CrimsonGlow, fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
