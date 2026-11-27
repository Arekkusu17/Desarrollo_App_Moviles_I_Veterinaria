package cl.duoc.veterinaria.ui.formularios

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import cl.duoc.veterinaria.datos.Registro

internal enum class Formulario(val titulo: String) {
    DUENO("Registrar dueño"),
    MASCOTA("Registrar mascota"),
    CONSULTA("Registrar consulta"),
    PRODUCTO("Registrar producto"),
    PEDIDO("Registrar pedido");

    fun cantidad(registro: Registro): Int = when (this) {
        DUENO -> registro.clientes.size
        MASCOTA -> registro.mascotas.size
        CONSULTA -> registro.consultas.size
        PRODUCTO -> registro.productos.size
        PEDIDO -> registro.pedidos.size
    }
}

@Composable
internal fun FormularioRegistro(
    formulario: Formulario,
    registro: Registro,
    ocupado: Boolean,
    error: String?,
    cerrar: () -> Unit,
    guardar: ((Registro) -> Registro) -> Unit
) {
    var nombre by rememberSaveable(formulario) { mutableStateOf("") }
    var detalle by rememberSaveable(formulario) { mutableStateOf("") }
    var referencia by rememberSaveable(formulario) { mutableStateOf<Int?>(null) }
    var producto by rememberSaveable(formulario) { mutableStateOf<Int?>(null) }

    val cantidadActual = formulario.cantidad(registro)
    var cantidadAntesDeGuardar by rememberSaveable(formulario) { mutableStateOf<Int?>(null) }
    LaunchedEffect(cantidadActual, ocupado, error, cantidadAntesDeGuardar) {
        val anterior = cantidadAntesDeGuardar
        if (anterior != null && !ocupado) {
            cantidadAntesDeGuardar = null
            if (cantidadActual > anterior) cerrar()
        }
    }

    AlertDialog(
        onDismissRequest = { if (!ocupado) cerrar() },
        title = { Text(formulario.titulo) },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (formulario) {
                    Formulario.DUENO -> {
                        Campo("Nombre", nombre, { nombre = it }, ocupado)
                        Campo("Teléfono o correo", detalle, { detalle = it }, ocupado)
                    }
                    Formulario.MASCOTA -> {
                        Campo("Nombre", nombre, { nombre = it }, ocupado)
                        Campo("Especie", detalle, { detalle = it }, ocupado)
                        Selector("Dueño", registro.clientes.map { it.id to it.nombre }, referencia, ocupado) {
                            referencia = it
                        }
                    }
                    Formulario.CONSULTA -> {
                        Selector("Mascota", registro.mascotas.map { it.id to it.nombre }, referencia, ocupado) {
                            referencia = it
                        }
                        Campo("Motivo", detalle, { detalle = it }, ocupado)
                    }
                    Formulario.PRODUCTO -> {
                        Campo("Nombre", nombre, { nombre = it }, ocupado)
                        Campo("Precio en pesos", detalle, { detalle = it }, ocupado, KeyboardType.Number)
                    }
                    Formulario.PEDIDO -> {
                        Selector("Cliente", registro.clientes.map { it.id to it.nombre }, referencia, ocupado) {
                            referencia = it
                        }
                        Selector("Producto", registro.productos.map { it.id to it.nombre }, producto, ocupado) {
                            producto = it
                        }
                        Campo("Cantidad", detalle, { detalle = it }, ocupado, KeyboardType.Number)
                    }
                }

                if (error != null) {
                    Text(error, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        dismissButton = { TextButton(onClick = cerrar, enabled = !ocupado) { Text("Cancelar") } },
        confirmButton = {
            Button(
                enabled = !ocupado,
                onClick = {
                    cantidadAntesDeGuardar = cantidadActual
                    guardar { actual ->
                        when (formulario) {
                            Formulario.DUENO -> actual.registrarCliente(nombre, detalle)
                            Formulario.MASCOTA -> actual.registrarMascota(nombre, detalle, referencia)
                            Formulario.CONSULTA -> actual.registrarConsulta(referencia, detalle, System.currentTimeMillis())
                            Formulario.PRODUCTO -> actual.registrarProducto(nombre, detalle)
                            Formulario.PEDIDO -> actual.registrarPedido(referencia, producto, detalle)
                        }
                    }
                }
            ) { Text(if (ocupado) "Guardando…" else "Guardar") }
        }
    )
}

@Composable
private fun Campo(
    etiqueta: String,
    valor: String,
    editar: (String) -> Unit,
    ocupado: Boolean,
    teclado: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = valor,
        onValueChange = editar,
        label = { Text(etiqueta) },
        enabled = !ocupado,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = teclado),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun Selector(
    etiqueta: String,
    opciones: List<Pair<Int, String>>,
    seleccionado: Int?,
    ocupado: Boolean,
    seleccionar: (Int) -> Unit
) {
    var desplegado by rememberSaveable { mutableStateOf(false) }
    val valor = opciones.firstOrNull { it.first == seleccionado }?.second
    Box {
        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            enabled = !ocupado,
            onClick = { desplegado = true }
        ) {
            Text(if (valor == null) "Seleccionar ${etiqueta.lowercase()}" else "$etiqueta: $valor")
        }
        DropdownMenu(expanded = desplegado, onDismissRequest = { desplegado = false }) {
            opciones.forEach { (id, nombre) ->
                DropdownMenuItem(text = { Text(nombre) }, onClick = {
                    seleccionar(id)
                    desplegado = false
                })
            }
        }
    }
}
