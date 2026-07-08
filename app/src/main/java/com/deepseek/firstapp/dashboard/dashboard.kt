package com.deepseek.firstapp.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.deepseek.firstapp.models.Car
import com.deepseek.firstapp.models.Payment
import com.deepseek.firstapp.navigation.ROUTE_ADDCAR
import com.deepseek.firstapp.navigation.ROUTE_CARLIST
import com.deepseek.firstapp.navigation.ROUTE_PAYMENTLIST
import com.deepseek.firstapp.navigation.ROUTE_USER_MANAGEMENT
import com.deepseek.firstapp.viewmodel.AuthViewModel
import com.deepseek.firstapp.viewmodel.CarViewModel
import com.deepseek.firstapp.viewmodel.PaymentViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(navController: NavHostController) {
    val context = LocalContext.current
    val authViewModel = AuthViewModel(navController, context)
    val carViewModel = remember { CarViewModel(navController, context) }
    val paymentViewModel = remember { PaymentViewModel(context) }
    
    var username by remember { mutableStateOf("Admin") }
    val cars = remember { mutableStateListOf<Car>() }
    val payments = remember { mutableStateListOf<Payment>() }

    LaunchedEffect(Unit) {
        authViewModel.getCurrentUserName { username = it }
        carViewModel.allCars(cars)
        paymentViewModel.allPayments(payments)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("DriveEase Admin", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.DarkGray, titleContentColor = Color.White),
                actions = {
                    IconButton(onClick = { authViewModel.logout() }) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Logout", tint = Color.White)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.horizontalGradient(listOf(Color.DarkGray, Color.Gray)))
                    .padding(24.dp)
            ) {
                Column {
                    Text(
                        text = "Hello, $username",
                        color = Color.White,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Welcome to your control center.", color = Color.LightGray)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Quick Stats Row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                StatCard("Total Cars", "${cars.size}", Icons.Default.DirectionsCar, Modifier.weight(1f))
                val totalRevenue = payments.sumOf { it.amount.toDoubleOrNull() ?: 0.0 }
                StatCard("Total Revenue", "Ksh ${totalRevenue.toInt()}", Icons.Default.Payments, Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Management", modifier = Modifier.align(Alignment.Start), fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(16.dp))

            // Management Grid-like cards
            AdminMenuCard(
                title = "Fleet Management",
                subtitle = "Manage car inventory",
                icon = Icons.Default.List,
                color = Color(0xFF673AB7),
                onClick = { navController.navigate(ROUTE_CARLIST) }
            )
            
            Spacer(modifier = Modifier.height(12.dp))

            AdminMenuCard(
                title = "Add New Car",
                subtitle = "Add a vehicle to fleet",
                icon = Icons.Default.AddCircle,
                color = Color(0xFF4CAF50),
                onClick = { navController.navigate(ROUTE_ADDCAR) }
            )

            Spacer(modifier = Modifier.height(12.dp))

            AdminMenuCard(
                title = "Revenue & Reports",
                subtitle = "View transaction history",
                icon = Icons.Default.Assessment,
                color = Color(0xFFFF9800),
                onClick = { navController.navigate(ROUTE_PAYMENTLIST) }
            )
            
            Spacer(modifier = Modifier.height(12.dp))

            AdminMenuCard(
                title = "Customer Profiles",
                subtitle = "Manage user accounts",
                icon = Icons.Default.Group,
                color = Color(0xFF2196F3),
                onClick = { navController.navigate(ROUTE_USER_MANAGEMENT) }
            )
        }
    }
}

@Composable
fun StatCard(label: String, value: String, icon: ImageVector, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.Start) {
            Icon(icon, contentDescription = null, tint = Color.DarkGray, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, maxLines = 1)
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        }
    }
}

@Composable
fun AdminMenuCard(title: String, subtitle: String, icon: ImageVector, color: Color, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(24.dp), tint = color)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(text = subtitle, color = Color.Gray, fontSize = 12.sp)
            }
            Spacer(modifier = Modifier.weight(1f))
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.LightGray)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DashboardScreenPreview() {
    DashboardScreen(rememberNavController())
}
