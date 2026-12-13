package com.example.customermanagement.models

data class Weather(
    val temperature: Double = 0.0,
    val time: String = "",
    val unit: String = "°C"
)