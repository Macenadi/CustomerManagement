package com.example.customermanagement.models

data class Customer(
    val ID: Long = 0,
    val Name: String = "",
    val Location: String = "",
    val Balance: Double = 0.0
)