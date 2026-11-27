package cl.duoc.veterinaria.ui.pantallas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.veterinaria.datos.Registro

@Composable
internal fun Inicio(registro: Registro, irAClinica: () -> Unit, irAVentas: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Resumen de atención", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Indicador("Clientes registrados", registro.clientes.size, Modifier.weight(1f))
            Indicador("Pedidos realizados", registro.pedidos.size, Modifier.weight(1f))
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Último cliente registrado", style = MaterialTheme.typography.labelLarge)
                Text(registro.ultimoCliente?.nombre ?: "Sin clientes registrados", style = MaterialTheme.typography.titleLarge)
            }
        }
        OutlinedButton(onClick = irAClinica, modifier = Modifier.fillMaxWidth()) {
            Text("Ver dueños, mascotas y consultas")
        }
        OutlinedButton(onClick = irAVentas, modifier = Modifier.fillMaxWidth()) {
            Text("Ver productos y pedidos")
        }
    }
}

@Composable
private fun Indicador(etiqueta: String, valor: Int, modifier: Modifier) {
    Card(
        modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(valor.toString(), style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            Text(etiqueta, style = MaterialTheme.typography.labelLarge)
        }
    }
}
