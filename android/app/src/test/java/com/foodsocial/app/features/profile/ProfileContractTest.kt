package com.foodsocial.app.features.profile

import org.junit.Assert.*
import org.junit.Test

class ProfileContractTest {
    @Test
    fun setupNicknameFollowsItsOwnContract() {
        assertNull(nicknameSetupError("a".repeat(30)))
        assertNotNull(nicknameSetupError("a".repeat(31)))
        assertNotNull(nicknameSetupError("Abc"))
        assertNotNull(nicknameSetupError(".abc"))
        assertNotNull(nicknameSetupError("abc."))
        assertNotNull(nicknameSetupError("ab"))
        assertNotNull(nicknameSetupError(" abc"))
    }

    @Test
    fun nicknameEditUsesSeparateLimitAndAvailabilityIsCaseInsensitive() {
        assertNull(nicknameEditError("Abc_123"))
        assertNull(nicknameEditError("a".repeat(20)))
        assertNotNull(nicknameEditError("a".repeat(21)))
        assertFalse(sampleNicknameAvailable("CHEF_NHAT"))
        assertTrue(sampleNicknameAvailable("BEP_NHA", current = "bep_nha"))
        assertTrue(sampleNicknameAvailable("chef_moi"))
    }

    @Test
    fun profileFieldsRespectBackendLengthLimits() {
        assertNotNull(profileNameError("   "))
        assertNull(profileNameError("a".repeat(80)))
        assertNotNull(profileNameError("a".repeat(81)))
        assertNull(profileBioError("a".repeat(300)))
        assertNotNull(profileBioError("a".repeat(301)))
    }
}
