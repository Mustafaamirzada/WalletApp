package com.example.walletapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.walletapp.data.repo.WalletRepository
import com.example.walletapp.ui.nav.WalletNavGraph
import com.example.walletapp.ui.theme.WalletAppTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var darkTheme by remember { mutableStateOf(true) }
            var ready by remember { mutableStateOf(false) }
            val repo = remember { WalletRepository.get(applicationContext) }

            LaunchedEffect(Unit) {
                launch {
                    runCatching { repo.ensureSeeded() }
                    ready = true
                }
            }

            WalletAppTheme(darkTheme = darkTheme) {
                if (ready) {
                    WalletNavGraph(
                        repo = repo,
                        darkTheme = darkTheme,
                        onToggleTheme = { darkTheme = it }
                    )
                }
            }
        }
    }
}
