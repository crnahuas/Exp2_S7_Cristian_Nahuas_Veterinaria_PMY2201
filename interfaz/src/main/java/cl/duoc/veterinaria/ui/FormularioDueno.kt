package cl.duoc.veterinaria.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import cl.duoc.veterinaria.viewmodel.EstadoRegistro

@Composable internal fun FormularioDueno(estado: EstadoRegistro, modifier: Modifier,
    editar: (String, String) -> Unit, guardar: () -> Unit) {
    val f = estado.dueno
    Formulario(modifier) {
        Titulo("Nuevo dueño", "Estos datos permiten identificar al responsable de la mascota.")
        Campo("Nombre del dueño", "nombre_dueno", f.nombre, { editar("nombre_dueno", it) }, error = estado.erroresCampos["nombre_dueno"])
        Campo("Teléfono", "telefono", f.telefono, { editar("telefono", it) }, KeyboardType.Phone, "+56 9 1234 5678", error = estado.erroresCampos["telefono"])
        Campo("Correo electrónico", "correo", f.correo, { editar("correo", it) }, KeyboardType.Email, error = estado.erroresCampos["correo"])
        ErrorFormulario(estado.error)
        Button(onClick = guardar, modifier = Modifier.fillMaxWidth().testTag("guardar_dueno")) { Text("Guardar dueño") }
    }
}
