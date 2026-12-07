package cl.duoc.veterinaria

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.duoc.veterinaria.datos.RepositoriosLocales
import cl.duoc.veterinaria.ui.ClinicaApp
import cl.duoc.veterinaria.viewmodel.*
import cl.duoc.veterinaria.ui.theme.VeterinariaTheme
import kotlinx.coroutines.CompletableDeferred
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProgresoCargaTest {
    @get:Rule val app = createComposeRule()

    @Test fun indicadoresSeMuestranDuranteLaCargaYDesaparecenAlTerminar() {
        // La prueba decide cuándo responde el repositorio. No cambia los tiempos
        // de la app. El reloj detenido permite fotografiar los indicadores en
        // un fotograma intermedio, con el arco y el segmento de avance visibles.
        val catalogoListo = CompletableDeferred<Unit>()
        val resumenListo = CompletableDeferred<Unit>()
        var solicitudes = 0
        lateinit var main: MainViewModel
        lateinit var registro: RegistroViewModel
        lateinit var consulta: ConsultaViewModel
        val store = androidx.lifecycle.ViewModelStore()
        app.runOnUiThread {
            val repos = RepositoriosLocales {
                if (solicitudes++ == 0) catalogoListo.await() else resumenListo.await()
            }
            main = MainViewModel(repos.resumen)
            registro = RegistroViewModel(repos.clientes, repos.mascotas, repos.pedidos, repos.productos)
            consulta = ConsultaViewModel(repos.productos)
            store.put("main", main); store.put("registro", registro); store.put("consulta", consulta)
        }
        app.mainClock.autoAdvance = false
        try {
            app.setContent { VeterinariaTheme { ClinicaApp(main, registro, consulta) } }
            app.mainClock.advanceTimeBy(400)
            app.onNodeWithTag("cargando").assertIsDisplayed()
            app.onNodeWithTag("mensaje_carga").assertTextEquals("Cargando servicios veterinarios…")
            app.onNodeWithTag("abrir_menu").assertDoesNotExist()
            app.onNodeWithTag("inicio").assertDoesNotExist()
            capturar("s7_00_carga_controlada.png")

            app.mainClock.autoAdvance = true
            catalogoListo.complete(Unit)
            app.waitUntil(15_000) { app.onAllNodesWithTag("inicio").fetchSemanticsNodes().isNotEmpty() }
            app.onNodeWithTag("cargando").assertDoesNotExist()
            app.onNodeWithTag("mensaje_carga").assertDoesNotExist()
            app.onNodeWithTag("abrir_menu").assertIsDisplayed()
            capturar("s7_00_inicio_tras_carga.png")

            app.onNodeWithTag("inicio").performScrollToIndex(1)
            app.waitForIdle()
            app.mainClock.autoAdvance = false
            app.runOnUiThread { main.actualizarResumen() }
            app.mainClock.advanceTimeBy(600)
            app.onNodeWithTag("progreso_resumen").assertIsDisplayed()
            app.onNodeWithTag("mensaje_progreso_resumen").assertTextEquals("Generando resumen de la clínica…")
            app.onNodeWithTag("actualizar_resumen").assertIsNotEnabled()
            capturar("s7_03_progreso_resumen_controlado.png")

            app.mainClock.autoAdvance = true
            resumenListo.complete(Unit)
            app.waitUntil(15_000) { app.onAllNodesWithTag("progreso_resumen").fetchSemanticsNodes().isEmpty() }
            app.onNodeWithTag("actualizar_resumen").assertIsEnabled()
            app.onNodeWithTag("total_clientes").assertTextEquals("0")
            capturar("s7_04_resumen_controlado_completado.png")
        } finally {
            app.mainClock.autoAdvance = true
            catalogoListo.complete(Unit)
            resumenListo.complete(Unit)
            app.runOnUiThread { store.clear() }
        }
    }

    private fun capturar(nombre: String) {
        app.waitForIdle()
        android.os.SystemClock.sleep(150)
        guardarCaptura(nombre)
    }
}
