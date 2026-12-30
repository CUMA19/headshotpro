package com.headshotpro.gaming.domain

import kotlin.math.roundToInt

enum class Playstyle { BALANCED, RUSHER, ONE_TAP, SNIPER, PRECISION }
enum class RangePref { CLOSE, MID, LONG }
enum class AimIssue { NONE, UNDERSHOOT, OVERSHOOT, JITTER }

data class SensitivityResult(
    val general: Int,
    val redDot: Int,
    val scope2x: Int,
    val scope4x: Int,
    val sniperScope: Int,
    val freeLook: Int,
    val fireButtonSizePct: Int,
    val fireButtonPlacement: String,
    val dpiDeltaMin: Int,
    val dpiDeltaMax: Int
)

object SensitivityCalculator {
    fun compute(
        refreshRateHz: Int,
        screenSizeInches: Double,
        playstyle: Playstyle,
        hudFingers: Int,
        rangePref: RangePref,
        aimIssue: AimIssue,
        currentGeneral: Int? = null,
        maxLimit: Int = 200
    ): SensitivityResult {
        var base = 166.0
        base += when {
            refreshRateHz >= 144 -> -4.0
            refreshRateHz >= 120 -> -2.0
            refreshRateHz <= 60 -> 10.0
            else -> 0.0
        }
        base += when {
            screenSizeInches >= 6.7 -> -4.0
            screenSizeInches <= 6.2 -> 6.0
            else -> 0.0
        }
        base += when (playstyle) {
            Playstyle.BALANCED -> 0.0
            Playstyle.RUSHER -> 18.0
            Playstyle.ONE_TAP -> 22.0
            Playstyle.SNIPER -> -18.0
            Playstyle.PRECISION -> -8.0
        }
        base += when (hudFingers) {
            4 -> 6.0
            3 -> 3.0
            else -> 0.0
        }
        base += when (rangePref) {
            RangePref.CLOSE -> 10.0
            RangePref.LONG -> -10.0
            RangePref.MID -> 0.0
        }
        base += when (aimIssue) {
            AimIssue.UNDERSHOOT -> 12.0
            AimIssue.OVERSHOOT -> -12.0
            AimIssue.JITTER -> -8.0
            AimIssue.NONE -> 0.0
        }
        if (currentGeneral != null && currentGeneral > 0) {
            base = base * 0.72 + currentGeneral * 0.28
        }

        fun c(v: Double, min: Int = 40) = v.roundToInt().coerceIn(min, maxLimit)

        val general = c(base, 60)
        val sniper = if (playstyle == Playstyle.SNIPER) 98 else c(general * 0.52, 35).coerceAtMost(100)
        val (dMin, dMax) = when (rangePref) {
            RangePref.CLOSE -> 40 to 90
            RangePref.LONG -> 0 to 40
            RangePref.MID -> 20 to 65
        }

        var fb = when (playstyle) {
            Playstyle.ONE_TAP -> 43
            Playstyle.RUSHER -> 45
            Playstyle.SNIPER -> 56
            Playstyle.PRECISION -> 54
            Playstyle.BALANCED -> 52
        }
        fb -= when (hudFingers) { 4 -> 2; 3 -> 1; else -> 0 }
        val fireButtonSizePct = fb.coerceIn(38, 65)
        val fireButtonPlacement = when (rangePref) {
            RangePref.CLOSE -> "Lower-right (extra upward drag room)"
            RangePref.LONG -> "Mid-lower right (steady tap position)"
            RangePref.MID -> "Balanced lower-right thumb arc"
        }

        return SensitivityResult(
            fireButtonSizePct = fireButtonSizePct,
            fireButtonPlacement = fireButtonPlacement,
            general = general,
            redDot = c(general * 0.91, 50),
            scope2x = c(general * 0.79, 45),
            scope4x = c(general * 0.69, 40),
            sniperScope = sniper,
            freeLook = c(general * 0.75, 45),
            dpiDeltaMin = dMin,
            dpiDeltaMax = dMax
        )
    }
}
