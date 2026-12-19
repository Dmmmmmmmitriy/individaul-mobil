package com.example.airlines.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.airlines.data.Aircraft
import com.example.airlines.data.AircraftBrief
import com.example.airlines.data.Category
import com.example.airlines.data.SortField
import com.example.airlines.data.SortState
import com.example.airlines.repository.MainRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MainRepository.getInstance(application)

    val categories: Flow<List<Category>> = repository.allCategories
    val sortState: StateFlow<SortState> = repository.sortState

    fun itemsBrief(categoryId: Int): Flow<List<AircraftBrief>> = repository.itemsBrief(categoryId)
    fun sortBy(field: SortField) = repository.sortBy(field)
    suspend fun aircraftFull(id: Int): Aircraft? = repository.aircraftFull(id)
}