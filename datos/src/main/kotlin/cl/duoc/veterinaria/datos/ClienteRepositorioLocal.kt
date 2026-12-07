package cl.duoc.veterinaria.datos

import cl.duoc.veterinaria.modelo.*
import cl.duoc.veterinaria.repositorio.ClienteRepositorio
import cl.duoc.veterinaria.utilidades.*
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

internal class ClienteRepositorioLocal(private val almacen: AlmacenClinica) : ClienteRepositorio {
    override val cambios = almacen.cambios.map { it.clientes }.distinctUntilChanged()
    override fun obtenerTodos() = almacen.actual.clientes

    override fun registrar(nombre: String, telefono: String, correo: String): Cliente {
        validarRegistro(
            "nombre_dueno" to { textoObligatorio(nombre, "el nombre del dueño") },
            "telefono" to { validarTelefono(telefono) },
            "correo" to { validarCorreo(correo) }
        )
        val nuevo = Cliente(obtenerTodos().size + 1, nombre, telefono, correo)
        val existente = obtenerTodos().find { it.correo.equals(nuevo.correo, ignoreCase = true) }
        if (existente != null) {
            if (!existente.nombre.equals(nuevo.nombre, ignoreCase = true) || existente.telefono != nuevo.telefono) {
                throw ErrorCampo("correo", "Ya existe un dueño con ese correo y otros datos de contacto.")
            }
            return existente
        }
        almacen.cambiar { it.copy(clientes = it.clientes + nuevo) }
        return nuevo
    }
}
