package com.carpinteria.mitallercarpinteria.data.model

/**
 * Datos de una foto vinculada a un encargo.
 * @param id identificador de la foto, opcional antes de guardarla
 * @param idEncargo identificador del encargo al que pertenece
 * @param rutaFoto ubicación o ruta de la imagen
 */
data class FotoEncargoDTO(
    val id: Long? = null,
    val idEncargo: Long,
    val rutaFoto: String
)
