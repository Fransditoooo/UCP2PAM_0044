package com.example.ternakku.data.remote

import com.example.ternakku.data.model.HewanListResponse
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.model.HewanResponse
import com.example.ternakku.data.model.LoginRequest
import com.example.ternakku.data.model.LoginResponse
import com.example.ternakku.data.model.RegisterRequest
import com.example.ternakku.data.model.RegisterResponse
import com.example.ternakku.data.model.SimpleResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {

    @POST("api/v1/auth/register")
    suspend fun register(@Body body: RegisterRequest): RegisterResponse

    @POST("api/v1/auth/login")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    @GET("api/v1/hewan")
    suspend fun getHewan(): HewanListResponse

    @GET("api/v1/hewan/{id}")
    suspend fun getHewanById(@Path("id") id: Int): HewanResponse

    @POST("api/v1/hewan")
    suspend fun createHewan(@Body body: HewanRequest): HewanResponse

    @PUT("api/v1/hewan/{id}")
    suspend fun updateHewan(@Path("id") id: Int, @Body body: HewanRequest): HewanResponse

    @DELETE("api/v1/hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): SimpleResponse
}
