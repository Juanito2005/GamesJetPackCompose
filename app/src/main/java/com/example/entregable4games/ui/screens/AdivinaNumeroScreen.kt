package com.example.entregable4games.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlin.random.Random

@Composable
fun AdivinaNumeroApp(navController: NavController) {
    var intentoUsuario by rememberSaveable { mutableStateOf("") }
    var numeroSecreto by rememberSaveable { mutableStateOf(Random.nextInt(1, 101)) }
    var intentosTotales by rememberSaveable { mutableStateOf(0) }
    var mensajeFeedback by rememberSaveable { mutableStateOf("Adivina mi número esta entre 1 y 100)") }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center

    ) {
        Text(
            text = "Adivina el Número",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "Intentos: $intentosTotales", style = MaterialTheme.typography.titleMedium)

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = mensajeFeedback,
            style = MaterialTheme.typography.bodyLarge,
            color = if (mensajeFeedback.contains("Ganado")) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
        )

        OutlinedTextField(
            value = intentoUsuario,
            onValueChange = { nuevoTexto -> intentoUsuario = nuevoTexto },
            label = { Text("Tu intento") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
            )
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                val numero = intentoUsuario.toIntOrNull()

                if (numero == null) {
                    mensajeFeedback = "Por favor, introduce un número válido."
                } else if (numero !in 1..100) {
                    mensajeFeedback = "Ingresa un número entre 1 y 100"
                } else {
                    intentosTotales++
                    if (numero == numeroSecreto) {
                        mensajeFeedback = clasificarUsuario(intentosTotales)
                    } else if (numero > numeroSecreto) {
                        mensajeFeedback = "Mi número es MENOR que $numero"
                    } else {
                        mensajeFeedback = "Mi número es MAYOR que $numero"
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("Probar")
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = {
                numeroSecreto = Random.nextInt(1, 101)
                intentosTotales = 0
                mensajeFeedback = "Adivina mi número"
                intentoUsuario = ""
            },
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("Nueva partida")
        }

        Spacer(modifier = Modifier.height(12.dp))

        TextButton(
            onClick = {
                navController.navigate("menu")
            }
        ) {
            Text("Volver al menú principal")
        }
    }
}

fun clasificarUsuario(intentos: Int): String {
    val nivel = when {
        intentos <= 5 -> "rápido"
        intentos in 6..10 -> "normal"
        else -> "lento"
    }
    return "¡Has adivinado! Tu nivel: $nivel"
}