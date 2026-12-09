package com.example.ternakku.data.repository

import com.example.ternakku.data.model.HewanDto
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.remote.ApiResult
import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.data.remote.safeApiCall

class HewanRepository(private val api: ApiService) {

    suspend fun getAll(): ApiResult<List<HewanDto>> {
        return when (val result = safeApiCall { api.getHewan() }) {
            is ApiResult.Success -> ApiResult.Success(result.data.data.orEmpty())
            is ApiResult.Error -> result
        }
    }

    suspend fun getById(id: Int): ApiResult<HewanDto> {
        return when (val result = safeApiCall { api.getHewanById(id) }) {
            is ApiResult.Success -> {
                val hewan = result.data.data
                if (hewan == null) {
                    ApiResult.Error("Data hewan tidak ditemukan")
                } else {
                    ApiResult.Success(hewan)
                }
            }

            is ApiResult.Error -> result
        }
    }

    suspend fun create(body: HewanRequest): ApiResult<HewanDto> {
        return when (val result = safeApiCall { api.createHewan(body) }) {
            is ApiResult.Success -> {
                val hewan = result.data.data
                if (hewan == null) ApiResult.Success(HewanDto(0, body.nama, body.jenis, body.tanggalLahir, body.harga, body.status))
                else ApiResult.Success(hewan)
            }

            is ApiResult.Error -> result
        }
    }

    suspend fun update(id: Int, body: HewanRequest): ApiResult<HewanDto> {
        return when (val result = safeApiCall { api.updateHewan(id, body) }) {
            is ApiResult.Success -> {
                val hewan = result.data.data
                if (hewan == null) ApiResult.Success(HewanDto(id, body.nama, body.jenis, body.tanggalLahir, body.harga, body.status))
                else ApiResult.Success(hewan)
            }

            is ApiResult.Error -> result
        }
    }

    suspend fun delete(id: Int): ApiResult<Unit> {
        return when (val result = safeApiCall { api.deleteHewan(id) }) {
            is ApiResult.Success -> ApiResult.Success(Unit)
            is ApiResult.Error -> result
        }
    }
}
