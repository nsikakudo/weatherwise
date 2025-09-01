package com.example.weatherwise.core.services.interceptor

import com.example.weatherwise.di.ApiKey
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthInterceptor @Inject constructor(
    @ApiKey private val apiKey: String
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val url = original.url.newBuilder()
            .addQueryParameter("appid", apiKey)
            .build()

        val request = original.newBuilder().url(url).build()
        return chain.proceed(request)
    }
}