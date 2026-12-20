package com.example.pedro3tia.Data.Model

import com.google.gson.annotations.SerializedName

data class TipsLatihan(
    val id: Long,
    val judul: String,
    val penulis: String,
    val isi: String,
    @SerializedName("created_at")
    val createdAt: String? = null
)
