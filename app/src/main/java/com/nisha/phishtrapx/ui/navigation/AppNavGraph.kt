package com.nisha.phishtrapx.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.nisha.phishtrapx.ui.screens.*

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object UrlScan : Screen("urlscan")
    object Recon : Screen("recon")
    object Darkweb : Screen("darkweb")
    object ApiConfig : Screen("apiconfig")
    object Report : Screen("report")
}

@Composable
fun AppNavGraph(startDestination: String) {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {

        composable(Screen.Login.route) { LoginScreen(navController) }
        composable(Screen.Register.route) { RegisterScreen(navController) }
        composable(Screen.Home.route) { HomeScreen(navController) }
        composable(Screen.UrlScan.route) { URLScanScreen(navController) }
        composable(Screen.Recon.route) { ReconScreen(navController) }
        composable(Screen.Darkweb.route) { DarkwebScreen(navController) }
        composable(Screen.ApiConfig.route) { ApiConfigScreen(navController) }
        composable(Screen.Report.route) { ReportScreen(navController) }
    }
}