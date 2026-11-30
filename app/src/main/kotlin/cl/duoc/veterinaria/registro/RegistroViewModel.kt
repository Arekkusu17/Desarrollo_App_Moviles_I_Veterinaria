package cl.duoc.veterinaria.registro

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import cl.duoc.veterinaria.datos.Registro
import cl.duoc.veterinaria.persistencia.ArchivoRegistro
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal data class EstadoRegistro(
    val registro: Registro? = null,
    val ocupado: Boolean = true,
    val error: String? = null
)

internal class RegistroViewModel(application: Application) : AndroidViewModel(application) {
    private val archivo = ArchivoRegistro(application.filesDir)
    private val estadoInterno = MutableLiveData<EstadoRegistro>()
    val estado: LiveData<EstadoRegistro> = estadoInterno

    init {
        cargar()
    }

    fun cargar() {
        if (estadoInterno.value?.ocupado == true) return

        estadoInterno.value = EstadoRegistro()
        viewModelScope.launch {
            try {
                val registro = withContext(Dispatchers.IO) { archivo.leer() }
                estadoInterno.value = EstadoRegistro(registro, ocupado = false)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                Log.e("Veterinaria", "Error al leer el registro", error)
                estadoInterno.value = EstadoRegistro(ocupado = false, error = "No pudimos abrir el registro.")
            }
        }
    }

    fun guardar(cambio: (Registro) -> Registro) {
        val actual = estadoInterno.value ?: return
        val registro = actual.registro ?: return
        if (actual.ocupado) return

        val actualizado = try {
            cambio(registro)
        } catch (error: IllegalArgumentException) {
            estadoInterno.value = actual.copy(error = error.message)
            return
        }

        estadoInterno.value = actual.copy(ocupado = true, error = null)
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) { archivo.guardar(actualizado) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                Log.e("Veterinaria", "Error al guardar el registro", error)
                estadoInterno.value = actual.copy(error = "No pudimos guardar el cambio. Inténtalo de nuevo.")
                return@launch
            }
            estadoInterno.value = EstadoRegistro(actualizado, ocupado = false)
        }
    }

    fun borrarError() {
        estadoInterno.value = estadoInterno.value?.copy(error = null)
    }
}
