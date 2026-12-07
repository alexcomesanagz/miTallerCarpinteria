package com.carpinteria.mitallercarpinteria.ui.viewModels.vm

import android.util.Log
import androidx.lifecycle.ViewModel
import com.carpinteria.mitallercarpinteria.data.model.ClienteDTO
import com.carpinteria.mitallercarpinteria.data.repositorio.objetosRepo.TallerRepoGeneral
import com.carpinteria.mitallercarpinteria.ui.componentes.TipoAvisoEncargo
import com.carpinteria.mitallercarpinteria.ui.viewModels.Uis.TallerUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class TallerViewModel : ViewModel() {

    // Estado que el ViewModel puede modificar internamente.
    private val _uiState = MutableStateFlow(TallerUiState())
    // La interfaz observa el estado, pero los cambios se realizan desde el ViewModel.
    val uiState: StateFlow<TallerUiState> = _uiState.asStateFlow()

    // Relaciona cada cliente con el orden en que se ha consultado.
    private val _actividadClientes = MutableStateFlow(emptyMap<Long, Long>())
    val actividadClientes: StateFlow<Map<Long, Long>> = _actividadClientes.asStateFlow()

    // Repositorio utilizado para cargar clientes y encargos.
    val tallerRepo = TallerRepoGeneral.repo

    // El contador da un orden creciente a cada consulta de cliente.
    private var contadorActividad = 0L
    // Se activa al crear un cliente antes de conocer su ID; se ordenará al recargar la lista.
    private var clienteNuevoPendienteDeOrdenar = false

    // Registra la consulta de un cliente y actualiza el orden de la lista.
    fun registrarActividadCliente(idCliente: Long?) {
        if (idCliente == null) return
        contadorActividad += 1L
        val nuevoMapa = _actividadClientes.value + (idCliente to contadorActividad)
        _actividadClientes.value = nuevoMapa

        _uiState.update { current ->
            current.copy(
                clientes = ordenarClientesPorActividad(current.clientes, nuevoMapa)
            )
        }
    }

    // Carga clientes y encargos desde el repositorio y actualiza el estado de pantalla.
    fun cargarDatosTaller() {
        _uiState.update { it.copy(isLoading = true, error = null) }

        tallerRepo.obtenerClientes(
            onSuccess = { listaClientes ->
                // Si se acaba de crear un cliente, lo identifica al recibir la lista actualizada.
                if (clienteNuevoPendienteDeOrdenar) {
                    val idsPrevios = _uiState.value.clientes.mapNotNull { it.id }.toSet()
                    listaClientes
                        .filter { cliente -> cliente.id != null && cliente.id !in idsPrevios }
                        .forEach { cliente -> registrarActividadCliente(cliente.id) }
                    clienteNuevoPendienteDeOrdenar = false
                }

                val mapaActual = _actividadClientes.value
                _uiState.update {
                    it.copy(
                        clientes = ordenarClientesPorActividad(listaClientes, mapaActual),
                        isLoading = false
                    )
                }
            },
            onError = {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Error al cargar los clientes"
                    )
                }
            }
        )

        tallerRepo.obtenerEncargos(
            onSuccess = { listaEncargos ->
                _uiState.update {
                    it.copy(encargos = listaEncargos)
                }
            },
            onError = {
                Log.e("TALLER_VM", "Error al cargar los encargos")
            }
        )
    }

    // Guarda el tipo y el detalle del aviso que debe mostrarse.
    fun mostrarAvisoEncargo(tipo: TipoAvisoEncargo, detalle: String? = null) {
        _uiState.update { current ->
            current.copy(avisoEncargo = tipo to (detalle ?: ""))
        }
    }

    // Elimina el aviso actual del estado de pantalla.
    fun limpiarAvisoEncargo() {
        _uiState.update { current ->
            if (current.avisoEncargo == null) current
            else current.copy(avisoEncargo = null)
        }
    }

    fun notificarGuardadoEncargo(
        esEdicion: Boolean,
        detalle: String?,
        idClienteAfectado: Long? = null
    ) {
        // Prepara el aviso de creación o actualización y registra al cliente como reciente.
        val tipo = if (esEdicion) TipoAvisoEncargo.ACTUALIZADO else TipoAvisoEncargo.CREADO
        val nuevoAviso = tipo to (detalle ?: "")
        Log.d("AVISO_DEBUG", "notificarGuardadoEncargo -> esEdicion=$esEdicion, detalle=$detalle")

        if (idClienteAfectado != null) {
            registrarActividadCliente(idClienteAfectado)
        } else {
            clienteNuevoPendienteDeOrdenar = true
        }

        _uiState.update { current ->
            val avisoActualizado = if (current.avisoEncargo == nuevoAviso) {
                current.avisoEncargo
            } else {
                nuevoAviso
            }
            current.copy(avisoEncargo = avisoActualizado)
        }

    }

    // Ordena los más consultados primero y conserva el orden anterior en caso de empate.
    private fun ordenarClientesPorActividad(
        clientes: List<ClienteDTO>,
        mapaActividad: Map<Long, Long>
    ): List<ClienteDTO> {
        if (mapaActividad.isEmpty()) return clientes
        return clientes.mapIndexed { indiceOriginal, cliente ->
            val puntaje = mapaActividad[cliente.id] ?: 0L
            Triple(cliente, puntaje, indiceOriginal)
        }.sortedWith(
            compareByDescending<Triple<ClienteDTO, Long, Int>> { it.second }
                .thenBy { it.third }
        ).map { it.first }
    }

    // Quita el cliente del orden y de la lista local; no lo elimina del servidor.
    fun eliminarActividadCliente(idCliente: Long?) {
        if (idCliente == null) return
        _actividadClientes.update { mapa -> mapa - idCliente }
        _uiState.update { current ->
            current.copy(
                clientes = current.clientes.filter { it.id != idCliente }
            )
        }
    }

    // Permite solicitar de nuevo la carga de clientes y encargos.
    fun refrescarDatos() {
        cargarDatosTaller()
    }
}
