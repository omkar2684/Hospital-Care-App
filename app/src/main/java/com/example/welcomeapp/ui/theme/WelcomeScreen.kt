package com.example.welcomeapp.ui.theme

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.welcomeapp.R

class WelcomeScreenActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WelcomeAppTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    WelcomeScreen()
                }
            }
        }
    }
}

@Composable
fun WelcomeScreen() {
    var selectedLanguage by remember { mutableStateOf("English") }
    val languageOptions = listOf("English", "Hindi", "Marathi", "Gujarati")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF5984FD))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Your health one tap away",
            color = Color(0xFF0A1C59),
            fontSize = 20.sp,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        Image(
            painter = painterResource(id = R.mipmap.hospilogo),
            contentDescription = "App Illustration",
            modifier = Modifier
                .size(200.dp)
                .padding(bottom = 24.dp)
        )

        Text(
            text = "Select Language",
            color = Color(0xFF0A1C59),
            fontSize = 14.sp,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        // Dropdown for language
        var expanded by remember { mutableStateOf(false) }
        Box(modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 24.dp)) {
            Button(onClick = { expanded = true }) {
                Text(text = selectedLanguage)
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                languageOptions.forEach { language ->
                    DropdownMenuItem(onClick = {
                        selectedLanguage = language
                        expanded = false
                    }, text = { Text(language) })
                }
            }
        }

        Button(
            onClick = { /* Navigate to next screen */ },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E88E5)),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("GET STARTED", color = Color.White)
        }

        Text(
            text = "Already have an account? Sign in now",
            color = Color(0xFF1E88E5),
            fontSize = 14.sp
        )
    }
}
