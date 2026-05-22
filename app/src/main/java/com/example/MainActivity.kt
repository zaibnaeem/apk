package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.ViewModelProvider
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.JournalViewModel
import com.example.ui.ZBTradeJournalMainApp

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        var viewModel: JournalViewModel? = null
        var errorThrowable: Throwable? = null
        try {
            viewModel = ViewModelProvider(this)[JournalViewModel::class.java]
        } catch (t: Throwable) {
            Log.e("ZB_MAIN", "Error instantiating JournalViewModel", t)
            errorThrowable = t
        }

        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val finalVm = viewModel
                    if (finalVm != null) {
                        ZBTradeJournalMainApp(viewModel = finalVm)
                    } else {
                        ErrorFallbackScreen(error = errorThrowable) {
                            try {
                                deleteDatabase("zb_trade_journal_db")
                                val intent = intent
                                finish()
                                startActivity(intent)
                            } catch (e: Exception) {
                                Log.e("ZB_MAIN", "Failed to clear DB and restart", e)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ErrorFallbackScreen(error: Throwable?, onReset: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F0F12))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "⚠️",
                fontSize = 48.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "JOURNAL INITIALIZATION ERROR",
                color = Color(0xFFFF5252),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "An exception occurred during ViewModel setup. This is often caused by local SQLite database file conflicts.",
                color = Color.LightGray,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(24.dp))
            
            // Error details box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1E1E24))
                    .padding(16.dp)
            ) {
                Text(
                    text = error?.let { "${it.javaClass.simpleName}: ${it.message}\n\n${it.stackTrace.take(8).joinToString("\n")}" } ?: "Unknown initialization error",
                    color = Color(0xFFFFD54F),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    lineHeight = 16.sp
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = onReset,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD700), contentColor = Color.Black)
            ) {
                Text(text = "RESET DATABASE & RESTART APP", fontWeight = FontWeight.Bold)
            }
        }
    }
}
