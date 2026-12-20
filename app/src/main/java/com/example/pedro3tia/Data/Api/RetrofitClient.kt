package com.example.pedro3tia.Data.Api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // GANTI dengan Project URL (diakhiri /rest/v1/) dan Publishable API Key dari Supabase.
    // Jangan gunakan secret key / service_role key pada aplikasi Android.
    const val BASE_URL = "https://lfnkvuntqizndtptuodo.supabase.co/rest/v1/"
    const val API_KEY = "sb_publishable_BgJPGgObIv_q6NJIQ394eQ_5wQ6OS4A"

    fun isConfigured(): Boolean {
        return !BASE_URL.contains("GANTI_PROJECT_REF") &&
            !API_KEY.contains("GANTI_DENGAN_KEY")
    }

    val service: KomunitasApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(KomunitasApiService::class.java)
    }
}
