package cl.duoc.veterinaria.modelo

import cl.duoc.veterinaria.utilidades.mensajeError
import java.time.format.DateTimeParseException

/** Reúne errores del dominio antes de modificar los datos, sin depender de UI. */
class ErroresRegistro(val campos: Map<String, String>) : IllegalArgumentException("Revisa los datos ingresados.")

internal fun validarRegistro(vararg reglas: Pair<String, () -> Unit>) {
    val errores = mutableMapOf<String, String>()
    reglas.forEach { (campo, regla) ->
        try {
            regla()
        } catch (e: IllegalArgumentException) {
            errores[campo] = mensajeError(e)
        } catch (e: DateTimeParseException) {
            errores[campo] = mensajeError(e)
        }
    }
    if (errores.isNotEmpty()) throw ErroresRegistro(errores)
}
