package com.carpinteria.mitallercarpinteria.ui.viewModels.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carpinteria.mitallercarpinteria.data.model.ClienteDTO
import com.carpinteria.mitallercarpinteria.data.repositorio.objetosRepo.TallerRepoGeneral
import com.carpinteria.mitallercarpinteria.ui.viewModels.Uis.DetalleTrabajoUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DetalleTrabajoViewModel : ViewModel() {

    // Estado que contiene los datos mostrados en la pantalla de detalle.
    private val _uiState = MutableStateFlow(DetalleTrabajoUiState())
    // La pantalla puede observar el estado, pero solo este ViewModel lo modifica.
    val uiState: StateFlow<DetalleTrabajoUiState> = _uiState.asStateFlow()

    // Repositorio desde el que se consultan y guardan clientes y encargos.
    private val repositorio = TallerRepoGeneral.repo

    // Carga el encargo y las fotos que pertenecen al cliente seleccionado.
    fun cargarDetalle(cliente: ClienteDTO?) {
        if (cliente == null) return
        // Muestra primero los datos básicos del cliente y activa el indicador de carga.
        _uiState.update {
            it.copy(
                cliente = cliente,
                tituloProyecto = cliente.titulosEncargos?.firstOrNull().orEmpty(),
                isLoading = true
            )
        }

        repositorio.obtenerEncargos(
            onSuccess = { encargos ->
                // Busca el encargo asociado a este cliente.
                val encargo = encargos.find { it.clienteId == cliente.id }
                // Separa mediciones y materiales por coma o salto de línea para mostrarlos como listas.
                val listaMediciones = encargo?.mediciones
                    ?.split("\n", ",")
                    ?.map { it.trim() }
                    ?.filter { it.isNotEmpty() }
                    .orEmpty()

                val listaMateriales = encargo?.materiales
                    ?.split("\n", ",")
                    ?.map { it.trim() }
                    ?.filter { it.isNotEmpty() }
                    .orEmpty()

                _uiState.update { actual ->
                    actual.copy(
                        tituloProyecto = encargo?.titulo ?: cliente.titulosEncargos?.firstOrNull().orEmpty(),
                        estadoTrabajo = encargo?.estado ?: "En curso",
                        fechaCreacion = encargo?.fechaCreacion.orEmpty(),
                        fechaEntrega = encargo?.fechaEntregaEstimada.orEmpty(),
                        mediciones = listaMediciones,
                        materiales = listaMateriales,
                        isLoading = false
                    )
                }

                if (encargo != null) {
                    // Las fotos se consultan por separado usando el ID del encargo.
                    repositorio.obtenerFotosEncargo(
                        idEncargo = encargo.id,
                        onSuccess = { fotos ->
                            _uiState.update { actual ->
                                actual.copy(
                                    rutasImagenes = fotos.map { it.rutaFoto }
                                )
                            }
                        }
                    )
                }
            },
            onError = {
                _uiState.update { it.copy(isLoading = false) }
            }
        )
    }

    // Actualiza el estado visible y guarda el trabajo completo con el nuevo estado.
    fun cambiarEstadoTrabajo(nuevoEstado: String) {
        // La interfaz refleja el cambio de inmediato mientras se prepara el guardado.
        _uiState.update { it.copy(estadoTrabajo = nuevoEstado) }
        viewModelScope.launch {
            val actual = _uiState.value
            val cliente = actual.cliente ?: return@launch
            repositorio.obtenerEncargos(
                onSuccess = { encargos ->
                    // Recupera el encargo actual para conservar su título si el estado no lo tiene.
                    val encargoActual = encargos.find { it.clienteId == cliente.id }
                    repositorio.guardarTrabajoCompleto(
                        formulario = com.carpinteria.mitallercarpinteria.ui.viewModels.Uis.EstadoFormularioTrabajo(
                            idCliente = cliente.id,
                            tituloProyecto = actual.tituloProyecto.ifBlank {
                                encargoActual?.titulo ?: cliente.titulosEncargos?.firstOrNull().orEmpty()
                            },
                            nombreCliente = cliente.nombre.orEmpty(),
                            telefonoCliente = cliente.telefono.orEmpty(),
                            estadoTrabajo = nuevoEstado,
                            mediciones = actual.mediciones.joinToString("\n"),
                            materialesTexto = actual.materiales.joinToString(", "),
                            rutasImagenes = actual.rutasImagenes
                        ),
                        onSuccess = {},
                        onError = {}
                    )
                },
                onError = {}
            )
        }
    }
}
