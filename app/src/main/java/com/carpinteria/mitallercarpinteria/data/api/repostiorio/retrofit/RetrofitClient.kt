package com.carpinteria.mitallercarpinteria.data.api.repostiorio.retrofit

import android.util.Log
import com.carpinteria.mitallercarpinteria.data.api.TallerApiService
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    // 10.0.2.2 redirige al localhost del ordenador anfitrión en el emulador de Android
    //
    // https://enlarge-jim-establish-options.trycloudflare.com
    // la url actual cambia si se reinicia el dispostivo mediante cloudflare
    private const val BASE_URL = "https://enlarge-jim-establish-options.trycloudflare.com"

    private val logInterceptor = Interceptor { chain ->
        val request = chain.request()
        Log.d("OKHTTP_TALLER", "Enviando ${request.method} ${request.url}")
        val response = chain.proceed(request)
        Log.d("OKHTTP_TALLER", "Respuesta ${response.code} para ${request.url}")
        response
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(logInterceptor)
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    val apiService: TallerApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TallerApiService::class.java)
    }

    /*
    val apiService: TallerApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TallerApiService::class.java)
    }

     */
}