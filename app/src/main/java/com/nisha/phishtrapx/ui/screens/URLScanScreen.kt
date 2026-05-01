package com.nisha.phishtrapx.ui.screens

import android.util.Base64
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.nisha.phishtrapx.viewmodel.ScanState
import com.nisha.phishtrapx.viewmodel.ScanViewModel
import kotlinx.coroutines.launch

@Composable
fun URLScanScreen(
    navController: NavController,
    scanViewModel: ScanViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {

    var urlInput by remember { mutableStateOf("") }
    val state by scanViewModel.state.collectAsState()
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        /** TOP BAR **/
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            TextButton(onClick = { navController.popBackStack() }) {
                Text("← Back", fontSize = 18.sp, color = Color.Cyan)
            }
            Text("Cyber Forensic Scan", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = urlInput,
            onValueChange = { urlInput = it },
            placeholder = { Text("https://example.com") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Button(
                modifier = Modifier.weight(1f).height(55.dp),
                onClick = { urlInput = "" }
            ) { Text("Paste") }

            Spacer(modifier = Modifier.width(15.dp))

            Button(
                modifier = Modifier.weight(1f).height(55.dp),
                onClick = { scope.launch { scanViewModel.scan(urlInput) } }
            ) { Text("Scan") }
        }

        Spacer(Modifier.height(20.dp))

        /** RESULTS SECTION **/
        when (state) {

            is ScanState.Loading -> CircularProgressIndicator(color = Color.Cyan)

            is ScanState.Success -> {
                val resp = (state as ScanState.Success).data

                /** CASE INFO **/
                InfoCard("Case Metadata") {
                    Text("Case ID: PTX-${System.currentTimeMillis()}", color = Color.White)
                    Text("Time: ${java.time.LocalDateTime.now()}", color = Color.White)
                }

                /** URL DETAILS **/
                InfoCard("URL Details") {
                    Text("Original: ${resp.original_url}", color = Color.White)
                    Text("Resolved: ${resp.resolved_url}", color = Color.Cyan)
                }

                /** NETWORK **/
                InfoCard("DNS / Network Data") {
                    Text("DNS Status: ${resp.dns_status}", color = Color.White)
                    Text("IP Address: ${resp.resolved_ip}", color = Color.White)
                    Text("Message: ${resp.dns_message}", color = Color.White)
                }

                /** THREAT INTEL **/
                InfoCard("Threat Intelligence") {
                    Text("AbuseIPDB: ${resp.results.abuse_ipdb}", color = Color.White)
                    Text("AI Prediction: ${resp.results.ai_prediction}", color = Color.Cyan)
                }

                /** SSL & HEADERS **/
                InfoCard("SSL & Security Headers") {
                    val ssl = resp.results.ssl_certificate as? Map<*, *> ?: emptyMap<Any,Any>()
                    val headers = resp.results.security_headers as? Map<*, *> ?: emptyMap<Any,Any>()

                    Text("Issuer: ${ssl["issuer"]}", color = Color.White)
                    Text("Days Left: ${ssl["days_left"]}", color = Color.White)
                    Text("TLS Version: ${ssl["tls_version"]}", color = Color.White)

                    Spacer(Modifier.height(8.dp))
                    Text("Security Headers", fontWeight = FontWeight.Bold, color = Color.Cyan)

                    if (headers.isEmpty()) Text("Missing | Weak Headers", color = Color.Red)
                    headers.forEach { (k, v) -> Text("$k : $v", color = Color.White) }
                }

                /** FINAL RISK **/
                ScoreCard(
                    resp.final_score,
                    resp.risk_level,
                    Color(android.graphics.Color.parseColor(resp.color))
                )

                /** SCREENSHOT **/
                ScreenshotViewer(resp.screenshot)
            }

            is ScanState.Error -> Text(
                (state as ScanState.Error).message,
                color = Color.Red,
                fontWeight = FontWeight.Bold
            )

            ScanState.Empty -> {}
        }
    }
}


/** COMPONENTS **/

@Composable
fun InfoCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(Color(0xFF0A0F24)),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.Cyan)
            Spacer(Modifier.height(6.dp))
            content()
        }
    }
}

@Composable
fun ScoreCard(score: Int, risk: String, color: Color) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        colors = CardDefaults.cardColors(Color(0xFF061122)),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("Final Score: $score%", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            Text("Risk Level: $risk", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = color)
        }
    }
}

@Composable
fun ScreenshotViewer(base64Image: String?) {
    val bitmap = remember(base64Image) {
        try {
            if (!base64Image.isNullOrEmpty()) {
                val bytes = Base64.decode(base64Image, Base64.DEFAULT)
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            } else null
        } catch (_: Exception) { null }
    }

    Box(
        modifier = Modifier.fillMaxWidth().height(260.dp)
            .border(1.dp, Color.Cyan, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(bitmap = bitmap.asImageBitmap(), contentDescription = null, modifier = Modifier.fillMaxSize())
        } else {
            Text("Screenshot Unavailable", color = Color.Gray)
        }
    }
}