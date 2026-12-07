package cl.duoc.veterinaria.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import cl.duoc.veterinaria.interfaz.R

internal val destinosPrincipales = listOf(
    "Inicio" to R.drawable.ic_inicio,
    "Dueños" to R.drawable.ic_duenos,
    "Mascotas" to R.drawable.ic_mascota,
    "Servicios" to R.drawable.ic_servicios,
    "Consultas" to R.drawable.ic_consulta
)

@Composable
internal fun MenuPrincipal(navegar: (String) -> Unit) {
    var abierto by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { abierto = true }, modifier = Modifier.testTag("abrir_menu")) {
            Icon(painterResource(R.drawable.ic_menu), contentDescription = "Abrir menú de la clínica")
        }
        DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false },
            modifier = Modifier.testTag("menu_principal")) {
            destinosPrincipales.forEach { (nombre, icono) ->
                DropdownMenuItem(
                    text = { Text(nombre) },
                    leadingIcon = { Icon(painterResource(icono), null, Modifier.size(24.dp)) },
                    onClick = { abierto = false; navegar(nombre) },
                    modifier = Modifier.testTag("menu_$nombre")
                )
            }
        }
    }
}
