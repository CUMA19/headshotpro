package com.headshotpro.gaming.domain

import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random

/** Kullanıcının yenilerken ne istediği (VIP PRO ve VIP ULTIMATE). */
enum class RefreshGoal { MIXED, FASTER, SLOWER, STEADIER }

/** Yenilemenin ne kadar büyük adım atacağı (yalnızca VIP ULTIMATE). */
enum class RefreshStrength(val factor: Double) { SMALL(0.5), MEDIUM(1.0), LARGE(2.0) }

/** Tek tek kilitlenebilen değerler ve izin verilen en küçük / en büyük sınırları. */
enum class SensField(val min: Int, val max: Int) {
    GENERAL(60, 200),
    RED_DOT(50, 200),
    SCOPE_2X(45, 200),
    SCOPE_4X(40, 200),
    SNIPER(35, 100),
    FREE_LOOK(45, 200),
    FIRE_BUTTON(38, 65)
}

fun SensitivityResult.valueOf(f: SensField): Int = when (f) {
    SensField.GENERAL -> general
    SensField.RED_DOT -> redDot
    SensField.SCOPE_2X -> scope2x
    SensField.SCOPE_4X -> scope4x
    SensField.SNIPER -> sniperScope
    SensField.FREE_LOOK -> freeLook
    SensField.FIRE_BUTTON -> fireButtonSizePct
}

fun SensitivityResult.withValues(values: Map<SensField, Int>): SensitivityResult =
    if (values.isEmpty()) this else copy(
        general = values[SensField.GENERAL] ?: general,
        redDot = values[SensField.RED_DOT] ?: redDot,
        scope2x = values[SensField.SCOPE_2X] ?: scope2x,
        scope4x = values[SensField.SCOPE_4X] ?: scope4x,
        sniperScope = values[SensField.SNIPER] ?: sniperScope,
        freeLook = values[SensField.FREE_LOOK] ?: freeLook,
        fireButtonSizePct = values[SensField.FIRE_BUTTON] ?: fireButtonSizePct
    )

/**
 * "Beğenmedim, yenile" özelliği. Android'e bağlı değildir, tek başına test edilebilir.
 */
object SensitivityRefresher {

    /** Yenileme, ilk hesaplanan değerden en fazla bu kadar uzaklaşabilir. */
    const val MAX_DRIFT = 40

    // Sıra: General, Red Dot, 2X, 4X, Sniper, Free Look, Ateş Tuşu
    private val PATTERNS = listOf(
        intArrayOf(-8, -8, -7, -6, -4, -5, 1),
        intArrayOf(8, 7, 6, 5, 3, 5, -1),
        intArrayOf(-3, -8, -12, -12, -8, 0, 2),
        intArrayOf(4, 10, 8, 6, 4, 0, -1),
        intArrayOf(-14, -12, -10, -9, -6, -8, 2),
        intArrayOf(12, 8, 4, 0, 0, 8, -2),
        intArrayOf(-6, 2, 6, 8, 6, -4, 1),
        intArrayOf(6, -4, -8, -8, -6, 10, -1),
        intArrayOf(-10, -4, 0, 4, 8, -10, 3),
        intArrayOf(10, 12, 10, 10, 5, 0, -2),
        intArrayOf(-18, -14, -12, -10, -8, -6, 3)
    )

    /** Hazır alternatiflerin en fazla sayısı (ilk öneri hariç). */
    val MAX_ALTERNATIVES: Int get() = PATTERNS.size

    /** İlk öneriden farklı, sırası hep aynı olan hazır alternatifler. */
    fun alternatives(base: SensitivityResult, count: Int): List<SensitivityResult> =
        PATTERNS.take(count.coerceIn(0, PATTERNS.size)).map { p ->
            val v = SensField.entries.associateWith { f ->
                if (f == SensField.GENERAL) visibleGeneral(base.general, p[0]) else reflect(base.valueOf(f) + p[f.ordinal], f)
            }
            base.withValues(ordered(v, emptySet()))
        }

    /** En çok bakılan sayı General olduğu için her alternatifte gözle görülür şekilde değişmeli. */
    private fun visibleGeneral(base: Int, delta: Int): Int {
        val f = SensField.GENERAL
        val clamped = (base + delta).coerceIn(f.min, f.max)
        if (abs(clamped - base) >= 3) return clamped
        return (base - delta).coerceIn(f.min, f.max)
    }

    /**
     * Ekranda görünen [current] değerinden sonraki öneri. [locked] içindeki değerler hiç değişmez.
     * Sınıra gelindiyse ve değişecek bir şey kalmadıysa null döner.
     */
    fun next(
        base: SensitivityResult,
        current: SensitivityResult,
        goal: RefreshGoal,
        strength: RefreshStrength = RefreshStrength.MEDIUM,
        locked: Set<SensField> = emptySet(),
        random: Random = Random.Default
    ): SensitivityResult? {
        if (locked.size == SensField.entries.size) return null
        if (goal != RefreshGoal.MIXED) {
            return step(base, current, goal, strength, locked).takeIf { it != current }
        }
        repeat(20) {
            val v = SensField.entries.associateWith { f ->
                if (f in locked) current.valueOf(f) else {
                    val range = ((if (f == SensField.FIRE_BUTTON) 3 else 12) * strength.factor).roundToInt()
                    reflect(base.valueOf(f) + random.nextInt(-range, range + 1), f)
                }
            }
            val candidate = current.withValues(ordered(v, locked))
            if (isClearlyDifferent(candidate, current)) return candidate
        }
        // Çoğu değer kilitliyse küçük bir fark da yeterlidir.
        return step(base, current, RefreshGoal.SLOWER, strength, locked).takeIf { it != current }
            ?: step(base, current, RefreshGoal.FASTER, strength, locked).takeIf { it != current }
    }

    private fun step(
        base: SensitivityResult,
        current: SensitivityResult,
        goal: RefreshGoal,
        strength: RefreshStrength,
        locked: Set<SensField>
    ): SensitivityResult {
        val d = when (goal) {
            RefreshGoal.FASTER -> intArrayOf(6, 6, 5, 5, 3, 5, -1)
            RefreshGoal.SLOWER -> intArrayOf(-6, -6, -5, -5, -3, -5, 1)
            else -> intArrayOf(-3, -6, -8, -8, -5, 0, 2)
        }
        val v = SensField.entries.associateWith { f ->
            val now = current.valueOf(f)
            if (f in locked) return@associateWith now
            val raw = d[f.ordinal] * strength.factor
            val delta = if (raw > 0) raw.roundToInt().coerceAtLeast(1) else if (raw < 0) -((-raw).roundToInt().coerceAtLeast(1)) else 0
            val drift = if (f == SensField.FIRE_BUTTON) 10 else MAX_DRIFT
            val lo = maxOf(f.min, base.valueOf(f) - drift)
            val hi = minOf(f.max, base.valueOf(f) + drift)
            // Değer zaten sınırın dışındaysa (ör. kilit açıldıysa) ters yöne zıplamasın.
            if (delta >= 0) (now + delta).coerceAtMost(maxOf(hi, now)) else (now + delta).coerceAtLeast(minOf(lo, now))
        }
        return current.withValues(ordered(v, locked))
    }

    /** Sınırı aşan değer sınırda takılıp kalmasın diye içeri geri yansıtılır. */
    private fun reflect(value: Int, f: SensField): Int = when {
        value > f.max -> f.max - (value - f.max)
        value < f.min -> f.min + (f.min - value)
        else -> value
    }.coerceIn(f.min, f.max)

    /** General >= Red Dot >= 2X >= 4X sırasını korur; kilitli değerlere dokunmaz. */
    private fun ordered(v: Map<SensField, Int>, locked: Set<SensField>): Map<SensField, Int> {
        val out = v.toMutableMap()
        val chain = listOf(SensField.GENERAL, SensField.RED_DOT, SensField.SCOPE_2X, SensField.SCOPE_4X)
        for (i in 1 until chain.size) {
            val f = chain[i]
            if (f !in locked) out[f] = minOf(out.getValue(f), maxOf(out.getValue(chain[i - 1]), f.min))
        }
        return out
    }

    private fun isClearlyDifferent(a: SensitivityResult, b: SensitivityResult): Boolean =
        SensField.entries.sumOf { abs(a.valueOf(it) - b.valueOf(it)) } >= 8
}
