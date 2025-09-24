package com.example.welcomeapp

sealed class ReminderListItem {
    data class HeaderItem(val date: String) : ReminderListItem()
    data class ReminderItem(val reminder: Reminder) : ReminderListItem()
}
