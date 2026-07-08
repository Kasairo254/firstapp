package com.deepseek.firstapp.models

import com.deepseek.firstapp.R

data class OnboardingItem(
    val title: String,
    val description: String,
    val imageRes: Int
)

val onboardingItems = listOf(
    OnboardingItem(
        title = "Drive Your Dream",
        description = "Discover a wide range of cars for every occasion",
        imageRes = R.drawable.car3
    ),
    OnboardingItem(
        title = "Seamless Booking",
        description = "Rent your favorite car in just a few taps",
        imageRes = R.drawable.car6
    ),
    OnboardingItem(
        title = "Safe & Secure",
        description = "Enjoy safe payments and reliable rental services",
        imageRes = R.drawable.range
    ),
)
