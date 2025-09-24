package com.example.welcomeapp

data class Slot(
    val slotId: String = "",
    val doctorId: String = "",
    val doctorName: String = "",
    val doctorProfession: String = "",
    val hospitalName: String = "",
    val date: String = "",
    val time: String = "",
    var status: String = "Available", // "Available" or "Booked"
    val bookedBy: String? = null // UID or patient name
)
