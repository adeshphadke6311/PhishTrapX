package com.nisha.phishtrapx

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import com.nisha.phishtrapx.data.store.SessionManager
import com.nisha.phishtrapx.ui.navigation.AppNavGraph
import com.nisha.phishtrapx.ui.navigation.Screen
import com.nisha.phishtrapx.ui.theme.PhishTrapXTheme
import androidx.compose.runtime.getValue


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            PhishTrapXTheme {

                val session = SessionManager(this)
                val token by session.getToken.collectAsState(initial = null)

                Surface(color = MaterialTheme.colorScheme.background) {

                    AppNavGraph(
                        startDestination = if (token != null) {
                            Screen.Home.route
                        } else {
                            Screen.Login.route
                        }
                    )
                }
            }
        }
    }
}