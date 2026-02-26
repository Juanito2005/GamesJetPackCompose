package com.example.entregable4games.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.random.Random

@Composable
fun PongSimplificadoScreen(navController: NavController) {

    var screenWidth by remember { mutableStateOf(1000f) }
    var screenHeight by remember { mutableStateOf(1000f) }

    var bolaX by remember { mutableStateOf(500f) }
    var bolaY by remember { mutableStateOf(500f) }
    var velocidadX by remember { mutableStateOf(15f) }
    var velocidadY by remember { mutableStateOf(15f) }

    var palaIzqY by remember { mutableStateOf(400f) }
    var palaDerY by remember { mutableStateOf(400f) }

    var puntosIzq by remember { mutableStateOf(0) }
    var puntosDer by remember { mutableStateOf(0) }

    var rallyActual by remember { mutableStateOf(0) }
    var maxRally by remember { mutableStateOf(0) }

    val altoPala = 250f
    val anchoPala = 35f
    val radioBola = 25f

    var velocidadCPU = 10f

    // Motor del Juego, un ciclo infinito que se dibuja a si mismo todo el tiempo
    LaunchedEffect(Unit) {
        var velocidadCPU = 8.5f

        while (true) {
            bolaX += velocidadX
            bolaY += velocidadY

            if (bolaY - radioBola <= 0f || bolaY + radioBola >= screenHeight) {
                velocidadY = -velocidadY
            }

            val centroPalaCPU = palaDerY + (altoPala / 2)
            val distancia = bolaY - centroPalaCPU

            if (abs(distancia) > velocidadCPU) {
                if (distancia > 0) {
                    palaDerY += velocidadCPU
                } else {
                    palaDerY -= velocidadCPU
                }
            }

            palaDerY = palaDerY.coerceIn(0f, screenHeight - altoPala)

            val tocaPalaIzqX = bolaX - radioBola <= 50f + anchoPala
            val tocaPalaIzqY = bolaY in palaIzqY..(palaIzqY + altoPala)

            if (tocaPalaIzqX && tocaPalaIzqY && velocidadX < 0) {
                velocidadX = -velocidadX * 1.05f
                velocidadY *= 1.05f

                rallyActual++
                if (rallyActual > maxRally) maxRally = rallyActual
            }

            // 5. Choque con Pala Derecha (CPU)
            val tocaPalaDerX = bolaX + radioBola >= screenWidth - 50f - anchoPala
            val tocaPalaDerY = bolaY in palaDerY..(palaDerY + altoPala)

            if (tocaPalaDerX && tocaPalaDerY && velocidadX > 0) {
                velocidadX = -velocidadX * 1.05f
                velocidadY *= 1.05f

                rallyActual++
                if (rallyActual > maxRally) maxRally = rallyActual
            }

            // Se resetean y generan nuevos valores aleatorios al hacer punto
            if (bolaX < 0f) {
                puntosDer++
                bolaX = screenWidth / 2f
                bolaY = screenHeight / 2f
                rallyActual = 0
                // Metodos para que la salida y velocidad de la bola sea aletaoria
                velocidadX = salidaBolaX()
                velocidadY = salidaBolaY()
                // Metodo para que la dificultad de la CPU cambie en cada punto
                velocidadCPU = nivelCpu()
            } else if (bolaX > screenWidth) {
                puntosIzq++
                bolaX = screenWidth / 2f
                bolaY = screenHeight / 2f
                rallyActual = 0
                // Metodos para que la salida y velocidad de la bola sea aletaoria
                velocidadX = salidaBolaX()
                velocidadY = salidaBolaY()
                // Lo mismo que lo de arriba
                velocidadCPU = nivelCpu()
            }

            delay(16L) // mas o menos 60FPS, creo
        }
    }

    Column(modifier = Modifier.fillMaxSize().systemBarsPadding()) {

        // Aqui van las netricas
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("TÚ: $puntosIzq", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                Text("Max Rally: $maxRally", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                TextButton(onClick = { navController.navigate("menu") }) { Text("Volver al Menú") }
                Text("Velocidad: ${abs(velocidadX.toInt())}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("CPU: $puntosDer", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                Text("Rally actual: $rallyActual", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
            }
        }
        val colorPala = MaterialTheme.colorScheme.primary
        val colorBola = MaterialTheme.colorScheme.secondary
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF121212))
                .onSizeChanged { size ->
                    screenWidth = size.width.toFloat()
                    screenHeight = size.height.toFloat()
                }
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        palaIzqY = (palaIzqY + dragAmount.y).coerceIn(0f, screenHeight - altoPala)
                    }
                }
        ) {
            // Esto es para la linea central
            drawLine(
                color = Color.DarkGray,
                start = Offset(screenWidth / 2f, 0f),
                end = Offset(screenWidth / 2f, screenHeight),
                strokeWidth = 4f
            )

            // Esto pa dibujar la pelota
            drawCircle(
                color = colorBola,
                radius = radioBola,
                center = Offset(bolaX, bolaY)
            )

            // Dibujar Pala del jugador (roja)
            drawRect(
                color = colorPala,
                topLeft = Offset(50f, palaIzqY),
                size = Size(anchoPala, altoPala)
            )

            // Dibujar Pala Derecha (CPU)
            drawRect(
                color = Color.Gray,
                topLeft = Offset(screenWidth - 50f - anchoPala, palaDerY),
                size = Size(anchoPala, altoPala)
            )
        }
    }
}

fun nivelCpu(): Float {
    val nivelCPU = Random.nextInt(1, 4)
    return when (nivelCPU) {
        1 -> 14f  // Normal
        2 -> 20f // Difícil
        else -> 117f // facil
    }
}


fun salidaBolaX(): Float {
    val posicionX = Random.nextInt(1, 4)
    return when (posicionX) {
        1 -> -12f
        2 -> -16f
        else -> -10f
    }
}

fun salidaBolaY(): Float {
    val posicionY = Random.nextInt(1, 4)
    // Random.nextBoolean() decide si la bola sale hacia arriba (-1) o hacia abajo (1)
    val direccion = if (Random.nextBoolean()) 1f else -1f

    return when (posicionY) {
        1 -> 10f * direccion // Angulo cerrado en teoria
        2 -> 15f * direccion // Ángulo perfecto 45º
        else -> 18f * direccion // Ángulo muy abierto
    }
}
