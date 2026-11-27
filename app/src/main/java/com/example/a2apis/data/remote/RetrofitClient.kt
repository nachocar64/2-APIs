package com.example.a2apis.data.remote

import com.example.a2apis.data.remote.mlp.MlpApiService
import com.example.a2apis.data.remote.poke.PokeApiService
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private const val BASE_URL_MLP = "https://ponyapi.net/v1/"

    private const val BASE_URL_POKE = "https://pokeapi.co/api/v2/"

    private val clienteHttp: OkHttpClient = OkHttpClient.Builder()
        // Muestra cada petición en Logcat (filtrar por "OkHttp"). Útil para depurar y para clase.
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
        .build()

    val mlpApiService: MlpApiService by lazy {
        createRetrofit(BASE_URL_MLP).create(MlpApiService::class.java)
    }

    val pokeApiService: PokeApiService by lazy {
        createRetrofit(BASE_URL_POKE).create(PokeApiService::class.java)
    }

    private fun createRetrofit(baseUrl: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(clienteHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
}