package com.example.quizmobile

data class TodoItem(
    val name: String = "",
    val timestamp: Long = 0L,
    val done: Boolean = false
)