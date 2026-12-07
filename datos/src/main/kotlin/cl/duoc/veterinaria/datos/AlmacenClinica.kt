package cl.duoc.veterinaria.datos

import cl.duoc.veterinaria.modelo.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal data class DatosClinica(
    val clientes: List<Cliente> = emptyList(),
    val mascotas: List<Mascota> = emptyList(),
    val pedidos: List<Pedido> = emptyList()
) {
    fun resumen() = ResumenClinica(clientes.size, pedidos.size, clientes.lastOrNull()?.nombre, mascotas.size)
}

/** Una sesión compartida. Publica nuevas instantáneas; nunca expone colecciones mutables. */
internal class AlmacenClinica {
    private val mutable = MutableStateFlow(DatosClinica())
    val cambios = mutable.asStateFlow()
    val actual get() = cambios.value
    fun cambiar(transformar: (DatosClinica) -> DatosClinica) { mutable.update(transformar) }
}
