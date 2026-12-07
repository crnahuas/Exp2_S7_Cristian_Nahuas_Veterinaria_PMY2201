package cl.duoc.veterinaria.datos

import cl.duoc.veterinaria.repositorio.*
import kotlinx.coroutines.delay

/** Punto de composición: todos los repositorios de una sesión comparten el almacén. */
class RepositoriosLocales(esperar: suspend () -> Unit = { delay(1_200) }) {
    private val almacen = AlmacenClinica()
    val clientes: ClienteRepositorio = ClienteRepositorioLocal(almacen)
    val mascotas: MascotaRepositorio = MascotaRepositorioLocal(almacen)
    val productos: ProductoRepositorio = ProductoRepositorioLocal(esperar)
    val pedidos: PedidoRepositorio = PedidoRepositorioLocal(almacen, productos)
    val resumen: ResumenRepositorio = ResumenRepositorioLocal(almacen, esperar)
}
