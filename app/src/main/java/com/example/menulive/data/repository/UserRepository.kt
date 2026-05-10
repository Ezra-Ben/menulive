package com.example.menulive.data.repository

import com.example.menulive.data.local.dao.UserDao
import com.example.menulive.data.model.User
import com.example.menulive.data.model.UserRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UserRepository(private val userDao: UserDao) {

    fun getUser(userId: String): Flow<User?> = userDao.getUserById(userId)

    suspend fun getUserByPhone(phoneNumber: String): User? = userDao.getUserByPhone(phoneNumber)

    suspend fun saveUser(user: User) = userDao.insertUser(user)

    suspend fun updateUser(user: User) = userDao.updateUser(user)

    suspend fun updateUserLocation(userId: String, lat: Double, lng: Double, address: String) {
        userDao.updateLocation(userId, lat, lng, address)
    }

}
