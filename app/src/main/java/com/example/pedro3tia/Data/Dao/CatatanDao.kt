package com.example.pedro3tia.Data.Dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.pedro3tia.Data.Entity.CatatanEntity

@Dao
interface CatatanDao {
    @Query("SELECT * FROM catatan ORDER BY createdAt DESC")
    suspend fun getAll(): List<CatatanEntity>
    @Query("SELECT * FROM catatan WHERE id = :id")
    suspend fun getById(id: Int): CatatanEntity?
    @Insert
    suspend fun insert(catatan: CatatanEntity)
    @Update
    suspend fun update(catatan: CatatanEntity)
    @Delete
    suspend fun delete(catatan: CatatanEntity)
}
