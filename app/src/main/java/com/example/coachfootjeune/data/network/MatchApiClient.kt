package com.example.coachfootjeune.data.network

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

object MatchApiClient {
    fun createMatchApiService(baseUrl: String, enableLogging: Boolean): MatchApiService {
        val httpClient = OkHttpClient.Builder().apply {
            if (enableLogging) {
                addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
            }
        }.build()
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(httpClient)
            .addConverterFactory(MatchJsonParser.json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(MatchApiService::class.java)
    }
}
