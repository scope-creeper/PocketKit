package com.pocketkit.app.logic

import kotlin.math.abs

enum class UnitCategory(val label: String) {
    LENGTH("Length"),
    MASS("Mass / Weight"),
    TEMPERATURE("Temperature"),
    VOLUME("Volume"),
    AREA("Area"),
    SPEED("Speed"),
    DATA("Data"),
    DURATION("Time")
}

data class MeasurementUnit(
    val id: String,
    val name: String,
    val symbol: String,
    val category: UnitCategory,
    val toBase: (Double) -> Double,
    val fromBase: (Double) -> Double
)

object UnitConverterEngine {
    val unitsByCategory: Map<UnitCategory, List<MeasurementUnit>> = mapOf(
        UnitCategory.LENGTH to listOf(
            linear("mm", "Millimeter", "mm", UnitCategory.LENGTH, 0.001),
            linear("cm", "Centimeter", "cm", UnitCategory.LENGTH, 0.01),
            linear("m", "Meter", "m", UnitCategory.LENGTH, 1.0),
            linear("km", "Kilometer", "km", UnitCategory.LENGTH, 1000.0),
            linear("in", "Inch", "in", UnitCategory.LENGTH, 0.0254),
            linear("ft", "Foot", "ft", UnitCategory.LENGTH, 0.3048),
            linear("yd", "Yard", "yd", UnitCategory.LENGTH, 0.9144),
            linear("mi", "Mile", "mi", UnitCategory.LENGTH, 1609.344),
            linear("nmi", "Nautical Mile", "nmi", UnitCategory.LENGTH, 1852.0)
        ),
        UnitCategory.MASS to listOf(
            linear("mg", "Milligram", "mg", UnitCategory.MASS, 0.000001),
            linear("g", "Gram", "g", UnitCategory.MASS, 0.001),
            linear("kg", "Kilogram", "kg", UnitCategory.MASS, 1.0),
            linear("t", "Metric Tonne", "t", UnitCategory.MASS, 1000.0),
            linear("oz", "Ounce", "oz", UnitCategory.MASS, 0.028349523125),
            linear("lb", "Pound", "lb", UnitCategory.MASS, 0.45359237),
            linear("st", "Stone", "st", UnitCategory.MASS, 6.35029318)
        ),
        UnitCategory.TEMPERATURE to listOf(
            MeasurementUnit("c", "Celsius", "°C", UnitCategory.TEMPERATURE, { it }, { it }),
            MeasurementUnit("f", "Fahrenheit", "°F", UnitCategory.TEMPERATURE, { (it - 32.0) * 5.0 / 9.0 }, { it * 9.0 / 5.0 + 32.0 }),
            MeasurementUnit("k", "Kelvin", "K", UnitCategory.TEMPERATURE, { it - 273.15 }, { it + 273.15 })
        ),
        UnitCategory.VOLUME to listOf(
            linear("ml", "Milliliter", "mL", UnitCategory.VOLUME, 0.001),
            linear("l", "Liter", "L", UnitCategory.VOLUME, 1.0),
            linear("tsp", "Teaspoon (US)", "tsp", UnitCategory.VOLUME, 0.00492892159375),
            linear("tbsp", "Tablespoon (US)", "tbsp", UnitCategory.VOLUME, 0.01478676478125),
            linear("floz", "Fluid Ounce (US)", "fl oz", UnitCategory.VOLUME, 0.0295735295625),
            linear("cup", "Cup (US)", "cup", UnitCategory.VOLUME, 0.2365882365),
            linear("pt", "Pint (US)", "pt", UnitCategory.VOLUME, 0.473176473),
            linear("gal", "Gallon (US)", "gal", UnitCategory.VOLUME, 3.785411784)
        ),
        UnitCategory.AREA to listOf(
            linear("sqm", "Square Meter", "m²", UnitCategory.AREA, 1.0),
            linear("sqkm", "Square Kilometer", "km²", UnitCategory.AREA, 1_000_000.0),
            linear("sqft", "Square Foot", "ft²", UnitCategory.AREA, 0.09290304),
            linear("sqyd", "Square Yard", "yd²", UnitCategory.AREA, 0.83612736),
            linear("acre", "Acre", "ac", UnitCategory.AREA, 4046.8564224),
            linear("ha", "Hectare", "ha", UnitCategory.AREA, 10_000.0)
        ),
        UnitCategory.SPEED to listOf(
            linear("mps", "Meters / sec", "m/s", UnitCategory.SPEED, 1.0),
            linear("kph", "Kilometers / hr", "km/h", UnitCategory.SPEED, 1.0 / 3.6),
            linear("mph", "Miles / hr", "mph", UnitCategory.SPEED, 0.44704),
            linear("kt", "Knots", "kn", UnitCategory.SPEED, 0.5144444444)
        ),
        UnitCategory.DATA to listOf(
            linear("b", "Byte", "B", UnitCategory.DATA, 1.0),
            linear("kb", "Kilobyte (1024)", "KB", UnitCategory.DATA, 1024.0),
            linear("mb", "Megabyte", "MB", UnitCategory.DATA, 1024.0 * 1024.0),
            linear("gb", "Gigabyte", "GB", UnitCategory.DATA, 1024.0 * 1024.0 * 1024.0),
            linear("tb", "Terabyte", "TB", UnitCategory.DATA, 1024.0 * 1024.0 * 1024.0 * 1024.0)
        ),
        UnitCategory.DURATION to listOf(
            linear("ms", "Millisecond", "ms", UnitCategory.DURATION, 0.001),
            linear("s", "Second", "s", UnitCategory.DURATION, 1.0),
            linear("min", "Minute", "min", UnitCategory.DURATION, 60.0),
            linear("hr", "Hour", "hr", UnitCategory.DURATION, 3600.0),
            linear("day", "Day", "d", UnitCategory.DURATION, 86400.0),
            linear("wk", "Week", "wk", UnitCategory.DURATION, 604800.0)
        )
    )

    private fun linear(
        id: String,
        name: String,
        symbol: String,
        category: UnitCategory,
        factorToBase: Double
    ) = MeasurementUnit(
        id = id,
        name = name,
        symbol = symbol,
        category = category,
        toBase = { it * factorToBase },
        fromBase = { it / factorToBase }
    )

    fun convert(value: Double, from: MeasurementUnit, to: MeasurementUnit): Double {
        if (from.id == to.id) return value
        return to.fromBase(from.toBase(value))
    }

    fun formatNumber(value: Double): String {
        if (!value.isFinite()) return "—"
        if (value == 0.0) return "0"
        val absVal = abs(value)
        return when {
            absVal >= 1e9 || absVal < 1e-5 -> String.format("%.6g", value)
            absVal == absVal.toLong().toDouble() && absVal < 1e12 -> value.toLong().toString()
            else -> String.format("%.6f", value).trimEnd('0').trimEnd('.')
        }
    }
}
