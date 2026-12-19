package com.example.airlines.repository

import android.content.Context
import com.example.airlines.data.Aircraft
import com.example.airlines.data.AircraftBrief
import com.example.airlines.data.AppDatabase
import com.example.airlines.data.Category
import com.example.airlines.data.SortField
import com.example.airlines.data.SortState
import com.example.airlines.dao.AircraftDao
import com.example.airlines.dao.CategoryDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class MainRepository private constructor(context: Context) {

    private val categoryDao: CategoryDao
    private val aircraftDao: AircraftDao
    private val scope = CoroutineScope(Dispatchers.IO)

    //категории для drawer
    val allCategories: Flow<List<Category>>

    //состояние сортировки в памяти
    private val _sortState = MutableStateFlow(SortState(SortField.NUMBER, true))
    val sortState: StateFlow<SortState> = _sortState

    companion object {
        @Volatile
        private var INSTANCE: MainRepository? = null

        fun getInstance(context: Context): MainRepository {
            return INSTANCE ?: synchronized(this) {
                val instance = MainRepository(context)
                INSTANCE = instance
                instance
            }
        }
    }

    init {
        val db = AppDatabase.getDatabase(context)
        categoryDao = db.categoryDao()
        aircraftDao = db.aircraftDao()
        allCategories = categoryDao.getAll()

        //при первом запуске наполняем базу демо-данными.
        scope.launch { seedIfEmpty() }
    }

    //список элементов категории + сортировка.
    //combine объединяет два потока данные из БД и состояние сортировки
    fun itemsBrief(categoryId: Int): Flow<List<AircraftBrief>> =
        combine(aircraftDao.getBriefByCategory(categoryId), _sortState) { list, sort ->
            when (sort.field) {
                SortField.NUMBER ->
                    if (sort.ascending) list.sortedBy { it.tailNumber }
                    else list.sortedByDescending { it.tailNumber }
                SortField.MODEL ->
                    if (sort.ascending) list.sortedBy { it.model }
                    else list.sortedByDescending { it.model }
            }
        }

    //долгое нажатие на поле: то же поле — переключаем направление,
    //новое поле — сортируем по возрастанию.
    fun sortBy(field: SortField) {
        val current = _sortState.value
        _sortState.value = if (current.field == field) {
            SortState(field, !current.ascending)
        } else {
            SortState(field, true)
        }
    }

    //полная информация
    suspend fun aircraftFull(id: Int): Aircraft? = aircraftDao.getFullById(id)

    //первичное наполнение одна категория + восемь бортов
    private suspend fun seedIfEmpty() {
        if (categoryDao.count() > 0) return
        val categoryId = categoryDao.insert(Category(name = "Авиакомпании")).toInt()
        val items = listOf(
            Aircraft(
                categoryId = categoryId,
                tailNumber = "RA-73100",
                model = "Airbus A320",
                capacity = 180,
                airline = "Аэрофлот",
                yearManufactured = 2015,
                rangeKm = 6100,
                cruiseSpeedKmH = 840,
                crewSize = 6,
                status = "В эксплуатации",
                cargoKg = 21000
            ),
            Aircraft(
                categoryId = categoryId,
                tailNumber = "RA-73200",
                model = "Boeing 737-800",
                capacity = 189,
                airline = "S7 Airlines",
                yearManufactured = 2018,
                rangeKm = 5760,
                cruiseSpeedKmH = 842,
                crewSize = 6,
                status = "В эксплуатации",
                cargoKg = 20000
            ),
            Aircraft(
                categoryId = categoryId,
                tailNumber = "RA-89001",
                model = "Sukhoi Superjet 100",
                capacity = 98,
                airline = "Россия",
                yearManufactured = 2019,
                rangeKm = 4420,
                cruiseSpeedKmH = 834,
                crewSize = 5,
                status = "В эксплуатации",
                cargoKg = 12000
            ),
            Aircraft(
                categoryId = categoryId,
                tailNumber = "RA-74001",
                model = "Boeing 777-300ER",
                capacity = 386,
                airline = "Аэрофлот",
                yearManufactured = 2017,
                rangeKm = 13650,
                cruiseSpeedKmH = 905,
                crewSize = 10,
                status = "В эксплуатации",
                cargoKg = 45000
            ),
            Aircraft(
                categoryId = categoryId,
                tailNumber = "RA-71001",
                model = "Airbus A350-900",
                capacity = 312,
                airline = "Аэрофлот",
                yearManufactured = 2020,
                rangeKm = 15000,
                cruiseSpeedKmH = 903,
                crewSize = 9,
                status = "В эксплуатации",
                cargoKg = 40000
            ),
            Aircraft(
                categoryId = categoryId,
                tailNumber = "RA-67001",
                model = "Embraer E170",
                capacity = 78,
                airline = "Aurora",
                yearManufactured = 2016,
                rangeKm = 3900,
                cruiseSpeedKmH = 870,
                crewSize = 4,
                status = "В обслуживании",
                cargoKg = 9000
            ),
            Aircraft(
                categoryId = categoryId,
                tailNumber = "RA-73500",
                model = "Boeing 737 MAX 8",
                capacity = 178,
                airline = "S7 Airlines",
                yearManufactured = 2021,
                rangeKm = 6570,
                cruiseSpeedKmH = 839,
                crewSize = 6,
                status = "В эксплуатации",
                cargoKg = 20500
            ),
            Aircraft(
                categoryId = categoryId,
                tailNumber = "RA-89050",
                model = "Sukhoi Superjet 100",
                capacity = 87,
                airline = "Ямал",
                yearManufactured = 2020,
                rangeKm = 4420,
                cruiseSpeedKmH = 834,
                crewSize = 5,
                status = "В обслуживании",
                cargoKg = 12000
            )
        )
        items.forEach { aircraftDao.insert(it) }
    }
}