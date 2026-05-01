package com.nisha.phishtrapx.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.nisha.phishtrapx.viewmodel.AuthViewModel
import kotlinx.coroutines.flow.collectLatest

@Composable
fun ApiConfigScreen(
    navController: NavController,
    viewModel: AuthViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {

    // Read values from DataStore (nullable)
    val loading by viewModel.loading.collectAsState()
    val error by viewModel.error.collectAsState()

    var vtKey by remember { mutableStateOf("") }
    var gsbKey by remember { mutableStateOf("") }
    var abuseKey by remember { mutableStateOf("") }
    var mlKey by remember { mutableStateOf("") }

    // Load keys once & watch for change
    LaunchedEffect(Unit) {
        viewModel.vtKey.collectLatest { vtKey = it ?: "" }
    }
    LaunchedEffect(Unit) {
        viewModel.gsbKey.collectLatest { gsbKey = it ?: "" }
    }
    LaunchedEffect(Unit) {
        viewModel.abuseKey.collectLatest { abuseKey = it ?: "" }
    }
    LaunchedEffect(Unit) {
        viewModel.mlKey.collectLatest { mlKey = it ?: "" }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // ===== TOP BAR =====
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = { navController.popBackStack() }) {
                Text("< Back", fontSize = 16.sp)
            }

            Text(
                text = "API CONFIG",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // ===== INPUT FIELDS =====
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text("Add / Update API Keys", fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Spacer(modifier = Modifier.height(20.dp))

            OutlinedTextField(
                value = vtKey,
                onValueChange = { vtKey = it },
                placeholder = { Text("VirusTotal API Key") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = gsbKey,
                onValueChange = { gsbKey = it },
                placeholder = { Text("Google Safe Browsing API Key") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = abuseKey,
                onValueChange = { abuseKey = it },
                placeholder = { Text("AbuseIPDB API Key") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = mlKey,
                onValueChange = { mlKey = it },
                placeholder = { Text("ML Engine API Key") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(22.dp))

            Button(
                onClick = {
                    viewModel.saveApiKeys(vtKey, gsbKey, abuseKey, mlKey)
                    navController.popBackStack()
                },
                modifier = Modifier.fillMaxWidth().height(55.dp)
            ) {
                Text("Save Keys", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { viewModel.checkServerConnection() },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                if (loading) {
                    CircularProgressIndicator(strokeWidth = 2.dp)
                } else {
                    Text("Test Backend Connection", fontSize = 17.sp)
                }
            }

            if (error.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(error, color = MaterialTheme.colorScheme.error)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
    }
}