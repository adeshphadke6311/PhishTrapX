package com.nisha.phishtrapx.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.nisha.phishtrapx.viewmodel.DarkWebState
import com.nisha.phishtrapx.viewmodel.DarkWebViewModel

@Composable
fun DarkwebScreen(
    navController: NavController,
    viewModel: DarkWebViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {

    var queryInput by remember { mutableStateOf("") }
    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = { navController.popBackStack() }) {
                Text("< Back", fontSize = 16.sp)
            }

            Text("Dark Web Intelligence", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = queryInput,
            onValueChange = { queryInput = it },
            placeholder = { Text("Enter email / username / phone") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(Modifier.height(15.dp))

        Button(
            modifier = Modifier.fillMaxWidth().height(50.dp),
            onClick = { if (queryInput.isNotEmpty()) viewModel.search(queryInput) }
        ) {
            Text("Search Breaches", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(20.dp))

        when (state) {

            is DarkWebState.Loading -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }

            is DarkWebState.Success -> {
                val result = (state as DarkWebState.Success).data
                val leaks = result.leaks ?: emptyList()

                Text(
                    "🔥 Breaches Found: ${result.breach_count}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color.Red
                )

                Spacer(Modifier.height(12.dp))

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 100.dp)
                ) {
                    items(leaks) { leak ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(Color(0xFF0A0F24))
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                Text("Source: ${leak.source}", fontWeight = FontWeight.Bold, color = Color.Cyan)
                                Text("Email: ${leak.email ?: "-"}")
                                Text("Username: ${leak.username ?: "-"}")
                                Text("Password: ${leak.password ?: "-"}")
                                Text("Hash: ${leak.hash ?: "-"}")
                                Text("Leak Date: ${leak.leaked_date ?: "-"}")
                            }
                        }
                    }
                }
            }

            is DarkWebState.Error -> Text(
                (state as DarkWebState.Error).message,
                color = Color.Red,
                fontWeight = FontWeight.Bold
            )

            DarkWebState.Empty -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) { Text("Search to view breach results") }
        }
    }
}