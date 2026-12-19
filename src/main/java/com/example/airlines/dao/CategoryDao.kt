package com.example.airlines.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.airlines.data.Category
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {

    //список категорий для Navigation Drawer.
    @Query("SELECT * FROM categories")
    fun getAll(): Flow<List<Category>>

    //пустая база или нет
    @Query("SELECT COUNT(*) FROM categories")
    suspend fun count(): Int

    //возвращает rowId вставленной строки для id новой категории
    @Insert
    suspend fun insert(category: Category): Long
}