package com.foodsocial.app.core.firebase

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.foodsocial.app.R
import com.foodsocial.app.core.network.CookMateBackendClient
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.tasks.await

data class FirebaseSignedInUser(
    val uid: String,
    val backendUserId: String?,
    val email: String,
    val fullName: String,
    val nickname: String?,
    val avatarUrl: String?,
    val requireNicknameSetup: Boolean,
)

/**
 * Quản lý Firebase Authentication (Google Sign-In qua Credential Manager),
 * đồng bộ POST /api/v1/auth/google và đăng ký FCM device token ngay sau đăng nhập.
 */
object FirebaseAuthManager {

    fun isSignedIn(): Boolean = runCatching { Firebase.auth.currentUser != null }.getOrDefault(false)

    suspend fun getFreshIdToken(forceRefresh: Boolean = false): String? {
        val user = runCatching { Firebase.auth.currentUser }.getOrNull() ?: return null
        return runCatching { user.getIdToken(forceRefresh).await().token }.getOrNull()
    }

    suspend fun signInWithGoogle(activityContext: Context): Result<FirebaseSignedInUser> =
        FirebaseTelemetry.traceSuspend("auth_google_signin") {
            runCatching {
                val webClientId = activityContext.getString(R.string.default_web_client_id)
                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(webClientId)
                    .setAutoSelectEnabled(false)
                    .build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()

                val credentialManager = CredentialManager.create(activityContext)
                val result = credentialManager.getCredential(
                    context = activityContext,
                    request = request,
                )

                val credential = result.credential
                if (credential !is CustomCredential ||
                    credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                ) {
                    error("Thông tin xác thực Google không hợp lệ.")
                }

                val googleCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val firebaseCredential = GoogleAuthProvider.getCredential(googleCredential.idToken, null)
                val authResult = Firebase.auth.signInWithCredential(firebaseCredential).await()
                val firebaseUser = authResult.user ?: error("Không thể lấy thông tin tài khoản Firebase.")
                val idToken = firebaseUser.getIdToken(true).await().token
                    ?: error("Không thể lấy Firebase ID Token.")

                val backendSync = CookMateBackendClient.syncGoogleLogin(idToken).getOrNull()

                // Đăng ký FCM device token ngay sau khi đăng nhập thành công
                FcmNotificationHelper.syncCurrentFcmToken(idToken)

                val userId = backendSync?.userId ?: firebaseUser.uid
                FirebaseTelemetry.setUserProfile(userId, accountType = "google")
                FirebaseTelemetry.logEvent("login_google", mapOf("method" to "google"))

                FirebaseSignedInUser(
                    uid = firebaseUser.uid,
                    backendUserId = backendSync?.userId,
                    email = backendSync?.email ?: firebaseUser.email.orEmpty(),
                    fullName = backendSync?.fullName?.takeIf { it.isNotBlank() }
                        ?: firebaseUser.displayName.orEmpty().ifBlank { "Đầu bếp CookMate" },
                    nickname = backendSync?.nickname,
                    avatarUrl = backendSync?.avatarUrl ?: firebaseUser.photoUrl?.toString(),
                    requireNicknameSetup = backendSync?.requireNicknameSetup ?: false,
                )
            }.onFailure { err ->
                FirebaseTelemetry.recordNonFatal("google_signin", err)
            }
        }

    suspend fun signOut() {
        runCatching {
            val idToken = getFreshIdToken()
            if (idToken != null) {
                FcmNotificationHelper.unregisterCurrentFcmToken(idToken)
            }
            Firebase.auth.signOut()
            FirebaseTelemetry.setUserProfile(null, accountType = "guest")
            FirebaseTelemetry.logEvent("sign_out")
        }
    }
}
