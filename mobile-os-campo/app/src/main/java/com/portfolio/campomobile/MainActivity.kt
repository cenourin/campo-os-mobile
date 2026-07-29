package com.portfolio.campomobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.portfolio.campomobile.navigation.CampoMobileNavGraph
import com.portfolio.campomobile.ui.theme.CampoMobileTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CampoMobileTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    CampoMobileNavGraph()
                }
            }
        }
    }
}
