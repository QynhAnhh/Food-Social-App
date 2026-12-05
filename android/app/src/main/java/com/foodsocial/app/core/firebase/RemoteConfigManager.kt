package com.foodsocial.app.core.firebase

import com.foodsocial.app.BuildConfig
import com.google.firebase.Firebase
import com.google.firebase.remoteconfig.remoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

data class AppRemoteConfig(
    val homeBannerText: String = "",
    val maintenanceMode: Boolean = false,
    val enableCooksnapUpload: Boolean = true,
    val feedPageSize: Int = 10,
)

/**
 * Quản lý Firebase Remote Config với các key chuẩn đồng bộ cùng Firebase Console (food-social-app-e4c50):
 * - home_banner_text
 * - maintenance_mode
 * - enable_cooksnap_upload
 * - feed_page_size
 */
object RemoteConfigManager {
    const val KEY_HOME_BANNER_TEXT = "home_banner_text"
    const val KEY_MAINTENANCE_MODE = "maintenance_mode"
    const val KEY_ENABLE_COOKSNAP_UPLOAD = "enable_cooksnap_upload"
    const val KEY_FEED_PAGE_SIZE = "feed_page_size"

    private val _config = MutableStateFlow(AppRemoteConfig())
    val config: StateFlow<AppRemoteConfig> = _config.asStateFlow()

    private val defaults: Map<String, Any> = mapOf(
        KEY_HOME_BANNER_TEXT to "",
        KEY_MAINTENANCE_MODE to false,
        KEY_ENABLE_COOKSNAP_UPLOAD to true,
        KEY_FEED_PAGE_SIZE to 10L,
    )

    fun initialize() {
        runCatching {
            val remoteConfig = Firebase.remoteConfig
            val settings = remoteConfigSettings {
                minimumFetchIntervalInSeconds = if (BuildConfig.DEBUG) 0L else 3600L
            }
            remoteConfig.setConfigSettingsAsync(settings)
            remoteConfig.setDefaultsAsync(defaults)
            refreshSnapshot()
        }.onFailure { err ->
            FirebaseTelemetry.recordNonFatal("remote_config_init", err)
        }
    }

    suspend fun fetchAndActivate(): AppRemoteConfig =
        FirebaseTelemetry.traceSuspend("remote_config_fetch") {
            runCatching {
                Firebase.remoteConfig.fetchAndActivate().await()
                refreshSnapshot()
            }.onFailure { err ->
                FirebaseTelemetry.recordNonFatal("remote_config_fetch", err)
            }
            _config.value
        }

    private fun refreshSnapshot() {
        val rc = Firebase.remoteConfig
        val pageSize = rc.getLong(KEY_FEED_PAGE_SIZE).toInt().coerceIn(1, 50)
        _config.value = AppRemoteConfig(
            homeBannerText = rc.getString(KEY_HOME_BANNER_TEXT).trim(),
            maintenanceMode = rc.getBoolean(KEY_MAINTENANCE_MODE),
            enableCooksnapUpload = rc.getBoolean(KEY_ENABLE_COOKSNAP_UPLOAD),
            feedPageSize = pageSize,
        )
    }
}
