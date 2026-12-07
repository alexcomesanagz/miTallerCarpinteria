package com.carpinteria.mitallercarpinteria.data.api.repostiorio.retrofit

import android.util.Log
import com.carpinteria.mitallercarpinteria.data.api.TallerApiService
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    //"http://10.0.2.2:8080/"
    // Dirección del backend en la red actual; puede cambiar al conectarse a otra Wi-Fi.
    // Es la raíz del servidor: TallerApiService añade las rutas api/clientes y api/encargos.
    private const val BASE_URL = "http://192.168.1.132:8080/"

    // Registra en Logcat la URL y el código HTTP de cada petición y respuesta.
    private val logInterceptor = Interceptor { chain ->
        val request = chain.request()
        Log.d("OKHTTP_TALLER", "Enviando ${request.method} ${request.url}")
        val response = chain.proceed(request)
        Log.d("OKHTTP_TALLER", "Respuesta ${response.code} para ${request.url}")
        response
    }

    // Configura las peticiones HTTP y cuánto espera al conectar y recibir una respuesta.
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(logInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    // Crea Retrofit al usarlo por primera vez y prepara la conversión JSON con Gson.
    val apiService: TallerApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TallerApiService::class.java)
    }
}
