package com.foodsocial.app.core.firebase

import android.content.SharedPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthSessionStoreTest {

    private class InMemorySharedPreferences : SharedPreferences {
        private val data = linkedMapOf<String, Any?>()

        override fun getAll(): MutableMap<String, *> = HashMap(data)
        override fun getString(key: String?, defValue: String?): String? =
            (data[key] as? String) ?: defValue
        override fun getStringSet(key: String?, defValues: MutableSet<String>?): MutableSet<String>? =
            @Suppress("UNCHECKED_CAST")
            (data[key] as? MutableSet<String>) ?: defValues
        override fun getInt(key: String?, defValue: Int): Int = (data[key] as? Int) ?: defValue
        override fun getLong(key: String?, defValue: Long): Long = (data[key] as? Long) ?: defValue
        override fun getFloat(key: String?, defValue: Float): Float = (data[key] as? Float) ?: defValue
        override fun getBoolean(key: String?, defValue: Boolean): Boolean =
            (data[key] as? Boolean) ?: defValue
        override fun contains(key: String?): Boolean = data.containsKey(key)
        override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
        override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit

        override fun edit(): SharedPreferences.Editor = object : SharedPreferences.Editor {
            private val pending = linkedMapOf<String, Any?>()
            private val removals = mutableSetOf<String>()
            private var clearAll = false

            override fun putString(key: String?, value: String?) = apply { if (key != null) pending[key] = value }
            override fun putStringSet(key: String?, values: MutableSet<String>?) = apply { if (key != null) pending[key] = values }
            override fun putInt(key: String?, value: Int) = apply { if (key != null) pending[key] = value }
            override fun putLong(key: String?, value: Long) = apply { if (key != null) pending[key] = value }
            override fun putFloat(key: String?, value: Float) = apply { if (key != null) pending[key] = value }
            override fun putBoolean(key: String?, value: Boolean) = apply { if (key != null) pending[key] = value }
            override fun remove(key: String?) = apply { if (key != null) removals += key }
            override fun clear() = apply { clearAll = true }
            override fun commit(): Boolean {
                apply()
                return true
            }
            override fun apply() {
                if (clearAll) data.clear()
                removals.forEach { data.remove(it) }
                pending.forEach { (k, v) -> if (v == null) data.remove(k) else data[k] = v }
            }
        }
    }

    @Test
    fun saveAndRestoreSessionPersistsAcrossAppRestart() {
        val prefs = InMemorySharedPreferences()
        val storeBeforeExit = AuthSessionStore(prefs)
        val user = FirebaseSignedInUser(
            uid = "fb-uid-123",
            backendUserId = "be-user-456",
            email = "chef@cookmate.vn",
            fullName = "Đầu bếp Minh",
            nickname = "chef_minh",
            avatarUrl = "https://res.cloudinary.com/demo/avatar.jpg",
            requireNicknameSetup = false,
        )

        storeBeforeExit.markOnboardingCompleted()
        storeBeforeExit.saveSession(user, bio = "Yêu nấu món Việt")

        // Giả lập mở lại app (tạo mới AuthSessionStore đọc từ cùng SharedPreferences)
        val storeAfterReopen = AuthSessionStore(prefs)
        val restored = storeAfterReopen.loadSession()

        assertTrue(storeAfterReopen.isOnboardingCompleted())
        assertNotNull(restored)
        assertEquals("fb-uid-123", restored!!.uid)
        assertEquals("be-user-456", restored.backendUserId)
        assertEquals("chef@cookmate.vn", restored.email)
        assertEquals("Đầu bếp Minh", restored.fullName)
        assertEquals("chef_minh", restored.nickname)
        assertEquals("https://res.cloudinary.com/demo/avatar.jpg", restored.avatarUrl)
        assertFalse(restored.requireNicknameSetup)
        assertEquals("Yêu nấu món Việt", storeAfterReopen.loadBio())
    }

    @Test
    fun updateProfileClearsNicknameSetupRequirementAndUpdatesFields() {
        val prefs = InMemorySharedPreferences()
        val store = AuthSessionStore(prefs)
        store.saveSession(
            FirebaseSignedInUser(
                uid = "fb-uid-1",
                backendUserId = "be-1",
                email = "new@cookmate.vn",
                fullName = "User Mới",
                nickname = null,
                avatarUrl = null,
                requireNicknameSetup = true,
            ),
        )

        store.updateProfile(
            fullName = "Lan Hương",
            nickname = "lan_huong",
            bio = "Mê làm bánh",
            avatarUrl = "https://res.cloudinary.com/demo/lan.jpg",
        )

        val restored = store.loadSession()
        assertNotNull(restored)
        assertEquals("Lan Hương", restored!!.fullName)
        assertEquals("lan_huong", restored.nickname)
        assertFalse(restored.requireNicknameSetup)
        assertEquals("https://res.cloudinary.com/demo/lan.jpg", restored.avatarUrl)
        assertEquals("Mê làm bánh", store.loadBio())
    }

    @Test
    fun clearSessionRemovesCredentialsButKeepsOnboardingFlag() {
        val prefs = InMemorySharedPreferences()
        val store = AuthSessionStore(prefs)
        store.markOnboardingCompleted()
        store.saveSession(
            FirebaseSignedInUser(
                uid = "fb-uid-1",
                backendUserId = "be-1",
                email = "chef@cookmate.vn",
                fullName = "Chef",
                nickname = "chef1",
                avatarUrl = null,
                requireNicknameSetup = false,
            ),
        )

        store.clearSession()

        assertNull(store.loadSession())
        assertNull(store.loadBio())
        assertTrue(store.isOnboardingCompleted())
    }
}
