package cl.duoc.veterinaria.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import kotlinx.coroutines.flow.first

internal const val DURACION_ENTRADA = 220
internal const val DURACION_SALIDA = 160

internal fun esFormulario(ruta: String) = ruta.startsWith("Nueva") || ruta == "Nuevo dueño"

/** Espera el fin de la salida antes de sustituir la pantalla, sin temporizadores. */
@Composable
internal fun TransicionPantalla(destino: String, contenido: @Composable (String) -> Unit) {
    var actual by rememberSaveable { mutableStateOf(destino) }
    val visibilidad = remember { MutableTransitionState(false).apply { targetState = true } }
    val pantallas = rememberSaveableStateHolder()
    LaunchedEffect(destino) {
        if (actual != destino) {
            visibilidad.targetState = false
            snapshotFlow { visibilidad.isIdle && !visibilidad.currentState }.first { it }
            actual = destino
        }
        visibilidad.targetState = true
    }
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).testTag("transicion_pantalla")) {
        AnimatedVisibility(
            visibleState = visibilidad,
            enter = fadeIn(tween(DURACION_ENTRADA)),
            exit = fadeOut(tween(DURACION_SALIDA))
        ) {
            key(actual) {
                // Las secciones recuerdan su scroll. Al salir de un formulario se descarta
                // su borrador; rememberSaveable sí conserva el formulario activo al rotar.
                if (esFormulario(actual)) contenido(actual)
                else pantallas.SaveableStateProvider(actual) { contenido(actual) }
            }
        }
        if (actual != destino || !visibilidad.isIdle) {
            // Evita guardar dos veces o tocar una pantalla que ya está desapareciendo.
            Box(Modifier.matchParentSize().testTag("transicion_en_curso").pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false).consume()
                    while (true) {
                        val evento = awaitPointerEvent()
                        evento.changes.forEach { it.consume() }
                        if (evento.changes.none { it.pressed }) break
                    }
                }
            })
        }
    }
}
