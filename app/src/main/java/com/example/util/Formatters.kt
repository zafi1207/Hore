package com.example.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

object Formatters {

    fun formatRupiah(amount: Double): String {
        val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        formatter.maximumFractionDigits = 0
        var formatted = formatter.format(amount)
        // Ensure standard Rp formatting like Rp20.000
        formatted = formatted.replace("Rp", "Rp ").replace(",00", "")
        return formatted.trim()
    }

    fun formatNumber(value: Double): String {
        val formatter = NumberFormat.getInstance(Locale("id", "ID"))
        formatter.maximumFractionDigits = 2
        return formatter.format(value)
    }

    fun formatDateIndonesian(dateString: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val date = inputFormat.parse(dateString) ?: return dateString
            val outputFormat = SimpleDateFormat("d MMMM yyyy", Locale("id", "ID"))
            outputFormat.format(date)
        } catch (e: Exception) {
            dateString
        }
    }

    fun getTodayString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }

    fun getTodayFormatted(): String {
        val sdf = SimpleDateFormat("d MMMM yyyy", Locale("id", "ID"))
        return sdf.format(Date())
    }
}
