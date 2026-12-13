package com.example.customermanagement

import com.example.customermanagement.validation.CustomerValidator
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test

class CustomerValidatorTest {

    @Test
    fun positiveBalanceIsValid() {
        assertTrue(CustomerValidator.isValidBalance("100.00"))
    }

    @Test
    fun decimalBalanceIsValid() {
        assertTrue(CustomerValidator.isValidBalance("50.50"))
    }

    @Test
    fun negativeBalanceIsInvalid() {
        assertFalse(CustomerValidator.isValidBalance("-100.00"))
    }

    @Test
    fun zeroBalanceIsInvalid() {
        assertFalse(CustomerValidator.isValidBalance("0"))
    }

    @Test
    fun nonNumericBalanceIsInvalid() {
        assertFalse(CustomerValidator.isValidBalance("ABC"))
    }

    @Test
    fun emptyBalanceIsInvalid() {
        assertFalse(CustomerValidator.isValidBalance(""))
    }

    @Test
    fun infiniteBalanceIsInvalid() {
        assertFalse(CustomerValidator.isValidBalance("Infinity"))
    }

    @Test
    fun nanBalanceIsInvalid() {
        assertFalse(CustomerValidator.isValidBalance("NaN"))
    }
}