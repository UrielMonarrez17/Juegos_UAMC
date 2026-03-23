package com.example.juegos_uamc

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

private const val DURACION_JUEGO_MS  = 30_000L
private const val TIEMPO_VISIBLE_MS  = 900L
private const val TOPO_SIZE_DP       = 64

private val ColorTopoFondo   = Color(0xFF8B5E3C)
private val ColorTopoAccento = Color(0xFFFFB703)
private val ColorFondoTopo   = Color(0xFF0A1F10)

enum class FaseJuego { LISTO, JUGANDO, TERMINADO }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EncuentraTopo(modifier: Modifier = Modifier, navController: NavController) {
    var fase          by remember { mutableStateOf(FaseJuego.LISTO) }
    var puntos        by remember { mutableIntStateOf(0) }
    var tiempoRestMs  by remember { mutableLongStateOf(DURACION_JUEGO_MS) }

    var topoX         by remember { mutableFloatStateOf(0.5f) }
    var topoY         by remember { mutableFloatStateOf(0.5f) }
    var topoVisible   by remember { mutableStateOf(false) }

    var areaW         by remember { mutableIntStateOf(1) }
    var areaH         by remember { mutableIntStateOf(1) }

    val scope = rememberCoroutineScope()

    fun iniciar() {
        puntos       = 0
        tiempoRestMs = DURACION_JUEGO_MS
        fase         = FaseJuego.JUGANDO

        scope.launch {
            while (fase == FaseJuego.JUGANDO && tiempoRestMs > 0) {
                topoX      = Random.nextFloat().coerceIn(0.05f, 0.85f)
                topoY      = Random.nextFloat().coerceIn(0.05f, 0.85f)
                topoVisible = true
                delay(TIEMPO_VISIBLE_MS)
                topoVisible = false
                delay(150L)
            }
        }

        scope.launch {
            while (tiempoRestMs > 0 && fase == FaseJuego.JUGANDO) {
                delay(100L)
                tiempoRestMs -= 100L
            }
            fase = FaseJuego.TERMINADO
        }
    }

    if (fase == FaseJuego.TERMINADO) {
        DialogoResultadoTopo(
            puntos      = puntos,
            onReiniciar = { iniciar() },
            onVolver    = { navController.popBackStack() }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title  = { Text(" Encuentra el Topo", fontWeight = FontWeight.Bold, color = ColorTexto, fontSize = 18.sp) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ColorTopBar),
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Text("←", fontSize = 22.sp, color = ColorTexto)
                    }
                },
                actions = {
                    if (fase == FaseJuego.JUGANDO) {
                        Text(
                            " ${tiempoRestMs / 1000}s",
                            color = if (tiempoRestMs < 5000L) ColorMina else ColorTexto,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                    }
                }
            )
        },
        containerColor = ColorFondoTopo,
        modifier        = modifier
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        listOf(Color(0xFF0D2E18), Color(0xFF050F08))
                    )
                )
        ) {
            when (fase) {
                FaseJuego.LISTO -> PantallaListo(onIniciar = { iniciar() })

                FaseJuego.JUGANDO -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .onSizeChanged { size ->
                                areaW = size.width
                                areaH = size.height
                            }
                    ) {
                        Card(
                            shape   = RoundedCornerShape(12.dp),
                            colors  = CardDefaults.cardColors(containerColor = ColorTopBar.copy(alpha = 0.85f)),
                            modifier = Modifier.align(Alignment.TopCenter).padding(top = 12.dp)
                        ) {
                            Text(
                                " $puntos atrape${if (puntos != 1) "s" else ""}",
                                color      = ColorTopoAccento,
                                fontWeight = FontWeight.Black,
                                fontSize   = 18.sp,
                                modifier   = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                            )
                        }

                        if (topoVisible) {
                            TopoBoton(
                                fracX    = topoX,
                                fracY    = topoY,
                                areaW    = areaW,
                                areaH    = areaH,
                                onClick  = { puntos++ }
                            )
                        }

                        BarraTiempo(
                            progreso = tiempoRestMs.toFloat() / DURACION_JUEGO_MS,
                            modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp)
                        )
                    }
                }

                FaseJuego.TERMINADO -> Box(Modifier.fillMaxSize())
            }
        }
    }
}

@Composable
fun PantallaListo(onIniciar: () -> Unit) {
    Column(
        modifier            = Modifier.fillMaxSize().padding(40.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("T", fontSize = 80.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        Text(
            "Encuentra el Topo",
            fontSize = 24.sp, fontWeight = FontWeight.Black,
            color = ColorTexto, textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(12.dp))
        Card(
            shape   = RoundedCornerShape(16.dp),
            colors  = CardDefaults.cardColors(containerColor = ColorTopBar),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ReglaItem( "Tienes 30 segundos")
                ReglaItem( "El topo aparece y desaparece rápido")
                ReglaItem( "Haz clic en él antes de que escape")
                ReglaItem( "¡El mayor número de atrapes gana!")
            }
        }
        Spacer(Modifier.height(32.dp))
        Button(
            onClick  = onIniciar,
            shape    = RoundedCornerShape(16.dp),
            colors   = ButtonDefaults.buttonColors(containerColor = ColorTopoAccento),
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text("¡Empezar!", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color(0xFF1A0A00))
        }
    }
}

@Composable
private fun ReglaItem( texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {

        Text(texto, color = ColorTexto.copy(0.85f), fontSize = 14.sp)
    }
}

@Composable
fun TopoBoton(fracX: Float, fracY: Float, areaW: Int, areaH: Int, onClick: () -> Unit) {

    val scale by animateFloatAsState(
        targetValue   = 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessHigh),
        label         = "topoScale"
    )

    val density = androidx.compose.ui.platform.LocalDensity.current
    val offsetX = with(density) { (fracX * areaW).toDp() }
    val offsetY = with(density) { (fracY * areaH).toDp() }

    Box(
        modifier = Modifier
            .offset(x = offsetX, y = offsetY)
            .size(TOPO_SIZE_DP.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    listOf(Color(0xFFD4A55A), ColorTopoFondo)
                )
            )
            .pointerInput(Unit) {
                detectTapGestures { onClick() }
            },
        contentAlignment = Alignment.Center
    ) {
        Text("T", fontSize = 34.sp, textAlign = TextAlign.Center)
    }
}

@Composable
fun BarraTiempo(progreso: Float, modifier: Modifier = Modifier) {
    val color = when {
        progreso > 0.5f -> ColorGanador
        progreso > 0.25f -> ColorTopoAccento
        else             -> ColorMina
    }
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Tiempo restante", color = ColorTexto.copy(0.5f), fontSize = 11.sp)
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress      = { progreso },
            modifier      = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
            color         = color,
            trackColor    = ColorTopBar
        )
    }
}

@Composable
fun DialogoResultadoTopo(puntos: Int, onReiniciar: () -> Unit, onVolver: () -> Unit) {
    val (titulo, subtitulo) = when {
        puntos >= 15 -> Triple( "","¡EXPERTO TOPO!", "Eres demasiado rápido para este topo")
        puntos >= 8  -> Triple("","¡Buen trabajo!", "Estás mejorando tu puntería")
        puntos >= 3  -> Triple( "","¡Casi!", "El topo es más rápido de lo que parece")
        else         -> Triple( "","¡El topo escapó!", "Necesitas más práctica")
    }

    Dialog(onDismissRequest = {}) {
        Card(
            shape    = RoundedCornerShape(20.dp),
            colors   = CardDefaults.cardColors(containerColor = Color(0xFF0D2E18)),
            modifier = Modifier.padding(16.dp)
        ) {
            Column(
                Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(titulo, fontSize = 24.sp, fontWeight = FontWeight.Black, color = ColorTopoAccento)
                Text(subtitulo, color = ColorTexto.copy(0.8f), fontSize = 14.sp, textAlign = TextAlign.Center)

                Box(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                        .background(ColorTopBar),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        Modifier.padding(vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("$puntos", fontSize = 52.sp, fontWeight = FontWeight.Black, color = ColorTopoAccento)
                        Text("atrapes en 30 segundos", color = ColorTexto.copy(0.5f), fontSize = 12.sp)
                    }
                }

                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = onReiniciar,
                    colors  = ButtonDefaults.buttonColors(containerColor = ColorTopoAccento),
                    shape   = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Jugar de nuevo", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1A0A00)) }
                OutlinedButton(
                    onClick = onVolver,
                    shape   = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Volver al menú", color = ColorTexto) }
            }
        }
    }
}