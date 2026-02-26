package com.example.entregable4games

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.entregable4games.ui.screens.AdivinaNumeroApp
import com.example.entregable4games.ui.screens.HundirFlotaScreen
import com.example.entregable4games.ui.screens.MainScreen
import com.example.entregable4games.ui.screens.PongSimplificadoScreen
import com.example.entregable4games.ui.theme.Entregable4GamesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Entregable4GamesTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "menu") {
        composable("menu") { MainScreen(navController) }
        composable("adivina") { AdivinaNumeroApp(navController) }
        composable("flota") { HundirFlotaScreen(navController) }
        composable("pong") { PongSimplificadoScreen(navController) }
    }
}

@Preview(showBackground = true)
@Composable
fun AppNavigationPreview() {
    Entregable4GamesTheme {
        AppNavigation()
    }
}