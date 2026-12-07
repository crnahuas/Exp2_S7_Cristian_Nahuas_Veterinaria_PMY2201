package cl.duoc.veterinaria.ui

import cl.duoc.veterinaria.viewmodel.*

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.collectLatest

@Composable
fun ClinicaApp(main: MainViewModel, registro: RegistroViewModel, consulta: ConsultaViewModel) {
    val inicio by main.estado.collectAsState()
    val estado by registro.estado.collectAsState()
    val catalogo by consulta.estado.collectAsState()
    var ruta by rememberSaveable { mutableStateOf("Inicio") }
    val avisos = remember { SnackbarHostState() }
    val etiquetaNavegacion = if (LocalConfiguration.current.screenWidthDp < 380)
        MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelMedium
    fun navegar(destino: String) {
        avisos.currentSnackbarData?.dismiss()
        registro.limpiarError()
        main.limpiarError()
        when (destino) {
            "Nuevo dueño" -> registro.abrirDueno()
            "Nueva mascota" -> registro.abrirMascota()
        }
        ruta = destino
    }
    fun agendar(id: Int = 0) { registro.abrirConsulta(id); navegar("Nueva consulta") }
    LaunchedEffect(registro) { registro.avisos.collectLatest { avisos.showSnackbar(it) } }
    val destino = when {
        catalogo.cargando -> "Carga"
        catalogo.error != null -> "Error"
        else -> ruta
    }
    TransicionPantalla(destino) { mostrada ->
        val formulario = esFormulario(mostrada)
        val disponible = mostrada != "Carga" && mostrada != "Error"
        fun volver() {
            navegar(when (mostrada) {
                "Nuevo dueño" -> "Dueños"
                "Nueva mascota" -> "Mascotas"
                "Nueva consulta" -> "Consultas"
                else -> "Inicio"
            })
        }
        BackHandler(enabled = disponible && mostrada != "Inicio") { volver() }
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = { Cabecera(formulario, ::volver, if (disponible) ::navegar else null) },
            snackbarHost = {
                SnackbarHost(avisos) { aviso ->
                    Snackbar(action = {
                        TextButton(onClick = { aviso.dismiss() }, modifier = Modifier.testTag("cerrar_aviso"),
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.inversePrimary)) {
                            Text("Cerrar")
                        }
                    }) { Text(aviso.visuals.message) }
                }
            },
            bottomBar = {
                if (!formulario && disponible) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
                        destinosPrincipales.forEach { (nombre, icono) ->
                            NavigationBarItem(
                                modifier = Modifier.testTag("nav_$nombre"), selected = mostrada == nombre,
                                onClick = { navegar(nombre) },
                                icon = { Icon(painterResource(icono), null, Modifier.size(24.dp)) },
                                label = { Text(nombre, style = etiquetaNavegacion, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                            )
                        }
                    }
                }
            }
        ) { padding ->
            val contenido = Modifier.fillMaxSize().padding(padding)
            when (mostrada) {
                "Carga" -> PantallaCarga("Cargando servicios veterinarios…", contenido)
                "Error" -> Column(contenido.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(catalogo.error.orEmpty(), Modifier.testTag("error_carga"))
                    Button(onClick = consulta::cargar) { Text("Reintentar") }
                }
                "Inicio" -> Inicio(inicio, catalogo.catalogo, estado.mascotas.isNotEmpty(), contenido, { navegar("Nuevo dueño") }, { agendar() }, main::actualizarResumen)
                "Dueños" -> Duenos(estado, contenido) { navegar("Nuevo dueño") }
                "Mascotas" -> Mascotas(estado, contenido, { navegar("Nueva mascota") }, ::agendar)
                "Servicios" -> Servicios(catalogo, estado.mascotas.isNotEmpty(), contenido, consulta::buscar) { agendar() }
                "Consultas" -> Consultas(estado, contenido, { agendar() }, registro::avanzarConsulta)
                "Nuevo dueño" -> FormularioDueno(estado, contenido.imePadding(), registro::editarDueno) {
                    if (registro.guardarDueno()) navegar("Dueños")
                }
                "Nueva mascota" -> FormularioMascota(estado, contenido.imePadding(), registro::editarMascota) {
                    if (registro.guardarMascota()) navegar("Mascotas")
                }
                "Nueva consulta" -> FormularioConsulta(estado, catalogo.catalogo, contenido.imePadding(),
                    registro::editarConsulta, registro::seleccionarServicio) {
                    if (registro.guardarConsulta()) navegar("Consultas")
                }
            }
        }
    }
}
