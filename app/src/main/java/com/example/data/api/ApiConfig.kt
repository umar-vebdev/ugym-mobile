package com.example.data.api

import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Single configuration point for the GymTrack backend API.
 * Reads [BASE_URL] from `BuildConfig.API_BASE_URL` (defined in `.env` / `.env.example`,
 * defaulting to `http://10.0.2.2:8000/api/v1/` for the Android emulator).
 * When blank, the app runs against local preview fixtures.
 */
object ApiConfig {
  val BASE_URL: String
    get() = BuildConfig.API_BASE_URL

  val isConfigured: Boolean
    get() = isValidUrl(BASE_URL)

  private fun isValidUrl(url: String): Boolean =
    url.isNotBlank() && (url.startsWith("http://") || url.startsWith("https://"))

  val moshi: Moshi by lazy {
    Moshi.Builder()
      .addLast(KotlinJsonAdapterFactory())
      .build()
  }

  private val errorAdapter by lazy {
    moshi.adapter(ApiErrorEnvelope::class.java)
  }

  fun createApiService(
    tokenProvider: () -> String?,
    languageProvider: () -> String = { "ru" },
    baseUrl: String = BASE_URL,
  ): UGymApiService? {
    if (!isValidUrl(baseUrl)) return null

    val headersInterceptor = Interceptor { chain ->
      val token = tokenProvider()
      val lang = languageProvider().ifBlank { "ru" }
      val requestBuilder = chain.request().newBuilder()
        .header("Accept", "application/json")
        .header("Accept-Language", lang)
      if (!token.isNullOrBlank()) {
        requestBuilder.header("Authorization", "Bearer $token")
      }
      chain.proceed(requestBuilder.build())
    }

    val loggingInterceptor = HttpLoggingInterceptor().apply {
      level = if (BuildConfig.DEBUG) {
        HttpLoggingInterceptor.Level.BASIC
      } else {
        HttpLoggingInterceptor.Level.NONE
      }
    }

    val okHttp = OkHttpClient.Builder()
      .addInterceptor(headersInterceptor)
      .addInterceptor(loggingInterceptor)
      .connectTimeout(15, TimeUnit.SECONDS)
      .readTimeout(20, TimeUnit.SECONDS)
      .writeTimeout(20, TimeUnit.SECONDS)
      .build()

    val normalizedUrl = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"

    return Retrofit.Builder()
      .baseUrl(normalizedUrl)
      .client(okHttp)
      .addConverterFactory(MoshiConverterFactory.create(moshi))
      .build()
      .create(UGymApiService::class.java)
  }

  /**
   * Parses GymTrack's standard `{ "error": { "code", "message", "details" } }` payload
   * from a Retrofit [HttpException].
   */
  fun parseApiError(throwable: Throwable): GymTrackApiException {
    if (throwable is GymTrackApiException) return throwable
    if (throwable is HttpException) {
      val code = throwable.code()
      val rawBody = runCatching { throwable.response()?.errorBody()?.string() }.getOrNull()
      if (!rawBody.isNullOrBlank()) {
        val parsed = runCatching { errorAdapter.fromJson(rawBody) }.getOrNull()
        val err = parsed?.error
        if (err != null) {
          val firstDetail = err.details?.values?.firstOrNull()?.firstOrNull()
          val displayMessage = firstDetail ?: err.message
          return GymTrackApiException(
            httpCode = code,
            errorCode = err.code,
            message = displayMessage,
            details = err.details,
          )
        }
      }
      return GymTrackApiException(
        httpCode = code,
        errorCode = "HTTP_$code",
        message = throwable.message() ?: "HTTP $code",
      )
    }
    val rawMsg = throwable.localizedMessage.orEmpty()
    val friendlyMessage =
      when {
        throwable is java.net.SocketTimeoutException ->
          "Сервер не ответил вовремя. Повторите попытку"
        throwable is java.net.ConnectException || throwable is java.net.UnknownHostException ->
          "Нет соединения с сервером. Проверьте подключение"
        throwable is java.io.EOFException ||
          rawMsg.contains("unexpected end of stream", ignoreCase = true) ||
          rawMsg.contains("connection reset", ignoreCase = true) ->
          "Соединение с сервером прервано. Повторите попытку"
        rawMsg.isNotBlank() -> rawMsg
        else -> "Ошибка сети. Попробуйте ещё раз"
      }
    return GymTrackApiException(
      httpCode = null,
      errorCode = "NETWORK_ERROR",
      message = friendlyMessage,
    )
  }
}

class GymTrackApiException(
  val httpCode: Int?,
  val errorCode: String,
  override val message: String,
  val details: Map<String, List<String>>? = null,
) : Exception(message)
