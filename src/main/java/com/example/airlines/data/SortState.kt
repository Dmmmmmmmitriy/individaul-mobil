package com.example.airlines.data

//сорт списка по этим параметрам
enum class SortField { NUMBER, MODEL }

//текущее состояние сортировки: поле + направление
data class SortState(val field: SortField, val ascending: Boolean)