package com.espa.mybiblio.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    // MODIFIER CETTE IP : Utilisez l'IP de votre machine (ex: 192.168.1.x) ou 10.0.2.2 pour l'émulateur
    private const val BASE_URL = "https://felt-tip-hardiness-contents.ngrok-free.dev/api/"

    private var token: String? = null

    /**
     * Définit le jeton d'authentification Bearer pour les requêtes futures.ç
     */
    fun setToken(t: String) { 
        token = t 
    }

    /**
     * Supprime le jeton (déconnexion).
     */
    fun clearToken() { 
        token = null 
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val req = chain.request().newBuilder()
                .addHeader("Accept", "application/json")
                .addHeader("ngrok-skip-browser-warning", "true")
                .apply { 
                    token?.let { addHeader("Authorization", "Bearer $it") } 
                }
                .build()
            chain.proceed(req)
        }
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .build()

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
