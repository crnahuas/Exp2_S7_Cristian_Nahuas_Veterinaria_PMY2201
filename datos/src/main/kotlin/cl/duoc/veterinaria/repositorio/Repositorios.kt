package cl.duoc.veterinaria.repositorio

import cl.duoc.veterinaria.modelo.*
import java.math.BigDecimal
import kotlinx.coroutines.flow.Flow

/** Contratos independientes de Android y del almacenamiento concreto. */
interface ClienteRepositorio {
    val cambios: Flow<List<Cliente>>
    fun obtenerTodos(): List<Cliente>
    fun registrar(nombre: String, telefono: String, correo: String): Cliente
}

interface MascotaRepositorio {
    val cambios: Flow<List<Mascota>>
    fun obtenerTodos(): List<Mascota>
    fun registrar(clienteId: Int, nombre: String, especie: Especie, raza: String, edad: String): Mascota
}

interface ProductoRepositorio {
    fun obtener(id: Int): Producto
    suspend fun cargarCatalogo(): List<Producto>
    fun buscar(texto: String, catalogo: List<Producto>): List<Producto>
    fun cotizar(ids: List<Int>): BigDecimal
}

interface PedidoRepositorio {
    val cambios: Flow<List<Pedido>>
    fun obtenerTodos(): List<Pedido>
    fun registrar(mascotaId: Int, fecha: String, motivo: String, servicios: List<Int>): Pedido
    fun avanzar(id: Int)
}

interface ResumenRepositorio {
    fun obtener(): ResumenClinica
    val cambios: Flow<ResumenClinica>
    suspend fun actualizar(): ResumenClinica
}
