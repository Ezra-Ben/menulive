package com.example.menulive.data.repository

import com.example.menulive.data.local.dao.AvailabilityUpdateDao
import com.example.menulive.data.model.AvailabilityUpdate
import kotlinx.coroutines.flow.Flow

class UpdateRepository(private val availabilityUpdateDao: AvailabilityUpdateDao) {
    fun getUpdatesForMenuItem(menuItemId: String): Flow<List<AvailabilityUpdate>> {
        return availabilityUpdateDao.getUpdatesForMenuItem(menuItemId)
    }

    suspend fun logAvailabilityUpdate(update: AvailabilityUpdate) {
        availabilityUpdateDao.insertUpdate(update)
    }
}
