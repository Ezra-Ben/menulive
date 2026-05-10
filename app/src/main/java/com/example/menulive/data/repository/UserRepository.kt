package com.example.menulive.data.repository

import com.example.menulive.data.local.dao.UserDao
import com.example.menulive.data.mapper.toFirestoreMap
import com.example.menulive.data.mapper.toUser
import com.example.menulive.data.model.User
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class UserRepository(
    private val userDao: UserDao,
    private val firestore: FirebaseFirestore,
    private val externalScope: CoroutineScope
) {

    fun getUser(userId: String): Flow<User?> = userDao.getUserById(userId)

    /**
     * Real-time listener for user profile changes from Firestore.
     * All processing moved to background thread.
     */
    fun syncUser(userId: String): Flow<Unit> = callbackFlow {
        val listener = firestore.collection("users")
            .document(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                
                // Move work to background scope
                externalScope.launch {
                    if (snapshot != null && snapshot.exists()) {
                        snapshot.data?.toUser()?.let { user ->
                            userDao.insertUser(user)
                        }
                    }
                }
                trySend(Unit)
            }
        awaitClose { listener.remove() }
    }

    suspend fun getUserByPhone(phoneNumber: String): User? = userDao.getUserByPhone(phoneNumber)

    suspend fun saveUser(user: User) {
        firestore.collection("users")
            .document(user.userId)
            .set(user.toFirestoreMap())
            .await()
        
        userDao.insertUser(user)
    }

    suspend fun updateUser(user: User) {
        firestore.collection("users")
            .document(user.userId)
            .set(user.toFirestoreMap())
            .await()
            
        userDao.updateUser(user)
    }

    suspend fun updateUserLocation(userId: String, lat: Double, lng: Double, address: String) {
        firestore.collection("users")
            .document(userId)
            .update(
                mapOf(
                    "latitude" to lat,
                    "longitude" to lng,
                    "savedAddress" to address
                )
            ).await()
            
        userDao.updateLocation(userId, lat, lng, address)
    }
}
