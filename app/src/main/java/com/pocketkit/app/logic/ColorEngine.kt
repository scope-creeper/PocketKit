package com.pocketkit.app.logic

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

data class RgbColor(val r: Int, val g: Int, val b: Int)
data class HslColor(val h: Float, val s: Float, val l: Float)

object ColorEngine {
    fun parseHex(input: String): RgbColor? {
        val cleaned = input.trim().removePrefix("#")
        val expanded = when (cleaned.length) {
            3 -> cleaned.map { "$it$it" }.joinToString("")
            6 -> cleaned
            8 -> cleaned.substring(2) // strip alpha
            else -> return null
        }
        val value = expanded.toLongOrNull(16) ?: return null
        val r = ((value shr 16) and 0xFF).toInt()
        val g = ((value shr 8) and 0xFF).toInt()
        val b = (value and 0xFF).toInt()
        return RgbColor(r, g, b)
    }

    fun toHex(rgb: RgbColor): String {
        return String.format("#%02X%02X%02X", rgb.r.coerceIn(0, 255), rgb.g.coerceIn(0, 255), rgb.b.coerceIn(0, 255))
    }

    fun rgbToHsl(rgb: RgbColor): HslColor {
        val r = rgb.r / 255f
        val g = rgb.g / 255f
        val b = rgb.b / 255f
        val maxC = max(r, max(g, b))
        val minC = min(r, min(g, b))
        val delta = maxC - minC

        val l = (maxC + minC) / 2f
        val s = if (delta == 0f) 0f else delta / (1f - abs(2f * l - 1f))
        val h = when {
            delta == 0f -> 0f
            maxC == r -> 60f * (((g - b) / delta) % 6f)
            maxC == g -> 60f * (((b - r) / delta) + 2f)
            else -> 60f * (((r - g) / delta) + 4f)
        }.let { if (it < 0f) it + 360f else it }

        return HslColor(h, s * 100f, l * 100f)
    }

    fun relativeLuminance(rgb: RgbColor): Double {
        fun channel(v: Int): Double {
            val c = v / 255.0
            return if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * channel(rgb.r) + 0.7152 * channel(rgb.g) + 0.0722 * channel(rgb.b)
    }

    fun contrastRatio(c1: RgbColor, c2: RgbColor): Double {
        val l1 = relativeLuminance(c1)
        val l2 = relativeLuminance(c2)
        val lighter = max(l1, l2)
        val darker = min(l1, l2)
        return (lighter + 0.05) / (darker + 0.05)
    }

    fun formatHsl(hsl: HslColor): String {
        return "hsl(${hsl.h.roundToInt()}°, ${hsl.s.roundToInt()}%, ${hsl.l.roundToInt()}%)"
    }
}
