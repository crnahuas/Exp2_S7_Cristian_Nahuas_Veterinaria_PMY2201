package cl.duoc.veterinaria.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import cl.duoc.veterinaria.utilidades.fechaActual
import cl.duoc.veterinaria.utilidades.formatearFecha
import cl.duoc.veterinaria.utilidades.interpretarFecha
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

// Material 3 representa los días a medianoche UTC. No aplicar la zona de Chile:
// hacerlo desplazaría la fecha elegida al día anterior.
internal fun fechaAMilisegundos(fecha: LocalDate): Long =
    fecha.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

internal fun fechaDesdeMilisegundos(valor: Long): LocalDate =
    Instant.ofEpochMilli(valor).atZone(ZoneOffset.UTC).toLocalDate()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CampoFecha(valor: String, error: String?, cambiar: (String) -> Unit) {
    var abierto by rememberSaveable { mutableStateOf(false) }
    Campo("Fecha de atención", "fecha", valor, cambiar, ayuda = "DD/MM/AAAA",
        error = error, iconoFinal = {
            TextButton(onClick = { abierto = true }, modifier = Modifier.testTag("abrir_calendario")) {
                Text("Elegir")
            }
        })
    if (abierto) {
        val inicial = runCatching { interpretarFecha(valor.trim()) }.getOrNull()
            ?.takeIf { it.year in 1..9999 } ?: fechaActual()
        val selector = rememberDatePickerState(
            initialSelectedDateMillis = fechaAMilisegundos(inicial), yearRange = 1..9999
        )
        DatePickerDialog(
            onDismissRequest = { abierto = false },
            confirmButton = {
                TextButton(
                    enabled = selector.selectedDateMillis != null,
                    onClick = {
                        selector.selectedDateMillis?.let { cambiar(formatearFecha(fechaDesdeMilisegundos(it))) }
                        abierto = false
                    }, modifier = Modifier.testTag("confirmar_fecha")
                ) { Text("Confirmar") }
            },
            dismissButton = {
                TextButton(onClick = { abierto = false }, modifier = Modifier.testTag("cancelar_fecha")) {
                    Text("Cancelar")
                }
            }
        ) {
            DatePicker(state = selector, title = { Text("Fecha de atención", Modifier.padding(start = 24.dp, top = 16.dp, bottom = 12.dp)) },
                modifier = Modifier.testTag("calendario_fecha"))
        }
    }
}
