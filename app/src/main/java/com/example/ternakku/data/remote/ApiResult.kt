package com.example.ternakku.data.remote

import com.google.gson.JsonParser
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

sealed interface ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>
    data class Error(val message: String, val code: Int? = null) : ApiResult<Nothing>
}

/**
 * Membungkus pemanggilan API supaya UI selalu mendapat pesan error yang siap
 * ditampilkan. Backend mengirim pesan error pada field "message" (auth) atau
 * pada array "errors" (validasi express-validator).
 */
suspend fun <T> safeApiCall(block: suspend () -> T): ApiResult<T> {
    return try {
        ApiResult.Success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        val raw = runCatching { e.response()?.errorBody()?.string() }.getOrNull()
        val message = extractMessage(raw) ?: "Terjadi kesalahan (kode ${e.code()})"
        ApiResult.Error(message, e.code())
    } catch (e: IOException) {
        ApiResult.Error("Tidak dapat terhubung ke server. Pastikan backend sudah berjalan.")
    } catch (e: Exception) {
        ApiResult.Error(e.message ?: "Terjadi kesalahan tidak terduga")
    }
}

private fun extractMessage(raw: String?): String? {
    if (raw.isNullOrBlank()) return null
    return runCatching {
        val json = JsonParser.parseString(raw)
        if (!json.isJsonObject) return@runCatching null
        val obj = json.asJsonObject
        val message = obj.get("message")?.takeIf { !it.isJsonNull }?.asString
        if (!message.isNullOrBlank()) return@runCatching message

        obj.getAsJsonArray("errors")
            ?.firstOrNull()
            ?.asJsonObject
            ?.get("msg")
            ?.takeIf { !it.isJsonNull }
            ?.asString
    }.getOrNull()
}
