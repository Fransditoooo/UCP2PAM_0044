package com.example.ternakku.data.model

import com.google.gson.annotations.SerializedName

data class HewanDto(
    @SerializedName("id") val id: Int,
    @SerializedName("nama") val nama: String,
    @SerializedName("jenis") val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String? = null,
    @SerializedName("harga") val harga: Long = 0L,
    @SerializedName("status") val status: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("updatedAt") val updatedAt: String? = null
)

data class HewanListResponse(
    @SerializedName("success") val success: Boolean? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: List<HewanDto>? = null
)

data class HewanResponse(
    @SerializedName("success") val success: Boolean? = null,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: HewanDto? = null
)

data class HewanRequest(
    @SerializedName("nama") val nama: String,
    @SerializedName("jenis") val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String,
    @SerializedName("harga") val harga: Long,
    @SerializedName("status") val status: String
)

data class SimpleResponse(
    @SerializedName("success") val success: Boolean? = null,
    @SerializedName("message") val message: String? = null
)
