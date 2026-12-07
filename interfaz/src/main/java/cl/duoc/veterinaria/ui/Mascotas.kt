package cl.duoc.veterinaria.ui

import cl.duoc.veterinaria.viewmodel.*

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

@Composable internal fun Mascotas(estado: EstadoRegistro, modifier: Modifier, registrar: () -> Unit, agendar: (Int) -> Unit) {
    LazyColumn(modifier.testTag("lista_mascotas"), contentPadding = PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 96.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { Titulo("Mascotas", "Cada ficha está asociada a su dueño.") }
        item {
            Button(onClick = registrar, enabled = estado.clientes.isNotEmpty(), modifier = Modifier.fillMaxWidth()) { Text("Registrar mascota") }
            if (estado.clientes.isEmpty()) Text("Primero registra un dueño en la sección Dueños.", style = MaterialTheme.typography.bodySmall)
        }
        if (estado.mascotas.isEmpty()) item { Vacio("Aún no hay mascotas registradas", "Completa una ficha para comenzar a organizar sus consultas.") }
        items(estado.mascotas, key = { it.id }) { mascota ->
            Tarjeta(Modifier.testTag("mascota_${mascota.id}")) {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconoMascota(48)
                    Column { Text(mascota.nombre, style = MaterialTheme.typography.titleLarge); Text("${mascota.especie} · ${mascota.edad} años") }
                }
                Text("Raza: ${mascota.raza}")
                Text("Dueño: ${mascota.dueno}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedButton(onClick = { agendar(mascota.id) }, modifier = Modifier.fillMaxWidth().testTag("agendar_${mascota.id}")) { Text("Agendar consulta") }
            }
        }
    }
}
