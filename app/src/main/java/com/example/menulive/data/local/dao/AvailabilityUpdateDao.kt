package com.example.menulive.data.local.dao

import androidx.room.*
import com.example.menulive.data.model.AvailabilityUpdate
import kotlinx.coroutines.flow.Flow

@Dao
interface AvailabilityUpdateDao {
    @Query("SELECT * FROM availability_updates WHERE menuItemId = :menuItemId ORDER BY updatedAt DESC")
    fun getUpdatesForMenuItem(menuItemId: String): Flow<List<AvailabilityUpdate>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUpdate(update: AvailabilityUpdate)
}
