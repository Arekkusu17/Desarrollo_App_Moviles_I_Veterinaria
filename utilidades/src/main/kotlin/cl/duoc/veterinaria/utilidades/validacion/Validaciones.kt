package cl.duoc.veterinaria.utilidades.validacion

fun textoObligatorio(valor: String, campo: String): String =
    valor.trim().also { require(it.isNotEmpty()) { "Ingresa $campo." } }

fun enteroPositivo(valor: String, campo: String, maximo: Int): Int {
    val numero = valor.trim().toIntOrNull()
    require(numero != null && numero in 1..maximo) {
        "Ingresa $campo entre 1 y $maximo."
    }
    return numero
}
