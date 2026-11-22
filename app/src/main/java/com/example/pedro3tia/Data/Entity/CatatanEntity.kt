package com.example.pedro3tia.Data.Entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "catatan")
data class CatatanEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val judul: String,
    val kategori: String,
    val durasi: Int,
    val isi: String,
    val createdAt: Long = System.currentTimeMillis()
)
