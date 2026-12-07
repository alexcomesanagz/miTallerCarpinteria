package com.carpinteria.mitallercarpinteria.data.model

/**
 * Datos que la app envía al backend para crear o actualizar un encargo.
 * @param clienteId identificador del cliente relacionado, si ya está disponible
 * @param titulo título del trabajo
 * @param estado estado actual del trabajo
 * @param mediciones medidas introducidas
 * @param materiales materiales indicados
 * @param fechaCreacion fecha de creación, si se envía
 * @param fechaEntregaEstimada fecha prevista de entrega
 * @param rutasFotos rutas de las fotos asociadas; puede omitirse
 */
data class EncargoRequestDTO(
    val clienteId: Long?,
    val titulo: String,
    val estado: String,
    val mediciones: String?,
    val materiales: String?,
    val fechaCreacion: String?,
    val fechaEntregaEstimada: String?,
    val rutasFotos: List<String>? = null
)
