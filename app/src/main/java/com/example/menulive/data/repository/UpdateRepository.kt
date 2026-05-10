package com.example.menulive.data.repository

import com.example.menulive.data.local.dao.AvailabilityUpdateDao
import com.example.menulive.data.mapper.toAvailabilityUpdate
import com.example.menulive.data.mapper.toFirestoreMap
import com.example.menulive.data.model.AvailabilityUpdate
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class UpdateRepository(
    private val availabilityUpdateDao: AvailabilityUpdateDao,
    private val firestore: FirebaseFirestore,
    private val externalScope: CoroutineScope
) {
    fun getUpdatesForMenuItem(menuItemId: String): Flow<List<AvailabilityUpdate>> {
        return availabilityUpdateDao.getUpdatesForMenuItem(menuItemId)
    }

    /**
     * Listen for real-time updates to availability logs.
     * All processing moved to background thread.
     */
    fun syncAvailabilityUpdates(menuItemId: String): Flow<Unit> = callbackFlow {
        val registration = firestore.collection("availability_updates")
            .whereEqualTo("menuItemId", menuItemId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                externalScope.launch {
                    snapshot?.documents?.forEach { doc ->
                        doc.data?.toAvailabilityUpdate()?.let { update ->
                            availabilityUpdateDao.insertUpdate(update)
                        }
                    }
                }
                trySend(Unit)
            }
        awaitClose { registration.remove() }
    }

    suspend fun logAvailabilityUpdate(update: AvailabilityUpdate) {
        // Write to Firestore first
        firestore.collection("availability_updates")
            .document(update.updateId)
            .set(update.toFirestoreMap())
            .await()
        
        // Local update
        availabilityUpdateDao.insertUpdate(update)
    }
}
