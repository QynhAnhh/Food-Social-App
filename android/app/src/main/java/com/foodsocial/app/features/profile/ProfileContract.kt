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

private val setupPattern = Regex("[a-z0-9._]{3,30}")
private val editPattern = Regex("[a-zA-Z0-9._]{3,20}")
private val reservedSampleNicknames = setOf("cookmate", "chef_nhat", "bep_nha")

internal fun nicknameSetupError(value: String): String? = when {
    !setupPattern.matches(value) -> "Dùng 3–30 ký tự gồm chữ thường, số, dấu chấm hoặc gạch dưới."
    value.startsWith('.') || value.endsWith('.') -> "Nickname không được bắt đầu hoặc kết thúc bằng dấu chấm."
    else -> null
}

internal fun nicknameEditError(value: String): String? =
    if (editPattern.matches(value)) null else "Dùng 3–20 ký tự gồm chữ cái, số, dấu chấm hoặc gạch dưới."

internal fun sampleNicknameAvailable(value: String, current: String? = null): Boolean =
    value.equals(current, ignoreCase = true) || reservedSampleNicknames.none { it.equals(value, ignoreCase = true) }

internal fun profileBioError(value: String): String? =
    if (value.length <= 300) null else "Tiểu sử tối đa 300 ký tự."
