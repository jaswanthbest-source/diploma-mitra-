package com.example.data.chatbot

import com.example.BuildConfig
import com.google.android.gms.tasks.Tasks
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.squareup.moshi.Moshi
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

class FirebaseAuthInterceptor(
  private val authProvider: () -> FirebaseAuth = { Firebase.auth },
) : Interceptor {

  override fun intercept(chain: Interceptor.Chain): Response {
    val original = chain.request()
    val user = authProvider().currentUser
    val token =
      if (user != null) {
        runCatching { Tasks.await(user.getIdToken(false), 5, TimeUnit.SECONDS).token }.getOrNull()
      } else {
        null
      }

    val authedRequest =
      if (!token.isNullOrBlank()) {
        original.newBuilder().header("Authorization", "Bearer $token").build()
      } else {
        original
      }

    val response = chain.proceed(authedRequest)

    // If token expired just before reaching server, refresh once cleanly.
    if (response.code == 401 && user != null) {
      val refreshed =
        runCatching { Tasks.await(user.getIdToken(true), 5, TimeUnit.SECONDS).token }.getOrNull()
      if (!refreshed.isNullOrBlank() && refreshed != token) {
        response.close()
        val retryRequest =
          original.newBuilder().header("Authorization", "Bearer $refreshed").build()
        return chain.proceed(retryRequest)
      }
    }

    return response
  }
}

object ChatbotNetworkClient {
  val moshi: Moshi by lazy { Moshi.Builder().build() }

  private val okHttpClient: OkHttpClient by lazy {
    val logging =
      HttpLoggingInterceptor().apply {
        level =
          if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC
          else HttpLoggingInterceptor.Level.NONE
        redactHeader("Authorization")
        redactHeader("Cookie")
      }
    OkHttpClient.Builder()
      .connectTimeout(10, TimeUnit.SECONDS)
      .readTimeout(25, TimeUnit.SECONDS)
      .writeTimeout(15, TimeUnit.SECONDS)
      .addInterceptor(FirebaseAuthInterceptor())
      .addInterceptor(logging)
      .build()
  }

  private val retrofit: Retrofit by lazy {
    val rawUrl = BuildConfig.CHATBOT_BASE_URL.trim()
    val normalizedBaseUrl = if (rawUrl.endsWith("/")) rawUrl else "$rawUrl/"
    Retrofit.Builder()
      .baseUrl(normalizedBaseUrl)
      .client(okHttpClient)
      .addConverterFactory(MoshiConverterFactory.create(moshi))
      .build()
  }

  val apiService: ChatbotApiService by lazy { retrofit.create(ChatbotApiService::class.java) }
}
