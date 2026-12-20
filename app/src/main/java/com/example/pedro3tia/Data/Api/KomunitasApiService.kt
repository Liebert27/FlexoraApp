package com.example.pedro3tia.Data.Api

import com.example.pedro3tia.Data.Model.TipsLatihan
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface KomunitasApiService {

    @Headers("Accept-Profile: flexora")
    @GET("tips_latihan")
    suspend fun getTips(
        @Header("apikey") apiKey: String,
        @Query("select") columns: String = "*",
        @Query("order") order: String = "id.desc"
    ): List<TipsLatihan>

    @Headers("Content-Profile: flexora")
    @POST("tips_latihan")
    suspend fun addTips(
        @Header("apikey") apiKey: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    @Headers("Content-Profile: flexora")
    @PATCH("tips_latihan")
    suspend fun editTips(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    @Headers("Content-Profile: flexora")
    @DELETE("tips_latihan")
    suspend fun deleteTips(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String
    ): Response<Unit>
}
