package cl.duoc.veterinaria.datos

import cl.duoc.veterinaria.modelo.Producto
import cl.duoc.veterinaria.repositorio.ProductoRepositorio
import java.math.BigDecimal
import java.text.Normalizer
import java.util.Locale

internal class ProductoRepositorioLocal(private val esperar: suspend () -> Unit) : ProductoRepositorio {
    private val catalogo = listOf(
        Producto(1, "Consulta general", "Evaluación veterinaria y revisión de tu mascota.", BigDecimal("18000.00")),
        Producto(2, "Vacunación", "Atención para el plan de vacunas de tu mascota.", BigDecimal("22000.00")),
        Producto(3, "Control preventivo", "Seguimiento del bienestar y control periódico.", BigDecimal("15000.00")),
        Producto(4, "Consulta dermatológica", "Revisión de la piel, el pelaje y los oídos.", BigDecimal("32000.00")),
        Producto(5, "Consulta nutricional", "Evaluación de la alimentación y el peso de tu mascota.", BigDecimal("28000.00")),
        Producto(6, "Consulta felina", "Atención veterinaria enfocada en gatos.", BigDecimal("26000.00")),
        Producto(7, "Control geriátrico", "Seguimiento del bienestar de mascotas mayores.", BigDecimal("24000.00")),
        Producto(8, "Desparasitación interna", "Atención para el control de parásitos internos.", BigDecimal("12000.00")),
        Producto(9, "Desparasitación externa", "Atención para el control de pulgas y garrapatas.", BigDecimal("14000.00")),
        Producto(10, "Examen de sangre", "Análisis de laboratorio para evaluación veterinaria.", BigDecimal("25000.00")),
        Producto(11, "Examen de orina", "Análisis de laboratorio de una muestra de orina.", BigDecimal("18000.00")),
        Producto(12, "Ecografía abdominal", "Diagnóstico por imágenes de la zona abdominal.", BigDecimal("38000.00")),
        Producto(13, "Radiografía", "Diagnóstico por imágenes para evaluación ósea.", BigDecimal("35000.00")),
        Producto(14, "Limpieza dental", "Evaluación e higiene bucal de tu mascota.", BigDecimal("45000.00")),
        Producto(15, "Corte de uñas", "Higiene y cuidado de las uñas de tu mascota.", BigDecimal("8000.00"))
    )
    override fun obtener(id: Int): Producto = requireNotNull(catalogo.find { it.id == id }) { "Selecciona servicios disponibles en el catálogo." }
    override suspend fun cargarCatalogo(): List<Producto> { esperar(); return catalogo.toList() }
    override fun buscar(texto: String, catalogo: List<Producto>): List<Producto> {
        val consulta = normalizar(texto.trim())
        return catalogo.filter { normalizar("${it.nombre} ${it.descripcion}").contains(consulta) }
    }

    private fun normalizar(texto: String): String = Normalizer.normalize(texto, Normalizer.Form.NFD)
        .replace(Regex("\\p{M}+"), "")
        .lowercase(Locale.ROOT)

    override fun cotizar(ids: List<Int>): BigDecimal {
        require(ids.all { id -> catalogo.any { it.id == id } }) { "Selecciona servicios disponibles en el catálogo." }
        return catalogo.filter { it.id in ids }.fold(BigDecimal("0.00")) { suma, producto -> suma + producto.precio }
    }
}
