package com.nisha.phishtrapx.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.nisha.phishtrapx.viewmodel.ReconState
import com.nisha.phishtrapx.viewmodel.ReconViewModel
import kotlinx.coroutines.launch

@Composable
fun ReconScreen(
    navController: NavController,
    viewModel: ReconViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {

    var targetInput by remember { mutableStateOf("") }
    val state by viewModel.state.collectAsState()
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {

        // ----------------- TOP BAR -----------------
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = { navController.popBackStack() }) {
                Text("< Back", fontSize = 16.sp)
            }

            Text(
                text = "RECON & OSINT",
                style = MaterialTheme.typography.headlineMedium,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(15.dp))

        // ---------------- INPUT SECTION ----------------
        OutlinedTextField(
            value = targetInput,
            onValueChange = { targetInput = it },
            placeholder = { Text("example.com / IP") },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(15.dp))

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            onClick = {
                scope.launch { viewModel.recon(targetInput) }
            }
        ) {
            Text("Start Recon Scan", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        }

        Spacer(modifier = Modifier.height(20.dp))

        // ---------------- RESULT SECTION ----------------
        when (state) {

            ReconState.Loading -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }

            is ReconState.Error -> Text(
                text = (state as ReconState.Error).message,
                color = Color.Red,
                fontWeight = FontWeight.Bold
            )

            is ReconState.Success -> {
                val data = (state as ReconState.Success).data

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .border(2.dp, Color.Gray, RoundedCornerShape(12.dp))
                        .padding(15.dp)
                ) {
                    Text("Scan Results", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Spacer(modifier = Modifier.height(10.dp))

                    InfoItem("Target", data.target)
                    InfoItem("DNS Records", data.dns_records.toString())
                    InfoItem("Open Ports", data.open_ports.toString())
                    InfoItem("Subdomains", data.subdomains.toString())
                    InfoItem("Whois", data.whois.toString())
                    InfoItem("IP Geolocation", data.geolocation.toString())
                    InfoItem("SSL Information", data.ssl_certificate.toString())
                    InfoItem("Security Headers", data.security_headers.toString())
                }
            }

            ReconState.Empty -> Text("Enter domain & start scan", fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun InfoItem(title: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        Text(value, fontSize = 15.sp)
    }
}