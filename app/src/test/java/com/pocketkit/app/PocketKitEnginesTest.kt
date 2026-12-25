package com.pocketkit.app

import com.pocketkit.app.logic.ColorEngine
import com.pocketkit.app.logic.CurrencyEngine
import com.pocketkit.app.logic.DateTimeEngine
import com.pocketkit.app.logic.EncodingEngine
import com.pocketkit.app.logic.EverydayEngines
import com.pocketkit.app.logic.RgbColor
import com.pocketkit.app.logic.SensorMathEngine
import com.pocketkit.app.logic.UnitCategory
import com.pocketkit.app.logic.UnitConverterEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class PocketKitEnginesTest {

    @Test
    fun unitConverter_lengthAndTemperature() {
        val lengthUnits = UnitConverterEngine.unitsByCategory[UnitCategory.LENGTH]!!
        val km = lengthUnits.first { it.id == "km" }
        val m = lengthUnits.first { it.id == "m" }
        assertEquals(2500.0, UnitConverterEngine.convert(2.5, km, m), 1e-6)

        val tempUnits = UnitConverterEngine.unitsByCategory[UnitCategory.TEMPERATURE]!!
        val c = tempUnits.first { it.id == "c" }
        val f = tempUnits.first { it.id == "f" }
        assertEquals(212.0, UnitConverterEngine.convert(100.0, c, f), 1e-6)
        assertEquals(0.0, UnitConverterEngine.convert(32.0, f, c), 1e-6)
    }

    @Test
    fun currencyConverter_fallbackRates() {
        val eur = CurrencyEngine.convert(100.0, "USD", "EUR", CurrencyEngine.fallbackRatesUsd)
        assertEquals(92.0, eur, 1e-6)
        val roundTrip = CurrencyEngine.convert(eur, "EUR", "USD", CurrencyEngine.fallbackRatesUsd)
        assertEquals(100.0, roundTrip, 1e-6)
    }

    @Test
    fun dateTimeEngine_diffAndTimezone() {
        val diff = DateTimeEngine.calculateDateDiff(
            LocalDate.of(2026, 1, 1),
            LocalDate.of(2026, 1, 15),
            includeEndDate = false
        )
        assertEquals(14L, diff.totalDays)
        assertEquals(2L, diff.weeks)
        assertEquals(0L, diff.remainingDays)
        assertEquals(10L, diff.weekdays)
        assertEquals(4L, diff.weekends)

        val utcTime = LocalDateTime.of(2026, 6, 1, 12, 0)
        val tokyo = DateTimeEngine.convertTimeZone(utcTime, "UTC", "Asia/Tokyo")
        assertEquals(21, tokyo.hour)
    }

    @Test
    fun colorEngine_hexRgbHslContrast() {
        val parsed = ColorEngine.parseHex("#2563EB")
        assertNotNull(parsed)
        assertEquals(RgbColor(37, 99, 235), parsed)
        assertEquals("#2563EB", ColorEngine.toHex(parsed!!))
        val whiteContrast = ColorEngine.contrastRatio(RgbColor(0, 0, 0), RgbColor(255, 255, 255))
        assertEquals(21.0, whiteContrast, 0.01)
    }

    @Test
    fun encodingEngine_roundTripTextHexBinaryBase64() {
        val rep = EncodingEngine.fromText("Hi")
        assertEquals("48 69", rep.hex)
        assertEquals("01001000 01101001", rep.binary)
        assertEquals("72 105", rep.decimal)
        assertEquals("SGk=", rep.base64)

        assertEquals("Hi", EncodingEngine.fromHex("4869").getOrThrow().text)
        assertEquals("Hi", EncodingEngine.fromBinary("01001000 01101001").getOrThrow().text)
        assertEquals("Hi", EncodingEngine.fromDecimal("72 105").getOrThrow().text)
        assertEquals("Hi", EncodingEngine.fromBase64("SGk=").getOrThrow().text)
    }

    @Test
    fun sensorMathEngine_cardinalsDmsAndDecibels() {
        assertEquals("N", SensorMathEngine.azimuthToCardinal(359f))
        assertEquals("E", SensorMathEngine.azimuthToCardinal(90f))
        assertEquals("SW", SensorMathEngine.azimuthToCardinal(225f))
        assertTrue(SensorMathEngine.formatDms(-36.8485, true).endsWith("S"))
        assertTrue(SensorMathEngine.formatDms(174.7633, false).endsWith("E"))

        val quiet = ShortArray(100) { 0 }
        assertEquals(0.0, SensorMathEngine.pcmSamplesToDecibels(quiet, 100), 1e-6)
        val loud = ShortArray(100) { 16000 }
        assertTrue(SensorMathEngine.pcmSamplesToDecibels(loud, 100) > 90.0)
    }

    @Test
    fun everydayEngines_tipPasswordPercentageText() {
        val tip = EverydayEngines.calculateTip(100.0, 20.0, 4, roundUpPerPerson = false)
        assertEquals(30.0, tip.perPersonTotal, 1e-6)

        val (pw, entropy) = EverydayEngines.generatePassword(16, true, true, true, true)
        assertEquals(16, pw.length)
        assertTrue(entropy > 80.0)

        val (discounted, savings) = EverydayEngines.discountPrice(80.0, 25.0)
        assertEquals(60.0, discounted, 1e-6)
        assertEquals(20.0, savings, 1e-6)

        val stats = EverydayEngines.analyzeText("Hello world. Second sentence!")
        assertEquals(4, stats.words)
        assertEquals(2, stats.sentences)
    }
}
