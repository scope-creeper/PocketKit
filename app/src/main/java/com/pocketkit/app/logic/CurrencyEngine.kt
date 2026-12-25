package com.pocketkit.app.logic

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class CurrencyInfo(
    val code: String,
    val name: String,
    val symbol: String
)

data class CurrencyRatesState(
    val ratesUsdBase: Map<String, Double>,
    val sourceLabel: String,
    val isLive: Boolean
)

object CurrencyEngine {
    val currencies = listOf(
        CurrencyInfo("USD", "US Dollar", "$"),
        CurrencyInfo("EUR", "Euro", "€"),
        CurrencyInfo("GBP", "British Pound", "£"),
        CurrencyInfo("NZD", "New Zealand Dollar", "NZ$"),
        CurrencyInfo("AUD", "Australian Dollar", "A$"),
        CurrencyInfo("CAD", "Canadian Dollar", "C$"),
        CurrencyInfo("JPY", "Japanese Yen", "¥"),
        CurrencyInfo("CHF", "Swiss Franc", "CHF"),
        CurrencyInfo("CNY", "Chinese Yuan", "¥"),
        CurrencyInfo("INR", "Indian Rupee", "₹"),
        CurrencyInfo("SGD", "Singapore Dollar", "S$"),
        CurrencyInfo("HKD", "Hong Kong Dollar", "HK$"),
        CurrencyInfo("KRW", "South Korean Won", "₩"),
        CurrencyInfo("MXN", "Mexican Peso", "MX$"),
        CurrencyInfo("BRL", "Brazilian Real", "R$"),
        CurrencyInfo("SEK", "Swedish Krona", "kr"),
        CurrencyInfo("NOK", "Norwegian Krone", "kr"),
        CurrencyInfo("DKK", "Danish Krone", "kr"),
        CurrencyInfo("PLN", "Polish Zloty", "zł"),
        CurrencyInfo("ZAR", "South African Rand", "R"),
        CurrencyInfo("THB", "Thai Baht", "฿"),
        CurrencyInfo("PHP", "Philippine Peso", "₱"),
        CurrencyInfo("IDR", "Indonesian Rupiah", "Rp"),
        CurrencyInfo("MYR", "Malaysian Ringgit", "RM")
    )

    // Built-in offline fallback rates relative to 1 USD
    val fallbackRatesUsd: Map<String, Double> = mapOf(
        "USD" to 1.0,
        "EUR" to 0.92,
        "GBP" to 0.79,
        "NZD" to 1.71,
        "AUD" to 1.54,
        "CAD" to 1.39,
        "JPY" to 154.0,
        "CHF" to 0.88,
        "CNY" to 7.24,
        "INR" to 84.5,
        "SGD" to 1.34,
        "HKD" to 7.78,
        "KRW" to 1395.0,
        "MXN" to 20.3,
        "BRL" to 5.80,
        "SEK" to 10.9,
        "NOK" to 11.1,
        "DKK" to 6.86,
        "PLN" to 4.05,
        "ZAR" to 18.1,
        "THB" to 34.5,
        "PHP" to 58.6,
        "IDR" to 15850.0,
        "MYR" to 4.46
    )

    fun convert(amount: Double, fromCode: String, toCode: String, ratesUsdBase: Map<String, Double>): Double {
        val fromRate = ratesUsdBase[fromCode] ?: return 0.0
        val toRate = ratesUsdBase[toCode] ?: return 0.0
        if (fromRate == 0.0) return 0.0
        return (amount / fromRate) * toRate
    }

    suspend fun fetchLiveRates(): CurrencyRatesState = withContext(Dispatchers.IO) {
        try {
            val url = URL("https://api.frankfurter.app/latest?from=USD")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 6000
                readTimeout = 6000
                requestMethod = "GET"
            }
            if (conn.responseCode == 200) {
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(body)
                val date = json.optString("date", "Today")
                val ratesObj = json.getJSONObject("rates")
                val merged = fallbackRatesUsd.toMutableMap()
                merged["USD"] = 1.0
                val keys = ratesObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    merged[key] = ratesObj.getDouble(key)
                }
                CurrencyRatesState(
                    ratesUsdBase = merged,
                    sourceLabel = "Live ECB rates ($date)",
                    isLive = true
                )
            } else {
                CurrencyRatesState(
                    ratesUsdBase = fallbackRatesUsd,
                    sourceLabel = "Offline fallback rates",
                    isLive = false
                )
            }
        } catch (_: Exception) {
            CurrencyRatesState(
                ratesUsdBase = fallbackRatesUsd,
                sourceLabel = "Offline fallback rates",
                isLive = false
            )
        }
    }
}
