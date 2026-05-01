package com.nisha.phishtrapx.data.remote

import com.nisha.phishtrapx.data.store.SessionManager
import com.nisha.phishtrapx.App
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first   // <-- FIX added

object RetrofitClient {


    //private const val BASE_URL = "http://10.69.183.33:8000/"
    //private const val BASE_URL = "http://192.168.1.31:8000/"
    //private const val BASE_URL = "http://192.168.1.44:8000/"
    const val BASE_URL = "http://10.0.2.2:8000/"



    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val authInterceptor = Interceptor { chain ->

        val token = try {
            val session = SessionManager(App.instance)
            runBlocking { session.getToken.first() ?: "" }
        } catch (e: Exception) {
            ""
        }

        val request = chain.request().newBuilder().apply {
            if (token.isNotEmpty()) {
                addHeader("Authorization", "Bearer $token")
            }
        }.build()

        chain.proceed(request)
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(logging)
        .addInterceptor(authInterceptor)
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    val instance: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
}