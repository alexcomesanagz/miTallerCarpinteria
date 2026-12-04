package com.carpinteria.mitallercarpinteria.data.model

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