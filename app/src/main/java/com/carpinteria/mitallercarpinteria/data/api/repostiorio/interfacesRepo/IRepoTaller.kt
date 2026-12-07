package com.carpinteria.mitallercarpinteria.data.repositorio.interfacesRepo

import com.carpinteria.mitallercarpinteria.data.model.ClienteDTO
import com.carpinteria.mitallercarpinteria.data.model.EncargoDTO
import com.carpinteria.mitallercarpinteria.data.model.FotoEncargoDTO
import com.carpinteria.mitallercarpinteria.ui.viewModels.Uis.EstadoFormularioTrabajo

/**
 * Define las operaciones de datos que pueden usar los ViewModels del taller.
 * Las implementaciones pueden obtener los datos de una fuente remota o local.
 */
interface IRepoTaller {
    /**
     * Solicita la lista de clientes.
     * @param onSuccess recibe la lista si la operación termina correctamente
     * @param onError se ejecuta si la operación falla
     */
    fun obtenerClientes(
        onSuccess: (List<ClienteDTO>) -> Unit,
        onError: () -> Unit
    )

    /**
     * Solicita la lista de encargos.
     * @param onSuccess recibe la lista si la operación termina correctamente
     * @param onError se ejecuta si la operación falla
     */
    fun obtenerEncargos(
        onSuccess: (List<EncargoDTO>) -> Unit,
        onError: () -> Unit
    )

    /**
     * Guarda los datos del cliente, el encargo y las fotos del formulario.
     * @param formulario datos introducidos en el asistente
     * @param onSuccess recibe el encargo guardado
     * @param onError se ejecuta si falla el guardado
     */
    fun guardarTrabajoCompleto(
        formulario: EstadoFormularioTrabajo,
        onSuccess: (EncargoDTO) -> Unit,
        onError: () -> Unit = {}
    )

    /**
     * Obtiene las fotos asociadas a un encargo.
     * @param idEncargo identificador del encargo
     * @param onSuccess recibe las fotos encontradas
     * @param onError se ejecuta si falla la consulta
     */
    fun obtenerFotosEncargo(
        idEncargo: Long,
        onSuccess: (List<FotoEncargoDTO>) -> Unit,
        onError: () -> Unit = {}
    )

    /**
     * Guarda las rutas de foto asociadas a un encargo.
     * @param idEncargo identificador del encargo
     * @param rutasFotos rutas de las fotos que se guardarán
     * @param onSuccess se ejecuta si se guardan correctamente
     * @param onError se ejecuta si falla el guardado
     */
    fun guardarFotosEncargo(
        idEncargo: Long,
        rutasFotos: List<String>,
        onSuccess: () -> Unit = {},
        onError: () -> Unit = {}
    )

    /**
     * Solicita eliminar un cliente.
     * @param idCliente identificador del cliente que se eliminará
     * @param onSuccess se ejecuta si la eliminación termina correctamente
     * @param onError se ejecuta si falla la eliminación
     */
    fun eliminarCliente(
        idCliente: Long,
        onSuccess: () -> Unit = {},
        onError: () -> Unit = {}
    )
}
