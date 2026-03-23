package com.example.juegos_uamc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.juegos_uamc.ui.theme.Juegos_UAMCTheme


val ColorFondo        = Color(0xFF0D1B2A)
val ColorTopBar       = Color(0xFF1B2A3B)
val ColorTexto        = Color(0xFFE0F0FF)
val ColorMina         = Color(0xFFE63946)
val ColorGanador      = Color(0xFF2DC653)
val ColorCeldaOculta  = Color(0xFF2E4057)
val ColorCeldaAbierta = Color(0xFF1A2F44)


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Juegos_UAMCTheme {
                val navController = rememberNavController()
                Scaffold(
                    modifier       = Modifier.fillMaxSize(),
                    containerColor = ColorFondo
                ) { innerPadding ->
                    NavHost(
                        navController    = navController,
                        startDestination = Screen.Home.route,
                        modifier         = Modifier.padding(innerPadding)
                    ) {
                        composable(Screen.Home.route) {
                            Home(modifier = Modifier.fillMaxSize(), navController = navController)
                        }
                        composable(Screen.Buscaminas.route) {
                            BuscaminasScreen(modifier = Modifier.fillMaxSize(), navController = navController)
                        }
                        composable(Screen.EncuentraTopo.route) {
                            EncuentraTopo(modifier = Modifier.fillMaxSize(), navController = navController)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Home(modifier: Modifier = Modifier, navController: NavController) {
    Box(
        modifier = modifier.background(
            Brush.verticalGradient(listOf(Color(0xFF0D1B2A), Color(0xFF1B2F44)))
        )
    ) {
        Column(
            modifier            = Modifier.fillMaxSize().padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(8.dp))
            Text(
                text          = "JUEGOS UAMC",
                fontSize      = 28.sp,
                fontWeight    = FontWeight.Black,
                color         = ColorTexto,
                letterSpacing = 4.sp,
                textAlign     = TextAlign.Center
            )
            Text(
                text      = "Elige tu juego",
                fontSize  = 14.sp,
                color     = ColorTexto.copy(alpha = 0.5f),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(48.dp))

            GameCard(
                title       = "Buscaminas",
                description = "Destapa 10 celdas seguidas\nsin pisar una mina",
                accentColor = ColorMina,
                onClick     = { navController.navigate(Screen.Buscaminas.route) }
            )
            Spacer(Modifier.height(20.dp))
            GameCard(
                title       = "Encuentra el Topo",
                description = "Atrapa al topo antes\nde que escape — ¡30 seg!",
                accentColor = Color(0xFFFFB703),
                onClick     = { navController.navigate(Screen.EncuentraTopo.route) }
            )
        }
    }
}

@Composable
fun GameCard( title: String, description: String,
    accentColor: Color, onClick: () -> Unit
) {
    Card(
        onClick   = onClick,
        shape     = RoundedCornerShape(20.dp),
        colors    = CardDefaults.cardColors(containerColor = ColorTopBar),
        modifier  = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Row(
            modifier              = Modifier.padding(20.dp),
            verticalAlignment     = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Column(Modifier.weight(1f)) {
                Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ColorTexto)
                Text(description, fontSize = 12.sp, color = ColorTexto.copy(0.55f), lineHeight = 16.sp)
            }
            Text("›", fontSize = 28.sp, color = accentColor, fontWeight = FontWeight.Bold)
        }
        Box(
            modifier = Modifier.fillMaxWidth().height(3.dp).background(
                Brush.horizontalGradient(listOf(accentColor, accentColor.copy(alpha = 0f)))
            )
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0D1B2A)
@Composable
fun HomePreview() {
    Juegos_UAMCTheme {
        Home(modifier = Modifier.fillMaxSize(), navController = rememberNavController())
    }
}