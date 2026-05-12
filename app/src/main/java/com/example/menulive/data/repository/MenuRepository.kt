package com.example.menulive.data.repository

import android.net.Uri
import com.example.menulive.data.local.dao.MenuItemDao
import com.example.menulive.data.mapper.toFirestoreMap
import com.example.menulive.data.mapper.toMenuItem
import com.example.menulive.data.model.MenuItem
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class MenuRepository(
    private val menuItemDao: MenuItemDao,
    private val firestore: FirebaseFirestore,
    private val storage: FirebaseStorage,
    private val externalScope: CoroutineScope
) {
    val allMenuItems: Flow<List<MenuItem>> = menuItemDao.getAllMenuItems()

    fun syncMenuItemsByRestaurant(restaurantId: String): Flow<Unit> = callbackFlow {
        val registration = firestore.collection("restaurants")
            .document(restaurantId)
            .collection("menu")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                // Move heavy work to background thread
                externalScope.launch {
                    snapshot?.documents?.forEach { doc ->
                        doc.data?.toMenuItem()?.let { menuItem ->
                            menuItemDao.insertMenuItem(menuItem)
                        }
                    }
                }
                trySend(Unit)
            }
        awaitClose { registration.remove() }
    }

    fun getMenuItemsByRestaurant(restaurantId: String): Flow<List<MenuItem>> {
        return menuItemDao.getMenuItemsByRestaurant(restaurantId)
    }

    fun getMenuItemsByCategory(categoryId: Int): Flow<List<MenuItem>> {
        return menuItemDao.getMenuItemsByCategory(categoryId)
    }

    suspend fun getMenuItemById(id: String): MenuItem? {
        return menuItemDao.getMenuItemById(id)
    }

    suspend fun uploadImage(uri: Uri, restaurantId: String): String {
        val fileName = "menu_items/${restaurantId}/${System.currentTimeMillis()}.jpg"
        val storageRef = storage.reference.child(fileName)
        storageRef.putFile(uri).await()
        return storageRef.downloadUrl.await().toString()
    }

    suspend fun insertMenuItem(menuItem: MenuItem) {
        // Write to Firestore first (Source of Truth)
        firestore.collection("restaurants")
            .document(menuItem.restaurantId)
            .collection("menu")
            .document(menuItem.menuItemId)
            .set(menuItem.toFirestoreMap())
            .await()
        
        // Local update
        menuItemDao.insertMenuItem(menuItem)
    }

    suspend fun updateMenuItem(menuItem: MenuItem) {
        firestore.collection("restaurants")
            .document(menuItem.restaurantId)
            .collection("menu")
            .document(menuItem.menuItemId)
            .set(menuItem.toFirestoreMap())
            .await()
            
        menuItemDao.updateMenuItem(menuItem)
    }

    suspend fun deleteMenuItem(menuItem: MenuItem) {
        firestore.collection("restaurants")
            .document(menuItem.restaurantId)
            .collection("menu")
            .document(menuItem.menuItemId)
            .delete()
            .await()
            
        menuItemDao.deleteMenuItem(menuItem)
    }
}
