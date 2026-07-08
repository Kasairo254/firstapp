package com.deepseek.firstapp.models

data class Payment(
    var id: String = "",
    var phoneNumber: String = "",
    var amount: String = "",
    var userId: String = "",
    var timestamp: Long = 0,
    var status: String = "Pending"
)
