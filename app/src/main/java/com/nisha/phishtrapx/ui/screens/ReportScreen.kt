package com.nisha.phishtrapx.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.nisha.phishtrapx.ui.theme.NeonCyan
import com.nisha.phishtrapx.ui.theme.DangerRed
import com.nisha.phishtrapx.ui.theme.SuccessGreen
import com.nisha.phishtrapx.ui.theme.GrayText

@Composable
fun ReportScreen(navController: NavController) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // ---------------- TOP BAR ----------------
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = { navController.popBackStack() }) {
                Text("< Back", fontSize = 16.sp)
            }

            Text(
                text = "SCAN REPORT",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = NeonCyan
            )
        }

        Spacer(modifier = Modifier.height(15.dp))

        // ---------------- THREAT SUMMARY BOX  ----------------
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, NeonCyan, RoundedCornerShape(14.dp))
                .padding(15.dp)
        ) {

            Text("Threat Summary", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))

            Text("Final Score: 87%", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = DangerRed)
            Text("Threat Type: Phishing Attack", fontSize = 18.sp, color = Color.White)

            Spacer(modifier = Modifier.height(10.dp))

            Text("Analysis Time: 2.3 seconds", fontSize = 14.sp, color = GrayText)
        }

        Spacer(modifier = Modifier.height(25.dp))

        // ---------------- API RESULTS SECTION ----------------
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color.Gray, RoundedCornerShape(12.dp))
                .padding(15.dp)
        ) {

            Text("API Results", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))

            ResultRow("VirusTotal", "Detected 2/69 engines", DangerRed)
            ResultRow("Google Safe Browsing", "Unsafe - Malware/Phishing", DangerRed)
            ResultRow("AbuseIPDB", "Score: 65/100 (Suspicious activity)", Color.Yellow)
            ResultRow("AI Prediction", "Risk: 92% Confidence", DangerRed)
            ResultRow("SSL/Headers", "Weak TLS | Mixed content found", Color.Yellow)
            ResultRow("DNS Lookup", "Valid but suspicious MX spoof", Color.Yellow)
            ResultRow("Port Scan", "Open Ports: 22, 80, 443, 8080", SuccessGreen)
        }

        Spacer(modifier = Modifier.height(25.dp))

        // ---------------- SCREENSHOT PREVIEW ----------------
        Text("Screenshot Preview", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .border(2.dp, Color.Gray, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("Screenshot will appear here", fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
fun ResultRow(api: String, result: String, color: Color) {
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Text(api, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = NeonCyan)
        Text(result, fontSize = 15.sp, color = color)
    }
}