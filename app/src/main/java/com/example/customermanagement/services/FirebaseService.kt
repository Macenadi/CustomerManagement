package com.example.customermanagement.services

import com.example.customermanagement.models.Customer
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class FirebaseService {

    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseFirestore.getInstance()
    private val customers = database.collection("Customers")

    // Anonymous authentication
    fun authenticate(onResult: (Boolean, String) -> Unit) {

        if (auth.currentUser != null) {
            onResult(true, "Connected to Firebase")
            return
        }

        auth.signInAnonymously()
            .addOnSuccessListener {
                onResult(true, "Connected to Firebase")
            }
            .addOnFailureListener {
                onResult(false, it.message ?: "Authentication failed")
            }
    }

    // Add a new customer
    fun addCustomer(
        customer: Customer,
        onResult: (Boolean, String) -> Unit
    ) {

        val customerData = mapOf(
            "ID" to customer.ID,
            "Name" to customer.Name,
            "Location" to customer.Location,
            "Balance" to customer.Balance
        )

        customers.document(customer.ID.toString())
            .set(customerData)
            .addOnSuccessListener {
                onResult(true, "Customer added successfully")
            }
            .addOnFailureListener {
                onResult(false, it.message ?: "Unable to add customer")
            }
    }

    // Calculate total customer balance
    fun calculateTotalBalance(
        onSuccess: (Double) -> Unit,
        onError: (String) -> Unit
    ) {

        customers.get()
            .addOnSuccessListener { documents ->

                var total = 0.0

                for (document in documents) {
                    total += document.getDouble("Balance") ?: 0.0
                }

                onSuccess(total)
            }
            .addOnFailureListener {
                onError(it.message ?: "Unable to calculate total balance")
            }
    }
}