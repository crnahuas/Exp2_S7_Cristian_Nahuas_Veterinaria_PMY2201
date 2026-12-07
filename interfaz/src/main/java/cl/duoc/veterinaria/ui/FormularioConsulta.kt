package cl.duoc.veterinaria.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import cl.duoc.veterinaria.modelo.Producto
import cl.duoc.veterinaria.utilidades.precio
import cl.duoc.veterinaria.viewmodel.EstadoRegistro

@Composable internal fun FormularioConsulta(estado: EstadoRegistro, catalogo: List<Producto>, modifier: Modifier,
    editar: (String, String) -> Unit, seleccionarServicio: (Int, Boolean) -> Unit, guardar: () -> Unit) {
    val f = estado.consulta
    Formulario(modifier) {
        Titulo("Nueva consulta", "Elige una mascota, la fecha y los servicios de su atención.")
        Selector("Mascota y dueño", "mascota_selector", estado.mascotas.map { it.id to "${it.nombre} · ${it.dueno}" },
            f.mascota, error = estado.erroresCampos["mascota_selector"]) { editar("mascota_selector", it.toString()) }
        CampoFecha(f.fecha, estado.erroresCampos["fecha"]) { editar("fecha", it) }
        Campo("Motivo de la consulta", "motivo", f.motivo, { editar("motivo", it) }, error = estado.erroresCampos["motivo"])
        Text("Servicios", style = MaterialTheme.typography.titleMedium)
        catalogo.forEach { servicio ->
            Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Checkbox(checked = servicio.id in f.servicios,
                        onCheckedChange = { seleccionarServicio(servicio.id, it) },
                        modifier = Modifier.testTag("servicio_${servicio.id}"))
                    Column(Modifier.weight(1f)) {
                        Text(servicio.nombre, style = MaterialTheme.typography.bodyLarge)
                        Text(precio(servicio.precio), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        ErrorCampoTexto("servicios", estado.erroresCampos["servicios"])
        Text("Total: ${precio(f.total)}", Modifier.testTag("total_consulta"), style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary)
        Text("Valores finales en pesos chilenos.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        ErrorFormulario(estado.error)
        Button(onClick = guardar, modifier = Modifier.fillMaxWidth().testTag("guardar_consulta")) { Text("Registrar consulta") }
    }
}
