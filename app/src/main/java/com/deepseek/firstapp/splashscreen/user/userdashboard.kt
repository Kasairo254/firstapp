package com.deepseek.firstapp.splashscreen.user

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import com.deepseek.firstapp.R
import com.deepseek.firstapp.models.Car
import com.deepseek.firstapp.navigation.ROUTE_MPESA_PAYMENT_WITH_AMOUNT
import com.deepseek.firstapp.navigation.ROUTE_CARLIST
import com.deepseek.firstapp.navigation.ROUTE_PROFILE
import com.deepseek.firstapp.viewmodel.AuthViewModel
import com.deepseek.firstapp.viewmodel.CarViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserDashboardScreen(navController: NavHostController) {
    val context = LocalContext.current
    val authViewModel = AuthViewModel(navController, context)
    val carViewModel = remember { CarViewModel(navController, context) }
    
    var searchText by remember { mutableStateOf("") }
    val cars = remember { mutableStateListOf<Car>() }
    var username by remember { mutableStateOf("User") }
    var profileImage by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        carViewModel.allCars(cars)
        authViewModel.mAuth.currentUser?.uid?.let { uid ->
            authViewModel.getUserData(uid) { user ->
                username = user?.fullname ?: "User"
                profileImage = user?.profileimage ?: ""
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("DriveEase Rentals", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
                actions = {
                    IconButton(onClick = { navController.navigate(ROUTE_PROFILE) }) {
                        if (profileImage.isNotEmpty()) {
                            AsyncImage(
                                model = profileImage,
                                contentDescription = "Profile",
                                modifier = Modifier.size(32.dp).clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(Icons.Default.AccountCircle, contentDescription = "Profile")
                        }
                    }
                    IconButton(onClick = { authViewModel.logout() }) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Logout")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Explore") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate(ROUTE_CARLIST) },
                    icon = { Icon(Icons.Default.DirectionsCar, contentDescription = "Cars") },
                    label = { Text("My Rentals") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate(ROUTE_PROFILE) },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text("Profile") }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            // Hero Section
            Box(modifier = Modifier.height(200.dp).fillMaxWidth()) {
                Image(
                    painter = painterResource(id = R.drawable.image4),
                    contentDescription = "Car Banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Column(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Text("Hello, $username!", color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("Find your perfect ride today.", color = Color.White)
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                // Search
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search by make or model...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text("Popular Categories", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow {
                    items(listOf("SUV", "Sedan", "Luxury", "Electric", "Economy")) { category ->
                        FilterChip(
                            onClick = {},
                            label = { Text(category) },
                            selected = category == "SUV",
                            modifier = Modifier.padding(end = 8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text("Available Now", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
                
                cars.filter { it.make.contains(searchText, true) || it.model.contains(searchText, true) }.forEach { car ->
                    CarDashboardItem(car) {
                        navController.navigate("$ROUTE_MPESA_PAYMENT_WITH_AMOUNT/${car.pricePerDay}")
                    }
                }
            }
        }
    }
}

@Composable
fun CarDashboardItem(car: Car, onRentClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = rememberAsyncImagePainter(car.imageUrl.ifEmpty { R.drawable.image4 }),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(100.dp).clip(RoundedCornerShape(12.dp))
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "${car.make} ${car.model}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(text = car.type ?: "Sedan", color = Color.Gray, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Ksh ${car.pricePerDay}/day", color = Color.Blue, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onRentClick,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
            ) {
                Text("Rent")
            }
        }
    }
}

val Car.type: String? get() = "SUV"

@Preview(showBackground = true)
@Composable
fun UserDashboardPreview() {
    UserDashboardScreen(rememberNavController())
}
