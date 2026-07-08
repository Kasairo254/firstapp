package com.deepseek.firstapp.screens.products

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.deepseek.firstapp.R
import com.deepseek.firstapp.models.Car
import com.deepseek.firstapp.navigation.ROUTE_ADDCAR
import com.deepseek.firstapp.navigation.ROUTE_UPDATECAR
import com.deepseek.firstapp.viewmodel.AuthViewModel
import com.deepseek.firstapp.viewmodel.CarViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CarListScreen(navController: NavHostController) {
    val context = LocalContext.current
    val carViewModel = remember { CarViewModel(navController, context) }
    val authViewModel = remember { AuthViewModel(navController, context) }
    val cars = remember { mutableStateListOf<Car>() }
    var userRole by remember { mutableStateOf("User") }

    LaunchedEffect(Unit) {
        carViewModel.allCars(cars)
        authViewModel.getCurrentUserRole { userRole = it }
    }

    val isAdmin = userRole.equals("admin", ignoreCase = true)

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Available Cars", color = Color.White) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.DarkGray)
            )
        },
        floatingActionButton = {
            if (isAdmin) {
                FloatingActionButton(
                    onClick = { navController.navigate(ROUTE_ADDCAR) },
                    containerColor = Color.DarkGray
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Car", tint = Color.White)
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(8.dp)
        ) {
            items(cars) { car ->
                CarItem(car, navController, carViewModel, isAdmin)
            }
        }
    }
}

@Composable
fun CarItem(car: Car, navController: NavHostController, viewModel: CarViewModel, isAdmin: Boolean) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column {
            AsyncImage(
                model = car.imageUrl.ifEmpty { R.drawable.image4 },
                contentDescription = "${car.make} ${car.model}",
                contentScale = ContentScale.Crop,
                placeholder = painterResource(R.drawable.image4),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            )
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${car.make} ${car.model}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Ksh ${car.pricePerDay}/day",
                        color = Color.Blue,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row {
                    Badge(containerColor = Color.LightGray) { Text(car.transmission) }
                    Spacer(modifier = Modifier.width(8.dp))
                    Badge(containerColor = Color.LightGray) { Text(car.fuelType) }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(text = car.description, style = MaterialTheme.typography.bodyMedium, maxLines = 2)

                if (isAdmin) {
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        OutlinedButton(
                            onClick = { navController.navigate("$ROUTE_UPDATECAR/${car.id}") },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Edit")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { viewModel.deleteCar(car.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Delete", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CarListScreenPreview() {
    CarListScreen(rememberNavController())
}
