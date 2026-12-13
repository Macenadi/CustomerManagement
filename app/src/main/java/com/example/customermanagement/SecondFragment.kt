package com.example.customermanagement

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.customermanagement.databinding.FragmentSecondBinding
import com.example.customermanagement.services.WeatherService
import java.util.Locale

class SecondFragment : Fragment() {

    private var _binding: FragmentSecondBinding? = null
    private val binding get() = _binding!!

    private val weatherService = WeatherService()

    private var currentTemperature: Double? = null

    private val capturedTemperatures = mutableListOf<Double>()

    private val mainHandler = Handler(Looper.getMainLooper())

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentSecondBinding.inflate(
            inflater, container, false
        )

        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        binding.buttonCaptureTemperature.isEnabled = false

        // Load current temperature
        loadTemperature()

        // Refresh temperature
        binding.buttonRefreshTemperature.setOnClickListener {
            loadTemperature()
        }

        // Capture temperature
        binding.buttonCaptureTemperature.setOnClickListener {
            captureTemperature()
        }

        // Clear captured values
        binding.buttonClearValues.setOnClickListener {

            capturedTemperatures.clear()

            updateCapturedValues()

            binding.textWeatherStatus.text =
                "Captured values cleared."
        }

        // Return to Customer Management
        binding.buttonSecond.setOnClickListener {

            findNavController().navigate(
                R.id.action_SecondFragment_to_FirstFragment
            )
        }

        updateCapturedValues()
    }

    // Retrieve current temperature from API
    private fun loadTemperature() {

        val activeBinding = binding

        currentTemperature = null

        binding.textWeatherStatus.text =
            "Loading weather data..."

        binding.buttonRefreshTemperature.isEnabled = false
        binding.buttonCaptureTemperature.isEnabled = false

        weatherService.getCurrentWeather(

            onSuccess = { weather ->

                mainHandler.post {

                    if (_binding === activeBinding) {

                        currentTemperature = weather.temperature

                        binding.textCurrentTemperature.text =
                            "Current Temperature: ${formatValue(weather.temperature)} °C"

                        binding.textWeatherTime.text =
                            "Last updated: ${weather.time.replace("T", " ")} UTC"

                        binding.textWeatherStatus.text =
                            "Weather data loaded successfully."

                        binding.buttonRefreshTemperature.isEnabled = true
                        binding.buttonCaptureTemperature.isEnabled = true
                    }
                }
            },

            onError = { error ->

                mainHandler.post {

                    if (_binding === activeBinding) {

                        binding.textWeatherStatus.text = error

                        binding.textCurrentTemperature.text =
                            "Current Temperature: -- °C"

                        binding.textWeatherTime.text =
                            "Last updated: --"

                        binding.buttonRefreshTemperature.isEnabled = true
                        binding.buttonCaptureTemperature.isEnabled = false
                    }
                }
            }
        )
    }

    // Add temperature to collection
    private fun captureTemperature() {

        val temperature = currentTemperature ?: return

        capturedTemperatures.add(temperature)

        updateCapturedValues()

        binding.textWeatherStatus.text =
            "Temperature captured successfully."
    }

    // Display captured values and calculate average
    private fun updateCapturedValues() {

        if (capturedTemperatures.isEmpty()) {

            binding.textCapturedValues.text =
                "No temperatures captured."

            binding.textAverageTemperature.text =
                "Average Temperature: -- °C"

        } else {

            binding.textCapturedValues.text =
                capturedTemperatures.mapIndexed { index, value ->

                    "${index + 1}. ${formatValue(value)} °C"

                }.joinToString("\n")

            val average = capturedTemperatures.average()

            binding.textAverageTemperature.text =
                "Average Temperature: ${formatValue(average)} °C"
        }
    }

    // Format temperature
    private fun formatValue(value: Double): String {

        return String.format(Locale.US, "%.2f", value)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}