package cl.duoc.veterinaria

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModelProvider
import cl.duoc.veterinaria.registro.EstadoRegistro
import cl.duoc.veterinaria.registro.RegistroViewModel
import cl.duoc.veterinaria.ui.VeterinariaApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, 0x66000000)
        )

        val modelo = ViewModelProvider(this)[RegistroViewModel::class.java]
        val estado = mutableStateOf(modelo.estado.value ?: EstadoRegistro())
        modelo.estado.observe(this) { estado.value = it }

        setContent {
            VeterinariaApp(
                estado = estado.value,
                guardar = modelo::guardar,
                recargar = modelo::cargar,
                borrarError = modelo::borrarError
            )
        }
    }
}
