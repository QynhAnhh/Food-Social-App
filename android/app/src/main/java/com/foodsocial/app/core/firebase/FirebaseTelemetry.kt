package com.foodsocial.app.core.firebase

import android.os.Bundle
import com.google.firebase.Firebase
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.analytics
import com.google.firebase.crashlytics.crashlytics
import com.google.firebase.perf.performance

/**
 * Trung tâm đo lường Firebase Analytics (Dashboard, Audience, Events),
 * Firebase Crashlytics và Firebase Performance Monitoring.
 */
object FirebaseTelemetry {

    private fun analyticsOrNull(): FirebaseAnalytics? =
        runCatching { Firebase.analytics }.getOrNull()

    fun configureDefaults(isDebug: Boolean) {
        runCatching {
            Firebase.crashlytics.isCrashlyticsCollectionEnabled = true
            Firebase.crashlytics.setCustomKey("build_type", if (isDebug) "debug" else "release")
            Firebase.performance.isPerformanceCollectionEnabled = true
            analyticsOrNull()?.setAnalyticsCollectionEnabled(true)
        }
    }

    fun setUserProfile(userId: String?, accountType: String) {
        runCatching {
            val analytics = analyticsOrNull()
            analytics?.setUserId(userId)
            analytics?.setUserProperty("account_type", accountType)
            Firebase.crashlytics.setUserId(userId.orEmpty())
            Firebase.crashlytics.setCustomKey("account_type", accountType)
        }
    }

    fun logScreenView(screenName: String, screenClass: String = "AppNavHost") {
        runCatching {
            val bundle = Bundle().apply {
                putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
                putString(FirebaseAnalytics.Param.SCREEN_CLASS, screenClass)
            }
            analyticsOrNull()?.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, bundle)
            Firebase.crashlytics.log("screen:$screenName")
        }
    }

    fun logEvent(eventName: String, params: Map<String, Any?> = emptyMap()) {
        runCatching {
            val bundle = Bundle().apply {
                params.forEach { (key, value) ->
                    when (value) {
                        is String -> putString(key, value.take(100))
                        is Int -> putLong(key, value.toLong())
                        is Long -> putLong(key, value)
                        is Double -> putDouble(key, value)
                        is Float -> putDouble(key, value.toDouble())
                        is Boolean -> putString(key, value.toString())
                        null -> Unit
                        else -> putString(key, value.toString().take(100))
                    }
                }
            }
            analyticsOrNull()?.logEvent(eventName, bundle)
        }
    }

    fun logBreadcrumb(message: String) {
        runCatching { Firebase.crashlytics.log(message) }
    }

    fun recordNonFatal(tag: String, throwable: Throwable) {
        runCatching {
            Firebase.crashlytics.log("non_fatal:$tag:${throwable.message}")
            Firebase.crashlytics.recordException(throwable)
        }
    }

    suspend fun <T> traceSuspend(traceName: String, block: suspend () -> T): T {
        val trace = runCatching {
            Firebase.performance.newTrace(traceName).also { it.start() }
        }.getOrNull()
        return try {
            block()
        } finally {
            runCatching { trace?.stop() }
        }
    }
}
