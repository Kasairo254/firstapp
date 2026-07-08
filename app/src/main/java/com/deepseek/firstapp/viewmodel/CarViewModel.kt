package com.deepseek.firstapp.viewmodel

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.navigation.NavHostController
import com.deepseek.firstapp.models.Car
import com.deepseek.firstapp.navigation.ROUTE_CARLIST
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import java.io.InputStream

class CarViewModel(var navController: NavHostController, var context: Context) {
    private var cloudinaryUrl = "https://api.cloudinary.com/v1_1/dbblm6pwr/upload" 
    private var uploadPreset = "products"
    val databaseReference by lazy { FirebaseDatabase.getInstance().getReference("Cars") }

    fun uploadCar(imageUri: Uri?, make: String, model: String, price: String, transmission: String, fuel: String, description: String) {
        val ref = databaseReference.push()
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val imageUrl = if (imageUri != null) {
                    uploadToCloudinary(context, imageUri)
                } else {
                    ""
                }
                val carData = Car(
                    id = ref.key ?: "",
                    make = make,
                    model = model,
                    pricePerDay = price,
                    transmission = transmission,
                    fuelType = fuel,
                    description = description,
                    imageUrl = imageUrl
                )
                ref.setValue(carData).addOnCompleteListener {
                    if (it.isSuccessful) {
                        Toast.makeText(context, "Car added successfully", Toast.LENGTH_LONG).show()
                        navController.navigate(ROUTE_CARLIST)
                    } else {
                        Toast.makeText(context, "Error: ${it.exception?.message}", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                CoroutineScope(Dispatchers.Main).launch {
                    Toast.makeText(context, "Upload failed ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun uploadToCloudinary(context: Context, uri: Uri): String {
        val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
        val fileBytes = inputStream?.readBytes() ?: throw Exception("Image read failed")
        val requestBody = MultipartBody.Builder().setType(MultipartBody.FORM)
            .addFormDataPart("file", "car.jpg", RequestBody.create("image/*".toMediaTypeOrNull(), fileBytes))
            .addFormDataPart("upload_preset", uploadPreset)
            .build()
        val request = Request.Builder().url(cloudinaryUrl).post(requestBody).build()
        val response = OkHttpClient().newCall(request).execute()
        if (!response.isSuccessful) throw Exception("Upload failed")
        val responseBody = response.body?.string()
        return Regex("\"secure_url\":\"(.*?)\"").find(responseBody ?: "")?.groupValues?.get(1)
            ?: throw Exception("Failed to get image URL")
    }

    fun allCars(carList: SnapshotStateList<Car>) {
        databaseReference.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                carList.clear()
                for (snap in snapshot.children) {
                    snap.getValue(Car::class.java)?.let { carList.add(it) }
                }
            }
            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(context, "Database Error", Toast.LENGTH_LONG).show()
            }
        })
    }

    fun updateCar(id: String, make: String, model: String, price: String, transmission: String, fuel: String, description: String, imageUri: Uri?, oldImageUrl: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val imageUrl = if (imageUri != null) uploadToCloudinary(context, imageUri) else oldImageUrl
                val carData = mapOf(
                    "make" to make,
                    "model" to model,
                    "pricePerDay" to price,
                    "transmission" to transmission,
                    "fuelType" to fuel,
                    "description" to description,
                    "imageUrl" to imageUrl
                )
                databaseReference.child(id).updateChildren(carData).addOnCompleteListener {
                    if (it.isSuccessful) {
                        Toast.makeText(context, "Car updated successfully", Toast.LENGTH_SHORT).show()
                        navController.navigate(ROUTE_CARLIST)
                    }
                }
            } catch (e: Exception) {
                CoroutineScope(Dispatchers.Main).launch {
                    Toast.makeText(context, "Update failed ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    fun getCarById(id: String, carState: MutableState<Car>) {
        databaseReference.child(id).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                snapshot.getValue(Car::class.java)?.let { carState.value = it }
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    fun deleteCar(id: String) {
        databaseReference.child(id).removeValue().addOnCompleteListener {
            if (it.isSuccessful) Toast.makeText(context, "Car removed", Toast.LENGTH_SHORT).show()
        }
    }
}
