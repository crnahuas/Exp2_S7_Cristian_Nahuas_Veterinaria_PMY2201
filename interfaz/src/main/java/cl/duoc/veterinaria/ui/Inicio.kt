package cl.duoc.veterinaria.ui

import cl.duoc.veterinaria.viewmodel.*

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import cl.duoc.veterinaria.ui.theme.VerdeClinica
import cl.duoc.veterinaria.utilidades.precio

@Composable internal fun Inicio(estado: EstadoInicio, catalogo: List<cl.duoc.veterinaria.modelo.Producto>, puedeAgendar: Boolean, modifier: Modifier, nuevoDueno: () -> Unit, nuevaConsulta: () -> Unit, actualizar: () -> Unit) {
    val resumen = estado.resumen
    LazyColumn(modifier.testTag("inicio"), contentPadding = PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 96.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        item {
            Surface(shape = RoundedCornerShape(24.dp), color = VerdeClinica, contentColor = androidx.compose.ui.graphics.Color.White) {
                Column(Modifier.fillMaxWidth().padding(22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("BIENVENIDO", style = MaterialTheme.typography.labelMedium)
                    Text("La atención de tus mascotas, organizada", style = MaterialTheme.typography.headlineMedium)
                    Text("Registra a sus dueños y organiza cada visita a la clínica.", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        item {
            Text("Resumen de la clínica", style = MaterialTheme.typography.titleLarge)
            TextButton(onClick = actualizar, enabled = !estado.actualizando,
                modifier = Modifier.testTag("actualizar_resumen")) { Text("Actualizar resumen") }
            AnimatedVisibility(visible = estado.actualizando, enter = fadeIn(), exit = fadeOut()) {
                Column(Modifier.fillMaxWidth().padding(bottom = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LinearProgressIndicator(Modifier.fillMaxWidth().testTag("progreso_resumen"))
                    Text(estado.mensajeProgreso ?: "Generando resumen de la clínica…",
                        Modifier.testTag("mensaje_progreso_resumen").semantics { liveRegion = LiveRegionMode.Polite },
                        style = MaterialTheme.typography.bodySmall)
                }
            }
            ErrorFormulario(estado.error)
            Spacer(Modifier.height(14.dp))
            Tarjeta {
                Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text("${resumen.totalClientes}", Modifier.testTag("total_clientes"), style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
                        Text("Clientes registrados", style = MaterialTheme.typography.bodySmall)
                        Text("Dueños", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Column(Modifier.weight(1f)) {
                        Text("${resumen.totalPedidos}", Modifier.testTag("total_pedidos"), style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
                        Text("Consultas registradas", style = MaterialTheme.typography.bodySmall)
                        Text("Pedidos de atención", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                HorizontalDivider()
                Text("Último cliente registrado", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(resumen.ultimoCliente ?: "Sin clientes registrados", Modifier.testTag("ultimo_cliente"), style = MaterialTheme.typography.titleMedium)
                Text("${resumen.totalMascotas} mascotas registradas", Modifier.testTag("total_mascotas"), color = MaterialTheme.colorScheme.secondary)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = nuevoDueno, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) { Text("Registrar dueño") }
                OutlinedButton(onClick = nuevaConsulta, enabled = puedeAgendar, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) { Text("Agendar consulta") }
            }
        }
        item { Text("Servicios veterinarios", style = MaterialTheme.typography.titleLarge) }
        items(catalogo, key = { it.id }) { producto ->
            Tarjeta {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text(producto.nombre, style = MaterialTheme.typography.titleMedium)
                        Text(producto.descripcion, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(precio(producto.precio), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
        item { NotaSesion() }
    }
}
