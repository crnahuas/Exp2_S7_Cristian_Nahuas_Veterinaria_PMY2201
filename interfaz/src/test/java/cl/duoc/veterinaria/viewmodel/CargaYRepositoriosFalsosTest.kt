package cl.duoc.veterinaria.viewmodel

import androidx.lifecycle.ViewModelStore
import cl.duoc.veterinaria.datos.RepositoriosLocales
import cl.duoc.veterinaria.modelo.Producto
import cl.duoc.veterinaria.modelo.ResumenClinica
import cl.duoc.veterinaria.repositorio.ProductoRepositorio
import cl.duoc.veterinaria.repositorio.ResumenRepositorio
import java.math.BigDecimal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CargaYRepositoriosFalsosTest {
    private val dispatcher = StandardTestDispatcher()
    private val store = ViewModelStore()
    @Before fun preparar() { Dispatchers.setMain(dispatcher) }
    @After fun terminar() { store.clear(); Dispatchers.resetMain() }
    private fun completar() { dispatcher.scheduler.advanceUntilIdle() }

    @Test fun catalogoEsperaUnaSolaCargaYPermiteReintentarTrasError() {
        var llamadas = 0
        var falla = true
        val repos = RepositoriosLocales { llamadas++; delay(1_200); if (falla) error("Fallo controlado") }
        val vm = ConsultaViewModel(repos.productos)
        store.put("consulta", vm)
        vm.cargar(); vm.cargar()
        dispatcher.scheduler.advanceTimeBy(1_199)
        assertTrue(vm.estado.value.cargando)
        completar()
        assertEquals(1, llamadas)
        assertFalse(vm.estado.value.cargando)
        assertNotNull(vm.estado.value.error)
        falla = false
        vm.cargar(); completar()
        assertEquals(2, llamadas)
        assertNull(vm.estado.value.error)
        assertEquals(15, vm.estado.value.productos.size)
    }

    @Test fun resumenConRepositorioFalsoConservaDatosDuranteErrorYSeRecupera() {
        val repositorio = ResumenFalso()
        val vm = MainViewModel(repositorio)
        store.put("main", vm)
        completar()
        repositorio.cambios.value = ResumenClinica(2, 1, "Bruno", 1)
        completar()
        vm.actualizarResumen(); vm.actualizarResumen()
        assertTrue(vm.estado.value.actualizando)
        assertEquals(2, vm.estado.value.resumen.totalClientes)
        completar()
        assertEquals(1, repositorio.llamadas)
        assertFalse(vm.estado.value.actualizando)
        assertNull(vm.estado.value.mensajeProgreso)
        assertNotNull(vm.estado.value.error)
        assertEquals("Bruno", vm.estado.value.resumen.ultimoCliente)
        repositorio.falla = false
        vm.actualizarResumen(); completar()
        assertNull(vm.estado.value.error)
    }

    @Test fun consultaAceptaOtraImplementacionSinCambiarElViewModel() {
        val producto = Producto(90, "Servicio de prueba", "", BigDecimal("1000.00"))
        val falso = object : ProductoRepositorio {
            override fun obtener(id: Int) = producto
            override suspend fun cargarCatalogo() = listOf(producto)
            override fun buscar(texto: String, catalogo: List<Producto>) = if (texto == "sin resultados") emptyList() else catalogo
            override fun cotizar(ids: List<Int>) = BigDecimal.ZERO
        }
        val vm = ConsultaViewModel(falso)
        store.put("consulta", vm)
        completar()
        assertEquals(90, vm.estado.value.productos.single().id)
        vm.buscar("sin resultados")
        assertTrue(vm.estado.value.productos.isEmpty())
    }

    @Test fun unRegistroDuranteActualizacionNoSePierdeAlCompletarResumen() {
        val repos = RepositoriosLocales { delay(100) }
        val vm = MainViewModel(repos.resumen)
        store.put("main", vm)
        completar()
        vm.actualizarResumen()
        repos.clientes.registrar("Ana", "+56912345678", "ana@ejemplo.cl")
        completar()
        assertEquals(1, vm.estado.value.resumen.totalClientes)
        assertFalse(vm.estado.value.actualizando)
    }

    private class ResumenFalso : ResumenRepositorio {
        override val cambios = MutableStateFlow(ResumenClinica())
        var falla = true
        var llamadas = 0
        override fun obtener() = cambios.value
        override suspend fun actualizar(): ResumenClinica {
            llamadas++
            delay(100)
            if (falla) error("Fallo controlado")
            return obtener()
        }
    }
}
