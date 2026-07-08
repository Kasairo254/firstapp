package com.deepseek.firstapp.models

data class Car(
    var id: String = "",
    var make: String = "",
    var model: String = "",
    var transmission: String = "Automatic",
    var fuelType: String = "Petrol",
    var pricePerDay: String = "",
    var description: String = "",
    var imageUrl: String = ""
)
