package com.foodsocial.app.core.firebase

import android.content.Context
import android.content.SharedPreferences

/**
 * Lưu trữ cục bộ phiên đăng nhập & trạng thái onboarding trong SharedPreferences
 * để giữ phiên mượt mà khi người dùng thoát và mở lại ứng dụng (kể cả khi mạng chậm / offline).
 */
class AuthSessionStore(private val prefs: SharedPreferences) {

    fun saveSession(user: FirebaseSignedInUser, bio: String? = null) {
        prefs.edit()
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .putString(KEY_UID, user.uid)
            .putString(KEY_BACKEND_USER_ID, user.backendUserId)
            .putString(KEY_EMAIL, user.email)
            .putString(KEY_FULL_NAME, user.fullName)
            .putString(KEY_NICKNAME, user.nickname)
            .putString(KEY_AVATAR_URL, user.avatarUrl)
            .putBoolean(KEY_REQUIRE_NICKNAME_SETUP, user.requireNicknameSetup)
            .apply {
                if (bio != null) putString(KEY_BIO, bio)
            }
            .apply()
    }

    fun updateProfile(
        fullName: String? = null,
        nickname: String? = null,
        bio: String? = null,
        avatarUrl: String? = null,
    ) {
        if (!prefs.getBoolean(KEY_IS_LOGGED_IN, false)) return
        prefs.edit().apply {
            if (!fullName.isNullOrBlank()) putString(KEY_FULL_NAME, fullName.trim())
            if (!nickname.isNullOrBlank()) {
                putString(KEY_NICKNAME, nickname.trim())
                putBoolean(KEY_REQUIRE_NICKNAME_SETUP, false)
            }
            if (bio != null) putString(KEY_BIO, bio.trim())
            if (avatarUrl != null) putString(KEY_AVATAR_URL, avatarUrl)
        }.apply()
    }

    fun loadSession(): FirebaseSignedInUser? {
        if (!prefs.getBoolean(KEY_IS_LOGGED_IN, false)) return null
        val uid = prefs.getString(KEY_UID, null)?.takeIf { it.isNotBlank() } ?: return null
        val fullName = prefs.getString(KEY_FULL_NAME, null)?.takeIf { it.isNotBlank() }
            ?: "Đầu bếp CookMate"
        return FirebaseSignedInUser(
            uid = uid,
            backendUserId = prefs.getString(KEY_BACKEND_USER_ID, null)?.takeIf { it.isNotBlank() },
            email = prefs.getString(KEY_EMAIL, null).orEmpty(),
            fullName = fullName,
            nickname = prefs.getString(KEY_NICKNAME, null)?.takeIf { it.isNotBlank() },
            avatarUrl = prefs.getString(KEY_AVATAR_URL, null)?.takeIf { it.isNotBlank() },
            requireNicknameSetup = prefs.getBoolean(KEY_REQUIRE_NICKNAME_SETUP, false),
        )
    }

    fun loadBio(): String? = prefs.getString(KEY_BIO, null)

    fun clearSession() {
        prefs.edit()
            .remove(KEY_IS_LOGGED_IN)
            .remove(KEY_UID)
            .remove(KEY_BACKEND_USER_ID)
            .remove(KEY_EMAIL)
            .remove(KEY_FULL_NAME)
            .remove(KEY_NICKNAME)
            .remove(KEY_BIO)
            .remove(KEY_AVATAR_URL)
            .remove(KEY_REQUIRE_NICKNAME_SETUP)
            .apply()
    }

    fun isOnboardingCompleted(): Boolean = prefs.getBoolean(KEY_ONBOARDING_COMPLETED, false)

    fun markOnboardingCompleted() {
        prefs.edit().putBoolean(KEY_ONBOARDING_COMPLETED, true).apply()
    }

    companion object {
        private const val PREFS_NAME = "cookmate-auth-session"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_UID = "uid"
        private const val KEY_BACKEND_USER_ID = "backend_user_id"
        private const val KEY_EMAIL = "email"
        private const val KEY_FULL_NAME = "full_name"
        private const val KEY_NICKNAME = "nickname"
        private const val KEY_BIO = "bio"
        private const val KEY_AVATAR_URL = "avatar_url"
        private const val KEY_REQUIRE_NICKNAME_SETUP = "require_nickname_setup"
        private const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"

        fun from(context: Context): AuthSessionStore =
            AuthSessionStore(context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE))

        fun saveSession(context: Context, user: FirebaseSignedInUser, bio: String? = null) =
            from(context).saveSession(user, bio)

        fun updateProfile(
            context: Context,
            fullName: String? = null,
            nickname: String? = null,
            bio: String? = null,
            avatarUrl: String? = null,
        ) = from(context).updateProfile(fullName, nickname, bio, avatarUrl)

        fun loadSession(context: Context): FirebaseSignedInUser? = from(context).loadSession()

        fun loadBio(context: Context): String? = from(context).loadBio()

        fun clearSession(context: Context) = from(context).clearSession()

        fun isOnboardingCompleted(context: Context): Boolean = from(context).isOnboardingCompleted()

        fun markOnboardingCompleted(context: Context) = from(context).markOnboardingCompleted()
    }
}
