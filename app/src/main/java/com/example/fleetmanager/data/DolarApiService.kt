package com.example.fleetmanager.data

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET

// 1. Modelo para mapear el JSON que devuelve DolarApi
data class DolarOficialResponse(
    val promedio: Float,      // Tasa BCV (ej. 36.5)
    val fechaActualizacion: String?
)

// 2. Interfaz Retrofit
interface DolarApiService {
    @GET("v1/dolares/oficial")
    suspend fun getDolarOficial(): DolarOficialResponse
}

// 3. Cliente Singleton de Retrofit
object DolarApiClient {
    private const val BASE_URL = "https://ve.dolarapi.com/"

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    val api: DolarApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(DolarApiService::class.java)
    }
}