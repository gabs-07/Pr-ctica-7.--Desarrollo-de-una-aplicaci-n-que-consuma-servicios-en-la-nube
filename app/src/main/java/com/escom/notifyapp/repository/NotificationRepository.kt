package com.escom.notifyapp.repository

import com.escom.notifyapp.model.AppNotification
import com.escom.notifyapp.model.User
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

class NotificationRepository {

    private val db = FirebaseFirestore.getInstance()
    private val http = OkHttpClient()

    companion object {
        private const val COL_NOTIFS = "notifications"
        private const val COL_USERS  = "users"

        // URL de tu Cloud Function que reenvía el mensaje FCM.
        // Reemplaza este valor con la URL que Firebase te asigna al desplegar la función.
        private const val CLOUD_FUNCTION_URL =
            "https://us-central1-TU_PROYECTO.cloudfunctions.net/sendNotification"
    }

    // ── Lectura ────────────────────────────────────────────────────────────

    /** Notificaciones que le corresponden al usuario (destinatario directo o "all") */
    suspend fun getNotificationsForUser(uid: String): List<AppNotification> {
        val byUid = db.collection(COL_NOTIFS)
            .whereArrayContains("recipients", uid)
            .orderBy("sentAt", Query.Direction.DESCENDING)
            .get().await()

        val byAll = db.collection(COL_NOTIFS)
            .whereArrayContains("recipients", "all")
            .orderBy("sentAt", Query.Direction.DESCENDING)
            .get().await()

        return (byUid.documents + byAll.documents)
            .distinctBy { it.id }
            .mapNotNull { it.toNotification() }
            .sortedByDescending { it.sentAt }
    }

    /** Todas las notificaciones (solo para administrador) */
    suspend fun getAllNotifications(): List<AppNotification> =
        db.collection(COL_NOTIFS)
            .orderBy("sentAt", Query.Direction.DESCENDING)
            .get().await()
            .mapNotNull { it.toNotification() }

    /** Todos los usuarios registrados (solo para administrador) */
    suspend fun getAllUsers(): List<User> =
        db.collection(COL_USERS)
            .orderBy("name")
            .get().await()
            .map {
                User(
                    uid      = it.getString("uid") ?: it.id,
                    name     = it.getString("name") ?: "",
                    email    = it.getString("email") ?: "",
                    phone    = it.getString("phone") ?: "",
                    role     = it.getString("role") ?: User.ROLE_USER,
                    fcmToken = it.getString("fcmToken") ?: ""
                )
            }

    // ── Escritura ──────────────────────────────────────────────────────────

    /**
     * Guarda la notificación en Firestore y llama a la Cloud Function
     * para que esta envíe el push FCM a los tokens de los destinatarios.
     */
    suspend fun sendNotification(
        sender: User,
        title: String,
        body: String,
        recipientUids: List<String>   // lista de UIDs o listOf("all")
    ): Result<Unit> = runCatching {
        val docRef = db.collection(COL_NOTIFS).document()
        val notif = AppNotification(
            id          = docRef.id,
            title       = title,
            body        = body,
            senderId    = sender.uid,
            senderName  = sender.name,
            recipients  = recipientUids,
            sentAt      = System.currentTimeMillis()
        )
        docRef.set(notif.toMap()).await()

        // Obtener tokens FCM de los destinatarios
        val tokens = resolveFcmTokens(recipientUids)
        if (tokens.isNotEmpty()) {
            callCloudFunction(title, body, tokens)
        }
    }

    /** Marca una notificación como leída */
    suspend fun markAsRead(notifId: String) {
        db.collection(COL_NOTIFS).document(notifId)
            .update("isRead", true).await()
    }

    // ── Helpers ────────────────────────────────────────────────────────────

    private suspend fun resolveFcmTokens(recipientUids: List<String>): List<String> {
        return if (recipientUids.contains("all")) {
            db.collection(COL_USERS).get().await()
                .mapNotNull { it.getString("fcmToken") }
                .filter { it.isNotEmpty() }
        } else {
            recipientUids.mapNotNull { uid ->
                db.collection(COL_USERS).document(uid).get().await()
                    .getString("fcmToken")
            }.filter { it.isNotEmpty() }
        }
    }

    /**
     * Llama a la Cloud Function que usa el Firebase Admin SDK para enviar
     * mensajes FCM. Esto evita exponer la clave de servicio en el cliente.
     */
    private fun callCloudFunction(title: String, body: String, tokens: List<String>) {
        val json = JSONObject().apply {
            put("title", title)
            put("body", body)
            put("tokens", JSONArray(tokens))
        }
        val request = Request.Builder()
            .url(CLOUD_FUNCTION_URL)
            .post(json.toString().toRequestBody("application/json".toMediaType()))
            .build()
        http.newCall(request).execute().close()
    }

    private fun AppNotification.toMap() = mapOf(
        "id"         to id,
        "title"      to title,
        "body"       to body,
        "senderId"   to senderId,
        "senderName" to senderName,
        "recipients" to recipients,
        "sentAt"     to sentAt,
        "isRead"     to isRead
    )

    @Suppress("UNCHECKED_CAST")
    private fun com.google.firebase.firestore.DocumentSnapshot.toNotification() =
        AppNotification(
            id         = id,
            title      = getString("title") ?: "",
            body       = getString("body") ?: "",
            senderId   = getString("senderId") ?: "",
            senderName = getString("senderName") ?: "",
            recipients = get("recipients") as? List<String> ?: emptyList(),
            sentAt     = getLong("sentAt") ?: 0L,
            isRead     = getBoolean("isRead") ?: false
        )
}
