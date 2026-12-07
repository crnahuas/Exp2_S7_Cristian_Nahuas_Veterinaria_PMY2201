package cl.duoc.veterinaria.ui

import cl.duoc.veterinaria.viewmodel.*

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import cl.duoc.veterinaria.utilidades.precio

@Composable
internal fun Servicios(estado: EstadoCatalogo, puedeAgendar: Boolean, modifier: Modifier, buscar: (String) -> Unit, agendar: () -> Unit) {
    LazyColumn(modifier.testTag("lista_servicios"), contentPadding = PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { Titulo("Servicios", "Consulta el catálogo y los precios de atención.") }
        item {
            OutlinedTextField(value = estado.busqueda, onValueChange = buscar,
                label = { Text("Buscar servicio") }, singleLine = true,
                placeholder = { Text("Nombre o descripción") },
                modifier = Modifier.fillMaxWidth().testTag("buscar_servicio"))
        }
        item {
            Text("${estado.productos.size} de ${estado.catalogo.size} servicios",
                modifier = Modifier.testTag("resumen_busqueda"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (estado.productos.isEmpty()) item {
            Vacio("No hay servicios que coincidan", "Prueba con otro nombre o descripción.")
        }
        items(estado.productos, key = { it.id }) { servicio ->
            Tarjeta(Modifier.testTag("catalogo_${servicio.id}")) {
                Text(servicio.nombre, style = MaterialTheme.typography.titleLarge)
                Text(servicio.descripcion, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(precio(servicio.precio), style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary)
            }
        }
        item {
            Button(onClick = agendar, enabled = puedeAgendar,
                modifier = Modifier.fillMaxWidth().testTag("agendar_desde_servicios")) {
                Text("Agendar consulta")
            }
            if (!puedeAgendar) Text("Registra una mascota para seleccionar sus servicios al agendar.",
                style = MaterialTheme.typography.bodySmall)
        }
    }
}
