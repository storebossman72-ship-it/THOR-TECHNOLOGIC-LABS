
package com.thor.technologiclabs

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            ThorTechnologyApp()
        }
    }
}

private val ThorBackground = Color(0xFF080D18)
private val ThorBlue = Color(0xFF168BFF)
private val ThorSilver = Color(0xFFE4EAF2)

@Composable
fun ThorTechnologyApp() {
    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ThorBackground)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "THOR",
                color = ThorSilver,
                fontSize = 38.sp,
                fontWeight = FontWeight.Black
            )

            Text(
                text = "TECHNOLOGIC LABS",
                color = ThorBlue,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Inteligencia que transforma.",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Tu centro de control tecnológico",
                color = ThorSilver
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {},
                colors = ButtonDefaults.buttonColors(
                    containerColor = ThorBlue
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Iniciar plataforma")
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Versión 1.0 • Android",
                color = Color.Gray,
                fontSize = 12.sp
            )
        }
    }
}
