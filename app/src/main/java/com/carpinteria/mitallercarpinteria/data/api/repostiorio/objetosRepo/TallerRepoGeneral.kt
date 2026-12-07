package com.carpinteria.mitallercarpinteria.data.repositorio.objetosRepo

import com.carpinteria.mitallercarpinteria.data.api.repostiorio.retrofit.RetrofitClient
import com.carpinteria.mitallercarpinteria.data.repositorio.reposRetrofit.TallerRepoRemoto

// Punto central desde el que los ViewModels obtienen la implementación del repositorio.
object TallerRepoGeneral {
    // Alternativa con datos de prueba en memoria para trabajar sin el backend.
    //val repo = TallerRepoLocal()

    // Implementación activa: usa Retrofit para comunicarse con el backend.
    val repo = TallerRepoRemoto(RetrofitClient.apiService)
}
