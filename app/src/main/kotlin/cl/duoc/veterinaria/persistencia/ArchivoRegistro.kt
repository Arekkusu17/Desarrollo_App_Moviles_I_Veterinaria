package cl.duoc.veterinaria.persistencia

import android.util.AtomicFile
import cl.duoc.veterinaria.datos.Registro
import cl.duoc.veterinaria.datos.clinica.Cliente
import cl.duoc.veterinaria.datos.clinica.Consulta
import cl.duoc.veterinaria.datos.clinica.Mascota
import cl.duoc.veterinaria.datos.ventas.Pedido
import cl.duoc.veterinaria.datos.ventas.Producto
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileNotFoundException

internal class ArchivoRegistro(directorio: File) {
    private val archivo = AtomicFile(File(directorio, "registro.json"))

    fun leer(): Registro {
        val contenido = try {
            archivo.readFully().decodeToString()
        } catch (error: FileNotFoundException) {
            if (archivo.baseFile.exists()) throw error
            return Registro()
        }

        val raiz = JSONObject(contenido)
        return Registro(
            clientes = raiz.leerLista("clientes") {
                Cliente(getInt("id"), getString("nombre"), getString("contacto"))
            },
            mascotas = raiz.leerLista("mascotas") {
                Mascota(getInt("id"), getString("nombre"), getString("especie"), getInt("clienteId"))
            },
            consultas = raiz.leerLista("consultas") {
                Consulta(getInt("id"), getInt("mascotaId"), getString("motivo"), getLong("fecha"))
            },
            productos = raiz.leerLista("productos") {
                Producto(getInt("id"), getString("nombre"), getInt("precio"))
            },
            pedidos = raiz.leerLista("pedidos") {
                Pedido(
                    getInt("id"), getInt("clienteId"), getInt("productoId"),
                    getInt("cantidad"), getInt("precioUnitario")
                )
            }
        )
    }

    fun guardar(registro: Registro) {
        val raiz = JSONObject()
            .put("clientes", registro.clientes.json { fila(id).put("nombre", nombre).put("contacto", contacto) })
            .put("mascotas", registro.mascotas.json {
                fila(id).put("nombre", nombre).put("especie", especie).put("clienteId", clienteId)
            })
            .put("consultas", registro.consultas.json {
                fila(id).put("mascotaId", mascotaId).put("motivo", motivo).put("fecha", fecha)
            })
            .put("productos", registro.productos.json { fila(id).put("nombre", nombre).put("precio", precio) })
            .put("pedidos", registro.pedidos.json {
                fila(id).put("clienteId", clienteId).put("productoId", productoId)
                    .put("cantidad", cantidad).put("precioUnitario", precioUnitario)
            })

        val salida = archivo.startWrite()
        try {
            salida.write(raiz.toString().encodeToByteArray())
            archivo.finishWrite(salida)
        } catch (error: Exception) {
            archivo.failWrite(salida)
            throw error
        }
    }

    private fun fila(id: Int): JSONObject = JSONObject().put("id", id)

    private fun <T> JSONObject.leerLista(clave: String, leer: JSONObject.() -> T): List<T> {
        val items = getJSONArray(clave)
        return List(items.length()) { leer(items.getJSONObject(it)) }
    }

    private fun <T> List<T>.json(convertir: T.() -> JSONObject): JSONArray =
        JSONArray(map(convertir))
}
