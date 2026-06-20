package com.escom.notifyapp.model

data class AppNotification(
    val id: String = "",
    val title: String = "",
    val body: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val recipients: List<String> = emptyList(),   // UIDs o "all"
    val sentAt: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)
