package com.pocketkit.app.logic

import kotlin.math.abs
import kotlin.math.log10
import kotlin.math.sqrt

object SensorMathEngine {
    fun azimuthToCardinal(degrees: Float): String {
        val normalized = ((degrees % 360f) + 360f) % 360f
        val directions = arrayOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
        val index = (((normalized + 22.5f) % 360f) / 45f).toInt()
        return directions[index.coerceIn(0, 7)]
    }

    fun formatDms(coordinate: Double, isLatitude: Boolean): String {
        val hemisphere = when {
            isLatitude && coordinate >= 0 -> "N"
            isLatitude -> "S"
            coordinate >= 0 -> "E"
            else -> "W"
        }
        val absVal = abs(coordinate)
        val deg = absVal.toInt()
        val minFull = (absVal - deg) * 60.0
        val min = minFull.toInt()
        val sec = (minFull - min) * 60.0
        return String.format("%d° %02d' %05.2f\" %s", deg, min, sec, hemisphere)
    }

    /**
     * Converts 16-bit PCM audio samples to an approximate dB SPL value (0..120 dB).
     * Calibration offset maps digital full-scale (32767) near ~105 dB SPL for typical phone mics.
     */
    fun pcmSamplesToDecibels(samples: ShortArray, count: Int): Double {
        if (count <= 0) return 0.0
        var sumSq = 0.0
        for (i in 0 until count) {
            val s = samples[i].toDouble()
            sumSq += s * s
        }
        val rms = sqrt(sumSq / count)
        if (rms < 1.0) return 0.0
        val dbFs = 20.0 * log10(rms / 32767.0) // negative dBFS, 0 at full scale
        return (dbFs + 105.0).coerceIn(0.0, 120.0)
    }

    fun decibelDescription(db: Double): String = when {
        db < 30 -> "Very Quiet (Library / Whisper)"
        db < 50 -> "Quiet Room"
        db < 65 -> "Normal Conversation"
        db < 80 -> "Busy Street / Traffic"
        db < 95 -> "Loud (Power Tools / Concert)"
        else -> "Very Loud (Hearing Risk)"
    }
}
