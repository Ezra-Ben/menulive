package com.example.menulive.data.repository

import com.example.menulive.data.local.dao.CategoryDao
import com.example.menulive.data.local.dao.RestaurantDao
import com.example.menulive.data.mapper.*
import com.example.menulive.data.model.Category
import com.example.menulive.data.model.Restaurant
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class RestaurantRepository(
    private val restaurantDao: RestaurantDao,
    private val categoryDao: CategoryDao,
    private val firestore: FirebaseFirestore,
    private val externalScope: CoroutineScope
) {

    val allRestaurants: Flow<List<Restaurant>> =
        restaurantDao.getAllRestaurants()

    val allCategories: Flow<List<Category>> =
        categoryDao.getAllCategories()

    fun getRestaurantById(id: String): Flow<Restaurant?> =
        restaurantDao.getRestaurantById(id)

    fun getRestaurantByOwner(ownerUserId: String): Flow<Restaurant?> {
        return restaurantDao.getRestaurantByOwner(ownerUserId)
    }

    suspend fun getRestaurantByOwnerId(ownerUserId: String): Restaurant? {
        return restaurantDao
            .getRestaurantByOwner(ownerUserId)
            .firstOrNull()
    }

    suspend fun insertRestaurant(restaurant: Restaurant) =
        restaurantDao.insertRestaurant(restaurant)

    suspend fun deleteRestaurant(restaurant: Restaurant) =
        restaurantDao.deleteRestaurant(restaurant)

    suspend fun insertCategories(categories: List<Category>) =
        categoryDao.insertCategories(categories)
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

    fun getRestaurantById(id: String): Flow<Restaurant?> = restaurantDao.getRestaurantById(id)

    suspend fun insertRestaurant(restaurant: Restaurant) {
        firestore.collection("restaurants")
            .document(restaurant.restaurantId)
            .set(restaurant.toFirestoreMap())
            .await()

        restaurantDao.insertRestaurant(restaurant)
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

    fun getRestaurantByOwnerUserId(ownerUserId: String): Flow<Restaurant?> {
        return restaurantDao.getRestaurantByOwnerUserId(ownerUserId)
    }

    suspend fun updateRestaurant(restaurant: Restaurant) {
        restaurantDao.updateRestaurant(restaurant)
    }
}
