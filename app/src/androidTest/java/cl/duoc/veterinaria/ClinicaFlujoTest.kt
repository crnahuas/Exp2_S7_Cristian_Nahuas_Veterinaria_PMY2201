package cl.duoc.veterinaria

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.espresso.Espresso.closeSoftKeyboard
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ClinicaFlujoTest {
    @get:Rule val app = createAndroidComposeRule<MainActivity>()

    @Test fun cargaInicialTerminaConResumenVacio() {
        // La espera es breve: la captura se toma solo si el estado aún está visible.
        if (runCatching { app.onNodeWithTag("cargando").isDisplayed() }.getOrDefault(false)) {
            capturar("00_carga.png")
        }
        esperarInicio()
        resumen("0", "0", "Sin clientes registrados")
        capturar("02_resumen_inicial.png")
    }

    @Test fun dueñosMascotasYConsultasSeActualizanYConservanAlRotar() {
        esperarInicio()
        nuevoDueno("Ana", "ana@ejemplo.cl")
        capturar("03_duenos.png")
        app.onNodeWithTag("nav_Inicio").performClick()
        resumen("1", "0", "Ana")
        nuevaMascota("Luna", 1, "Gato", "3")
        app.onNodeWithText("Dueño: Ana").assertIsDisplayed()
        capturar("04_mascotas.png")
        nuevaConsulta(1, "Control anual", true)
        app.onNodeWithTag("estado_1").assertTextEquals("Programada")
        capturar("05_consulta_registrada.png")
        nuevoDueno("Bruno", "bruno@ejemplo.cl")
        nuevaMascota("Toby", 2, "Perro", "5")
        nuevaConsulta(2, "Revisión general", false)
        app.onNodeWithTag("lista_consultas").performScrollToIndex(0)
        capturar("06_consultas.png")
        app.onNodeWithTag("lista_consultas").performScrollToNode(hasTestTag("consulta_1"))
        app.onNodeWithTag("avanzar_1").performScrollTo().performClick()
        app.onNodeWithTag("estado_1").assertTextEquals("En atención")
        app.waitUntil(5_000) { app.onAllNodesWithTag("cerrar_aviso").fetchSemanticsNodes().isNotEmpty() }
        app.onNodeWithTag("cerrar_aviso").performClick()
        app.onNodeWithTag("avanzar_1").performScrollTo().performClick()
        app.onNodeWithTag("estado_1").assertTextEquals("Finalizada")
        capturar("07_consulta_finalizada.png")
        app.onNodeWithTag("nav_Inicio").performClick()
        resumen("2", "2", "Bruno")
        app.onNodeWithTag("total_mascotas").assertTextEquals("2 mascotas registradas")
        capturar("08_resumen_actualizado.png")
        capturar("09_antes_rotacion.png")
        try {
            app.runOnIdle { app.activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE }
            app.waitUntil(15_000) { app.activity.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE }
            resumen("2", "2", "Bruno")
            android.os.SystemClock.sleep(1_500)
            capturar("10_despues_rotacion.png")
            app.activityRule.scenario.recreate()
            resumen("2", "2", "Bruno")
        } finally {
            app.runOnIdle { app.activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT }
            app.waitUntil(15_000) { app.activity.resources.configuration.orientation == Configuration.ORIENTATION_PORTRAIT }
        }
    }

    @Test fun formulariosInvalidosNoRegistranDatos() {
        esperarInicio()
        app.onNodeWithTag("nav_Mascotas").performClick()
        app.onNodeWithText("Registrar mascota").assertIsNotEnabled()
        app.onNodeWithTag("nav_Dueños").performClick()
        app.onNodeWithText("Registrar dueño").performClick()
        guardar("dueno")
        app.onNodeWithTag("error_nombre_dueno", useUnmergedTree = true).performScrollTo().assertTextContains("nombre", substring = true)
        app.onNodeWithTag("error_telefono", useUnmergedTree = true).performScrollTo().assertExists()
        app.onNodeWithTag("error_correo", useUnmergedTree = true).performScrollTo().assertExists()
        capturar("12_validaciones_dueno.png")
        campo("nombre_dueno", "Ana")
        campo("telefono", "+56912345678")
        campo("correo", "ana@")
        closeSoftKeyboard()
        guardar("dueno")
        app.onNodeWithTag("error_correo", useUnmergedTree = true).performScrollTo().assertTextContains("correo", substring = true)
        app.onNodeWithTag("volver").performClick()
        app.onNodeWithTag("nav_Inicio").performClick()
        resumen("0", "0", "Sin clientes registrados")
    }

    @Test fun cancelarConsultaNoIncrementaElResumen() {
        esperarInicio()
        nuevoDueno("Ana", "ana@ejemplo.cl")
        nuevaMascota("Luna", 1, "Gato", "3")
        app.onNodeWithTag("agendar_1").performClick()
        campo("motivo", "Control anual")
        closeSoftKeyboard()
        app.onNodeWithTag("volver").performClick()
        app.onNodeWithTag("nav_Inicio").performClick()
        resumen("1", "0", "Ana")
    }

    @Test fun calendarioConfirmaCancelaYConservaElFormularioAlRecrear() {
        esperarInicio()
        nuevoDueno("Ana", "ana@ejemplo.cl")
        nuevaMascota("Luna", 1, "Gato", "3")
        app.onNodeWithTag("agendar_1").performClick()
        campo("fecha", "23/11/2026")
        campo("motivo", "Control desde calendario")
        closeSoftKeyboard()
        app.onNodeWithTag("abrir_calendario").performScrollTo().performClick()
        app.onNodeWithTag("calendario_fecha").assertExists()
        capturar("13_calendario_abierto.png")
        app.onNode(hasAnyAncestor(hasTestTag("calendario_fecha")) and hasText("15", substring = true) and hasClickAction()).performClick()
        app.activityRule.scenario.recreate()
        app.onNodeWithTag("calendario_fecha").assertExists()
        capturar("13_selector_fecha.png")
        app.onNodeWithTag("confirmar_fecha").performClick()
        app.onNodeWithTag("campo_fecha").assertTextContains("15/11/2026", substring = true)
        app.onNodeWithTag("campo_motivo").assertTextContains("Control desde calendario", substring = true)
        app.onNodeWithTag("abrir_calendario").performClick()
        app.onNode(hasAnyAncestor(hasTestTag("calendario_fecha")) and hasText("16", substring = true) and hasClickAction()).performClick()
        app.onNodeWithTag("cancelar_fecha").performClick()
        app.onNodeWithTag("campo_fecha").assertTextContains("15/11/2026", substring = true)
        guardar("consulta")
        app.onNodeWithText("CONSULTA #1 · 15/11/2026").assertExists()
    }

    @Test fun erroresDeMascotaYConsultaSeMuestranJuntoALosCampos() {
        esperarInicio()
        nuevoDueno("Ana", "ana@ejemplo.cl")
        app.onNodeWithTag("nav_Mascotas").performClick()
        app.onNodeWithText("Registrar mascota").performClick()
        campo("edad", "41")
        closeSoftKeyboard()
        guardar("mascota")
        app.onNodeWithTag("error_nombre_mascota", useUnmergedTree = true).performScrollTo().assertExists()
        app.onNodeWithTag("error_edad", useUnmergedTree = true).performScrollTo().assertExists()
        campo("nombre_mascota", "Luna")
        campo("edad", "3")
        closeSoftKeyboard()
        guardar("mascota")
        app.onNodeWithTag("agendar_1").performClick()
        campo("fecha", "31/02/2026")
        closeSoftKeyboard()
        app.onNodeWithTag("servicio_1").performScrollTo().performClick()
        guardar("consulta")
        app.onNodeWithTag("error_fecha", useUnmergedTree = true).performScrollTo().assertExists()
        app.onNodeWithTag("error_motivo", useUnmergedTree = true).performScrollTo().assertExists()
        app.onNodeWithTag("error_servicios", useUnmergedTree = true).performScrollTo().assertExists()
        app.activityRule.scenario.recreate()
        app.onNodeWithTag("error_fecha", useUnmergedTree = true).performScrollTo().assertExists()
        app.onNodeWithTag("campo_fecha").assertTextContains("31/02/2026", substring = true)
        capturar("14_validaciones_consulta.png")
        app.onNodeWithTag("volver").performClick()
        app.onNodeWithTag("nav_Inicio").performClick()
        resumen("1", "0", "Ana")
    }

    @Test fun menuSuperiorNavegaYCierraSinDuplicarPantallas() {
        esperarInicio()
        val destinos = listOf("Dueños" to "lista_duenos", "Mascotas" to "lista_mascotas",
            "Servicios" to "lista_servicios", "Consultas" to "lista_consultas", "Inicio" to "inicio")
        app.onNodeWithTag("abrir_menu").performClick()
        app.onNodeWithTag("menu_principal").assertIsDisplayed()
        capturar("s7_01_menu_principal.png")
        androidx.test.espresso.Espresso.pressBack()
        app.onNodeWithTag("menu_principal").assertDoesNotExist()
        app.onNodeWithTag("inicio").assertExists()
        destinos.forEach { (opcion, pantalla) ->
            app.onNodeWithTag("abrir_menu").performClick()
            app.onNodeWithTag("menu_$opcion").performClick()
            app.onNodeWithTag(pantalla).assertExists()
            app.onNodeWithTag("menu_principal").assertDoesNotExist()
        }
        app.onNodeWithTag("abrir_menu").performClick()
        app.onNodeWithTag("menu_Inicio").performClick()
        app.onAllNodesWithTag("inicio").assertCountEquals(1)
        app.onNodeWithTag("nav_Servicios").performClick()
        app.onNodeWithText("Consulta general").assertExists()
        app.onNodeWithTag("lista_servicios").performScrollToNode(hasTestTag("catalogo_3"))
        capturar("s7_02_servicios.png")
        // La lista crea las filas visibles; llegar al botón aunque el catálogo crezca.
        app.onNodeWithTag("lista_servicios").performScrollToNode(hasTestTag("agendar_desde_servicios"))
        app.onNodeWithTag("agendar_desde_servicios").assertIsNotEnabled()
    }

    @Test fun progresoDelResumenSeOcultaYConservaRegistrosAlRecrear() {
        esperarInicio()
        nuevoDueno("Ana", "ana@ejemplo.cl")
        app.onNodeWithTag("nav_Inicio").performClick()
        app.onNodeWithTag("actualizar_resumen").performScrollTo().performClick()
        app.onNodeWithTag("progreso_resumen").assertExists()
        app.onNodeWithTag("mensaje_progreso_resumen").assertTextEquals("Generando resumen de la clínica…")
        app.onNodeWithTag("actualizar_resumen").assertIsNotEnabled()
        capturar("s7_03_progreso_resumen.png")
        app.activityRule.scenario.recreate()
        esperarInicio()
        app.waitUntil(10_000) { app.onAllNodesWithTag("progreso_resumen").fetchSemanticsNodes().isEmpty() }
        app.onNodeWithTag("actualizar_resumen").performScrollTo().assertIsEnabled()
        resumen("1", "0", "Ana")
        capturar("s7_04_resumen_completado.png")
    }

    @Test fun transicionConservaLaSalidaHastaTerminarYPresentaElDestino() {
        esperarInicio()
        app.onNodeWithTag("inicio").performScrollToIndex(0)
        capturar("s7_05_antes_fade.png")
        app.mainClock.autoAdvance = false
        try {
            app.onNodeWithTag("nav_Dueños").performClick()
            app.mainClock.advanceTimeBy(80)
            app.onNodeWithTag("inicio").assertExists()
            app.onNodeWithTag("lista_duenos").assertDoesNotExist()
            app.onNodeWithTag("transicion_en_curso").assertExists()
            app.onNodeWithTag("nav_Mascotas").performClick() // El toque durante la salida se bloquea.
            capturar("s7_06_fade_out.png")
            app.mainClock.advanceTimeBy(128)
            app.waitForIdle()
            app.mainClock.advanceTimeBy(80)
            app.onNodeWithTag("lista_duenos").assertExists()
            app.onNodeWithTag("inicio").assertDoesNotExist()
            capturar("s7_07_fade_in.png")
            app.mainClock.advanceTimeBy(500)
            app.onNodeWithTag("transicion_en_curso").assertDoesNotExist()
            app.onNodeWithTag("lista_duenos").assertIsDisplayed()
            capturar("s7_08_despues_fade.png")
        } finally {
            app.mainClock.autoAdvance = true
        }
    }

    @Test fun consultaDeServiciosReflejaBusquedaYConservaEstadoAlRecrear() {
        esperarInicio()
        app.onNodeWithTag("nav_Servicios").performClick()
        app.onNodeWithTag("buscar_servicio").performTextReplacement("consulta")
        closeSoftKeyboard()
        app.onNodeWithTag("resumen_busqueda").assertTextEquals("4 de 15 servicios")
        app.onNodeWithTag("catalogo_1").assertExists()
        app.onNodeWithTag("catalogo_2").assertDoesNotExist()
        capturar("s7_15_busqueda_servicios.png")
        app.activityRule.scenario.recreate()
        app.onNodeWithTag("buscar_servicio").assertTextContains("consulta", substring = true)
        app.onNodeWithTag("resumen_busqueda").assertTextEquals("4 de 15 servicios")
        app.onNodeWithTag("buscar_servicio").performTextReplacement("laboratorio")
        closeSoftKeyboard()
        app.onNodeWithTag("resumen_busqueda").assertTextEquals("2 de 15 servicios")
        app.onNodeWithTag("catalogo_10").assertExists()
        app.onNodeWithTag("catalogo_1").assertDoesNotExist()
        capturar("s7_17_busqueda_descripcion.png")
        app.onNodeWithTag("buscar_servicio").performTextReplacement("ecografia")
        closeSoftKeyboard()
        app.onNodeWithTag("resumen_busqueda").assertTextEquals("1 de 15 servicios")
        app.onNodeWithTag("catalogo_12").assertExists()
        capturar("s7_18_busqueda_sin_tilde.png")
        app.onNodeWithTag("buscar_servicio").performTextReplacement("sin coincidencias")
        closeSoftKeyboard()
        app.onNodeWithTag("resumen_busqueda").assertTextEquals("0 de 15 servicios")
        app.onNodeWithText("No hay servicios que coincidan").assertExists()
        app.onNodeWithTag("catalogo_12").assertDoesNotExist()
        capturar("s7_16_busqueda_vacia.png")
        app.onNodeWithTag("buscar_servicio").performTextReplacement("")
        closeSoftKeyboard()
        app.onNodeWithTag("resumen_busqueda").assertTextEquals("15 de 15 servicios")
        capturar("s7_19_catalogo_completo.png")
        app.onNodeWithTag("lista_servicios").performScrollToNode(hasTestTag("catalogo_15"))
        app.onNodeWithTag("catalogo_15").assertExists()
    }

    @Test fun nuevosServiciosSeSeleccionanYActualizanElPedidoYElResumen() {
        esperarInicio()
        nuevoDueno("Ana", "ana@ejemplo.cl")
        nuevaMascota("Luna", 1, "Gato", "3")
        app.onNodeWithTag("agendar_1").performClick()
        campo("fecha", "23/11/2026")
        campo("motivo", "Revisión y cuidado")
        closeSoftKeyboard()
        app.onNodeWithTag("servicio_15").performScrollTo().performClick()
        app.onNodeWithTag("total_consulta").performScrollTo().assertTextContains("26.000", substring = true)
        capturar("s7_20_nuevo_servicio_seleccionado.png")
        guardar("consulta")
        app.onNodeWithTag("lista_consultas").assertExists()
        app.onNodeWithText("Consulta general, Corte de uñas").assertExists()
        app.onNodeWithTag("nav_Inicio").performClick()
        resumen("1", "1", "Ana")
    }

    private fun esperarInicio() { app.waitUntil(15_000) { app.onAllNodesWithTag("inicio").fetchSemanticsNodes().isNotEmpty() } }
    private fun nuevoDueno(nombre: String, correo: String) {
        app.onNodeWithTag("nav_Dueños").performClick()
        app.onNodeWithText("Registrar dueño").performClick()
        campo("nombre_dueno", nombre)
        campo("telefono", "+56912345678")
        campo("correo", correo)
        closeSoftKeyboard()
        guardar("dueno")
        app.onNodeWithTag("lista_duenos").assertExists()
    }
    private fun nuevaMascota(nombre: String, dueno: Int, especie: String, edad: String) {
        app.onNodeWithTag("nav_Mascotas").performClick()
        app.onNodeWithText("Registrar mascota").performClick()
        app.onNodeWithTag("dueno_selector").performClick()
        app.onNodeWithTag("dueno_selector_$dueno").performClick()
        campo("nombre_mascota", nombre)
        app.onNodeWithText(especie).performScrollTo().performClick()
        campo("raza", "Mestiza")
        campo("edad", edad)
        closeSoftKeyboard()
        guardar("mascota")
        app.onNodeWithTag("lista_mascotas").assertExists()
    }
    private fun nuevaConsulta(mascota: Int, motivo: String, vacuna: Boolean) {
        app.onNodeWithTag("nav_Consultas").performClick()
        app.onNodeWithText("Agendar consulta").performClick()
        app.onNodeWithTag("mascota_selector").performClick()
        app.onNodeWithTag("mascota_selector_$mascota").performClick()
        campo("fecha", "23/11/2026")
        campo("motivo", motivo)
        closeSoftKeyboard()
        if (vacuna) app.onNodeWithTag("servicio_2").performScrollTo().performClick()
        app.onNodeWithTag("total_consulta").performScrollTo().assertTextContains(if (vacuna) "40.000" else "18.000", substring = true)
        capturar("11_formulario_consulta.png")
        guardar("consulta")
        app.onNodeWithTag("lista_consultas").assertExists()
    }
    private fun campo(id: String, texto: String) { app.onNodeWithTag("campo_$id").performScrollTo().performTextReplacement(texto) }
    private fun guardar(tipo: String) { app.onNodeWithTag("guardar_$tipo").performScrollTo().performClick() }
    private fun resumen(clientes: String, pedidos: String, ultimo: String) {
        app.onNodeWithTag("inicio").performScrollToIndex(1)
        app.onNodeWithTag("total_clientes").performScrollTo().assertTextEquals(clientes)
        app.onNodeWithTag("total_pedidos").assertTextEquals(pedidos)
        app.onNodeWithTag("ultimo_cliente").performScrollTo().assertTextEquals(ultimo)
    }
    private fun capturar(nombre: String) {
        app.waitForIdle()
        // Espera también a que SurfaceFlinger presente el último fotograma de Compose.
        android.os.SystemClock.sleep(500)
        guardarCaptura(nombre)
    }
}
