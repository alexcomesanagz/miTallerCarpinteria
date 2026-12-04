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

interface TallerApiService {

    @GET("api/clientes")
    fun obtenerClientesCall(): Call<List<ClienteDTO>>

    @POST("api/clientes")
    fun crearClienteCall(@Body cliente: ClienteDTO): Call<ClienteDTO>

    @PUT("api/clientes/{id}")
    fun actualizarClienteCall(
        @Path("id") id: Long,
        @Body cliente: ClienteDTO
    ): Call<ClienteDTO>

    @DELETE("api/clientes/{id}")
    fun eliminarClienteCall(@Path("id") id: Long): Call<Unit>

    @GET("api/encargos")
    fun obtenerEncargosCall(): Call<List<EncargoDTO>>

    @POST("api/encargos")
    fun crearEncargoCall(@Body encargo: EncargoRequestDTO): Call<EncargoDTO>

    @PUT("api/encargos/{id}")
    fun actualizarEncargoCall(
        @Path("id") id: Long,
        @Body encargo: EncargoRequestDTO
    ): Call<EncargoDTO>

    @GET("api/encargos/{id}/fotos")
    fun obtenerFotosEncargoCall(@Path("id") idEncargo: Long): Call<List<String>>

    @POST("api/encargos/{id}/fotos")
    fun guardarFotosEncargoCall(
        @Path("id") idEncargo: Long,
        @Body fotos: List<FotoEncargoDTO>
    ): Call<List<FotoEncargoDTO>>
}