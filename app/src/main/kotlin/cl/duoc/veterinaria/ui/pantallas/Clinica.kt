package cl.duoc.veterinaria.ui.pantallas

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import cl.duoc.veterinaria.datos.Registro
import cl.duoc.veterinaria.ui.componentes.Cabecera
import cl.duoc.veterinaria.ui.componentes.FilaRegistro
import cl.duoc.veterinaria.ui.componentes.Vacio
import cl.duoc.veterinaria.ui.formularios.Formulario
import java.text.DateFormat
import java.util.Date
import java.util.Locale

internal fun LazyListScope.clinica(registro: Registro, abrir: (Formulario) -> Unit) {
    val duenos = registro.clientes.associateBy { it.id }
    val mascotas = registro.mascotas.associateBy { it.id }
    clientes(registro, titulo = "Dueños", abrir = abrir)

    item {
        Cabecera("Mascotas", "Agregar mascota", registro.clientes.isNotEmpty()) {
            abrir(Formulario.MASCOTA)
        }
    }
    if (registro.mascotas.isEmpty()) {
        item {
            Vacio(if (registro.clientes.isEmpty()) "Registra primero a un dueño." else "Aún no hay mascotas.")
        }
    }
    items(registro.mascotas.asReversed(), key = { "mascota-${it.id}" }) {
        FilaRegistro(it.nombre, "${it.especie} · Dueño: ${duenos[it.clienteId]?.nombre.orEmpty()}")
    }

    item {
        Cabecera("Consultas", "Agregar consulta", registro.mascotas.isNotEmpty()) {
            abrir(Formulario.CONSULTA)
        }
    }
    if (registro.consultas.isEmpty()) {
        item {
            Vacio(if (registro.mascotas.isEmpty()) "Registra primero una mascota." else "Aún no hay consultas.")
        }
    }
    items(registro.consultas.asReversed(), key = { "consulta-${it.id}" }) {
        val fecha = DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.forLanguageTag("es-CL")).format(Date(it.fecha))
        FilaRegistro(it.motivo, "${mascotas[it.mascotaId]?.nombre.orEmpty()} · $fecha")
    }
}

internal fun LazyListScope.clientes(
    registro: Registro,
    titulo: String = "Clientes",
    abrir: (Formulario) -> Unit
) {
    item { Cabecera(titulo, "Agregar dueño") { abrir(Formulario.DUENO) } }
    if (registro.clientes.isEmpty()) item { Vacio("Aún no hay dueños registrados.") }
    items(registro.clientes.asReversed(), key = { "dueno-${it.id}" }) {
        FilaRegistro(it.nombre, it.contacto)
    }
}
