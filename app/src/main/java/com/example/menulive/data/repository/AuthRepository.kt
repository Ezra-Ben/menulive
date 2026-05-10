package com.example.menulive.data.repository

import com.example.menulive.data.local.dao.UserDao
import com.example.menulive.data.mapper.toFirestoreMap
import com.example.menulive.data.mapper.toUser
import com.example.menulive.data.model.User
import com.example.menulive.data.model.UserRole
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import java.util.Date

class AuthRepository(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val userDao: UserDao,
    private val externalScope: CoroutineScope
) {
    private val _currentUser = MutableStateFlow<FirebaseUser?>(auth.currentUser)
    val currentUserState: StateFlow<FirebaseUser?> = _currentUser.asStateFlow()

    init {
        auth.addAuthStateListener {
            _currentUser.value = it.currentUser
        }
    }

    val currentUserId: String? get() = auth.currentUser?.uid

    suspend fun signUp(email: String, password: String, fullName: String, phone: String, role: UserRole): Result<User> {
        return try {
            val authResult = auth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = authResult.user ?: return Result.failure(Exception("Signup failed"))
            
            val newUser = User(
                userId = firebaseUser.uid,
                fullName = fullName,
                email = email,
                phoneNumber = phone,
                role = role,
                createdAt = Date()
            )

            // Save to Firestore (Remote Source of Truth)
            firestore.collection("users")
                .document(newUser.userId)
                .set(newUser.toFirestoreMap())
                .await()

            // Cache locally in Room
            userDao.insertUser(newUser)

            Result.success(newUser)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signIn(email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            // On sign in, we should ideally sync the user profile to Room
            result.user?.uid?.let { uid ->
                fetchAndCacheUser(uid)
            }
            Result.success(result.user!!)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun fetchAndCacheUser(userId: String) {
        try {
            val snapshot = firestore.collection("users").document(userId).get().await()
            if (snapshot.exists()) {
                val user = snapshot.data?.toUser()
                if (user != null) {
                    userDao.insertUser(user)
                }
            }
        } catch (e: Exception) {
            // Log or handle sync error
        }
    }

    suspend fun handleGoogleSignIn(firebaseUser: FirebaseUser, role: UserRole): Result<User> {
        return try {
            val userDoc = firestore.collection("users").document(firebaseUser.uid).get().await()
            
            if (userDoc.exists()) {
                val user = userDoc.data?.toUser() ?: return Result.failure(Exception("Data corruption"))
                userDao.insertUser(user)
                Result.success(user)
            } else {
                val newUser = User(
                    userId = firebaseUser.uid,
                    fullName = firebaseUser.displayName ?: "",
                    email = firebaseUser.email ?: "",
                    phoneNumber = firebaseUser.phoneNumber ?: "",
                    role = role,
                    profilePhotoUrl = firebaseUser.photoUrl?.toString(),
                    createdAt = Date()
                )
                
                firestore.collection("users")
                    .document(newUser.userId)
                    .set(newUser.toFirestoreMap())
                    .await()
                
                userDao.insertUser(newUser)
                Result.success(newUser)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun signOut() {
        auth.signOut()
    }
}
