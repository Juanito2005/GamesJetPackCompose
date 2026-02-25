package com.example.entregable4games

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.entregable4games.ui.theme.Entregable4GamesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Entregable4GamesTheme {
                AdivinaNumeroApp()
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    Entregable4GamesTheme {
        Greeting("Android")
    }
}

@Composable
fun AdivinaNumeroApp() {
    var numeroSecreto by rememberSaveable { mutableStateOf(Random.nextInt(1, 101)) }

    var entradaUsuario = TextField()
    var intentoUsuario by rememberSaveable { mutableStateOf(entradaUsuario) }
    var intentosTotales by rememberSaveable { mutableStateOf(0) }
    var mensajeFeedback by rememberSaveable { mutableStateOf("Adivina mi número") }

    Column(modifier = Modifier.padding(16.dp)) {

        Text(text = "Intentos: $intentosTotales")
        Text(text = mensajeFeedback)

        OutlinedTextField(
            value = intentoUsuario,
            onValueChange = { nuevoTexto -> intentoUsuario = nuevoTexto },
            label = { Text("Tu intento") }
        )

        Button(
            onClick = {
                // --- 3. ZONA DE LÓGICA ---
                // ??? PREGUNTA B: Convierte 'intentoUsuario' a Int de forma segura.
                val numero = String.toIntOrNull()

                    if (numero == null) {
                        mensajeFeedback = "Por favor, introduce un número válido."
                    } else if (numero !in 1..100) {
                        // ??? PREGUNTA C: ¿Qué mensaje de error pondrías aquí para cumplir
                            mensajeFeedback = "Ingresa un numero entre 1 y 100"
                    } else {
                        // Lógica principal
                        intentosTotales++
                        if (numero == numeroSecreto) {
                            // ??? PREGUNTA D: El PDF pide valorar si fue "rápido" (<=5),
                            // "normal" o "lento"[cite: 15]. ¿Cómo harías ese if/else?
                        } else if (numero > numeroSecreto) {
                            mensajeFeedback = "Mi número es MENOR que $numero" [cite: 8]
                        } else {
                            mensajeFeedback = "Mi número es MAYOR que $numero" [cite: 8]
                        }
                    }
            }
        ) {
            Text("Probar") [cite: 7, 21]
        }

        // Botón Nueva Partida...
    }
}