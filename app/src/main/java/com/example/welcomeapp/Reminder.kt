package com.example.welcomeapp

data class Reminder(
    val id: String = "",
    var medicineName: String = "",
    var dosageDetails: String = "",
    var time: String = "",
    var notes: String = "",
    var date: String = ""
)
