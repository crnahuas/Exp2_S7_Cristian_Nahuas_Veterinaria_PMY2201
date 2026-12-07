package cl.duoc.veterinaria.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.veterinaria.repositorio.ProductoRepositorio
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Consulta de productos (servicios veterinarios), no gestión de pedidos de atención. */
class ConsultaViewModel(private val repositorio: ProductoRepositorio) : ViewModel() {
    private val mutable = MutableStateFlow(EstadoCatalogo())
    val estado = mutable.asStateFlow()
    private var cargaIniciada = false
    init { cargar() }

    fun cargar() {
        if (estado.value.cargando && cargaIniciada) return
        cargaIniciada = true
        mutable.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            try {
                val catalogo = repositorio.cargarCatalogo()
                mutable.update { it.copy(cargando = false, catalogo = catalogo,
                    productos = repositorio.buscar(it.busqueda, catalogo)) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mutable.update { it.copy(cargando = false, error = "No pudimos cargar la clínica. Intenta nuevamente.") }
            }
        }
    }

    fun buscar(texto: String) {
        mutable.update { it.copy(busqueda = texto, productos = repositorio.buscar(texto, it.catalogo)) }
    }
}
