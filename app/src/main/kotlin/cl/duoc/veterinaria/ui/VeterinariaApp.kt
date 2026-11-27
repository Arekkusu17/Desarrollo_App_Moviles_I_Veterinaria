package cl.duoc.veterinaria.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.veterinaria.R
import cl.duoc.veterinaria.datos.Registro
import cl.duoc.veterinaria.registro.EstadoRegistro
import cl.duoc.veterinaria.ui.formularios.Formulario
import cl.duoc.veterinaria.ui.formularios.FormularioRegistro
import cl.duoc.veterinaria.ui.pantallas.Inicio
import cl.duoc.veterinaria.ui.pantallas.clientes
import cl.duoc.veterinaria.ui.pantallas.clinica
import cl.duoc.veterinaria.ui.pantallas.pedidos
import cl.duoc.veterinaria.ui.pantallas.productos
import cl.duoc.veterinaria.ui.pantallas.ventas
import kotlinx.coroutines.flow.first

private val colores = lightColorScheme(
    primary = Color(0xFF205A47),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCEEE4),
    onPrimaryContainer = Color(0xFF123D2F),
    background = Color(0xFFF6F7F2),
    onBackground = Color(0xFF172923),
    surface = Color(0xFFFCFCF7),
    onSurface = Color(0xFF172923),
    surfaceVariant = Color(0xFFEAF0E8),
    onSurfaceVariant = Color(0xFF465B52)
)

private enum class Destino(val titulo: String) {
    INICIO("Inicio"),
    CLINICA("Clínica"),
    VENTAS("Ventas"),
    CLIENTES("Clientes"),
    PRODUCTOS("Productos"),
    PEDIDOS("Pedidos");

    val pestana: Destino
        get() = when (this) {
            CLIENTES -> CLINICA
            PRODUCTOS, PEDIDOS -> VENTAS
            else -> this
        }
}

private val pestanas = listOf(Destino.INICIO, Destino.CLINICA, Destino.VENTAS)
private val accesos = listOf(
    Destino.CLIENTES to R.drawable.ic_clientes,
    Destino.PRODUCTOS to R.drawable.ic_productos,
    Destino.PEDIDOS to R.drawable.ic_pedidos
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun VeterinariaApp(
    estado: EstadoRegistro,
    guardar: ((Registro) -> Registro) -> Unit,
    recargar: () -> Unit,
    borrarError: () -> Unit
) {
    var destino by rememberSaveable { mutableStateOf(Destino.INICIO) }
    var formulario by rememberSaveable { mutableStateOf<Formulario?>(null) }
    val registro = estado.registro

    BackHandler(enabled = destino != Destino.INICIO && formulario == null) {
        destino = Destino.INICIO
    }

    MaterialTheme(colorScheme = colores) {
        Scaffold(topBar = {
            Column {
                TopAppBar(
                    title = { Text("Veterinaria", fontWeight = FontWeight.Bold) },
                    actions = {
                        MenuPrincipal(
                            disponible = registro != null && !estado.ocupado,
                            navegar = { destino = it },
                            recargar = recargar
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary,
                        actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
                PrimaryTabRow(selectedTabIndex = pestanas.indexOf(destino.pestana)) {
                    pestanas.forEach { tab ->
                        Tab(
                            selected = destino.pestana == tab,
                            onClick = { destino = tab },
                            text = { Text(tab.titulo) }
                        )
                    }
                }
            }
        }) { espacio ->
            Box(Modifier.fillMaxSize().padding(espacio), contentAlignment = Alignment.Center) {
                if (registro == null) {
                    Column(
                        modifier = Modifier.padding(24.dp).semantics { liveRegion = LiveRegionMode.Polite },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (estado.ocupado) {
                            CircularProgressIndicator()
                            Text("Cargando datos de la veterinaria…")
                        } else {
                            Text(estado.error.orEmpty())
                            TextButton(onClick = recargar) { Text("Reintentar") }
                        }
                    }
                } else {
                    ContenidoAnimado(
                        destino = destino,
                        registro = registro,
                        navegar = { destino = it },
                        abrir = { formulario = it }
                    )
                }
            }

            if (registro != null) {
                formulario?.let { activo ->
                    FormularioRegistro(
                        formulario = activo,
                        registro = registro,
                        ocupado = estado.ocupado,
                        error = estado.error,
                        cerrar = {
                            borrarError()
                            formulario = null
                        },
                        guardar = guardar
                    )
                }
            }
        }
    }
}

@Composable
private fun MenuPrincipal(
    disponible: Boolean,
    navegar: (Destino) -> Unit,
    recargar: () -> Unit
) {
    var abierto by remember { mutableStateOf(false) }

    Box {
        IconButton(onClick = { abierto = true }, enabled = disponible) {
            Icon(painterResource(R.drawable.ic_menu), contentDescription = "Abrir menú")
        }
        DropdownMenu(expanded = abierto && disponible, onDismissRequest = { abierto = false }) {
            accesos.forEach { (destino, icono) ->
                DropdownMenuItem(
                    text = { Text(destino.titulo) },
                    leadingIcon = {
                        Icon(painterResource(icono), contentDescription = null)
                    },
                    onClick = {
                        abierto = false
                        navegar(destino)
                    }
                )
            }
            HorizontalDivider()
            DropdownMenuItem(
                text = { Text("Actualizar datos") },
                leadingIcon = {
                    Icon(painterResource(R.drawable.ic_actualizar), contentDescription = null)
                },
                onClick = {
                    abierto = false
                    recargar()
                }
            )
        }
    }
}

@Composable
private fun ContenidoAnimado(
    destino: Destino,
    registro: Registro,
    navegar: (Destino) -> Unit,
    abrir: (Formulario) -> Unit
) {
    var mostrado by remember { mutableStateOf(destino) }
    val visible = remember { MutableTransitionState(false) }

    LaunchedEffect(destino) {
        if (mostrado != destino) {
            visible.targetState = false
            snapshotFlow { visible.isIdle && !visible.currentState }.first { it }
            mostrado = destino
        }
        visible.targetState = true
    }

    val abrirFormulario: (Formulario) -> Unit = {
        if (mostrado == destino) abrir(it)
    }

    AnimatedVisibility(
        visibleState = visible,
        modifier = Modifier.fillMaxSize(),
        enter = fadeIn(tween(durationMillis = 220)),
        exit = fadeOut(tween(durationMillis = 160))
    ) {
        key(mostrado) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 20.dp)
            ) {
                when (mostrado) {
                    Destino.INICIO -> item {
                        Inicio(
                            registro,
                            irAClinica = { if (mostrado == destino) navegar(Destino.CLINICA) },
                            irAVentas = { if (mostrado == destino) navegar(Destino.VENTAS) }
                        )
                    }
                    Destino.CLINICA -> clinica(registro, abrirFormulario)
                    Destino.VENTAS -> ventas(registro, abrirFormulario)
                    Destino.CLIENTES -> clientes(registro, abrir = abrirFormulario)
                    Destino.PRODUCTOS -> productos(registro, abrirFormulario)
                    Destino.PEDIDOS -> pedidos(registro, abrirFormulario)
                }
            }
        }
    }
}
