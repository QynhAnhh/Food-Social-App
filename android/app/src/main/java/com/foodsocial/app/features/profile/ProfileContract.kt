package com.foodsocial.app.features.profile

internal enum class NicknameAvailability { Idle, Checking, Available, Taken }

internal data class ProfileEdits(
    val fullName: String,
    val nickname: String?,
    val bio: String?,
    val avatar: SampleAvatar,
    val avatarUri: String?,
)

internal data class AllergyIngredient(val id: Int, val name: String)

private val nicknamePattern = Regex("[a-z0-9._]{3,30}")
private val reservedSampleNicknames = setOf("cookmate", "chef_nhat", "bep_nha")

internal fun nicknameError(value: String): String? = when {
    !nicknamePattern.matches(value) -> "Dùng 3–30 ký tự gồm chữ thường, số, dấu chấm hoặc gạch dưới."
    value.startsWith('.') || value.endsWith('.') -> "Nickname không được bắt đầu hoặc kết thúc bằng dấu chấm."
    else -> null
}

internal fun nicknameSetupError(value: String): String? = nicknameError(value)

internal fun nicknameEditError(value: String): String? = nicknameError(value)

internal fun sampleNicknameAvailable(value: String, current: String? = null): Boolean =
    value.equals(current, ignoreCase = true) || reservedSampleNicknames.none { it.equals(value, ignoreCase = true) }

internal fun profileBioError(value: String): String? =
    if (value.length <= 300) null else "Tiểu sử tối đa 300 ký tự."
