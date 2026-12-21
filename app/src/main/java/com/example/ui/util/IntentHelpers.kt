package com.example.ui.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.speech.RecognizerIntent
import android.widget.Toast
import java.net.URLEncoder
import kotlin.math.abs
import kotlin.math.roundToInt

object IntentHelpers {

    fun openDialer(context: Context, phoneNumber: String) {
        val clean = phoneNumber.filter { it.isDigit() || it == '+' }.ifEmpty { "9876501234" }
        val intent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:$clean")
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "Phone dialer nahi khula: $clean", Toast.LENGTH_SHORT).show()
        }
    }

    fun openWhatsApp(context: Context, whatsappNumber: String, message: String) {
        val cleanNumber = whatsappNumber.filter { it.isDigit() }.ifEmpty { "919876501234" }
        val encoded = try {
            URLEncoder.encode(message, "UTF-8")
        } catch (_: Exception) {
            ""
        }
        val uri = Uri.parse("https://wa.me/$cleanNumber?text=$encoded")
        val intent = Intent(Intent.ACTION_VIEW, uri)
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(
                context,
                "Booking save ho gayi! WhatsApp open karne ke liye app install karein.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    fun buildSpeechIntent(promptText: String = "Kahan se kahan saaman bhejna hai?"): Intent {
        return Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, promptText)
        }
    }

    fun effectivePricePerKm(vehicleBasePerKm: Int, adminDefaultPerKm: Int): Int {
        // Tata Ace baseline is 18 Rs/km; scales cleanly when Admin updates Price per KM setting
        val scale = adminDefaultPerKm.coerceIn(5, 200) / 18.0
        return (vehicleBasePerKm * scale).roundToInt().coerceAtLeast(1)
    }

    fun calculateFare(basePrice: Int, vehiclePerKm: Int, adminDefaultPerKm: Int, distanceKm: Int): Int {
        val perKm = effectivePricePerKm(vehiclePerKm, adminDefaultPerKm)
        return basePrice + (distanceKm.coerceAtLeast(1) * perKm)
    }

    fun estimateDistanceKm(pickup: String, drop: String): Int {
        val p = pickup.trim().lowercase()
        val d = drop.trim().lowercase()
        if (p.isEmpty() || d.isEmpty()) return 8
        if (p == d) return 2
        val hash = abs((p.hashCode() * 31) xor d.hashCode())
        return (hash % 18) + 4 // Realistic local city range: 4 km – 21 km
    }

    data class ParsedVoiceBooking(
        val pickup: String? = null,
        val drop: String? = null,
        val schedule: String? = null,
        val vehicleHint: String? = null
    )

    fun parseVoiceCommand(rawText: String): ParsedVoiceBooking {
        val text = rawText.trim()
        val lower = text.lowercase()

        val schedule = when {
            lower.contains("kal") || lower.contains("tomorrow") -> "Kal"
            lower.contains("aaj") || lower.contains("today") || lower.contains("abhi") -> "Aaj"
            else -> null
        }

        val vehicleHint = when {
            lower.contains("19") || lower.contains("bada truck") -> "Truck 19 Ft"
            lower.contains("14") || lower.contains("truck") -> "Truck 14 Ft"
            lower.contains("407") || lower.contains("tempo") -> "Tempo 407"
            lower.contains("pickup") || lower.contains("dukaan") -> "Pickup"
            lower.contains("ace") || lower.contains("chhota hathi") || lower.contains("hathi") -> "Tata Ace"
            lower.contains("auto") || lower.contains("rickshaw") -> "Auto"
            lower.contains("bike") || lower.contains("parcel") -> "Bike"
            else -> null
        }

        val cleanedForRoute = text
            .replace(Regex("(?i)(tata ace|tempo 407|truck 14 ft|truck 19 ft|pickup|auto|bike|aaj|kal|today|tomorrow|chahiye|bhejna hai|jana hai)"), "")
            .replace(",", " ")
            .trim()

        val seParts = cleanedForRoute.split(Regex("(?i)\\s+(se|to|from)\\s+"))
        return if (seParts.size >= 2) {
            ParsedVoiceBooking(
                pickup = seParts[0].trim().ifBlank { null },
                drop = seParts[1].trim().ifBlank { null },
                schedule = schedule,
                vehicleHint = vehicleHint
            )
        } else {
            ParsedVoiceBooking(
                pickup = cleanedForRoute.ifBlank { null },
                drop = null,
                schedule = schedule,
                vehicleHint = vehicleHint
            )
        }
    }

    fun formatRupees(amount: Int): String {
        return "₹$amount"
    }
}
