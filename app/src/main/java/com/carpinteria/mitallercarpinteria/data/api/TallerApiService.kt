package com.carpinteria.mitallercarpinteria.data.api

import com.carpinteria.mitallercarpinteria.data.model.ClienteDTO
import com.carpinteria.mitallercarpinteria.data.model.EncargoDTO
import com.carpinteria.mitallercarpinteria.data.model.EncargoRequestDTO
import com.carpinteria.mitallercarpinteria.data.model.FotoEncargoDTO
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * Declara las llamadas HTTP disponibles; Retrofit genera su implementación.
 */
interface TallerApiService {

    /** Solicita al backend la lista de clientes. */
    @GET("api/clientes")
    fun obtenerClientesCall(): Call<List<ClienteDTO>>

    /** Envía los datos de un cliente para crearlo. */
    @POST("api/clientes")
    fun crearClienteCall(@Body cliente: ClienteDTO): Call<ClienteDTO>

    /**
     * Envía los cambios de un cliente existente.
     * @param id identificador que sustituye a {id} en la ruta
     * @param cliente datos actualizados que se envían en el cuerpo
     */
    @PUT("api/clientes/{id}")
    fun actualizarClienteCall(
        @Path("id") id: Long,
        @Body cliente: ClienteDTO
    ): Call<ClienteDTO>

    /** Solicita eliminar el cliente indicado. */
    @DELETE("api/clientes/{id}")
    fun eliminarClienteCall(@Path("id") id: Long): Call<Unit>

    /** Solicita al backend la lista de encargos. */
    @GET("api/encargos")
    fun obtenerEncargosCall(): Call<List<EncargoDTO>>

    /** Envía los datos necesarios para crear un encargo. */
    @POST("api/encargos")
    fun crearEncargoCall(@Body encargo: EncargoRequestDTO): Call<EncargoDTO>

    /**
     * Envía los cambios de un encargo existente.
     * @param id identificador que sustituye a {id} en la ruta
     * @param encargo datos actualizados que se envían en el cuerpo
     */
    @PUT("api/encargos/{id}")
    fun actualizarEncargoCall(
        @Path("id") id: Long,
        @Body encargo: EncargoRequestDTO
    ): Call<EncargoDTO>

    /** Solicita las rutas de las fotos asociadas al encargo. */
    @GET("api/encargos/{id}/fotos")
    fun obtenerFotosEncargoCall(@Path("id") idEncargo: Long): Call<List<String>>

    /**
     * Envía las fotos que se asociarán al encargo.
     * @param idEncargo identificador que sustituye a {id} en la ruta
     * @param fotos datos de las fotos que se envían en el cuerpo
     */
    @POST("api/encargos/{id}/fotos")
    fun guardarFotosEncargoCall(
        @Path("id") idEncargo: Long,
        @Body fotos: List<FotoEncargoDTO>
    ): Call<List<FotoEncargoDTO>>
}
