package com.deepseek.firstapp.screens.payment

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.deepseek.firstapp.models.Payment
import com.deepseek.firstapp.viewmodel.PaymentViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentListScreen(navController: NavHostController) {
    val context = LocalContext.current
    val viewModel = remember { PaymentViewModel(context) }
    val payments = remember { mutableStateListOf<Payment>() }

    LaunchedEffect(Unit) {
        viewModel.allPayments(payments)
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Payment History", color = Color.White) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.DarkGray)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(8.dp)
        ) {
            items(payments) { payment ->
                PaymentItem(payment)
            }
        }
    }
}

@Composable
fun PaymentItem(payment: Payment) {
    val date = Date(payment.timestamp)
    val format = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    val dateString = format.format(date)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Phone: ${payment.phoneNumber}", fontWeight = FontWeight.Bold)
                Text(text = "Ksh ${payment.amount}", color = Color.Blue, fontWeight = FontWeight.SemiBold)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "Date: $dateString", fontSize = 12.sp, color = Color.Gray)
            Text(text = "Status: ${payment.status}", fontSize = 12.sp, color = if (payment.status == "Initiated") Color.Blue else Color.Green)
        }
    }
}
