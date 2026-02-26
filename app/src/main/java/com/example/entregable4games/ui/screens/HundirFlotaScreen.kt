package com.example.entregable4games.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlin.random.Random

enum class EstadoCelda { SIN_DISPARAR, AGUA, BARCO_HUNDIDO }

@Composable
fun HundirFlotaScreen(navController: NavController) {

    val tablero = remember { List(25) { EstadoCelda.SIN_DISPARAR }.toMutableStateList() }
    var posicionesBarcos by remember { mutableStateOf(generarBarcosAleatorios()) }
    var disparos by remember { mutableStateOf(0) }
    var barcosHundidos by remember { mutableStateOf(0) }
    var impactos by remember { mutableStateOf(0) }
    var mensaje by remember { mutableStateOf("Pulsa en una casilla para disparar.") }

    Column(
        modifier = Modifier
            .systemBarsPadding()
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Hundir la Flota", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.secondary, textAlign = TextAlign.Center)

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth().align(Alignment.CenterHorizontally)
        ) {
            Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Disparos: $disparos | Hundidos: $barcosHundidos / 3", style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)

                val porcentajeAcierto = if (disparos > 0) (impactos * 100) / disparos else 0
                Text("Precisión: $porcentajeAcierto%", color = if (porcentajeAcierto >= 50) Color.Green else Color.LightGray, textAlign = TextAlign.Center)

                Spacer(modifier = Modifier.height(8.dp))
                Text(mensaje, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(5),
            modifier = Modifier.fillMaxWidth().aspectRatio(1f)
        ) {
            items(25) { index ->

                val colorBoton = when (tablero[index]) {
                    EstadoCelda.SIN_DISPARAR -> MaterialTheme.colorScheme.surfaceVariant
                    EstadoCelda.AGUA -> Color(0xFF03A9F4)
                    EstadoCelda.BARCO_HUNDIDO -> MaterialTheme.colorScheme.secondary
                }

                Button(
                    onClick = {
                        // 1. Evitar que siga jugando si ya ganó
                        if (barcosHundidos == 3) return@Button

                        // 2. Comprobar que no pulse repetido
                        if (tablero[index] == EstadoCelda.SIN_DISPARAR) {
                            disparos++
                            // 3. Evaluar si acertó usando "=" (asignación real)
                            if (posicionesBarcos.contains(index)) {
                                tablero[index] = EstadoCelda.BARCO_HUNDIDO
                                impactos++
                                barcosHundidos++

                                if (barcosHundidos == 3) {
                                    val aciertoFinal = (impactos * 100) / disparos
                                    val evaluacion = when {
                                        aciertoFinal >= 50 -> "Excelente puntería"
                                        aciertoFinal >= 20 -> "Aceptable"
                                        else -> "Necesitas mejorar"
                                    }
                                    mensaje = "¡Partida terminada! $evaluacion"
                                } else {
                                    mensaje = "¡Tocado y hundido!"
                                }
                            } else {
                                tablero[index] = EstadoCelda.AGUA
                                mensaje = "Agua... Intenta en otro lado"
                            }
                        } else {
                            mensaje = "¡Ya has disparado en esta casilla!"
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colorBoton),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.padding(2.dp).aspectRatio(1f)
                ) {
                    val textoCelda = when (tablero[index]) {
                        EstadoCelda.BARCO_HUNDIDO -> "X"
                        EstadoCelda.AGUA -> "O"
                        else -> ""
                    }
                    Text(textoCelda, style = MaterialTheme.typography.titleLarge, color = Color.White)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                tablero.fill(EstadoCelda.SIN_DISPARAR) // Rellena la lista entera con el estado por defecto
                posicionesBarcos = generarBarcosAleatorios()
                disparos = 0
                barcosHundidos = 0
                impactos = 0
                mensaje = "Pulsa en una casilla para disparar."
            },
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) { Text("Nueva Partida") }

        Spacer(modifier = Modifier.height(8.dp))

        TextButton(onClick = { navController.navigate("menu") }) { Text("Volver al menú") }
    }
}

fun generarBarcosAleatorios(): Set<Int> {
    val barcos = mutableSetOf<Int>()
    while (barcos.size < 3) { barcos.add(Random.nextInt(25)) }
    return barcos
}