package com.example.kplab8.data.auth

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class AuthRepository(private val auth: FirebaseAuth) {

    fun currentUser(): FirebaseUser? = auth.currentUser

    fun signOut() = auth.signOut()

    suspend fun signIn(email: String, password: String): Result<FirebaseUser> =
        suspendCancellableCoroutine { cont ->
            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    val user = task.result?.user
                    cont.resume(
                        if (task.isSuccessful && user != null) Result.success(user)
                        else Result.failure(task.exception ?: Exception("Login failed"))
                    )
                }
        }

    suspend fun register(email: String, password: String): Result<FirebaseUser> =
        suspendCancellableCoroutine { cont ->
            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    val user = task.result?.user
                    cont.resume(
                        if (task.isSuccessful && user != null) Result.success(user)
                        else Result.failure(task.exception ?: Exception("Register failed"))
                    )
                }
        }

    suspend fun updatePassword(newPassword: String): Result<Unit> =
        suspendCancellableCoroutine { cont ->
            val user = auth.currentUser
            if (user == null) {
                cont.resume(Result.failure(Exception("No user")))
                return@suspendCancellableCoroutine
            }
            user.updatePassword(newPassword).addOnCompleteListener { task ->
                cont.resume(
                    if (task.isSuccessful) Result.success(Unit)
                    else Result.failure(task.exception ?: Exception("Update password failed"))
                )
            }
        }

    suspend fun deleteAccount(): Result<Unit> =
        suspendCancellableCoroutine { cont ->
            val user = auth.currentUser
            if (user == null) {
                cont.resume(Result.failure(Exception("No user")))
                return@suspendCancellableCoroutine
            }
            user.delete().addOnCompleteListener { task ->
                cont.resume(
                    if (task.isSuccessful) Result.success(Unit)
                    else Result.failure(task.exception ?: Exception("Delete failed"))
                )
            }
        }
}