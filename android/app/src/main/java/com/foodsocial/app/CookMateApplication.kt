package com.foodsocial.app

import android.app.Application
import com.foodsocial.app.core.firebase.FcmNotificationHelper
import com.foodsocial.app.core.firebase.FirebaseTelemetry
import com.foodsocial.app.core.firebase.RemoteConfigManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Application khởi tạo đồng bộ toàn bộ Firebase SDKs:
 * - FCM Notification Channel (food_social_default)
 * - Remote Config (home_banner_text, maintenance_mode, enable_cooksnap_upload, feed_page_size)
 * - Analytics, Crashlytics & Performance Monitoring
 */
class CookMateApplication : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        FcmNotificationHelper.createNotificationChannel(this)
        FirebaseTelemetry.configureDefaults(BuildConfig.DEBUG)
        RemoteConfigManager.initialize()
        FirebaseTelemetry.logEvent("app_initialized")

        appScope.launch {
            RemoteConfigManager.fetchAndActivate()
            FcmNotificationHelper.syncCurrentFcmToken()
        }
    }
}
