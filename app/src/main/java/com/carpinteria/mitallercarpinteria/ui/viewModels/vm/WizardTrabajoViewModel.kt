package com.carpinteria.mitallercarpinteria.ui.viewModels.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carpinteria.mitallercarpinteria.data.model.ClienteDTO
import com.carpinteria.mitallercarpinteria.data.repositorio.objetosRepo.TallerRepoGeneral
import com.carpinteria.mitallercarpinteria.ui.viewModels.Uis.EstadoFormularioTrabajo
import com.carpinteria.mitallercarpinteria.ui.viewModels.Uis.WizardTrabajoUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class WizardTrabajoViewModel : ViewModel() {

    // Estado del asistente: paso actual, formulario, validaciones y guardado.
    private val _uiState = MutableStateFlow(WizardTrabajoUiState())
    // La pantalla observa este estado y vuelve a dibujarse cuando cambia.
    val uiState: StateFlow<WizardTrabajoUiState> = _uiState.asStateFlow()

    // Repositorio que guarda y consulta los datos del trabajo.
    private val repositorio = TallerRepoGeneral.repo

    // Evitan iniciar dos guardados a la vez y reiniciar una sesión ya preparada.
    private var guardadoEnCurso = false
    private var sesionInicializada = false
    private var idClienteInicializado: Long? = null

    // Prepara un formulario nuevo o carga los datos de un cliente que se va a editar.
    fun inicializar(clienteInicial: ClienteDTO?, forzarReinicio: Boolean = false) {
        val nuevoId = clienteInicial?.id
        // Si esta misma sesión ya está preparada, conserva lo que el usuario haya escrito.
        if (!forzarReinicio && sesionInicializada && idClienteInicializado == nuevoId) {
            return
        }

        sesionInicializada = true
        idClienteInicializado = nuevoId
        guardadoEnCurso = false

        _uiState.value = WizardTrabajoUiState(
            pasoActual = 1,
            esEdicion = clienteInicial != null,
            formulario = EstadoFormularioTrabajo.desdeCliente(clienteInicial)
        )

        if (clienteInicial != null) {
            repositorio.obtenerEncargos(
                onSuccess = { encargos ->
                    // Busca el encargo del cliente y rellena con él los campos de edición.
                    val encargo = encargos.find { it.clienteId == clienteInicial.id }
                    _uiState.update { actual ->
                        actual.copy(
                            formulario = actual.formulario.copy(
                                tituloProyecto = encargo?.titulo
                                    ?: clienteInicial.titulosEncargos?.firstOrNull().orEmpty(),
                                estadoTrabajo = encargo?.estado ?: "En curso",
                                fechaEntregaEstimada = encargo?.fechaEntregaEstimada.orEmpty(),
                                fechaCreacion = encargo?.fechaCreacion.orEmpty(),
                                mediciones = encargo?.mediciones.orEmpty(),
                                materialesTexto = encargo?.materiales.orEmpty()
                            )
                        )
                    }

                    if (encargo != null) {
                        // Las fotos se cargan aparte porque pertenecen al encargo.
                        repositorio.obtenerFotosEncargo(
                            idEncargo = encargo.id,
                            onSuccess = { fotos ->
                                _uiState.update { actual ->
                                    actual.copy(
                                        formulario = actual.formulario.copy(
                                            rutasImagenes = fotos.map { it.rutaFoto }
                                        )
                                    )
                                }
                            }
                        )
                    }
                },
                onError = {}
            )
        }
    }

    // --- PASO 1: CLIENTE Y DATOS PRINCIPALES ---
    // Actualiza el título y borra su error de validación anterior.
    fun onTituloChange(nuevoTitulo: String) {
        _uiState.update {
            it.copy(
                formulario = it.formulario.copy(tituloProyecto = nuevoTitulo),
                errorTitulo = null
            )
        }
    }

    // Actualiza el nombre y borra su error de validación anterior.
    fun onClienteChange(nuevoNombre: String) {
        _uiState.update {
            it.copy(
                formulario = it.formulario.copy(nombreCliente = nuevoNombre),
                errorCliente = null
            )
        }
    }

    // Actualiza el teléfono y borra su error de validación anterior.
    fun onTelefonoChange(nuevoTelefono: String) {
        _uiState.update {
            it.copy(
                formulario = it.formulario.copy(telefonoCliente = nuevoTelefono),
                errorTelefono = null
            )
        }
    }

    fun onEstadoChange(nuevoEstado: String) {
        _uiState.update {
            it.copy(formulario = it.formulario.copy(estadoTrabajo = nuevoEstado))
        }
    }

    fun onFechaEntregaChange(nuevaFecha: String) {
        _uiState.update {
            it.copy(formulario = it.formulario.copy(fechaEntregaEstimada = nuevaFecha))
        }
    }

    // --- PASO 2: DETALLES (MEDICIONES Y MATERIALES) ---
    // Guarda en el estado las mediciones introducidas en el segundo paso.
    fun onMedicionesChange(nuevasMediciones: String) {
        _uiState.update {
            it.copy(formulario = it.formulario.copy(mediciones = nuevasMediciones))
        }
    }

    // Guarda en el estado los materiales introducidos en el segundo paso.
    fun onMaterialesChange(nuevosMateriales: String) {
        _uiState.update {
            it.copy(formulario = it.formulario.copy(materialesTexto = nuevosMateriales))
        }
    }

    // --- PASO 3: FOTOGRAFÍAS (RUTAS) ---
    // Añade las nuevas rutas al formulario; ignora una lista vacía.
    fun agregarRutasFotos(nuevasRutas: List<String>) {
        if (nuevasRutas.isEmpty()) return
        _uiState.update {
            it.copy(
                formulario = it.formulario.copy(
                    rutasImagenes = it.formulario.rutasImagenes + nuevasRutas
                ),
                errorGuardado = null
            )
        }
    }

    // Quita del formulario la foto que ocupa la posición indicada.
    fun eliminarFotoEnIndice(index: Int) {
        _uiState.update {
            it.copy(
                formulario = it.formulario.copy(
                    rutasImagenes = it.formulario.rutasImagenes.filterIndexed { i, _ -> i != index }
                ),
                errorGuardado = null
            )
        }
    }

    // Oculta el mensaje de error del último intento de guardado.
    fun limpiarErrorGuardado() {
        _uiState.update { it.copy(errorGuardado = null) }
    }

    // --- NAVEGACIÓN ENTRE PASOS ---
    // Vuelve al paso anterior o sale del asistente si ya está en el primero.
    fun retrocederPaso(onSalirWizard: () -> Unit) {
        val pasoActual = _uiState.value.pasoActual
        if (pasoActual <= 1) {
            onSalirWizard()
        } else {
            _uiState.update { it.copy(pasoActual = pasoActual - 1, errorGuardado = null) }
        }
    }

    // Valida el primer paso, avanza por el formulario y guarda al llegar al último.
    fun avanzarPasoOGuardar(onGuardadoExitoso: () -> Unit) {
        val actual = _uiState.value
        when (actual.pasoActual) {
            1 -> {
                // Comprueba título, nombre y formato de teléfono antes de avanzar.
                val form = actual.formulario
                val telefonoLimpio = normalizarTelefonoEspana(form.telefonoCliente)
                val errTitulo = if (form.tituloProyecto.isBlank()) "Escriba un título para continuar" else null
                val errCliente = if (form.nombreCliente.isBlank()) "Escriba el nombre del cliente" else null
                val errTelefono = when {
                    form.telefonoCliente.isBlank() -> "Escriba un teléfono de contacto"
                    !Regex("^[6789]\\d{8}$").matches(telefonoLimpio) ->
                        "Teléfono no válido (9 dígitos empezando por 6, 7, 8 o 9)"
                    else -> null
                }

                if (errTitulo != null || errCliente != null || errTelefono != null) {
                    _uiState.update {
                        it.copy(
                            errorTitulo = errTitulo,
                            errorCliente = errCliente,
                            errorTelefono = errTelefono
                        )
                    }
                    return
                }
                _uiState.update {
                    it.copy(
                        pasoActual = 2,
                        formulario = it.formulario.copy(telefonoCliente = telefonoLimpio)
                    )
                }
            }

            2 -> _uiState.update { it.copy(pasoActual = 3, errorGuardado = null) }

            3 -> guardarEnBaseDeDatos(onGuardadoExitoso)
        }
    }

    // Quita separadores y prefijos españoles para validar un teléfono de nueve dígitos.
    private fun normalizarTelefonoEspana(telefonoRaw: String): String {
        var limpio = telefonoRaw.trim()
            .replace(" ", "")
            .replace("-", "")
            .replace(".", "")
        if (limpio.startsWith("+34")) {
            limpio = limpio.substring(3)
        } else if (limpio.startsWith("0034")) {
            limpio = limpio.substring(4)
        }
        return limpio
    }

    // Evita duplicados, muestra el indicador de carga y entrega el resultado del guardado.
    private fun guardarEnBaseDeDatos(onGuardadoExitoso: () -> Unit) {
        if (guardadoEnCurso || _uiState.value.guardando) return
        guardadoEnCurso = true

        val form = _uiState.value.formulario
        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true, errorGuardado = null) }
            repositorio.guardarTrabajoCompleto(
                formulario = form,
                onSuccess = {
                    _uiState.update { it.copy(guardando = false, errorGuardado = null) }
                    guardadoEnCurso = false
                    onGuardadoExitoso()
                },
                onError = {
                    _uiState.update {
                        it.copy(
                            guardando = false,
                            errorGuardado = "No se pudo guardar el trabajo. Compruebe la conexión con el servidor."
                        )
                    }
                    guardadoEnCurso = false
                }
            )
        }
    }
}
