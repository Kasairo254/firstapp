package com.deepseek.firstapp.viewmodel

import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.ViewModel
import com.deepseek.firstapp.models.Payment
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class PaymentViewModel(private val context: Context) : ViewModel() {
    private val databaseReference = FirebaseDatabase.getInstance().getReference("Payments")

    fun allPayments(paymentList: SnapshotStateList<Payment>) {
        databaseReference.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                paymentList.clear()
                for (snap in snapshot.children) {
                    snap.getValue(Payment::class.java)?.let { paymentList.add(it) }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(context, "Database Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
