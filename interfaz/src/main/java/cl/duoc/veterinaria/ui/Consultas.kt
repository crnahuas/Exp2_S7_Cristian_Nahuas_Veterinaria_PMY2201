package cl.duoc.veterinaria.ui

import cl.duoc.veterinaria.viewmodel.*

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.veterinaria.utilidades.precio

@Composable internal fun Consultas(estado: EstadoRegistro, modifier: Modifier, registrar: () -> Unit, avanzar: (Int) -> Unit) {
    LazyColumn(modifier.testTag("lista_consultas"), contentPadding = PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 96.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { Titulo("Consultas", "Revisa cada atención y actualiza su estado.") }
        item {
            Button(onClick = registrar, enabled = estado.mascotas.isNotEmpty(), modifier = Modifier.fillMaxWidth()) { Text("Agendar consulta") }
            if (estado.mascotas.isEmpty()) Text("Primero registra una mascota con su dueño.", style = MaterialTheme.typography.bodySmall)
            ErrorFormulario(estado.error)
        }
        if (estado.consultas.isEmpty()) item { Vacio("Aún no hay consultas registradas", "Agenda una atención para una de tus mascotas.") }
        items(estado.consultas, key = { it.id }) { consulta ->
            Tarjeta(Modifier.testTag("consulta_${consulta.id}")) {
                Text("CONSULTA #${consulta.id} · ${consulta.fecha}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Text(consulta.mascota, style = MaterialTheme.typography.titleLarge)
                Text("Dueño: ${consulta.dueno}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(consulta.motivo)
                Text(consulta.servicios, style = MaterialTheme.typography.bodySmall)
                Text(consulta.estado.descripcion, Modifier.testTag("estado_${consulta.id}"), color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                HorizontalDivider()
                Text(precio(consulta.total), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                consulta.estado.accion?.let { accion ->
                    Button(onClick = { avanzar(consulta.id) }, modifier = Modifier.fillMaxWidth().testTag("avanzar_${consulta.id}")) { Text(accion) }
                }
            }
        }
    }
}
