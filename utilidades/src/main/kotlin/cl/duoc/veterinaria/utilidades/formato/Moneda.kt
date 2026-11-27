package cl.duoc.veterinaria.utilidades.formato

import java.text.NumberFormat
import java.util.Locale

fun pesos(valor: Long): String =
    NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL")).format(valor)
