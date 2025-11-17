package com.example.osadmin.data.repository

import com.example.osadmin.data.model.Admin
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.tasks.await

class AuthRepository {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val db = FirebaseDatabase.getInstance().getReference("Admins")

    suspend fun registerAdmin(email: String, password: String, name: String): Result<Unit> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val uid = result.user?.uid ?: ""
            val admin = Admin(
                email = email,
                name = name,
                uid = uid
            )
            db.child(uid).setValue(admin).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginAdmin(email: String, password: String): Result<Unit> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val user = result.user
            if (user != null) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Login failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun logout() {
        auth.signOut()
    }

    suspend fun resetPassword(email: String): Result<Unit> {
        return try {
            auth.sendPasswordResetEmail(email).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAdminName(): Result<String> {
        return try {
            val uid = auth.currentUser?.uid ?: return Result.failure(Exception("User not found"))
            val snapshot = db.child(uid).get().await()
            if (snapshot.exists()) {
                val name = snapshot.child("name").getValue(String::class.java)
                if (name != null) {
                    Result.success(name)
                } else {
                    Result.failure(Exception("Name not found"))
                }
            }else{
                Result.failure(Exception("Admin not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}