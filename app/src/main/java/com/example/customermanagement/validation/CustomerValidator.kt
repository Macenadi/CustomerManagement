package com.example.customermanagement.validation

object CustomerValidator {

    // Check if the balance is numeric
    fun isNumeric(balance: String): Boolean {
        return balance.toDoubleOrNull()?.isFinite() == true
    }

    // Check if the balance is positive
    fun isPositive(balance: String): Boolean {
        val value = balance.toDoubleOrNull()
        return value != null && value.isFinite() && value > 0
    }

    // Validate customer balance
    fun isValidBalance(balance: String): Boolean {
        return isNumeric(balance) && isPositive(balance)
    }
}