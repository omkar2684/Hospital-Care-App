package com.example.welcomeapp
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Doctor(
    val uid: String = "",
    val name: String = "",
    val profession: String = "",
    val hospitalType: String = "",
    val hospitalName: String = "",
    val experience: String = "",
    val info: String = "",
    val workHours: String = ""
) : Parcelable
