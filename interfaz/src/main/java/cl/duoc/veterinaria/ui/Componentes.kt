package cl.duoc.veterinaria.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import cl.duoc.veterinaria.interfaz.R

@Composable internal fun Cabecera(volver: Boolean, alVolver: () -> Unit, navegar: ((String) -> Unit)? = null) {
    Surface(color = MaterialTheme.colorScheme.background) {
        Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            if (volver) TextButton(onClick = alVolver, modifier = Modifier.testTag("volver")) { Text("‹ Volver") }
            else IconoMascota(42)
            Column(Modifier.weight(1f)) {
                Text("Clínica Veterinaria", style = MaterialTheme.typography.titleLarge)
                if (!volver) Text("Dueños, mascotas y consultas", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (!volver && navegar != null) MenuPrincipal(navegar)
        }
    }
}

@Composable internal fun IconoMascota(tamano: Int) {
    Box(Modifier.size(tamano.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
        Icon(painterResource(R.drawable.ic_mascota), null, Modifier.size((tamano * .6f).dp), tint = MaterialTheme.colorScheme.primary)
    }
}

@Composable internal fun Selector(etiqueta: String, id: String, opciones: List<Pair<Int, String>>, seleccionado: Int, error: String? = null, cambiar: (Int) -> Unit) {
    var abierto by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(etiqueta, style = MaterialTheme.typography.labelLarge)
        OutlinedButton(onClick = { abierto = true }, modifier = Modifier.fillMaxWidth().testTag(id), shape = RoundedCornerShape(12.dp)) {
            Text(opciones.find { it.first == seleccionado }?.second ?: "Seleccionar", Modifier.weight(1f))
            Text("⌄")
        }
        ErrorCampoTexto(id, error)
        DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            opciones.forEach { (clave, nombre) ->
                DropdownMenuItem(text = { Text(nombre) }, onClick = { cambiar(clave); abierto = false }, modifier = Modifier.testTag("${id}_$clave"))
            }
        }
    }
}

@Composable internal fun Formulario(modifier: Modifier, contenido: @Composable ColumnScope.() -> Unit) {
    Column(modifier.verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        contenido()
        Spacer(Modifier.height(24.dp))
    }
}
@Composable internal fun Campo(etiqueta: String, id: String, valor: String, cambiar: (String) -> Unit, teclado: KeyboardType = KeyboardType.Text, ayuda: String? = null, error: String? = null,
    iconoFinal: (@Composable () -> Unit)? = null) {
    OutlinedTextField(value = valor, onValueChange = cambiar, label = { Text(etiqueta) }, singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("campo_$id"), shape = RoundedCornerShape(12.dp),
        keyboardOptions = KeyboardOptions(keyboardType = teclado), isError = error != null, trailingIcon = iconoFinal,
        supportingText = if (error != null) ({ ErrorCampoTexto(id, error) }) else ayuda?.let { { Text(it) } })
}
@Composable internal fun Titulo(titulo: String, descripcion: String) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(titulo, style = MaterialTheme.typography.headlineLarge)
        Text(descripcion, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
@Composable internal fun Tarjeta(modifier: Modifier = Modifier, contenido: @Composable ColumnScope.() -> Unit) {
    Surface(modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = contenido)
    }
}
@Composable internal fun Vacio(titulo: String, detalle: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        IconoMascota(64)
        Text(titulo, style = MaterialTheme.typography.titleMedium)
        Text(detalle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
@Composable internal fun ErrorFormulario(error: String?) {
    if (error != null) Text(error, Modifier.testTag("error_formulario"), color = MaterialTheme.colorScheme.error)
}
@Composable internal fun NotaSesion() {
    Text("Los datos se mantienen durante esta sesión, incluso al girar la pantalla.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable internal fun ErrorCampoTexto(campo: String, error: String?) {
    if (error != null) Text(error, Modifier.testTag("error_$campo"),
        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
}
