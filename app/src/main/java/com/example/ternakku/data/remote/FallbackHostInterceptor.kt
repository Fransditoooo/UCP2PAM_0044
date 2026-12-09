package com.example.ternakku.data.remote

import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException

/**
 * Kalau alamat API utama tidak bisa dihubungi, request diulang sekali ke alamat
 * cadangan. Berguna karena base URL default (10.0.2.2) hanya berlaku pada
 * emulator dengan NAT standar; bila emulator memakai jalur lain, fallback ke
 * 127.0.0.1 akan berhasil selama `adb reverse tcp:3000 tcp:3000` dijalankan.
 */
class FallbackHostInterceptor(private val fallbackBaseUrl: String) : Interceptor {

    private val fallback = fallbackBaseUrl.toHttpUrlOrNull()

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        return try {
            chain.proceed(request)
        } catch (e: IOException) {
            val target = fallback
            if (target == null || request.url.host == target.host && request.url.port == target.port) {
                throw e
            }
            val retryUrl = request.url.newBuilder()
                .scheme(target.scheme)
                .host(target.host)
                .port(target.port)
                .build()
            chain.proceed(request.newBuilder().url(retryUrl).build())
        }
    }
}
