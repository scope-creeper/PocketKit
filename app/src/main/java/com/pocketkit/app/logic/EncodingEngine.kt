package com.pocketkit.app.logic

import java.nio.charset.StandardCharsets
import java.util.Base64

data class EncodedRepresentations(
    val text: String,
    val hex: String,
    val binary: String,
    val decimal: String,
    val base64: String
)

object EncodingEngine {
    fun fromBytes(bytes: ByteArray): EncodedRepresentations {
        val text = String(bytes, StandardCharsets.UTF_8)
        val hex = bytes.joinToString(" ") { String.format("%02X", it.toInt() and 0xFF) }
        val binary = bytes.joinToString(" ") {
            Integer.toBinaryString(it.toInt() and 0xFF).padStart(8, '0')
        }
        val decimal = bytes.joinToString(" ") { (it.toInt() and 0xFF).toString() }
        val base64 = Base64.getEncoder().encodeToString(bytes)
        return EncodedRepresentations(text, hex, binary, decimal, base64)
    }

    fun fromText(text: String): EncodedRepresentations {
        return fromBytes(text.toByteArray(StandardCharsets.UTF_8))
    }

    fun fromHex(hexInput: String): Result<EncodedRepresentations> {
        val cleaned = hexInput.replace(Regex("[\\s,:-]+"), "").removePrefix("0x").removePrefix("0X")
        if (cleaned.isEmpty()) return Result.success(fromBytes(ByteArray(0)))
        if (cleaned.length % 2 != 0) {
            return Result.failure(IllegalArgumentException("Hex must have an even number of characters"))
        }
        return try {
            val bytes = ByteArray(cleaned.length / 2) { i ->
                cleaned.substring(i * 2, i * 2 + 2).toInt(16).toByte()
            }
            Result.success(fromBytes(bytes))
        } catch (_: NumberFormatException) {
            Result.failure(IllegalArgumentException("Invalid hex characters (use 0-9, A-F)"))
        }
    }

    fun fromBinary(binaryInput: String): Result<EncodedRepresentations> {
        val trimmed = binaryInput.trim()
        if (trimmed.isEmpty()) return Result.success(fromBytes(ByteArray(0)))
        val tokens = if (trimmed.contains(Regex("[\\s,]+"))) {
            trimmed.split(Regex("[\\s,]+")).filter { it.isNotEmpty() }
        } else {
            if (trimmed.length % 8 != 0) {
                return Result.failure(IllegalArgumentException("Continuous binary must be a multiple of 8 bits"))
            }
            trimmed.chunked(8)
        }
        return try {
            val bytes = ByteArray(tokens.size) { i ->
                val v = tokens[i].toInt(2)
                if (v !in 0..255) throw IllegalArgumentException("Byte out of range")
                v.toByte()
            }
            Result.success(fromBytes(bytes))
        } catch (_: Exception) {
            Result.failure(IllegalArgumentException("Invalid binary (use 0 and 1, 8 bits per byte)"))
        }
    }

    fun fromDecimal(decimalInput: String): Result<EncodedRepresentations> {
        val trimmed = decimalInput.trim()
        if (trimmed.isEmpty()) return Result.success(fromBytes(ByteArray(0)))
        val tokens = trimmed.split(Regex("[\\s,]+")).filter { it.isNotEmpty() }
        return try {
            val bytes = ByteArray(tokens.size) { i ->
                val v = tokens[i].toInt()
                if (v !in 0..255) throw IllegalArgumentException("Each byte must be 0–255")
                v.toByte()
            }
            Result.success(fromBytes(bytes))
        } catch (_: Exception) {
            Result.failure(IllegalArgumentException("Enter space-separated integers 0–255"))
        }
    }

    fun fromBase64(b64Input: String): Result<EncodedRepresentations> {
        val trimmed = b64Input.trim()
        if (trimmed.isEmpty()) return Result.success(fromBytes(ByteArray(0)))
        return try {
            val bytes = Base64.getDecoder().decode(trimmed)
            Result.success(fromBytes(bytes))
        } catch (_: Exception) {
            Result.failure(IllegalArgumentException("Invalid Base64 string"))
        }
    }
}
