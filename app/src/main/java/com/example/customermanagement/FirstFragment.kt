package com.example.customermanagement

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.customermanagement.databinding.FragmentFirstBinding
import com.example.customermanagement.models.Customer
import com.example.customermanagement.services.FirebaseService
import com.example.customermanagement.validation.CustomerValidator
import java.util.Locale

class FirstFragment : Fragment() {

    private var _binding: FragmentFirstBinding? = null
    private val binding get() = _binding!!

    private val firebaseService = FirebaseService()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentFirstBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.buttonAddCustomer.isEnabled = false
        binding.buttonCalculateTotal.isEnabled = false

        // Connect to Firebase
        firebaseService.authenticate { success, message ->

            _binding?.let {
                it.textStatus.text = message
                it.buttonAddCustomer.isEnabled = success
                it.buttonCalculateTotal.isEnabled = success
            }
        }

        // Add Customer button
        binding.buttonAddCustomer.setOnClickListener {
            addCustomer()
        }

        // Calculate Total Balance button
        binding.buttonCalculateTotal.setOnClickListener {
            calculateTotalBalance()
        }

        // Open Dublin Weather page
        binding.buttonOpenWeather.setOnClickListener {
            findNavController().navigate(
                R.id.action_FirstFragment_to_SecondFragment
            )
        }
    }

    // Validate and save customer
    private fun addCustomer() {

        val id = binding.editCustomerId.text.toString().trim()
        val name = binding.editCustomerName.text.toString().trim()
        val location = binding.editLocation.text.toString().trim()
        val balance = binding.editBalance.text.toString().trim()

        val customerId = id.toLongOrNull()

        // Validate customer ID
        if (customerId == null || customerId <= 0) {
            binding.editCustomerId.error = "Enter a valid customer ID"
            return
        }

        // Validate customer name
        if (name.isEmpty()) {
            binding.editCustomerName.error = "Customer name is required"
            return
        }

        // Validate location
        if (location.isEmpty()) {
            binding.editLocation.error = "Location is required"
            return
        }

        // Numeric balance validation
        if (!CustomerValidator.isNumeric(balance)) {
            binding.editBalance.error = "Balance must be numeric"
            return
        }

        // Positive balance validation
        if (!CustomerValidator.isPositive(balance)) {
            binding.editBalance.error = "Balance must be positive"
            return
        }

        // Create customer
        val customer = Customer(
            ID = customerId,
            Name = name,
            Location = location,
            Balance = balance.toDouble()
        )

        binding.buttonAddCustomer.isEnabled = false

        // Save customer to Firebase
        firebaseService.addCustomer(customer) { success, message ->

            _binding?.let {
                it.textStatus.text = message
                it.buttonAddCustomer.isEnabled = true

                if (success) {
                    clearFields()
                }
            }
        }
    }

    // Calculate balance of all customers
    private fun calculateTotalBalance() {

        binding.buttonCalculateTotal.isEnabled = false

        firebaseService.calculateTotalBalance(

            onSuccess = { total ->

                _binding?.let {
                    val formattedTotal = String.format(
                        Locale.US, "%.2f", total
                    )

                    it.textTotalBalance.text =
                        "Total Customer Balance: €$formattedTotal"

                    it.textStatus.text = "Total calculated successfully"
                    it.buttonCalculateTotal.isEnabled = true
                }
            },

            onError = { message ->

                _binding?.let {
                    it.textStatus.text = message
                    it.buttonCalculateTotal.isEnabled = true
                }
            }
        )
    }

    // Clear fields after successful registration
    private fun clearFields() {
        binding.editCustomerId.text.clear()
        binding.editCustomerName.text.clear()
        binding.editLocation.text.clear()
        binding.editBalance.text.clear()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}