package com.example.hatirlatici

data class Reminder(
    val id: Int,
    val title: String,
    val note: String,
    val category: String,
    val triggerAtMillis: Long
)
