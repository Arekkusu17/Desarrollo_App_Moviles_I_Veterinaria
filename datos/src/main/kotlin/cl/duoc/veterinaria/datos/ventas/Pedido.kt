package cl.duoc.veterinaria.datos.ventas

data class Pedido(
    val id: Int,
    val clienteId: Int,
    val productoId: Int,
    val cantidad: Int,
    val precioUnitario: Int
) {
    val total: Long get() = precioUnitario.toLong() * cantidad
}
