package com.carpinteria.mitallercarpinteria.data.model

/**
 * Datos de un encargo que devuelve el backend y muestra la app.
 * @param id identificador del encargo
 * @param titulo nombre o título del trabajo
 * @param estado situación actual del trabajo
 * @param mediciones medidas del trabajo, si existen
 * @param materiales materiales del trabajo, si se han indicado
 * @param fechaCreacion fecha en que se creó el encargo
 * @param fechaEntregaEstimada fecha prevista de entrega
 * @param clienteId identificador del cliente asociado
 * @param nombreCliente nombre del cliente asociado
 */
data class EncargoDTO(
    val id: Long,
    val titulo: String,
    val estado: String,
    val mediciones: String?,
    val materiales: String?,
    val fechaCreacion: String?,
    val fechaEntregaEstimada: String?,
    val clienteId: Long?,
    val nombreCliente: String?
)
