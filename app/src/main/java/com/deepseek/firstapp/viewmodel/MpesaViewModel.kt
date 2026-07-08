package com.deepseek.firstapp.viewmodel

import android.content.Context
import android.util.Base64
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deepseek.firstapp.models.STKPushRequest
import com.deepseek.firstapp.network.MpesaApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.deepseek.firstapp.models.Payment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MpesaViewModel : ViewModel() {

    private val BASE_URL = "https://sandbox.safaricom.co.ke/"
    
    // IMPORTANT: Replace these with your actual keys from Safaricom Developer Portal
    private val CONSUMER_KEY = "Jg1Ph8k8GiUtzzOnAYkYvH435e0kAEd2tVX1Xv6ThGyBFsTS"
    private val CONSUMER_SECRET = "xqlW0XDJdRQABY7ETD3wjJBxb2MAdjEq6G44Bdr8WZTxGnCQ2cUAtRFAhLH5q4qA"
    
    // For Sandbox Shortcode 174379, the Passkey is usually:
    // bfb279f9aa9bdbcf158e97dd71a467cd2e0c893059b10f78e6b72ada1ed2c919
    private val PASSKEY = "bfb279f9aa9bdbcf158e97dd71a467cd2e0c893059b10f78e6b72ada1ed2c919"
    private val BUSINESS_SHORT_CODE = "174379"
    private val CALLBACK_URL = "https://mydomain.com/path"

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(logging)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val mpesaApi = retrofit.create(MpesaApi::class.java)

    fun initiateSTKPush(context: Context, phoneNumber: String, amount: String) {
        if (CONSUMER_KEY == "YOUR_CONSUMER_KEY") {
            Toast.makeText(context, "Please set your M-Pesa Consumer Key in MpesaViewModel", Toast.LENGTH_LONG).show()
            return
        }
        
        viewModelScope.launch {
            try {
                val token = getAccessToken(context)
                if (token != null) {
                    performSTKPush(context, token, phoneNumber, amount)
                    savePaymentToFirebase(phoneNumber, amount)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun savePaymentToFirebase(phoneNumber: String, amount: String) {
        val database = FirebaseDatabase.getInstance().getReference("Payments")
        val paymentId = database.push().key ?: return
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
        
        val payment = Payment(
            id = paymentId,
            phoneNumber = phoneNumber,
            amount = amount,
            userId = userId,
            timestamp = System.currentTimeMillis(),
            status = "Initiated"
        )
        
        database.child(paymentId).setValue(payment)
    }

    private suspend fun getAccessToken(context: Context): String? {
        val keys = "$CONSUMER_KEY:$CONSUMER_SECRET"
        val authHeader = "Basic " + Base64.encodeToString(keys.toByteArray(), Base64.NO_WRAP)
        
        val response = mpesaApi.getAccessToken(authHeader)
        return if (response.isSuccessful) {
            response.body()?.accessToken
        } else {
            val errorBody = response.errorBody()?.string()
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Token Error ${response.code()}: $errorBody", Toast.LENGTH_LONG).show()
            }
            null
        }
    }

    private suspend fun performSTKPush(context: Context, token: String, phoneNumber: String, amount: String) {
        val timestamp = SimpleDateFormat("yyyyMMddHHmmss", Locale.getDefault()).format(Date())
        val password = Base64.encodeToString(
            (BUSINESS_SHORT_CODE + PASSKEY + timestamp).toByteArray(),
            Base64.NO_WRAP
        )

        // Ensure phone number starts with 254
        var cleanPhone = phoneNumber.replace(" ", "").replace("-", "")
        if (cleanPhone.startsWith("+")) cleanPhone = cleanPhone.substring(1)
        if (cleanPhone.startsWith("0")) cleanPhone = "254" + cleanPhone.substring(1)
        if (cleanPhone.startsWith("7") || cleanPhone.startsWith("1")) cleanPhone = "254" + cleanPhone
        
        // Ensure amount is a whole number (no decimals)
        val formattedAmount = try {
            amount.toDouble().toInt().toString()
        } catch (e: Exception) {
            amount
        }

        val request = STKPushRequest(
            businessShortCode = BUSINESS_SHORT_CODE,
            password = password,
            timestamp = timestamp,
            transactionType = "CustomerPayBillOnline",
            amount = formattedAmount,
            partyA = cleanPhone,
            partyB = BUSINESS_SHORT_CODE,
            phoneNumber = cleanPhone,
            callBackURL = CALLBACK_URL,
            accountReference = "FirstApp Payment",
            transactionDesc = "Payment for car rental"
        )

        val authHeader = "Bearer $token"
        val response = mpesaApi.sendSTKPush(authHeader, request)

        withContext(Dispatchers.Main) {
            if (response.isSuccessful) {
                Toast.makeText(context, "STK Push sent successfully", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(context, "STK Push failed: ${response.errorBody()?.string()}", Toast.LENGTH_LONG).show()
            }
        }
    }
}
