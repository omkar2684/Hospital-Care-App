package com.example.welcomeapp

fun formatDateHeader(dateStr: String): String {
    val inputFormat = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
    val outputFormat = java.text.SimpleDateFormat("dd MMMM yyyy", java.util.Locale.getDefault())
    return try {
        outputFormat.format(inputFormat.parse(dateStr)!!)
    } catch (e: Exception) {
        dateStr
    }
}
