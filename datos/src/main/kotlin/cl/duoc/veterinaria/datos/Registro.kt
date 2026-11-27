package cl.duoc.veterinaria.datos

import cl.duoc.veterinaria.datos.clinica.Cliente
import cl.duoc.veterinaria.datos.clinica.Consulta
import cl.duoc.veterinaria.datos.clinica.Mascota
import cl.duoc.veterinaria.datos.ventas.Pedido
import cl.duoc.veterinaria.datos.ventas.Producto
import cl.duoc.veterinaria.utilidades.validacion.enteroPositivo
import cl.duoc.veterinaria.utilidades.validacion.textoObligatorio

data class Registro(
    val clientes: List<Cliente> = emptyList(),
    val mascotas: List<Mascota> = emptyList(),
    val consultas: List<Consulta> = emptyList(),
    val productos: List<Producto> = emptyList(),
    val pedidos: List<Pedido> = emptyList()
) {
    val ultimoCliente: Cliente? get() = clientes.lastOrNull()

    fun registrarCliente(nombre: String, contacto: String): Registro {
        val cliente = Cliente(
            id = clientes.size + 1,
            nombre = textoObligatorio(nombre, "el nombre del dueño"),
            contacto = textoObligatorio(contacto, "un teléfono o correo")
        )
        return copy(clientes = clientes + cliente)
    }

    fun registrarMascota(nombre: String, especie: String, clienteId: Int?): Registro {
        val dueno = cliente(clienteId)
        val mascota = Mascota(
            id = mascotas.size + 1,
            nombre = textoObligatorio(nombre, "el nombre de la mascota"),
            especie = textoObligatorio(especie, "la especie"),
            clienteId = dueno.id
        )
        return copy(mascotas = mascotas + mascota)
    }

    fun registrarConsulta(mascotaId: Int?, motivo: String, fecha: Long): Registro {
        val mascota = requireNotNull(mascotas.firstOrNull { it.id == mascotaId }) {
            "Selecciona una mascota."
        }
        val consulta = Consulta(
            id = consultas.size + 1,
            mascotaId = mascota.id,
            motivo = textoObligatorio(motivo, "el motivo de la consulta"),
            fecha = fecha
        )
        return copy(consultas = consultas + consulta)
    }

    fun registrarProducto(nombre: String, precio: String): Registro {
        val producto = Producto(
            id = productos.size + 1,
            nombre = textoObligatorio(nombre, "el nombre del producto"),
            precio = enteroPositivo(precio, "un precio en pesos", 10_000_000)
        )
        return copy(productos = productos + producto)
    }

    fun registrarPedido(clienteId: Int?, productoId: Int?, cantidad: String): Registro {
        val dueno = cliente(clienteId)
        val producto = requireNotNull(productos.firstOrNull { it.id == productoId }) {
            "Selecciona un producto."
        }
        val pedido = Pedido(
            id = pedidos.size + 1,
            clienteId = dueno.id,
            productoId = producto.id,
            cantidad = enteroPositivo(cantidad, "una cantidad", 999),
            precioUnitario = producto.precio
        )
        return copy(pedidos = pedidos + pedido)
    }

    private fun cliente(id: Int?): Cliente =
        requireNotNull(clientes.firstOrNull { it.id == id }) { "Selecciona un dueño." }
}
