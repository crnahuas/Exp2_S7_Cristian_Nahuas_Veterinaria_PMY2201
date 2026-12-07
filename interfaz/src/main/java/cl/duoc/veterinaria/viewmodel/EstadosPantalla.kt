package cl.duoc.veterinaria.viewmodel

import cl.duoc.veterinaria.modelo.*
import java.math.BigDecimal

data class ClienteVista(val id: Int, val nombre: String, val telefono: String, val correo: String, val mascotas: Int)
data class MascotaVista(val id: Int, val nombre: String, val dueno: String, val especie: String, val raza: String, val edad: Int)
data class ConsultaVista(val id: Int, val mascota: String, val dueno: String, val fecha: String,
    val motivo: String, val servicios: String, val total: BigDecimal, val estado: EstadoConsulta)

data class EstadoInicio(
    val resumen: ResumenClinica = ResumenClinica(),
    val actualizando: Boolean = false,
    val error: String? = null,
    val mensajeProgreso: String? = null
)

data class EstadoCatalogo(
    val cargando: Boolean = true,
    val error: String? = null,
    val catalogo: List<Producto> = emptyList(),
    val productos: List<Producto> = emptyList(),
    val busqueda: String = ""
)

data class DuenoFormulario(val nombre: String = "", val telefono: String = "", val correo: String = "")
data class MascotaFormulario(val dueno: Int = 0, val nombre: String = "", val especie: Especie = Especie.PERRO,
    val raza: String = "", val edad: String = "")
data class ConsultaFormulario(val mascota: Int = 0, val fecha: String = "", val motivo: String = "",
    val servicios: List<Int> = listOf(1), val total: BigDecimal = BigDecimal("0.00"))

data class EstadoRegistro(
    val clientes: List<ClienteVista> = emptyList(),
    val mascotas: List<MascotaVista> = emptyList(),
    val consultas: List<ConsultaVista> = emptyList(),
    val dueno: DuenoFormulario = DuenoFormulario(),
    val mascota: MascotaFormulario = MascotaFormulario(),
    val consulta: ConsultaFormulario = ConsultaFormulario(),
    val error: String? = null,
    val erroresCampos: Map<String, String> = emptyMap()
)
