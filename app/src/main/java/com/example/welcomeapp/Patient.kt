package com.example.welcomeapp

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Patient(
    val uid: String = "",
    val name: String = ""
) : Parcelable
