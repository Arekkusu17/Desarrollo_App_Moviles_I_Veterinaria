package cl.duoc.veterinaria.ui.pantallas

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import cl.duoc.veterinaria.datos.Registro
import cl.duoc.veterinaria.ui.componentes.Cabecera
import cl.duoc.veterinaria.ui.componentes.FilaRegistro
import cl.duoc.veterinaria.ui.componentes.Vacio
import cl.duoc.veterinaria.ui.formularios.Formulario
import cl.duoc.veterinaria.utilidades.formato.pesos

internal fun LazyListScope.ventas(registro: Registro, abrir: (Formulario) -> Unit) {
    productos(registro, abrir)
    pedidos(registro, abrir)
}

internal fun LazyListScope.productos(registro: Registro, abrir: (Formulario) -> Unit) {
    item { Cabecera("Productos", "Agregar producto") { abrir(Formulario.PRODUCTO) } }
    if (registro.productos.isEmpty()) item { Vacio("Aún no hay productos registrados.") }
    items(registro.productos.asReversed(), key = { "producto-${it.id}" }) {
        FilaRegistro(it.nombre, pesos(it.precio.toLong()))
    }
}

internal fun LazyListScope.pedidos(registro: Registro, abrir: (Formulario) -> Unit) {
    val productos = registro.productos.associateBy { it.id }
    val clientes = registro.clientes.associateBy { it.id }
    val sePuedePedir = productos.isNotEmpty() && clientes.isNotEmpty()
    item { Cabecera("Pedidos", "Agregar pedido", sePuedePedir) { abrir(Formulario.PEDIDO) } }
    if (registro.pedidos.isEmpty()) {
        item {
            Vacio(if (sePuedePedir) "Aún no hay pedidos." else "Registra al menos un cliente y un producto.")
        }
    }
    items(registro.pedidos.asReversed(), key = { "pedido-${it.id}" }) {
        FilaRegistro(
            "${productos[it.productoId]?.nombre.orEmpty()} × ${it.cantidad} · ${pesos(it.total)}",
            "Pedido #${it.id} · ${clientes[it.clienteId]?.nombre.orEmpty()}"
        )
    }
}
