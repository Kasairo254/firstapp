package com.deepseek.firstapp.viewmodel

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.navigation.NavHostController
import com.deepseek.firstapp.models.User
import com.deepseek.firstapp.navigation.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import java.io.InputStream

class AuthViewModel(var navController: NavHostController, var context: Context) {
    val mAuth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val databaseReference = FirebaseDatabase.getInstance().getReference("Users")
    private var cloudinaryUrl = "https://api.cloudinary.com/v1_1/dbblm6pwr/upload"
    private var uploadPreset = "products"

    fun signup(fullname: String, email: String, password: String, confirmpassword: String) {
        if (email.isBlank() || password.isBlank() || confirmpassword.isBlank()) {
            Toast.makeText(context, "Email and password cannot be blank", Toast.LENGTH_LONG).show()
            return
        } else if (password != confirmpassword) {
            Toast.makeText(context, "passwords do not match", Toast.LENGTH_LONG).show()
        } else {
            mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener {
                    if (it.isSuccessful) {
                        val userdata = User(
                            fullname = fullname,
                            email = email,
                            password = password,
                            userID = mAuth.currentUser!!.uid,
                            profileimage = "",
                            role = "User"
                        )
                        databaseReference.child(mAuth.currentUser!!.uid).setValue(userdata).addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                Toast.makeText(context, "User registered successfully", Toast.LENGTH_LONG).show()
                                navController.navigate(ROUTE_Login)
                            } else {
                                Toast.makeText(context, "${task.exception!!.message}", Toast.LENGTH_LONG).show()
                            }
                        }
                    } else {
                        Toast.makeText(context, "Registration Error: ${it.exception?.message}", Toast.LENGTH_LONG).show()
                        navController.navigate(ROUTE_Register)
                    }
                }
        }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            Toast.makeText(context, "Email and password cannot be empty", Toast.LENGTH_SHORT).show()
            return
        }
        mAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener {
            if (it.isSuccessful) {
                val userId = mAuth.currentUser?.uid ?: return@addOnCompleteListener
                databaseReference.child(userId).get().addOnSuccessListener { snapshot ->
                    val role = snapshot.child("role").getValue(String::class.java) ?: "User"
                    Toast.makeText(context, "Successfully logged in", Toast.LENGTH_LONG).show()
                    if (role.equals("admin", ignoreCase = true)) {
                        navController.navigate(ROUTE_Dashboard)
                    } else {
                        navController.navigate(ROUTE_USERDASHBOARD)
                    }
                }.addOnFailureListener { e ->
                    Toast.makeText(context, "Error fetching user data: ${e.message}", Toast.LENGTH_SHORT).show()
                    navController.navigate(ROUTE_USERDASHBOARD)
                }
            } else {
                Toast.makeText(context, "Login Error: ${it.exception?.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    fun logout() {
        mAuth.signOut()
        navController.navigate(ROUTE_Login) {
            popUpTo(0)
        }
    }

    fun getUserData(userId: String, onResult: (User?) -> Unit) {
        databaseReference.child(userId).get().addOnSuccessListener {
            onResult(it.getValue(User::class.java))
        }.addOnFailureListener {
            onResult(null)
        }
    }

    fun updateProfile(userId: String, fullname: String, email: String, imageUri: Uri?, oldImageUrl: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val imageUrl = if (imageUri != null) uploadToCloudinary(imageUri) else oldImageUrl
                val userData = mapOf(
                    "fullname" to fullname,
                    "email" to email,
                    "profileimage" to imageUrl
                )
                databaseReference.child(userId).updateChildren(userData).addOnCompleteListener {
                    if (it.isSuccessful) {
                        Toast.makeText(context, "Profile updated successfully", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                CoroutineScope(Dispatchers.Main).launch {
                    Toast.makeText(context, "Update failed: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun uploadToCloudinary(uri: Uri): String {
        val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
        val fileBytes = inputStream?.readBytes() ?: throw Exception("Image read failed")
        val requestBody = MultipartBody.Builder().setType(MultipartBody.FORM)
            .addFormDataPart("file", "profile.jpg", RequestBody.create("image/*".toMediaTypeOrNull(), fileBytes))
            .addFormDataPart("upload_preset", uploadPreset)
            .build()
        val request = Request.Builder().url(cloudinaryUrl).post(requestBody).build()
        val response = OkHttpClient().newCall(request).execute()
        if (!response.isSuccessful) throw Exception("Upload failed")
        val responseBody = response.body?.string()
        return Regex("\"secure_url\":\"(.*?)\"").find(responseBody ?: "")?.groupValues?.get(1)
            ?: throw Exception("Failed to get image URL")
    }

    fun getAllUsers(userList: SnapshotStateList<User>) {
        databaseReference.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                userList.clear()
                for (snap in snapshot.children) {
                    snap.getValue(User::class.java)?.let { userList.add(it) }
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    fun getCurrentUserName(onResult: (String) -> Unit) {
        val userId = mAuth.currentUser?.uid ?: run {
            onResult("user")
            return
        }
        databaseReference.child(userId).get().addOnSuccessListener { snapshot ->
            onResult(snapshot.child("fullname").getValue(String::class.java) ?: "User")
        }.addOnFailureListener {
            onResult("user")
        }
    }

    fun getCurrentUserRole(onResult: (String) -> Unit) {
        val userId = mAuth.currentUser?.uid ?: run {
            onResult("User")
            return
        }
        databaseReference.child(userId).get().addOnSuccessListener { snapshot ->
            onResult(snapshot.child("role").getValue(String::class.java) ?: "User")
        }.addOnFailureListener {
            onResult("User")
        }
    }
}
