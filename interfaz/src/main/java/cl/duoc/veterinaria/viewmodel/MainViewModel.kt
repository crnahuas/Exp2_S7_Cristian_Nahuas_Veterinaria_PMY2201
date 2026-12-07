package cl.duoc.veterinaria.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.veterinaria.repositorio.ResumenRepositorio
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Estado y acciones de presentación del inicio; el repositorio produce el resumen. */
class MainViewModel(private val repositorio: ResumenRepositorio) : ViewModel() {
    private val mutable = MutableStateFlow(EstadoInicio())
    val estado = mutable.asStateFlow()

    init {
        viewModelScope.launch {
            repositorio.cambios.collect { resumen -> mutable.update { it.copy(resumen = resumen) } }
        }
    }

    fun limpiarError() { mutable.update { it.copy(error = null) } }

    fun actualizarResumen() {
        if (estado.value.actualizando) return
        mutable.update { it.copy(actualizando = true, error = null, mensajeProgreso = "Generando resumen de la clínica…") }
        viewModelScope.launch {
            try {
                val resumen = repositorio.actualizar()
                mutable.update { it.copy(resumen = resumen) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mutable.update { it.copy(error = "No pudimos actualizar el resumen. Intenta nuevamente.") }
            } finally {
                mutable.update { it.copy(actualizando = false, mensajeProgreso = null) }
            }
        }
    }
}
