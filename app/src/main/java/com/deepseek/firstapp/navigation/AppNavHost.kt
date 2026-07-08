package com.deepseek.firstapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.deepseek.firstapp.dashboard.DashboardScreen
import com.deepseek.firstapp.screens.login.LoginScreen
import com.deepseek.firstapp.screens.onboardscreen.OnboardingScreen
import com.deepseek.firstapp.screens.products.AddCarScreen
import com.deepseek.firstapp.screens.products.CarListScreen
import com.deepseek.firstapp.screens.products.UpdateCarScreen
import com.deepseek.firstapp.screens.register.RegisterScreen
import com.deepseek.firstapp.splashscreen.SplashScreen
import com.deepseek.firstapp.splashscreen.user.UserDashboardScreen
import com.deepseek.firstapp.screens.payment.MpesaPaymentScreen
import com.deepseek.firstapp.screens.payment.PaymentListScreen
import com.deepseek.firstapp.screens.profile.ProfileScreen
import com.deepseek.firstapp.screens.admin.UserManagementScreen

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = ROUTE_SPLASHSCREEN
){
    NavHost(
        navController = navController,
        modifier = modifier,
        startDestination = startDestination
    ){
        composable (ROUTE_SPLASHSCREEN){ SplashScreen(navController) }
        composable (ROUTE_Login){ LoginScreen (navController) }
        composable (ROUTE_Dashboard){ DashboardScreen(navController) }
        composable (ROUTE_Register){ RegisterScreen(navController) }
        composable (ROUTE_ADDCAR) { AddCarScreen(navController) }
        composable (ROUTE_CARLIST){ CarListScreen(navController) }
        composable ("$ROUTE_UPDATECAR/{id}"){
            val id = it.arguments?.getString("id")
            UpdateCarScreen(navController, id!!)
        }
        composable (ROUTE_USERDASHBOARD){ UserDashboardScreen(navController) }
        composable (ROUTE_ONBOARDING){ OnboardingScreen(navController) }
        composable (ROUTE_MPESA_PAYMENT){ MpesaPaymentScreen(navController, "") }
        composable ("$ROUTE_MPESA_PAYMENT_WITH_AMOUNT/{amount}"){
            val amount = it.arguments?.getString("amount") ?: ""
            MpesaPaymentScreen(navController, amount)
        }
        composable (ROUTE_PAYMENTLIST){ PaymentListScreen(navController) }
        composable (ROUTE_PROFILE){ ProfileScreen(navController) }
        composable (ROUTE_USER_MANAGEMENT){ UserManagementScreen(navController) }
    }
}
