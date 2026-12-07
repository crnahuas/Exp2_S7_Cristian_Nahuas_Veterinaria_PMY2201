package cl.duoc.veterinaria.datos

import cl.duoc.veterinaria.modelo.*
import cl.duoc.veterinaria.repositorio.MascotaRepositorio
import cl.duoc.veterinaria.utilidades.*
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

internal class MascotaRepositorioLocal(private val almacen: AlmacenClinica) : MascotaRepositorio {
    override val cambios = almacen.cambios.map { it.mascotas }.distinctUntilChanged()
    override fun obtenerTodos() = almacen.actual.mascotas

    override fun registrar(clienteId: Int, nombre: String, especie: Especie, raza: String, edad: String): Mascota {
        validarRegistro(
            "dueno_selector" to { require(almacen.actual.clientes.any { it.id == clienteId }) { "Selecciona un dueño registrado." } },
            "nombre_mascota" to { textoObligatorio(nombre, "el nombre de la mascota") },
            "raza" to { require(raza.trim().length <= 80) { "La raza admite hasta 80 caracteres." } },
            "edad" to { validarEdad(edad) }
        )
        val nueva = Mascota(obtenerTodos().size + 1, clienteId, nombre, especie, raza, validarEdad(edad))
        if (obtenerTodos().any { it.clienteId == clienteId && it.nombre.equals(nueva.nombre, true) && it.especie == especie }) {
            throw ErrorCampo("nombre_mascota", "Este dueño ya tiene una mascota registrada con ese nombre y especie.")
        }
        almacen.cambiar { it.copy(mascotas = it.mascotas + nueva) }
        return nueva
    }
}
