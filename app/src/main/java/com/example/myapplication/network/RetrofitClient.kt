package com.example.myapplication.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    // FastAPI Backend - Update with your local IP address
    // For physical device on same WiFi: http://YOUR_LOCAL_IP:8000/
    // For Android emulator: http://10.0.2.2:8000/
    private const val BASE_URL = "http://10.0.2.2:8000/"
    
    // Default admin credentials (change in production)
    const val DEMO_EMAIL = "admin@sensesafe.com"
    const val DEMO_PASSWORD = "admin123"
    const val DEMO_TOKEN = "demo_token_for_testing_only"

    val instance: ApiService by lazy {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        retrofit.create(ApiService::class.java)
    }
}
