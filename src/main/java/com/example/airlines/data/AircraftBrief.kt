package com.example.airlines.data

//частичная выборка из DAO
data class AircraftBrief(
    val id: Int,
    val tailNumber: String,
    val model: String,
    val capacity: Int
)