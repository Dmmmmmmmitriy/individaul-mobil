package com.example.airlines.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "aircraft",
    foreignKeys = [ForeignKey(
        entity = Category::class,
        parentColumns = ["id"],
        childColumns = ["categoryId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("categoryId")]
)
data class Aircraft(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val categoryId: Int,
    val tailNumber: String,      // номер борта
    val model: String,           // модель самолёта
    val capacity: Int,           // вместимость
    val airline: String,         // авиакомпания
    val yearManufactured: Int,   // год выпуска
    val rangeKm: Int,            // дальность полёта, км
    val cruiseSpeedKmH: Int,     // крейсерская скорость, км/ч
    val crewSize: Int,           // экипаж, чел
    val status: String,          // статус
    val cargoKg: Int             // грузоподъёмность, кг
)