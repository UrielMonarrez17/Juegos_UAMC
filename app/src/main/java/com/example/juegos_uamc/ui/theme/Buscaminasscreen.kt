package com.example.juegos_uamc

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController

private const val COLS       = 7
private const val ROWS       = 11
private const val TOTAL      = COLS * ROWS
private const val MINE_COUNT = 12
private const val WIN_STREAK = 10

private val coloresNumero = listOf(
    Color.Transparent, Color(0xFF48CAE4), Color(0xFF52B788),
    Color(0xFFFFB703), Color(0xFFE76F51), Color(0xFFE63946),
    Color(0xFFAD2831), Color(0xFF6A0572), Color(0xFF212529)
)

data class Celda(
    val esMina: Boolean     = false,
    val destapada: Boolean  = false,
    val minasContiguas: Int = 0
)

data class EstadoJuego(
    val celdas: List<Celda>,
    val rachaActual: Int        = 0,
    val juegoTerminado: Boolean = false,
    val gano: Boolean           = false,
    val celdaExplotada: Int     = -1
)

fun inicializarTablero(): EstadoJuego {
    val posicionesMinas = (0 until TOTAL).shuffled().take(MINE_COUNT).toSet()
    val celdas = (0 until TOTAL).map { idx ->
        Celda(esMina = idx in posicionesMinas, minasContiguas = contarMinasContiguas(idx, posicionesMinas))
    }
    return EstadoJuego(celdas = celdas)
}

fun contarMinasContiguas(idx: Int, minas: Set<Int>): Int {
    val fila = idx / COLS; val col = idx % COLS; var count = 0
    for (df in -1..1) for (dc in -1..1) {
        if (df == 0 && dc == 0) continue
        val nf = fila + df; val nc = col + dc
        if (nf in 0 until ROWS && nc in 0 until COLS && (nf * COLS + nc) in minas) count++
    }
    return count
}

fun procesarClick(estado: EstadoJuego, idx: Int): EstadoJuego {
    if (estado.juegoTerminado) return estado
    val celda = estado.celdas[idx]
    if (celda.destapada) return estado
    val nuevas = estado.celdas.toMutableList()
    nuevas[idx] = celda.copy(destapada = true)
    return if (celda.esMina) {
        val todas = nuevas.map { if (it.esMina) it.copy(destapada = true) else it }
        estado.copy(celdas = todas, rachaActual = 0, juegoTerminado = true, gano = false, celdaExplotada = idx)
    } else {
        val racha = estado.rachaActual + 1
        estado.copy(celdas = nuevas, rachaActual = racha, juegoTerminado = racha >= WIN_STREAK, gano = racha >= WIN_STREAK)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuscaminasScreen(modifier: Modifier = Modifier, navController: NavController) {
    var estado by remember { mutableStateOf(inicializarTablero()) }

    if (estado.juegoTerminado) {
        DialogoFin(
            gano      = estado.gano,
            racha     = estado.rachaActual,
            onReiniciar = { estado = inicializarTablero() },
            onVolver    = { navController.popBackStack() }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title  = { Text(" Buscaminas", fontWeight = FontWeight.Bold, color = ColorTexto, fontSize = 20.sp) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ColorTopBar),
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) { Text("←", fontSize = 22.sp, color = ColorTexto) }
                },
                actions = {
                    RachaIndicador(racha = estado.rachaActual)
                    Spacer(Modifier.width(4.dp))
                    IconButton(onClick = { estado = inicializarTablero() }) { Text("Repetir", fontSize = 10.sp) }
                }
            )
        },
        containerColor = ColorFondo,
        modifier        = modifier
    ) { padding ->
        Column(
            Modifier.padding(padding).padding(8.dp).fillMaxSize()
        ) {
            for (fila in 0 until ROWS) {
                Row(Modifier.fillMaxWidth().weight(1f)) {
                    for (col in 0 until COLS) {
                        val idx = fila * COLS + col
                        CeldaBoton(
                            celda       = estado.celdas[idx],
                            esExplotada = idx == estado.celdaExplotada,
                            modifier    = Modifier.weight(1f).fillMaxHeight().padding(1.5.dp),
                            onClick     = { estado = procesarClick(estado, idx) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RachaIndicador(racha: Int) {
    val progreso = (racha.toFloat() / WIN_STREAK).coerceIn(0f, 1f)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("$racha/$WIN_STREAK", color = if (racha > 0) ColorGanador else ColorTexto, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        LinearProgressIndicator(
            progress      = { progreso },
            modifier      = Modifier.width(80.dp).height(4.dp).clip(RoundedCornerShape(2.dp)),
            color         = ColorGanador,
            trackColor    = ColorCeldaOculta
        )
    }
}

@Composable
fun CeldaBoton(celda: Celda, esExplotada: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val colorFondo by animateColorAsState(
        targetValue = when {
            !celda.destapada -> ColorCeldaOculta
            celda.esMina     -> if (esExplotada) Color(0xFFFF0000) else ColorMina.copy(alpha = 0.7f)
            else             -> ColorCeldaAbierta
        },
        animationSpec = tween(200), label = "color"
    )
    val escala by animateFloatAsState(
        targetValue = if (esExplotada) 1.12f else 1f,
        animationSpec = tween(150), label = "escala"
    )
    Button(
        onClick        = onClick,
        modifier       = modifier.scale(escala),
        shape          = RectangleShape,
        colors         = ButtonDefaults.buttonColors(containerColor = colorFondo),
        contentPadding = PaddingValues(0.dp),
        elevation      = ButtonDefaults.buttonElevation(if (celda.destapada) 0.dp else 4.dp)
    ) {
        when {
            !celda.destapada         -> Box(Modifier.fillMaxSize().background(Brush.verticalGradient(
                listOf(ColorCeldaOculta.copy(0.9f), ColorCeldaOculta.copy(0.6f)))))
            celda.esMina             -> Text("X", fontSize = 14.sp)
            celda.minasContiguas > 0 -> Text(
                celda.minasContiguas.toString(), fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold, color = coloresNumero[celda.minasContiguas]
            )
            else -> {}
        }
    }
}

@Composable
fun DialogoFin(gano: Boolean, racha: Int, onReiniciar: () -> Unit, onVolver: () -> Unit) {
    Dialog(onDismissRequest = {}) {
        Card(
            shape  = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (gano) Color(0xFF0A3622) else Color(0xFF3A0A0A)
            ),
            modifier = Modifier.padding(16.dp)
        ) {
            Column(
                Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    if (gano) "¡GANASTE!" else "¡BOOM!",
                    fontSize = 26.sp, fontWeight = FontWeight.Black,
                    color = if (gano) ColorGanador else ColorMina
                )
                Text(
                    if (gano) "Destapaste $racha celdas seguidas. ¡Eres el mejor zapador!"
                    else      "Pisaste una mina tras $racha destapes. ¡Inténtalo de nuevo!",
                    color = ColorTexto.copy(0.85f), fontSize = 14.sp, textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = onReiniciar,
                    colors  = ButtonDefaults.buttonColors(containerColor = if (gano) ColorGanador else ColorMina),
                    shape   = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
                ) { Text("Jugar de nuevo", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White) }
                OutlinedButton(
                    onClick = onVolver,
                    shape   = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()
                ) { Text("Volver al menú", color = ColorTexto) }
            }
        }
    }
}