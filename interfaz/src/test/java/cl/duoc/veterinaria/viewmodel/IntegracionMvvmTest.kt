package cl.duoc.veterinaria.viewmodel

import androidx.lifecycle.ViewModelStore
import cl.duoc.veterinaria.datos.RepositoriosLocales
import cl.duoc.veterinaria.modelo.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class IntegracionMvvmTest {
    private val dispatcher = StandardTestDispatcher()
    private val store = ViewModelStore()
    private lateinit var repos: RepositoriosLocales
    private lateinit var main: MainViewModel
    private lateinit var registro: RegistroViewModel
    private lateinit var consulta: ConsultaViewModel
    private val estado get() = registro.estado.value

    @Before fun preparar() {
        Dispatchers.setMain(dispatcher)
        repos = RepositoriosLocales()
        main = MainViewModel(repos.resumen)
        registro = RegistroViewModel(repos.clientes, repos.mascotas, repos.pedidos, repos.productos)
        consulta = ConsultaViewModel(repos.productos)
        store.put("main", main); store.put("registro", registro); store.put("consulta", consulta)
        completar()
    }
    @After fun terminar() { store.clear(); Dispatchers.resetMain() }
    private fun completar() { dispatcher.scheduler.advanceUntilIdle() }

    @Test fun registroActualizaListasYResumenDeOtroViewModel() {
        dueno()
        assertEquals(1, main.estado.value.resumen.totalClientes)
        assertEquals("Ana", estado.clientes.single().nombre)
        mascota()
        registro.abrirConsulta(1)
        registro.editarConsulta("fecha", "29/02/2028")
        registro.editarConsulta("motivo", "Control anual")
        registro.seleccionarServicio(2, true)
        assertEquals("40000.00", estado.consulta.total.toPlainString())
        assertTrue(registro.guardarConsulta())
        completar()
        assertEquals(1, main.estado.value.resumen.totalPedidos)
        assertEquals("29/02/2028", estado.consultas.single().fecha)
        assertEquals("40000.00", estado.consultas.single().total.toPlainString())
        registro.avanzarConsulta(1); completar()
        assertEquals(EstadoConsulta.EN_ATENCION, estado.consultas.single().estado)
        registro.avanzarConsulta(1); completar()
        assertEquals(EstadoConsulta.FINALIZADA, estado.consultas.single().estado)
        assertEquals(1, main.estado.value.resumen.totalPedidos)
        assertEquals(15, consulta.estado.value.catalogo.size)
    }

    @Test fun erroresDeDuenoSeMuestranJuntosYNoAlteranElResumen() {
        registro.abrirDueno()
        registro.editarDueno("telefono", "123")
        registro.editarDueno("correo", "ana@")
        assertFalse(registro.guardarDueno())
        assertEquals(setOf("nombre_dueno", "telefono", "correo"), estado.erroresCampos.keys)
        registro.editarDueno("telefono", "+56912345678")
        assertEquals(setOf("nombre_dueno", "correo"), estado.erroresCampos.keys)
        assertEquals(0, main.estado.value.resumen.totalClientes)
        dueno()
        assertTrue(estado.erroresCampos.isEmpty())
    }

    @Test fun duplicadoNoModificaDatosYElErrorSeLimpiaAlEditar() {
        dueno()
        registro.abrirDueno()
        registro.editarDueno("nombre_dueno", "Otra persona")
        registro.editarDueno("telefono", "+56912345678")
        registro.editarDueno("correo", "ANA@ejemplo.cl")
        assertFalse(registro.guardarDueno())
        assertEquals(setOf("correo"), estado.erroresCampos.keys)
        assertEquals("Ana", main.estado.value.resumen.ultimoCliente)
        registro.editarDueno("correo", "otra@ejemplo.cl")
        assertTrue(estado.erroresCampos.isEmpty())
        assertTrue(registro.guardarDueno()); completar()
        assertEquals(2, main.estado.value.resumen.totalClientes)
    }

    @Test fun mascotasInvalidasYDuplicadasNoSeInsertan() {
        dueno()
        registro.abrirMascota()
        registro.editarMascota("raza", "a".repeat(81))
        registro.editarMascota("edad", "41")
        assertFalse(registro.guardarMascota())
        assertEquals(setOf("nombre_mascota", "raza", "edad"), estado.erroresCampos.keys)
        mascota()
        registro.abrirMascota()
        registro.editarMascota("nombre_mascota", " luna ")
        registro.editarMascota("especie", "GATO")
        registro.editarMascota("edad", "3")
        assertFalse(registro.guardarMascota())
        assertEquals(setOf("nombre_mascota"), estado.erroresCampos.keys)
        assertEquals(1, main.estado.value.resumen.totalMascotas)
    }

    @Test fun consultaInvalidaConservaBorradorYNoRegistraPedido() {
        dueno(); mascota()
        registro.abrirConsulta(1)
        registro.editarConsulta("fecha", "29/02/2026")
        registro.seleccionarServicio(1, false)
        assertFalse(registro.guardarConsulta())
        assertEquals(setOf("fecha", "motivo", "servicios"), estado.erroresCampos.keys)
        assertEquals("29/02/2026", estado.consulta.fecha)
        assertEquals(0, main.estado.value.resumen.totalPedidos)
        assertTrue(repos.pedidos.obtenerTodos().isEmpty())
    }

    @Test fun abrirOtroFormularioDescartaElBorradorAnteriorAlVolver() {
        dueno(); mascota()
        registro.abrirConsulta(1)
        registro.editarConsulta("motivo", "Sin guardar")
        registro.seleccionarServicio(2, true)
        registro.abrirConsulta(1)
        assertEquals("", estado.consulta.motivo)
        assertEquals(listOf(1), estado.consulta.servicios)
        assertEquals("18000.00", estado.consulta.total.toPlainString())
        assertEquals(0, main.estado.value.resumen.totalPedidos)
    }

    @Test fun rafagaDeRegistrosNoMezclaRelacionesDeDistintasEmisiones() {
        // Varias escrituras antes de que los observadores procesen los cambios.
        repos.clientes.registrar("Ana", "+56912345678", "ana@ejemplo.cl")
        repos.mascotas.registrar(1, "Luna", Especie.GATO, "", "3")
        repos.pedidos.registrar(1, "29/02/2028", "Control", listOf(1))
        completar()
        assertEquals("Ana", estado.mascotas.single().dueno)
        assertEquals("Luna", estado.consultas.single().mascota)
        assertEquals(ResumenClinica(1, 1, "Ana", 1), main.estado.value.resumen)
    }

    @Test fun busquedaSinResultadosYLimpiezaNoAlteranElCatalogoCompleto() {
        val completo = consulta.estado.value.catalogo
        consulta.buscar("consulta")
        assertEquals(listOf(1, 4, 5, 6), consulta.estado.value.productos.map { it.id })
        consulta.buscar("laboratorio")
        assertEquals(listOf(10, 11), consulta.estado.value.productos.map { it.id })
        consulta.buscar("ecografia")
        assertEquals("Ecografía abdominal", consulta.estado.value.productos.single().nombre)
        consulta.buscar("no existe")
        assertTrue(consulta.estado.value.productos.isEmpty())
        assertEquals(completo, consulta.estado.value.catalogo)
        consulta.buscar("")
        assertEquals(completo, consulta.estado.value.productos)
    }

    private fun dueno() {
        registro.abrirDueno()
        registro.editarDueno("nombre_dueno", "Ana")
        registro.editarDueno("telefono", "+56912345678")
        registro.editarDueno("correo", "ana@ejemplo.cl")
        assertTrue(registro.guardarDueno()); completar()
    }
    private fun mascota() {
        registro.abrirMascota()
        registro.editarMascota("nombre_mascota", "Luna")
        registro.editarMascota("especie", "GATO")
        registro.editarMascota("edad", "3")
        assertTrue(registro.guardarMascota()); completar()
    }
}
