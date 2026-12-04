package com.foodsocial.app.core.firebase

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.foodsocial.app.MainActivity
import com.foodsocial.app.R
import com.foodsocial.app.core.network.CookMateBackendClient
import com.google.firebase.Firebase
import com.google.firebase.messaging.messaging
import kotlinx.coroutines.tasks.await

/**
 * Hỗ trợ kênh thông báo FCM (Channel ID: food_social_default)
 * và đồng bộ device token lên POST /api/v1/notifications/device-token.
 */
object FcmNotificationHelper {
    const val CHANNEL_ID = "food_social_default"
    private const val CHANNEL_NAME = "Thông báo CookMate"
    private const val CHANNEL_DESCRIPTION = "Thông báo người theo dõi mới, đánh giá và bình luận công thức."

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = CHANNEL_DESCRIPTION
                enableVibration(true)
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            manager?.createNotificationChannel(channel)
        }
    }

    /**
     * Lấy FCM token hiện tại và đăng ký lên Backend (POST /api/v1/notifications/device-token).
     */
    suspend fun syncCurrentFcmToken(idToken: String? = null): Boolean {
        val authToken = idToken ?: FirebaseAuthManager.getFreshIdToken() ?: return false
        return runCatching {
            val fcmToken = Firebase.messaging.token.await()
            if (fcmToken.isBlank()) return false
            registerTokenWithBackend(fcmToken, authToken)
        }.onFailure { err ->
            FirebaseTelemetry.recordNonFatal("fcm_sync_token", err)
        }.getOrDefault(false)
    }

    suspend fun registerTokenWithBackend(fcmToken: String, idToken: String): Boolean {
        val res = CookMateBackendClient.registerFcmDeviceToken(fcmToken, idToken)
        res.onSuccess {
            FirebaseTelemetry.logEvent("fcm_token_registered")
        }.onFailure { err ->
            FirebaseTelemetry.recordNonFatal("fcm_register_backend", err)
        }
        return res.isSuccess
    }

    suspend fun unregisterCurrentFcmToken(idToken: String) {
        runCatching {
            val fcmToken = Firebase.messaging.token.await()
            if (fcmToken.isNotBlank()) {
                CookMateBackendClient.unregisterFcmDeviceToken(fcmToken, idToken)
            }
        }
    }

    fun showNotification(
        context: Context,
        title: String,
        body: String,
        notificationId: Int = (System.currentTimeMillis() % Int.MAX_VALUE).toInt(),
    ) {
        createNotificationChannel(context)
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.cookmate_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        }
    }
}
