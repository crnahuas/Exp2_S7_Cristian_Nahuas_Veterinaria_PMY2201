package cl.duoc.veterinaria.datos

import cl.duoc.veterinaria.modelo.*
import cl.duoc.veterinaria.repositorio.PedidoRepositorio
import cl.duoc.veterinaria.repositorio.ProductoRepositorio
import cl.duoc.veterinaria.utilidades.*
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

internal class PedidoRepositorioLocal(
    private val almacen: AlmacenClinica,
    private val productos: ProductoRepositorio
) : PedidoRepositorio {
    override val cambios = almacen.cambios.map { it.pedidos }.distinctUntilChanged()
    override fun obtenerTodos() = almacen.actual.pedidos

    override fun registrar(mascotaId: Int, fecha: String, motivo: String, servicios: List<Int>): Pedido {
        validarRegistro(
            "mascota_selector" to { require(almacen.actual.mascotas.any { it.id == mascotaId }) { "Selecciona una mascota registrada." } },
            "fecha" to { interpretarFecha(fecha.trim()) },
            "motivo" to { textoObligatorio(motivo, "el motivo de la consulta", 240) },
            "servicios" to {
                require(servicios.isNotEmpty()) { "Selecciona al menos un servicio." }
                productos.cotizar(servicios)
            }
        )
        val mascota = almacen.actual.mascotas.first { it.id == mascotaId }
        // Los productos se consultan en la misma fuente usada para la cotización.
        val seleccionados = servicios.distinct().map(productos::obtener)
        val nuevo = Pedido(obtenerTodos().size + 1, mascota.id, mascota.clienteId,
            interpretarFecha(fecha.trim()), motivo, seleccionados)
        almacen.cambiar { it.copy(pedidos = it.pedidos + nuevo) }
        return nuevo
    }

    override fun avanzar(id: Int) {
        val actual = requireNotNull(obtenerTodos().find { it.id == id }) { "La consulta no existe." }
        val siguiente = actual.avanzar()
        almacen.cambiar { datos -> datos.copy(pedidos = datos.pedidos.map { if (it.id == id) siguiente else it }) }
    }
}
