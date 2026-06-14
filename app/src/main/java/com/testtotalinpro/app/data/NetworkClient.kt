package com.testtotalinpro.app.data

import android.content.Context
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object NetworkClient {
    private const val PREFS_NAME = "api_settings"
    private const val KEY_BASE_URL = "base_url"
    
    // Default URL: 10.0.2.2 is localhost on developer's machine in Android Emulator
    private const val DEFAULT_BASE_URL = "http://10.0.2.2:8000/"
    
    private var currentBaseUrl = DEFAULT_BASE_URL
    @Volatile
    private var apiService: ApiService? = null

    fun initialize(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedUrl = prefs.getString(KEY_BASE_URL, DEFAULT_BASE_URL) ?: DEFAULT_BASE_URL
        setBaseUrlInternal(savedUrl)
    }

    fun getBaseUrl(): String = currentBaseUrl

    fun updateBaseUrl(context: Context, newUrl: String) {
        val formattedUrl = setBaseUrlInternal(newUrl)
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_BASE_URL, formattedUrl).apply()
    }

    private fun setBaseUrlInternal(newUrl: String): String {
        var formattedUrl = newUrl.trim()
        if (formattedUrl.isEmpty()) {
            formattedUrl = DEFAULT_BASE_URL
        } else {
            if (!formattedUrl.startsWith("http://") && !formattedUrl.startsWith("https://")) {
                formattedUrl = "http://$formattedUrl"
            }
            if (!formattedUrl.endsWith("/")) {
                formattedUrl += "/"
            }
        }
        synchronized(this) {
            currentBaseUrl = formattedUrl
            apiService = null // Invalidate cached service to rebuild with new URL
        }
        return formattedUrl
    }

    fun getService(): ApiService {
        val localInstance = apiService
        if (localInstance != null) {
            return localInstance
        }

        return synchronized(this) {
            var localInstance2 = apiService
            if (localInstance2 == null) {
                val logging = HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BODY
                }
                val okHttpClient = OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .build()

                val retrofit = Retrofit.Builder()
                    .baseUrl(currentBaseUrl)
                    .client(okHttpClient)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()

                localInstance2 = retrofit.create(ApiService::class.java)
                apiService = localInstance2
            }
            localInstance2!!
        }
    }
}
