package com.carpinteria.mitallercarpinteria.data.repositorio.reposLocal

import com.carpinteria.mitallercarpinteria.data.model.ClienteDTO
import com.carpinteria.mitallercarpinteria.data.model.EncargoDTO
import com.carpinteria.mitallercarpinteria.data.model.FotoEncargoDTO
import com.carpinteria.mitallercarpinteria.data.repositorio.interfacesRepo.IRepoTaller
import com.carpinteria.mitallercarpinteria.ui.viewModels.Uis.EstadoFormularioTrabajo
import java.time.LocalDate
import java.time.format.DateTimeFormatter

// Repositorio alternativo de pruebas: conserva datos de ejemplo en memoria, sin llamar al backend.
class TallerRepoLocal : IRepoTaller {
    // Clientes de ejemplo para probar las pantallas sin datos remotos.
    private val listaClientesFalsos = mutableListOf(
        ClienteDTO(id = 1L, nombre = "Carmen Ruiz", telefono = "600111222", titulosEncargos = listOf("Armario de roble")),
        ClienteDTO(id = 2L, nombre = "Manuel Ortega", telefono = "600333444", titulosEncargos = listOf("Mesa de comedor")),
        ClienteDTO(id = 3L, nombre = "Pilar Gómez", telefono = "600555666", titulosEncargos = listOf("Puerta de entrada"))
    )

    // Encargos de ejemplo asociados a esos clientes.
    private val listaEncargosFalsos = mutableListOf(
        EncargoDTO(
            id = 1L,
            titulo = "Armario de roble",
            estado = "En curso",
            mediciones = null,
            materiales = "Roble",
            fechaCreacion = "2026-01-01",
            fechaEntregaEstimada = "2026-02-01",
            clienteId = 1L,
            nombreCliente = "Carmen Ruiz"
        )
    )

    // Asocia cada encargo con sus fotos de ejemplo.
    private val fotosPorEncargo = mutableMapOf<Long, MutableList<FotoEncargoDTO>>(
        1L to mutableListOf(
            FotoEncargoDTO(
                id = 1L,
                idEncargo = 1L,
                rutaFoto = "https://images.unsplash.com/photo-1659930087003-2d64e33181f7?auto=format&fit=crop&w=900&q=82"
            )
        )
    )

    // Devuelve los clientes de prueba; si no hay datos, notifica el error.
    override fun obtenerClientes(
        onSuccess: (List<ClienteDTO>) -> Unit,
        onError: () -> Unit
    ) {
        if (listaClientesFalsos.isNotEmpty()) {
            onSuccess(listaClientesFalsos)
        } else {
            onError()
        }
    }

    // Devuelve los encargos de prueba; si no hay datos, notifica el error.
    override fun obtenerEncargos(
        onSuccess: (List<EncargoDTO>) -> Unit,
        onError: () -> Unit
    ) {
        if (listaEncargosFalsos.isNotEmpty()) {
            onSuccess(listaEncargosFalsos)
        } else {
            onError()
        }
    }

    // Devuelve las fotos del encargo o una lista vacía si no tiene.
    override fun obtenerFotosEncargo(
        idEncargo: Long,
        onSuccess: (List<FotoEncargoDTO>) -> Unit,
        onError: () -> Unit
    ) {
        onSuccess(fotosPorEncargo[idEncargo].orEmpty())
    }

    override fun guardarTrabajoCompleto(
        formulario: EstadoFormularioTrabajo,
        onSuccess: (EncargoDTO) -> Unit,
        onError: () -> Unit
    ) {
        // 1. Crear o actualizar Cliente
        // Si el formulario no trae ID, genera uno mayor que los ya existentes.
        val idCliente = formulario.idCliente ?: ((listaClientesFalsos.maxOfOrNull { it.id } ?: 0L) + 1L)
        val indiceCliente = listaClientesFalsos.indexOfFirst { it.id == idCliente }

        if (indiceCliente >= 0) {
            val existente = listaClientesFalsos[indiceCliente]
            listaClientesFalsos[indiceCliente] = existente.copy(
                nombre = formulario.nombreCliente,
                telefono = formulario.telefonoCliente,
                titulosEncargos = listOf(formulario.tituloProyecto)
            )
        } else {
            listaClientesFalsos.add(
                ClienteDTO(
                    id = idCliente,
                    nombre = formulario.nombreCliente,
                    telefono = formulario.telefonoCliente,
                    titulosEncargos = listOf(formulario.tituloProyecto)
                )
            )
        }

        // 2. Crear o actualizar Encargo
        // Busca si ya existe un encargo para ese cliente y reutiliza su ID al editar.
        val indiceEncargo = listaEncargosFalsos.indexOfFirst { it.clienteId == idCliente }
        val idEncargo = if (indiceEncargo >= 0) {
            listaEncargosFalsos[indiceEncargo].id
        } else {
            (listaEncargosFalsos.maxOfOrNull { it.id } ?: 0L) + 1L
        }

        val hoyIso = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        val fechaCreacionFinal = if (indiceEncargo >= 0) {
            listaEncargosFalsos[indiceEncargo].fechaCreacion
        } else {
            hoyIso
        }

        val fechaEntregaSolicitada = formulario.fechaEntregaEstimada.ifBlank {
            if (indiceEncargo >= 0) listaEncargosFalsos[indiceEncargo].fechaEntregaEstimada else null
        }

        // Evita guardar una entrega anterior a la fecha de creación.
        val fechaEntregaValidada = if (fechaEntregaSolicitada != null && fechaCreacionFinal != null) {
            try {
                val formatter = DateTimeFormatter.ISO_LOCAL_DATE
                val fCreacion = LocalDate.parse(fechaCreacionFinal, formatter)
                val fEntrega = LocalDate.parse(fechaEntregaSolicitada, formatter)
                if (fEntrega.isBefore(fCreacion)) fCreacion.format(formatter) else fechaEntregaSolicitada
            } catch (_: Exception) {
                fechaEntregaSolicitada
            }
        } else {
            fechaEntregaSolicitada
        }

        val encargoGuardado = EncargoDTO(
            id = idEncargo,
            titulo = formulario.tituloProyecto,
            estado = formulario.estadoTrabajo,
            mediciones = formulario.mediciones.ifBlank { null },
            materiales = formulario.materialesTexto.ifBlank { null },
            fechaCreacion = fechaCreacionFinal,
            fechaEntregaEstimada = fechaEntregaValidada,
            clienteId = idCliente,
            nombreCliente = formulario.nombreCliente
        )

        if (indiceEncargo >= 0) {
            listaEncargosFalsos[indiceEncargo] = encargoGuardado
        } else {
            listaEncargosFalsos.add(encargoGuardado)
        }

        // 3. Guarda las rutas limpias y sin duplicados asociadas al encargo.
        val fotosLimpias = formulario.rutasImagenes
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .mapIndexed { idx, ruta ->
                FotoEncargoDTO(
                    id = (idx + 1).toLong(),
                    idEncargo = idEncargo,
                    rutaFoto = ruta
                )
            }
        fotosPorEncargo[idEncargo] = fotosLimpias.toMutableList()

        onSuccess(encargoGuardado)
    }

    // Sustituye la lista de fotos del encargo por las rutas recibidas.
    override fun guardarFotosEncargo(
        idEncargo: Long,
        rutasFotos: List<String>,
        onSuccess: () -> Unit,
        onError: () -> Unit
    ) {
        val limpias = rutasFotos
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .mapIndexed { index, ruta ->
                FotoEncargoDTO(
                    id = (index + 1).toLong(),
                    idEncargo = idEncargo,
                    rutaFoto = ruta
                )
            }
        fotosPorEncargo[idEncargo] = limpias.toMutableList()
        onSuccess()
    }

    // Elimina en memoria el cliente, sus encargos y las fotos asociadas.
    override fun eliminarCliente(
        idCliente: Long,
        onSuccess: () -> Unit,
        onError: () -> Unit
    ) {
        val idsEncargosABorrar = listaEncargosFalsos
            .filter { it.clienteId == idCliente }
            .map { it.id }

        idsEncargosABorrar.forEach { idEncargo ->
            fotosPorEncargo.remove(idEncargo)
        }

        listaEncargosFalsos.removeAll { it.clienteId == idCliente }
        val eliminado = listaClientesFalsos.removeAll { it.id == idCliente }

        if (eliminado) {
            onSuccess()
        } else {
            onError()
        }
    }
}
