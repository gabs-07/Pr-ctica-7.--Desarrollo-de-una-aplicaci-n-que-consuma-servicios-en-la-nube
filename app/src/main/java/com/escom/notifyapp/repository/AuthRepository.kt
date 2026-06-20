package com.escom.notifyapp.repository

import com.escom.notifyapp.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.tasks.await

class AuthRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db   = FirebaseFirestore.getInstance()

    companion object {
        // Contraseña maestra que protege el registro de administradores.
        // En producción guárdala en Firebase Remote Config o una Cloud Function.
        const val MASTER_PASSWORD = "ESCOM2026"
        const val COLLECTION_USERS = "users"
    }

    val currentUser get() = auth.currentUser

    /** Inicio de sesión con email y contraseña */
    suspend fun login(email: String, password: String): Result<User> = runCatching {
        val result = auth.signInWithEmailAndPassword(email, password).await()
        val uid = result.user?.uid ?: error("UID nulo tras el login")
        refreshFcmToken(uid)
        getUserProfile(uid) ?: error("Perfil no encontrado")
    }

    /** Registro de usuario normal */
    suspend fun registerUser(name: String, email: String, password: String): Result<User> =
        registerInternal(name, email, password, User.ROLE_USER)

    /** Registro de administrador (requiere contraseña maestra) */
    suspend fun registerAdmin(
        name: String,
        email: String,
        password: String,
        masterPassword: String
    ): Result<User> {
        if (masterPassword != MASTER_PASSWORD)
            return Result.failure(Exception("Contraseña maestra incorrecta"))
        return registerInternal(name, email, password, User.ROLE_ADMIN)
    }

    private suspend fun registerInternal(
        name: String, email: String, password: String, role: String
    ): Result<User> = runCatching {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        val uid = result.user?.uid ?: error("UID nulo tras el registro")
        val token = fetchFcmToken()
        val user = User(uid = uid, name = name, email = email, role = role, fcmToken = token)
        db.collection(COLLECTION_USERS).document(uid).set(user.toMap()).await()
        user
    }

    suspend fun getUserProfile(uid: String): User? {
        val doc = db.collection(COLLECTION_USERS).document(uid).get().await()
        return if (doc.exists()) doc.toUser() else null
    }

    suspend fun updateProfile(uid: String, name: String, phone: String): Result<Unit> =
        runCatching {
            db.collection(COLLECTION_USERS).document(uid)
                .update(mapOf("name" to name, "phone" to phone)).await()
        }

    fun logout() = auth.signOut()

    private suspend fun fetchFcmToken(): String = runCatching {
        FirebaseMessaging.getInstance().token.await()
    }.getOrDefault("")

    private suspend fun refreshFcmToken(uid: String) {
        val token = fetchFcmToken()
        if (token.isNotEmpty()) {
            db.collection(COLLECTION_USERS).document(uid)
                .update("fcmToken", token).await()
        }
    }

    // ── Extensiones de mapeo ───────────────────────────────────────────────

    private fun User.toMap() = mapOf(
        "uid" to uid,
        "name" to name,
        "email" to email,
        "phone" to phone,
        "role" to role,
        "fcmToken" to fcmToken,
        "createdAt" to createdAt
    )

    @Suppress("UNCHECKED_CAST")
    private fun com.google.firebase.firestore.DocumentSnapshot.toUser() = User(
        uid       = getString("uid") ?: id,
        name      = getString("name") ?: "",
        email     = getString("email") ?: "",
        phone     = getString("phone") ?: "",
        role      = getString("role") ?: User.ROLE_USER,
        fcmToken  = getString("fcmToken") ?: "",
        createdAt = getLong("createdAt") ?: 0L
    )
}
