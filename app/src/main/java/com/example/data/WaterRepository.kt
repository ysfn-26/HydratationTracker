package com.example.data

import kotlinx.coroutines.flow.Flow

class WaterRepository(private val dao: WaterIntakeDao) {
    val allIntakes: Flow<List<WaterIntake>> = dao.getAllIntakes()

    suspend fun insert(amountMl: Int) {
        dao.insertIntake(WaterIntake(amountMl = amountMl))
    }

    suspend fun deleteById(id: Long) {
        dao.deleteIntakeById(id)
    }

    suspend fun clearAll() {
        dao.clearAllIntakes()
    }
}
