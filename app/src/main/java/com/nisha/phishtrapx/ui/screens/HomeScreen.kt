package com.nisha.phishtrapx.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nisha.phishtrapx.ui.navigation.Screen
import com.nisha.phishtrapx.ui.theme.NeonCyan
import com.nisha.phishtrapx.viewmodel.AuthViewModel

@Composable
fun HomeScreen(
    navController: NavController,
    authViewModel: AuthViewModel = viewModel()
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {

        // ---------------- TITLE ----------------
        Text(
            text = "PHISHTRAP-X",
            fontSize = 34.sp,
            fontWeight = FontWeight.ExtraBold,
            color = NeonCyan,
            modifier = Modifier.padding(top = 10.dp)
        )

        // ---------------- GRID FEATURES ----------------
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                FeatureBox("URL Scan") { navController.navigate(Screen.UrlScan.route) }
                FeatureBox("Recon") { navController.navigate(Screen.Recon.route) }
            }

            Spacer(modifier = Modifier.height(25.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                FeatureBox("Dark Web") { navController.navigate(Screen.Darkweb.route) }
                FeatureBox("API Config") { navController.navigate(Screen.ApiConfig.route) }
            }

            Spacer(modifier = Modifier.height(35.dp))
            
        }

        // ---------------- LOGOUT ----------------
        TextButton(
            onClick = {
                authViewModel.logout()
                navController.navigate(Screen.Login.route) {
                    popUpTo(Screen.Home.route) { inclusive = true }
                }
            },
            modifier = Modifier.padding(bottom = 10.dp)
        ) {
            Text("Logout", fontSize = 16.sp, color = NeonCyan)
        }
    }
}

@Composable
fun FeatureBox(title: String, onClick: () -> Unit) {
    ElevatedButton(
        onClick = onClick,
        modifier = Modifier
            .width(165.dp)
            .height(120.dp)
    ) {
        Text(title, fontSize = 19.sp, fontWeight = FontWeight.Bold)
    }
}