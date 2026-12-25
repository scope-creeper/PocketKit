package com.pocketkit.app.logic

import java.security.SecureRandom
import kotlin.math.ceil
import kotlin.math.log2

data class TipResult(
    val tipAmount: Double,
    val totalAmount: Double,
    val perPersonTotal: Double,
    val perPersonTip: Double
)

data class TextStats(
    val characters: Int,
    val charactersNoSpaces: Int,
    val words: Int,
    val sentences: Int,
    val paragraphs: Int,
    val readingTimeSeconds: Int
)

object EverydayEngines {
    private val secureRandom = SecureRandom()

    fun calculateTip(
        billAmount: Double,
        tipPercent: Double,
        splitCount: Int,
        roundUpPerPerson: Boolean
    ): TipResult {
        val people = splitCount.coerceAtLeast(1)
        val tip = billAmount * (tipPercent / 100.0)
        val rawTotal = billAmount + tip
        val perPerson = if (roundUpPerPerson) ceil(rawTotal / people) else rawTotal / people
        val adjustedTotal = perPerson * people
        val adjustedTip = (adjustedTotal - billAmount).coerceAtLeast(0.0)
        return TipResult(
            tipAmount = adjustedTip,
            totalAmount = adjustedTotal,
            perPersonTotal = perPerson,
            perPersonTip = adjustedTip / people
        )
    }

    fun generatePassword(
        length: Int,
        useUpper: Boolean,
        useLower: Boolean,
        useDigits: Boolean,
        useSymbols: Boolean
    ): Pair<String, Double> {
        val upper = "ABCDEFGHJKLMNPQRSTUVWXYZ"
        val lower = "abcdefghijkmnopqrstuvwxyz"
        val digits = "23456789"
        val symbols = "!@#\$%^&*()-_=+[]{}?"

        val pools = mutableListOf<String>()
        if (useUpper) pools.add(upper)
        if (useLower) pools.add(lower)
        if (useDigits) pools.add(digits)
        if (useSymbols) pools.add(symbols)
        if (pools.isEmpty()) pools.add(lower)

        val combined = pools.joinToString("")
        val safeLen = length.coerceIn(4, 64)
        val chars = mutableListOf<Char>()

        pools.forEach { pool ->
            if (chars.size < safeLen) {
                chars.add(pool[secureRandom.nextInt(pool.length)])
            }
        }
        while (chars.size < safeLen) {
            chars.add(combined[secureRandom.nextInt(combined.length)])
        }
        // Fisher-Yates shuffle with SecureRandom
        for (i in chars.lastIndex downTo 1) {
            val j = secureRandom.nextInt(i + 1)
            val tmp = chars[i]
            chars[i] = chars[j]
            chars[j] = tmp
        }

        val entropyBits = safeLen * log2(combined.length.toDouble())
        return chars.joinToString("") to entropyBits
    }

    fun analyzeText(text: String): TextStats {
        val chars = text.length
        val charsNoSpaces = text.count { !it.isWhitespace() }
        val words = if (text.isBlank()) 0 else text.trim().split(Regex("\\s+")).size
        val sentences = if (text.isBlank()) 0 else text.split(Regex("[.!?]+")).count { it.isNotBlank() }
        val paragraphs = if (text.isBlank()) 0 else text.split(Regex("\\n\\s*\\n")).count { it.isNotBlank() }
        val readingTimeSec = if (words == 0) 0 else ((words / 220.0) * 60.0).toInt().coerceAtLeast(1)
        return TextStats(chars, charsNoSpaces, words, sentences, paragraphs, readingTimeSec)
    }

    fun percentOf(percent: Double, base: Double): Double = (percent / 100.0) * base

    fun whatPercent(part: Double, whole: Double): Double? =
        if (whole == 0.0) null else (part / whole) * 100.0

    fun percentChange(from: Double, to: Double): Double? =
        if (from == 0.0) null else ((to - from) / from) * 100.0

    fun discountPrice(original: Double, discountPercent: Double): Pair<Double, Double> {
        val savings = original * (discountPercent / 100.0)
        return (original - savings) to savings
    }
}
