package com.carpinteria.mitallercarpinteria.data.model

/**
 * Datos de un cliente que la app recibe o envía al backend.
 * @param id identificador del cliente
 * @param nombre nombre del cliente
 * @param telefono teléfono de contacto, si está disponible
 * @param titulosEncargos títulos de los trabajos asociados, si se incluyen
 */
data class ClienteDTO(
    val id: Long,
    val nombre: String,
    val telefono: String?,
    val titulosEncargos: List<String>?
)
