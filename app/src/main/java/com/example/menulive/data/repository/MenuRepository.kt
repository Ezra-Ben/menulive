package com.example.menulive.data.repository

import com.example.menulive.data.local.dao.MenuItemDao
import com.example.menulive.data.model.MenuItem
import kotlinx.coroutines.flow.Flow

class MenuRepository(private val menuItemDao: MenuItemDao) {
    val allMenuItems: Flow<List<MenuItem>> = menuItemDao.getAllMenuItems()

    fun getMenuItemsByRestaurant(restaurantId: String): Flow<List<MenuItem>> {
        return menuItemDao.getMenuItemsByRestaurant(restaurantId)
    }

    fun getMenuItemsByCategory(categoryId: Int): Flow<List<MenuItem>> {
        return menuItemDao.getMenuItemsByCategory(categoryId)
    }

    suspend fun getMenuItemById(id: String): MenuItem? {
        return menuItemDao.getMenuItemById(id)
    }

    suspend fun insertMenuItem(menuItem: MenuItem) {
        menuItemDao.insertMenuItem(menuItem)
    }

    suspend fun updateMenuItem(menuItem: MenuItem) {
        menuItemDao.updateMenuItem(menuItem)
    }

    suspend fun deleteMenuItem(menuItem: MenuItem) {
        menuItemDao.deleteMenuItem(menuItem)
    }
}
