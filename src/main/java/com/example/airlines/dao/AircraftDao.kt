package com.example.airlines.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.airlines.data.Aircraft
import com.example.airlines.data.AircraftBrief
import kotlinx.coroutines.flow.Flow

@Dao
interface AircraftDao {

    //выборка только id, номер, модель, вместимость
    @Query("SELECT id, tailNumber, model, capacity FROM aircraft WHERE categoryId = :categoryId")
    fun getBriefByCategory(categoryId: Int): Flow<List<AircraftBrief>>

    //полная информация
    @Query("SELECT * FROM aircraft WHERE id = :id")
    suspend fun getFullById(id: Int): Aircraft?

    @Insert
    suspend fun insert(aircraft: Aircraft)
}