package com.escom.notifyapp.model

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val role: String = ROLE_USER,   // "user" | "admin"
    val fcmToken: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val ROLE_USER = "user"
        const val ROLE_ADMIN = "admin"
    }

    fun isAdmin() = role == ROLE_ADMIN
}
