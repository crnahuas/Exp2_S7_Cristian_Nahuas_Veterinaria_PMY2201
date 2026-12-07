package cl.duoc.veterinaria

import cl.duoc.veterinaria.datos.RepositoriosLocales
import cl.duoc.veterinaria.modelo.*
import java.math.BigDecimal
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class RepositoriosLocalesTest {
    private fun dueno(repo: RepositoriosLocales) = repo.clientes.registrar("Ana", "+56 9 1234 5678", "ana@ejemplo.cl")
    private fun mascota(repo: RepositoriosLocales): Mascota {
        val cliente = dueno(repo)
        return repo.mascotas.registrar(cliente.id, "Luna", Especie.GATO, "Mestiza", "3")
    }

    @Test fun `catalogo carga sin crear registros`() = runTest {
        val repo = RepositoriosLocales()
        val catalogo = repo.productos.cargarCatalogo()
        assertEquals(15, catalogo.size)
        assertEquals(catalogo.size, catalogo.map { it.id }.distinct().size)
        assertEquals(ResumenClinica(), repo.resumen.obtener())
    }

    @Test fun `busqueda encuentra grupos descripciones y nombres sin tildes`() = runTest {
        val repo = RepositoriosLocales()
        val catalogo = repo.productos.cargarCatalogo()
        assertEquals(listOf(1, 4, 5, 6), repo.productos.buscar("  CONSULTA  ", catalogo).map { it.id })
        assertEquals(listOf(10, 11), repo.productos.buscar("laboratorio", catalogo).map { it.id })
        assertEquals(listOf(12), repo.productos.buscar("ecografia", catalogo).map { it.id })
        assertEquals(listOf(12, 13), repo.productos.buscar("imagenes", catalogo).map { it.id })
        assertTrue(repo.productos.buscar("sin coincidencias", catalogo).isEmpty())
        assertEquals(catalogo, repo.productos.buscar("   ", catalogo))
        assertEquals(15, catalogo.size)
    }

    @Test fun `nuevos servicios se cotizan y se guardan en el pedido`() {
        val repo = RepositoriosLocales()
        val luna = mascota(repo)
        val pedido = repo.pedidos.registrar(luna.id, "23/11/2026", "Higiene", listOf(14, 15, 15))
        assertEquals(listOf("Limpieza dental", "Corte de uñas"), pedido.servicios.map { it.nombre })
        assertEquals(BigDecimal("53000.00"), pedido.total)
        assertEquals(pedido.total, repo.productos.cotizar(listOf(14, 15)))
        assertEquals(1, repo.resumen.obtener().totalPedidos)
    }

    @Test fun `dueños repetidos no cambian conteo ni ultimo cliente`() {
        val repo = RepositoriosLocales()
        val ana = dueno(repo)
        repo.clientes.registrar("Bruno", "+56987654321", "bruno@ejemplo.cl")
        assertSame(ana, repo.clientes.registrar("ANA", "+56912345678", "ANA@EJEMPLO.CL"))
        assertEquals(ResumenClinica(2, 0, "Bruno", 0), repo.resumen.obtener())
    }

    @Test fun `correo compartido con otros datos no sustituye dueño existente`() {
        val repo = RepositoriosLocales()
        val ana = dueno(repo)
        assertThrows<IllegalArgumentException> { repo.clientes.registrar("Otra persona", "+56911111111", ana.correo) }
        assertEquals("Ana", repo.clientes.obtenerTodos().single().nombre)
    }

    @Test fun `mascota requiere dueño y edad valida sin dejar registros parciales`() {
        val repo = RepositoriosLocales()
        assertThrows<IllegalArgumentException> { repo.mascotas.registrar(99, "Luna", Especie.GATO, "", "3") }
        val cliente = dueno(repo)
        assertThrows<IllegalArgumentException> { repo.mascotas.registrar(cliente.id, "Luna", Especie.GATO, "", "-1") }
        assertTrue(repo.mascotas.obtenerTodos().isEmpty())
        assertEquals(1, repo.resumen.obtener().totalClientes)
    }

    @Test fun `ficha duplicada no se registra dos veces`() {
        val repo = RepositoriosLocales()
        val luna = mascota(repo)
        assertThrows<IllegalArgumentException> { repo.mascotas.registrar(luna.clienteId, "LUNA", Especie.GATO, "", "3") }
        assertEquals(1, repo.resumen.obtener().totalMascotas)
    }

    @Test fun `consulta vincula mascota dueño y servicios con costo correcto`() {
        val repo = RepositoriosLocales()
        val luna = mascota(repo)
        val pedido = repo.pedidos.registrar(luna.id, "23/11/2026", "Control anual", listOf(1, 2, 2))
        assertEquals(luna.clienteId, pedido.clienteId)
        assertEquals(luna.id, pedido.mascotaId)
        assertEquals(2, pedido.servicios.size)
        assertEquals(BigDecimal("40000.00"), pedido.total)
        assertEquals(ResumenClinica(1, 1, "Ana", 1), repo.resumen.obtener())
    }

    @Test fun `consulta invalida no incrementa pedidos`() {
        val repo = RepositoriosLocales()
        val luna = mascota(repo)
        assertThrows<ErroresRegistro> { repo.pedidos.registrar(luna.id, "30/02/2026", "Control", listOf(1)) }
        assertThrows<IllegalArgumentException> { repo.pedidos.registrar(luna.id, "23/11/2026", "", listOf(1)) }
        assertThrows<IllegalArgumentException> { repo.pedidos.registrar(luna.id, "23/11/2026", "Control", emptyList()) }
        assertThrows<IllegalArgumentException> { repo.pedidos.registrar(luna.id, "23/11/2026", "Control", listOf(99)) }
        assertThrows<IllegalArgumentException> { repo.pedidos.registrar(99, "23/11/2026", "Control", listOf(1)) }
        assertEquals(0, repo.resumen.obtener().totalPedidos)
    }

    @Test fun `cotizacion es independiente y no produce consultas`() {
        val repo = RepositoriosLocales()
        assertEquals(BigDecimal("55000.00"), repo.productos.cotizar(listOf(1, 2, 3)))
        assertEquals(BigDecimal("0.00"), repo.productos.cotizar(emptyList()))
        assertEquals(ResumenClinica(), repo.resumen.obtener())
    }

    @Test fun `atencion avanza hasta finalizada sin duplicar consultas`() {
        val repo = RepositoriosLocales()
        val pedido = repo.pedidos.registrar(mascota(repo).id, "23/11/2026", "Revisión", listOf(1))
        assertEquals(EstadoConsulta.PROGRAMADA, pedido.estado)
        repo.pedidos.avanzar(pedido.id)
        assertEquals(EstadoConsulta.EN_ATENCION, repo.pedidos.obtenerTodos().single().estado)
        repo.pedidos.avanzar(pedido.id)
        assertEquals(EstadoConsulta.FINALIZADA, repo.pedidos.obtenerTodos().single().estado)
        assertThrows<IllegalArgumentException> { repo.pedidos.avanzar(pedido.id) }
        assertEquals(1, repo.resumen.obtener().totalPedidos)
    }

    @Test fun `producto rechaza precios negativos y decimales no monetarios`() {
        assertThrows<IllegalArgumentException> { Producto(1, "Servicio", "", BigDecimal("-1")) }
        assertThrows<IllegalArgumentException> { Producto(1, "Servicio", "", BigDecimal("10.001")) }
    }
}
