package com.foodsocial.app.core.firebase

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Service nhận Push Notification từ Firebase Cloud Messaging (Channel ID: food_social_default)
 * và tự động cập nhật token mới lên POST /api/v1/notifications/device-token.
 */
class CookMateFirebaseMessagingService : FirebaseMessagingService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        FirebaseTelemetry.logBreadcrumb("fcm:onNewToken")
        serviceScope.launch {
            val idToken = FirebaseAuthManager.getFreshIdToken() ?: return@launch
            FcmNotificationHelper.registerTokenWithBackend(token, idToken)
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val title = message.notification?.title ?: message.data["title"] ?: "CookMate"
        val body = message.notification?.body ?: message.data["body"] ?: return
        val type = message.data["type"] ?: "GENERAL"

        FirebaseTelemetry.logEvent(
            "fcm_notification_received",
            mapOf("notification_type" to type),
        )
        FcmNotificationHelper.showNotification(applicationContext, title, body)
    }
}
