package cl.duoc.veterinaria.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.veterinaria.datos.Registro
import cl.duoc.veterinaria.registro.EstadoRegistro
import cl.duoc.veterinaria.ui.formularios.Formulario
import cl.duoc.veterinaria.ui.formularios.FormularioRegistro
import cl.duoc.veterinaria.ui.pantallas.Inicio
import cl.duoc.veterinaria.ui.pantallas.clinica
import cl.duoc.veterinaria.ui.pantallas.ventas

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

private enum class Seccion(val titulo: String) {
    INICIO("Inicio"), CLINICA("Clínica"), VENTAS("Ventas")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun VeterinariaApp(
    estado: EstadoRegistro,
    guardar: ((Registro) -> Registro) -> Unit,
    recargar: () -> Unit,
    borrarError: () -> Unit
) {
    var seccion by rememberSaveable { mutableStateOf(Seccion.INICIO) }
    var formulario by rememberSaveable { mutableStateOf<Formulario?>(null) }

    MaterialTheme(colorScheme = colores) {
        Scaffold(topBar = {
            Column {
                TopAppBar(
                    title = { Text("Veterinaria", fontWeight = FontWeight.Bold) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
                PrimaryTabRow(selectedTabIndex = seccion.ordinal) {
                    Seccion.entries.forEach { tab ->
                        Tab(
                            selected = seccion == tab,
                            onClick = { seccion = tab },
                            text = { Text(tab.titulo) }
                        )
                    }
                }
            }
        }) { espacio ->
            val registro = estado.registro
            if (registro == null) {
                Box(Modifier.fillMaxSize().padding(espacio), contentAlignment = Alignment.Center) {
                    if (estado.ocupado) {
                        CircularProgressIndicator()
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(estado.error.orEmpty())
                            TextButton(onClick = recargar) { Text("Reintentar") }
                        }
                    }
                }
            } else {
                key(seccion) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(espacio).padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(vertical = 20.dp)
                    ) {
                        when (seccion) {
                            Seccion.INICIO -> item {
                                Inicio(registro, irAClinica = { seccion = Seccion.CLINICA }, irAVentas = { seccion = Seccion.VENTAS })
                            }
                            Seccion.CLINICA -> clinica(registro) { formulario = it }
                            Seccion.VENTAS -> ventas(registro) { formulario = it }
                        }
                    }
                }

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
