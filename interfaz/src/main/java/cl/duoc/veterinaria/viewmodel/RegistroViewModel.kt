package cl.duoc.veterinaria.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.veterinaria.modelo.*
import cl.duoc.veterinaria.repositorio.*
import cl.duoc.veterinaria.utilidades.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/** Formularios, errores y eventos de registro. Las reglas y escrituras se delegan al Model. */
class RegistroViewModel(
    private val clientes: ClienteRepositorio,
    private val mascotas: MascotaRepositorio,
    private val pedidos: PedidoRepositorio,
    private val productos: ProductoRepositorio
) : ViewModel() {
    private val mutable = MutableStateFlow(EstadoRegistro())
    val estado = mutable.asStateFlow()
    private val canalAvisos = Channel<String>(Channel.BUFFERED)
    val avisos = canalAvisos.receiveAsFlow()

    init {
        viewModelScope.launch {
            combine(clientes.cambios, mascotas.cambios, pedidos.cambios) { _, _, _ ->
                // Leer la instantánea vigente evita combinar una relación nueva
                // con una emisión anterior de sus entidades relacionadas.
                val duenos = clientes.obtenerTodos()
                val fichas = mascotas.obtenerTodos()
                val atenciones = pedidos.obtenerTodos()
                val porDueno = duenos.associateBy { it.id }
                val porMascota = fichas.associateBy { it.id }
                Triple(
                    duenos.map { c -> ClienteVista(c.id, c.nombre, c.telefono, c.correo, fichas.count { it.clienteId == c.id }) },
                    fichas.map { m -> MascotaVista(m.id, m.nombre, requireNotNull(porDueno[m.clienteId]).nombre,
                        m.especie.descripcion, m.raza, m.edad) },
                    atenciones.asReversed().map { a -> ConsultaVista(a.id, requireNotNull(porMascota[a.mascotaId]).nombre,
                        requireNotNull(porDueno[a.clienteId]).nombre, formatearFecha(a.fecha), a.motivo,
                        a.servicios.joinToString { it.nombre }, a.total, a.estado) }
                )
            }.collect { (duenos, fichas, atenciones) ->
                mutable.update { it.copy(clientes = duenos, mascotas = fichas, consultas = atenciones) }
            }
        }
    }

    fun abrirDueno() { mutable.update { it.copy(dueno = DuenoFormulario(), error = null, erroresCampos = emptyMap()) } }
    fun abrirMascota() { mutable.update { it.copy(mascota = MascotaFormulario(dueno = clientes.obtenerTodos().firstOrNull()?.id ?: 0), error = null, erroresCampos = emptyMap()) } }
    fun abrirConsulta(preseleccion: Int = 0) {
        val id = mascotas.obtenerTodos().find { it.id == preseleccion }?.id ?: mascotas.obtenerTodos().firstOrNull()?.id ?: 0
        val formulario = ConsultaFormulario(mascota = id, fecha = formatearFecha(fechaActual()), total = productos.cotizar(listOf(1)))
        mutable.update { it.copy(consulta = formulario, error = null, erroresCampos = emptyMap()) }
    }

    fun editarDueno(campo: String, valor: String) {
        mutable.update {
            val formulario = when (campo) {
                "nombre_dueno" -> it.dueno.copy(nombre = valor)
                "telefono" -> it.dueno.copy(telefono = valor)
                "correo" -> it.dueno.copy(correo = valor)
                else -> return
            }
            it.copy(dueno = formulario, error = null, erroresCampos = it.erroresCampos - campo)
        }
    }

    fun editarMascota(campo: String, valor: String) {
        mutable.update {
            val formulario = when (campo) {
                "dueno_selector" -> it.mascota.copy(dueno = valor.toInt())
                "nombre_mascota" -> it.mascota.copy(nombre = valor)
                "especie" -> it.mascota.copy(especie = Especie.valueOf(valor))
                "raza" -> it.mascota.copy(raza = valor)
                "edad" -> it.mascota.copy(edad = valor)
                else -> return
            }
            val limpiar = if (campo == "dueno_selector" || campo == "especie") setOf(campo, "nombre_mascota") else setOf(campo)
            it.copy(mascota = formulario, error = null, erroresCampos = it.erroresCampos - limpiar)
        }
    }

    fun editarConsulta(campo: String, valor: String) {
        mutable.update {
            val formulario = when (campo) {
                "mascota_selector" -> it.consulta.copy(mascota = valor.toInt())
                "fecha" -> it.consulta.copy(fecha = valor)
                "motivo" -> it.consulta.copy(motivo = valor)
                else -> return
            }
            it.copy(consulta = formulario, error = null, erroresCampos = it.erroresCampos - campo)
        }
    }

    fun seleccionarServicio(id: Int, seleccionado: Boolean) {
        val actual = estado.value.consulta
        val ids = if (seleccionado) (actual.servicios + id).distinct() else actual.servicios - id
        // El cálculo es una regla del Model. Aquí solo exponemos su resultado.
        val total = productos.cotizar(ids)
        mutable.update { it.copy(consulta = it.consulta.copy(servicios = ids, total = total), erroresCampos = it.erroresCampos - "servicios") }
    }

    fun guardarDueno(): Boolean {
        val f = estado.value.dueno
        return intentar("Dueño registrado.") { clientes.registrar(f.nombre, f.telefono, f.correo) }
    }
    fun guardarMascota(): Boolean {
        val f = estado.value.mascota
        return intentar("Mascota registrada.") { mascotas.registrar(f.dueno, f.nombre, f.especie, f.raza, f.edad) }
    }
    fun guardarConsulta(): Boolean {
        val f = estado.value.consulta
        return intentar("Consulta registrada.") { pedidos.registrar(f.mascota, f.fecha, f.motivo, f.servicios) }
    }
    fun avanzarConsulta(id: Int) { intentar("Estado de la consulta actualizado.") { pedidos.avanzar(id) } }
    fun limpiarError() { mutable.update { it.copy(error = null, erroresCampos = emptyMap()) } }

    private fun intentar(aviso: String, accion: () -> Unit): Boolean {
        limpiarError()
        return try {
            accion()
            canalAvisos.trySend(aviso)
            true
        } catch (e: ErroresRegistro) {
            mutable.update { it.copy(erroresCampos = e.campos) }
            false
        } catch (e: ErrorCampo) {
            mutable.update { it.copy(erroresCampos = mapOf(e.campo to mensajeError(e))) }
            false
        } catch (e: IllegalArgumentException) {
            mutable.update { it.copy(error = mensajeError(e)) }
            false
        }
    }
}
