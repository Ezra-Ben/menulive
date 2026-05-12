package com.example.menulive.data.repository

import android.net.Uri
import com.example.menulive.data.local.dao.CategoryDao
import com.example.menulive.data.local.dao.RestaurantDao
import com.example.menulive.data.mapper.*
import com.example.menulive.data.model.Category
import com.example.menulive.data.model.Restaurant
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class RestaurantRepository(
    private val restaurantDao: RestaurantDao,
    private val categoryDao: CategoryDao,
    private val firestore: FirebaseFirestore,
    private val storage: FirebaseStorage,
    private val externalScope: CoroutineScope
) {

    val allRestaurants: Flow<List<Restaurant>> =
        restaurantDao.getAllRestaurants()

    val allCategories: Flow<List<Category>> =
        categoryDao.getAllCategories()

    fun getRestaurantById(id: String): Flow<Restaurant?> =
        restaurantDao.getRestaurantById(id)

    fun getRestaurantByOwnerUserId(ownerUserId: String): Flow<Restaurant?> {
        return restaurantDao.getRestaurantByOwnerUserId(ownerUserId)
    }

    suspend fun uploadImage(uri: Uri, restaurantId: String): String {
        val fileName = "restaurants/${restaurantId}/profile.jpg"
        val storageRef = storage.reference.child(fileName)
        storageRef.putFile(uri).await()
        return storageRef.downloadUrl.await().toString()
    }

    suspend fun insertRestaurant(restaurant: Restaurant) {
        firestore.collection("restaurants")
            .document(restaurant.restaurantId)
            .set(restaurant.toFirestoreMap())
            .await()

        restaurantDao.insertRestaurant(restaurant)
    }

    suspend fun updateRestaurant(restaurant: Restaurant) {
        firestore.collection("restaurants")
            .document(restaurant.restaurantId)
            .set(restaurant.toFirestoreMap())
            .await()

        restaurantDao.updateRestaurant(restaurant)
    }

    suspend fun deleteRestaurant(restaurant: Restaurant) {
        firestore.collection("restaurants")
            .document(restaurant.restaurantId)
            .delete()
            .await()

        restaurantDao.deleteRestaurant(restaurant)
    }

    suspend fun insertCategories(categories: List<Category>) {
        categories.forEach { category ->
            firestore.collection("categories")
                .document(category.id.toString())
                .set(category.toFirestoreMap())
                .await()
        }
        categoryDao.insertCategories(categories)
    }

    fun getRestaurantsByIds(ids: List<String>): Flow<List<Restaurant>> {
        return restaurantDao.getRestaurantsByIds(ids)
    }

    /**
     * Listen for real-time updates to all restaurants in Firestore.
     */
    fun syncRestaurants(): Flow<Unit> = callbackFlow {
        val registration = firestore.collection("restaurants")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                externalScope.launch {
                    snapshot?.documents?.forEach { doc ->
                        doc.data?.toRestaurant()?.let { restaurant ->
                            restaurantDao.insertRestaurant(restaurant)
                        }
                    }
                }
                trySend(Unit)
            }
        awaitClose { registration.remove() }
    }

    /**
     * Listen for real-time updates to sync categories.
     */
    fun syncCategories(): Flow<Unit> = callbackFlow {
        val registration = firestore.collection("categories")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                externalScope.launch {
                    snapshot?.documents?.forEach { doc ->
                        doc.data?.toCategory()?.let { category ->
                            categoryDao.insertCategories(listOf(category))
                        }
                    }
                }
                trySend(Unit)
            }
        awaitClose { registration.remove() }
    }
}
