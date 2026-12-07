package com.carpinteria.mitallercarpinteria.data.repositorio.reposRetrofit

import android.util.Log
import com.carpinteria.mitallercarpinteria.data.api.TallerApiService
import com.carpinteria.mitallercarpinteria.data.model.ClienteDTO
import com.carpinteria.mitallercarpinteria.data.model.EncargoDTO
import com.carpinteria.mitallercarpinteria.data.model.EncargoRequestDTO
import com.carpinteria.mitallercarpinteria.data.model.FotoEncargoDTO
import com.carpinteria.mitallercarpinteria.data.repositorio.interfacesRepo.IRepoTaller
import com.carpinteria.mitallercarpinteria.ui.viewModels.Uis.EstadoFormularioTrabajo
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.time.LocalDate
import java.time.format.DateTimeFormatter

// Implementa las operaciones del taller enviando solicitudes HTTP mediante Retrofit.
class TallerRepoRemoto(private val apiService: TallerApiService) : IRepoTaller {

    companion object {
        private const val TAG = "TALLER_REMOTO"
    }

    // Solicita los clientes y entrega la lista o el error mediante callbacks.
    override fun obtenerClientes(
        onSuccess: (List<ClienteDTO>) -> Unit,
        onError: () -> Unit
    ) {
        apiService.obtenerClientesCall().enqueue(object : Callback<List<ClienteDTO>> {
            override fun onResponse(
                call: Call<List<ClienteDTO>>,
                response: Response<List<ClienteDTO>>
            ) {
                if (response.isSuccessful && response.body() != null) {
                    onSuccess(response.body()!!)
                } else {
                    Log.e(TAG, "obtenerClientes HTTP ${response.code()}: ${response.errorBody()?.string()}")
                    onError()
                }
            }

            override fun onFailure(call: Call<List<ClienteDTO>>, t: Throwable) {
                Log.e(TAG, "obtenerClientes fallo de red", t)
                onError()
            }
        })
    }

    // Solicita los encargos al backend y comunica el resultado mediante callbacks.
    override fun obtenerEncargos(
        onSuccess: (List<EncargoDTO>) -> Unit,
        onError: () -> Unit
    ) {
        apiService.obtenerEncargosCall().enqueue(object : Callback<List<EncargoDTO>> {
            override fun onResponse(
                call: Call<List<EncargoDTO>>,
                response: Response<List<EncargoDTO>>
            ) {
                if (response.isSuccessful && response.body() != null) {
                    onSuccess(response.body()!!)
                } else {
                    Log.e(TAG, "obtenerEncargos HTTP ${response.code()}: ${response.errorBody()?.string()}")
                    onError()
                }
            }

            override fun onFailure(call: Call<List<EncargoDTO>>, t: Throwable) {
                Log.e(TAG, "obtenerEncargos fallo de red", t)
                onError()
            }
        })
    }

    // El backend devuelve rutas; aquí se convierten al formato FotoEncargoDTO de la app.
    override fun obtenerFotosEncargo(
        idEncargo: Long,
        onSuccess: (List<FotoEncargoDTO>) -> Unit,
        onError: () -> Unit
    ) {
        apiService.obtenerFotosEncargoCall(idEncargo).enqueue(object : Callback<List<String>> {
            override fun onResponse(
                call: Call<List<String>>,
                response: Response<List<String>>
            ) {
                if (response.isSuccessful && response.body() != null) {
                    val fotosMapeadas = response.body()!!
                        .filter { it.isNotBlank() }
                        .map { ruta ->
                            FotoEncargoDTO(
                                id = null,
                                idEncargo = idEncargo,
                                rutaFoto = ruta
                            )
                        }
                    onSuccess(fotosMapeadas)
                } else {
                    Log.e(TAG, "obtenerFotosEncargo HTTP ${response.code()}: ${response.errorBody()?.string()}")
                    onError()
                }
            }

            override fun onFailure(call: Call<List<String>>, t: Throwable) {
                Log.e(TAG, "obtenerFotosEncargo fallo de red", t)
                onError()
            }
        })
    }

    // Guarda primero al cliente y después crea o actualiza su encargo con sus fotos.
    override fun guardarTrabajoCompleto(
        formulario: EstadoFormularioTrabajo,
        onSuccess: (EncargoDTO) -> Unit,
        onError: () -> Unit
    ) {
        // Un ID válido significa que se actualiza un cliente existente; sin ID, se crea.
        val esEdicionCliente = formulario.idCliente != null && formulario.idCliente > 0L
        val clientePayload = ClienteDTO(
            id = if (esEdicionCliente) formulario.idCliente else 0L,
            nombre = formulario.nombreCliente.trim(),
            telefono = formulario.telefonoCliente.trim(),
            titulosEncargos = listOf(formulario.tituloProyecto.trim())
        )

        Log.d(TAG, "Guardando cliente (edicion=$esEdicionCliente): $clientePayload")

        val llamadaCliente = if (esEdicionCliente) {
            apiService.actualizarClienteCall(formulario.idCliente, clientePayload)
        } else {
            apiService.crearClienteCall(clientePayload)
        }

        llamadaCliente.enqueue(object : Callback<ClienteDTO> {
            override fun onResponse(call: Call<ClienteDTO>, respCliente: Response<ClienteDTO>) {
                val clienteGuardado = respCliente.body()
                if (!respCliente.isSuccessful || clienteGuardado == null) {
                    Log.e(TAG, "Error guardando cliente HTTP ${respCliente.code()}: ${respCliente.errorBody()?.string()}")
                    onError()
                    return
                }

                // Busca si el cliente ya tiene encargo para decidir entre POST y PUT.
                apiService.obtenerEncargosCall().enqueue(object : Callback<List<EncargoDTO>> {
                    override fun onResponse(
                        call: Call<List<EncargoDTO>>,
                        respLista: Response<List<EncargoDTO>>
                    ) {
                        val encargoExistente = if (respLista.isSuccessful) {
                            respLista.body().orEmpty().find { it.clienteId == clienteGuardado.id }
                        } else {
                            null
                        }

                        // Limpia la fecha y conserva la anterior si el formulario la deja vacía.
                        val fechaEntregaLimpia = normalizarFechaIso(formulario.fechaEntregaEstimada)
                            ?: encargoExistente?.fechaEntregaEstimada

                        // Elimina rutas vacías y duplicadas antes de enviarlas.
                        val rutasLimpias = formulario.rutasImagenes
                            .map { it.trim() }
                            .filter { it.isNotEmpty() }
                            .distinct()

                        val encargoPayload = EncargoRequestDTO(
                            clienteId = clienteGuardado.id,
                            titulo = formulario.tituloProyecto.trim(),
                            estado = formulario.estadoTrabajo,
                            mediciones = formulario.mediciones.ifBlank { null },
                            materiales = formulario.materialesTexto.ifBlank { null },
                            fechaCreacion = null,
                            fechaEntregaEstimada = fechaEntregaLimpia,
                            rutasFotos = rutasLimpias
                        )

                        Log.d(TAG, "Guardando encargo (existente=${encargoExistente != null}): $encargoPayload")

                        val llamadaEncargo = if (encargoExistente != null) {
                            apiService.actualizarEncargoCall(encargoExistente.id, encargoPayload)
                        } else {
                            apiService.crearEncargoCall(encargoPayload)
                        }

                        llamadaEncargo.enqueue(object : Callback<EncargoDTO> {
                            override fun onResponse(
                                call: Call<EncargoDTO>,
                                respEncargo: Response<EncargoDTO>
                            ) {
                                val encargoGuardado = respEncargo.body()
                                if (!respEncargo.isSuccessful || encargoGuardado == null) {
                                    Log.e(TAG, "Error guardando encargo HTTP ${respEncargo.code()}: ${respEncargo.errorBody()?.string()}")
                                    onError()
                                    return
                                }

                                Log.d(TAG, "Trabajo guardado con éxito: idEncargo=${encargoGuardado.id}")
                                onSuccess(encargoGuardado)
                            }

                            override fun onFailure(call: Call<EncargoDTO>, t: Throwable) {
                                Log.e(TAG, "Fallo de red guardando encargo", t)
                                onError()
                            }
                        })
                    }

                    override fun onFailure(call: Call<List<EncargoDTO>>, t: Throwable) {
                        Log.e(TAG, "Fallo de red consultando encargos", t)
                        onError()
                    }
                })
            }

            override fun onFailure(call: Call<ClienteDTO>, t: Throwable) {
                Log.e(TAG, "Fallo de red guardando cliente", t)
                onError()
            }
        })
    }

    // Guarda una lista de rutas de fotos; si está vacía, termina correctamente sin petición.
    override fun guardarFotosEncargo(
        idEncargo: Long,
        rutasFotos: List<String>,
        onSuccess: () -> Unit,
        onError: () -> Unit
    ) {
        val fotosDto = rutasFotos
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .map { ruta ->
                FotoEncargoDTO(
                    idEncargo = idEncargo,
                    rutaFoto = ruta
                )
            }

        if (fotosDto.isEmpty()) {
            onSuccess()
            return
        }

        apiService.guardarFotosEncargoCall(idEncargo, fotosDto)
            .enqueue(object : Callback<List<FotoEncargoDTO>> {
                override fun onResponse(
                    call: Call<List<FotoEncargoDTO>>,
                    response: Response<List<FotoEncargoDTO>>
                ) {
                    if (response.isSuccessful) {
                        onSuccess()
                    } else {
                        Log.e(TAG, "Error guardando fotos HTTP ${response.code()}: ${response.errorBody()?.string()}")
                        onError()
                    }
                }

                override fun onFailure(call: Call<List<FotoEncargoDTO>>, t: Throwable) {
                    Log.e(TAG, "Fallo de red guardando fotos", t)
                    onError()
                }
            })
    }

    // Solicita al backend eliminar el cliente y comunica si la operación terminó bien.
    override fun eliminarCliente(
        idCliente: Long,
        onSuccess: () -> Unit,
        onError: () -> Unit
    ) {
        apiService.eliminarClienteCall(idCliente)
            .enqueue(object : Callback<Unit> {
                override fun onResponse(
                    call: Call<Unit>,
                    response: Response<Unit>
                ) {
                    if (response.isSuccessful) {
                        onSuccess()
                    } else {
                        Log.e(TAG, "Error eliminando cliente HTTP ${response.code()}")
                        onError()
                    }
                }

                override fun onFailure(call: Call<Unit>, t: Throwable) {
                    Log.e(TAG, "Fallo de red eliminando cliente", t)
                    onError()
                }
            })
    }

    // Devuelve la fecha en formato ISO o null si está vacía o no tiene un formato válido.
    private fun normalizarFechaIso(fechaRaw: String): String? {
        val limpia = fechaRaw.trim()
        if (limpia.isEmpty()) return null
        return try {
            LocalDate.parse(limpia, DateTimeFormatter.ISO_LOCAL_DATE).format(DateTimeFormatter.ISO_LOCAL_DATE)
        } catch (_: Exception) {
            null
        }
    }
}
    /*
    override fun obtenerClientes(
        onSuccess: (List<ClienteDTO>) -> Unit,
        onError: () -> Unit
    ) {
        apiService.obtenerClientesCall().enqueue(object : Callback<List<ClienteDTO>> {
            override fun onResponse(
                call: Call<List<ClienteDTO>>,
                response: Response<List<ClienteDTO>>
            ) {
                if (response.isSuccessful && response.body() != null) {
                    onSuccess(response.body()!!)
                } else {
                    onError()
                }
            }

            override fun onFailure(call: Call<List<ClienteDTO>>, t: Throwable) {
                onError()
            }
        })
    }

    override fun obtenerEncargos(
        onSuccess: (List<EncargoDTO>) -> Unit,
        onError: () -> Unit
    ) {
        apiService.obtenerEncargosCall().enqueue(object : Callback<List<EncargoDTO>> {
            override fun onResponse(
                call: Call<List<EncargoDTO>>,
                response: Response<List<EncargoDTO>>
            ) {
                if (response.isSuccessful && response.body() != null) {
                    onSuccess(response.body()!!)
                } else {
                    onError()
                }
            }

            override fun onFailure(call: Call<List<EncargoDTO>>, t: Throwable) {
                onError()
            }
        })
    }

    override fun obtenerFotosEncargo(
        idEncargo: Long,
        onSuccess: (List<FotoEncargoDTO>) -> Unit,
        onError: () -> Unit
    ) {
        apiService.obtenerFotosEncargoCall(idEncargo).enqueue(object : Callback<List<FotoEncargoDTO>> {
            override fun onResponse(call: Call<List<FotoEncargoDTO>>, response: Response<List<FotoEncargoDTO>>) {
                if (response.isSuccessful && response.body() != null) onSuccess(response.body()!!)
                else onError()
            }
            override fun onFailure(call: Call<List<FotoEncargoDTO>>, t: Throwable) = onError()
        })
    }

    override fun guardarTrabajoCompleto(
        formulario: EstadoFormularioTrabajo,
        onSuccess: (EncargoDTO) -> Unit,
        onError: () -> Unit
    ) {
        val clienteNuevo = ClienteDTO(
            id = formulario.idCliente ?: 0L,
            nombre = formulario.nombreCliente,
            telefono = formulario.telefonoCliente,
            titulosEncargos = listOf(formulario.tituloProyecto)
        )

        apiService.crearClienteCall(clienteNuevo).enqueue(object : Callback<ClienteDTO> {
            override fun onResponse(call: Call<ClienteDTO>, respCliente: Response<ClienteDTO>) {
                val clienteGuardado = respCliente.body()
                if (!respCliente.isSuccessful || clienteGuardado == null) {
                    onError()
                    return
                }

                val encargoNuevo = EncargoDTO(
                    id = 0L,
                    titulo = formulario.tituloProyecto,
                    estado = formulario.estadoTrabajo,
                    mediciones = formulario.mediciones.ifBlank { null },
                    materiales = formulario.materialesTexto.ifBlank { null },
                    fechaCreacion = null,
                    fechaEntregaEstimada = null,
                    clienteId = clienteGuardado.id,
                    nombreCliente = clienteGuardado.nombre
                )

                apiService.crearEncargoCall(encargoNuevo).enqueue(object : Callback<EncargoDTO> {
                    override fun onResponse(call: Call<EncargoDTO>, respEncargo: Response<EncargoDTO>) {
                        val encargoGuardado = respEncargo.body()
                        if (!respEncargo.isSuccessful || encargoGuardado == null) {
                            onError()
                            return
                        }

                        val fotosDto = formulario.rutasImagenes
                            .map { it.trim() }
                            .filter { it.isNotEmpty() }
                            .distinct()
                            .map { ruta ->
                                FotoEncargoDTO(
                                    idEncargo = encargoGuardado.id,
                                    rutaFoto = ruta
                                )
                            }

                        if (fotosDto.isEmpty()) {
                            onSuccess(encargoGuardado)
                            return
                        }

                        apiService.guardarFotosEncargoCall(encargoGuardado.id, fotosDto)
                            .enqueue(object : Callback<List<FotoEncargoDTO>> {
                                override fun onResponse(
                                    call: Call<List<FotoEncargoDTO>>,
                                    respFotos: Response<List<FotoEncargoDTO>>
                                ) {
                                    if (respFotos.isSuccessful) onSuccess(encargoGuardado) else onError()
                                }
                                override fun onFailure(call: Call<List<FotoEncargoDTO>>, t: Throwable) = onError()
                            })
                    }
                    override fun onFailure(call: Call<EncargoDTO>, t: Throwable) = onError()
                })
            }
            override fun onFailure(call: Call<ClienteDTO>, t: Throwable) = onError()
        })
    }

    override fun guardarFotosEncargo(
        idEncargo: Long,
        rutasFotos: List<String>,
        onSuccess: () -> Unit,
        onError: () -> Unit
    ) {
        val fotosDto = rutasFotos
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .map { ruta ->
                FotoEncargoDTO(
                    idEncargo = idEncargo,
                    rutaFoto = ruta
                )
            }

        if (fotosDto.isEmpty()) {
            onSuccess()
            return
        }

        apiService.guardarFotosEncargoCall(idEncargo, fotosDto)
            .enqueue(object : Callback<List<FotoEncargoDTO>> {
                override fun onResponse(
                    call: Call<List<FotoEncargoDTO>>,
                    response: Response<List<FotoEncargoDTO>>
                ) {
                    if (response.isSuccessful) {
                        onSuccess()
                    } else {
                        onError()
                    }
                }

                override fun onFailure(call: Call<List<FotoEncargoDTO>>, t: Throwable) {
                    onError()
                }
            })
    }

    override fun eliminarCliente(
        idCliente: Long,
        onSuccess: () -> Unit,
        onError: () -> Unit
    ) {
        apiService.eliminarClienteCall(idCliente)
            .enqueue(object : Callback<Unit> {
                override fun onResponse(
                    call: Call<Unit>,
                    response: Response<Unit>
                ) {
                    if (response.isSuccessful) {
                        onSuccess()
                    } else {
                        onError()
                    }
                }

                override fun onFailure(call: Call<Unit>, t: Throwable) {
                    onError()
                }
            })
    }
}

     */
