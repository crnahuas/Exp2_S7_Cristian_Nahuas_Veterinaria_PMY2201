package cl.duoc.veterinaria.ui

import cl.duoc.veterinaria.viewmodel.*

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

@Composable internal fun Duenos(estado: EstadoRegistro, modifier: Modifier, registrar: () -> Unit) {
    LazyColumn(modifier.testTag("lista_duenos"), contentPadding = PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 96.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { Titulo("Dueños", "Registra los datos de contacto de cada responsable.") }
        item { Button(onClick = registrar, modifier = Modifier.fillMaxWidth()) { Text("Registrar dueño") } }
        if (estado.clientes.isEmpty()) item { Vacio("Aún no hay dueños registrados", "Agrega al primer dueño para registrar sus mascotas.") }
        items(estado.clientes, key = { it.id }) { cliente ->
            Tarjeta(Modifier.testTag("dueno_${cliente.id}")) {
                Text(cliente.nombre, style = MaterialTheme.typography.titleMedium)
                Text(cliente.correo)
                Text(cliente.telefono)
                Text("${cliente.mascotas} mascota(s) a su cargo", color = MaterialTheme.colorScheme.secondary)
            }
        }
    }
}
