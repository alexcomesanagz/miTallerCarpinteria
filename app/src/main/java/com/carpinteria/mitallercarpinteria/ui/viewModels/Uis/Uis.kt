package com.carpinteria.mitallercarpinteria.ui.viewModels.Uis

import com.carpinteria.mitallercarpinteria.data.model.ClienteDTO
import com.carpinteria.mitallercarpinteria.data.model.EncargoDTO
import com.carpinteria.mitallercarpinteria.ui.componentes.ModoTarjetaTrabajo
import com.carpinteria.mitallercarpinteria.ui.componentes.TipoAvisoEncargo

/**
 * Objeto de estado que utiliza la pantalla principal del taller
 * @param isLoading indica si se están cargando datos de la red o base de datos
 * @param clientes lista de clientes obtenidos del taller
 * @param encargos lista de encargos o proyectos activos
 * @param error mensaje de error opcional en caso de fallo
 * @param avisoEncargo tipo y detalle del aviso que puede mostrarse en pantalla
 */
data class TallerUiState(
    val isLoading: Boolean = false,
    val clientes: List<ClienteDTO> = listOf(),
    val encargos: List<EncargoDTO> = listOf(),
    val error: String? = null,
    val avisoEncargo: Pair<TipoAvisoEncargo, String>? = null
)

/**
 * Estado de la pantalla que muestra y permite gestionar la lista de trabajos.
 * @param isLoading indica si se están cargando clientes
 * @param clientes lista completa de clientes
 * @param clientesFiltrados clientes que coinciden con la búsqueda y el modo actual
 * @param encargos trabajos asociados a los clientes
 * @param modoActual determina qué acciones de la lista están disponibles
 * @param textoBusqueda texto escrito por el usuario en el buscador
 * @param clienteAEliminar cliente seleccionado para confirmar su eliminación
 * @param avisoEliminacion mensaje que se muestra tras intentar eliminar un cliente
 */
data class TrabajosUiState(
    val isLoading: Boolean = false,
    val clientes: List<ClienteDTO> = emptyList(),
    val clientesFiltrados: List<ClienteDTO> = emptyList(),
    val encargos: List<EncargoDTO> = emptyList(),
    val modoActual: ModoTarjetaTrabajo = ModoTarjetaTrabajo.COMPLETA,
    val textoBusqueda: String = "",
    val clienteAEliminar: ClienteDTO? = null,
    val avisoEliminacion: String? = null
)

/**
 * Valores que el usuario introduce en los tres pasos del formulario de trabajo.
 * @param idCliente identificador del cliente; null indica que todavía no existe
 * @param tituloProyecto título del trabajo
 * @param nombreCliente nombre del cliente
 * @param telefonoCliente teléfono del cliente
 * @param estadoTrabajo estado actual del trabajo
 * @param fechaEntregaEstimada fecha prevista de entrega
 * @param fechaCreacion fecha en que se creó el trabajo
 * @param mediciones medidas introducidas para el trabajo
 * @param materialesTexto materiales necesarios para el trabajo
 * @param rutasImagenes rutas de las fotos seleccionadas
 */
data class EstadoFormularioTrabajo(
    val idCliente: Long? = null,
    val tituloProyecto: String = "",
    val nombreCliente: String = "",
    val telefonoCliente: String = "",
    val estadoTrabajo: String = "En curso",
    val fechaEntregaEstimada: String = "",
    val fechaCreacion: String = "",
    val mediciones: String = "",
    val materialesTexto: String = "",
    val rutasImagenes: List<String> = emptyList()
) {
    companion object {
        /**
         * Prepara los datos básicos del formulario a partir de un cliente existente.
         * Si no se recibe cliente, devuelve un formulario vacío para crear uno nuevo.
         * @param cliente cliente cuyos datos se usarán al iniciar la edición
         */
        fun desdeCliente(cliente: ClienteDTO?): EstadoFormularioTrabajo {
            if (cliente == null) return EstadoFormularioTrabajo()
            return EstadoFormularioTrabajo(
                idCliente = cliente.id,
                tituloProyecto = cliente.titulosEncargos?.firstOrNull().orEmpty(),
                nombreCliente = cliente.nombre.orEmpty(),
                telefonoCliente = cliente.telefono.orEmpty()
            )
        }
    }
}

/**
 * Datos que necesita la pantalla para mostrar el detalle de un trabajo.
 * @param cliente cliente asociado al trabajo
 * @param tituloProyecto título del trabajo
 * @param estadoTrabajo estado actual del trabajo
 * @param fechaCreacion fecha de creación
 * @param fechaEntrega fecha estimada de entrega
 * @param mediciones medidas del trabajo separadas para mostrarlas en pantalla
 * @param materiales materiales separados para mostrarlos en pantalla
 * @param rutasImagenes rutas de las fotos asociadas
 * @param isLoading indica si se está cargando el detalle
 */
data class DetalleTrabajoUiState(
    val cliente: ClienteDTO? = null,
    val tituloProyecto: String = "",
    val estadoTrabajo: String = "En curso",
    val fechaCreacion: String = "",
    val fechaEntrega: String = "",
    val mediciones: List<String> = emptyList(),
    val materiales: List<String> = emptyList(),
    val rutasImagenes: List<String> = emptyList(),
    val isLoading: Boolean = false
)

/**
 * Estado de la pantalla del asistente para crear o editar un trabajo.
 * @param pasoActual número del paso que se muestra
 * @param esEdicion indica si el formulario modifica un trabajo existente
 * @param formulario valores introducidos en el formulario
 * @param errorTitulo mensaje de validación del título
 * @param errorCliente mensaje de validación del nombre del cliente
 * @param errorTelefono mensaje de validación del teléfono
 * @param guardando indica si el guardado está en curso
 * @param errorGuardado mensaje que se muestra si falla el guardado
 */
data class WizardTrabajoUiState(
    val pasoActual: Int = 1,
    val esEdicion: Boolean = false,
    val formulario: EstadoFormularioTrabajo = EstadoFormularioTrabajo(),
    val errorTitulo: String? = null,
    val errorCliente: String? = null,
    val errorTelefono: String? = null,
    val guardando: Boolean = false,
    val errorGuardado: String? = null
)
