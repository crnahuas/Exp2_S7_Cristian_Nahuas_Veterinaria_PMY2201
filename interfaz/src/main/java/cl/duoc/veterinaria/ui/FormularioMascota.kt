package cl.duoc.veterinaria.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import cl.duoc.veterinaria.modelo.Especie
import cl.duoc.veterinaria.viewmodel.EstadoRegistro

@Composable internal fun FormularioMascota(estado: EstadoRegistro, modifier: Modifier,
    editar: (String, String) -> Unit, guardar: () -> Unit) {
    val f = estado.mascota
    Formulario(modifier) {
        Titulo("Nueva mascota", "Asocia la ficha al dueño responsable de su atención.")
        Selector("Dueño", "dueno_selector", estado.clientes.map { it.id to it.nombre }, f.dueno,
            error = estado.erroresCampos["dueno_selector"]) { editar("dueno_selector", it.toString()) }
        Campo("Nombre de la mascota", "nombre_mascota", f.nombre, { editar("nombre_mascota", it) }, error = estado.erroresCampos["nombre_mascota"])
        Text("Especie", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Especie.entries.forEach { opcion ->
                FilterChip(selected = f.especie == opcion, onClick = { editar("especie", opcion.name) }, label = { Text(opcion.descripcion) })
            }
        }
        Campo("Raza (opcional)", "raza", f.raza, { editar("raza", it) }, error = estado.erroresCampos["raza"])
        Campo("Edad en años", "edad", f.edad, { editar("edad", it) }, KeyboardType.Number,
            "Usa 0 si aún no cumple un año.", error = estado.erroresCampos["edad"])
        ErrorFormulario(estado.error)
        Button(onClick = guardar, modifier = Modifier.fillMaxWidth().testTag("guardar_mascota")) { Text("Guardar mascota") }
    }
}
