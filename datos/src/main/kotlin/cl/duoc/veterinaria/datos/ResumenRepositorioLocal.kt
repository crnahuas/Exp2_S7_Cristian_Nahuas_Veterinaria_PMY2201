package cl.duoc.veterinaria.datos

import cl.duoc.veterinaria.repositorio.ResumenRepositorio
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

internal class ResumenRepositorioLocal(
    private val almacen: AlmacenClinica,
    private val esperar: suspend () -> Unit
) : ResumenRepositorio {
    override val cambios = almacen.cambios.map { it.resumen() }.distinctUntilChanged()
    override fun obtener() = almacen.actual.resumen()
    override suspend fun actualizar() = run { esperar(); almacen.actual.resumen() }
}
