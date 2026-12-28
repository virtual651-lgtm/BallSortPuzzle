/*
 * com.example.ballsort.data
 * Google ile Giriş (Credential Manager + Firebase Auth) ve Cloud Firestore yedekleme yöneticisi.
 * google-services.json henüz eklenmemişse güvenli şekilde "yapılandırılmadı" durumuna düşer ve çökmez.
 */
package com.example.ballsort.data

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.ballsort.BuildConfig
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

data class CloudAccountState(
    val isConfigured: Boolean = false,
    val isSignedIn: Boolean = false,
    val uid: String? = null,
    val displayName: String? = null,
    val email: String? = null,
    val lastBackupMs: Long? = null,
    val isBusy: Boolean = false,
    val lastError: String? = null,
)

sealed interface CloudSyncResult {
    data class Success(val updatedAtMs: Long, val unlockedLevel: Int = 0) : CloudSyncResult
    data object NotConfigured : CloudSyncResult
    data object NotSignedIn : CloudSyncResult
    data object NoCloudBackup : CloudSyncResult
    data object Cancelled : CloudSyncResult
    data class Error(val message: String) : CloudSyncResult
}

@Singleton
class CloudBackupManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val progressRepository: ProgressRepository,
    private val json: Json,
) {
    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _state = MutableStateFlow(CloudAccountState())
    val state: StateFlow<CloudAccountState> = _state.asStateFlow()

    init {
        refreshAuthState()
    }

    fun isFirebaseConfigured(): Boolean {
        return try {
            FirebaseApp.getApps(context).isNotEmpty()
        } catch (_: Throwable) {
            false
        }
    }

    fun refreshAuthState() {
        if (!isFirebaseConfigured()) {
            _state.value = CloudAccountState(isConfigured = false)
            return
        }
        val user = try {
            FirebaseAuth.getInstance().currentUser
        } catch (_: Throwable) {
            null
        }
        _state.update {
            it.copy(
                isConfigured = true,
                isSignedIn = user != null,
                uid = user?.uid,
                displayName = user?.displayName,
                email = user?.email,
                lastError = null,
            )
        }
    }

    suspend fun signInWithGoogle(activityContext: Context): CloudSyncResult {
        if (!isFirebaseConfigured()) {
            _state.update { it.copy(isConfigured = false, lastError = null) }
            return CloudSyncResult.NotConfigured
        }

        val webClientIdRes = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName,
        )
        if (webClientIdRes == 0) {
            return CloudSyncResult.NotConfigured
        }
        val webClientId = context.getString(webClientIdRes)

        _state.update { it.copy(isBusy = true, lastError = null) }
        return try {
            val credentialManager = CredentialManager.create(activityContext)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setServerClientId(webClientId)
                .setFilterByAuthorizedAccounts(false)
                .setAutoSelectEnabled(true)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val response = credentialManager.getCredential(activityContext, request)
            val credential = response.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
                val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
                val authResult = FirebaseAuth.getInstance().signInWithCredential(firebaseCred).await()
                val user = authResult.user
                _state.update {
                    it.copy(
                        isConfigured = true,
                        isSignedIn = user != null,
                        uid = user?.uid,
                        displayName = user?.displayName ?: googleCred.displayName,
                        email = user?.email ?: googleCred.id,
                        isBusy = false,
                        lastError = null,
                    )
                }
                CloudSyncResult.Success(System.currentTimeMillis())
            } else {
                _state.update { it.copy(isBusy = false) }
                CloudSyncResult.Error("Geçersiz Google kimlik bilgisi.")
            }
        } catch (_: GetCredentialCancellationException) {
            _state.update { it.copy(isBusy = false) }
            CloudSyncResult.Cancelled
        } catch (e: Exception) {
            _state.update { it.copy(isBusy = false, lastError = e.localizedMessage) }
            CloudSyncResult.Error(e.localizedMessage ?: "Giriş başarısız.")
        }
    }

    suspend fun signOut() {
        if (isFirebaseConfigured()) {
            try {
                FirebaseAuth.getInstance().signOut()
            } catch (_: Throwable) {
            }
        }
        try {
            CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
        } catch (_: Throwable) {
        }
        _state.update {
            CloudAccountState(
                isConfigured = isFirebaseConfigured(),
                isSignedIn = false,
            )
        }
    }

    suspend fun backupNow(): CloudSyncResult {
        if (!isFirebaseConfigured()) return CloudSyncResult.NotConfigured
        val user = FirebaseAuth.getInstance().currentUser ?: return CloudSyncResult.NotSignedIn

        _state.update { it.copy(isBusy = true, lastError = null) }
        return try {
            val save = progressRepository.saveData.first()
            val encoded = json.encodeToString(save)
            val now = System.currentTimeMillis()
            val totalStars = save.levels.values.sumOf { it.stars }
            val payload = hashMapOf<String, Any>(
                "saveJson" to encoded,
                "updatedAtMs" to now,
                "unlockedLevel" to save.unlockedLevel,
                "totalStars" to totalStars,
                "appVersion" to BuildConfig.VERSION_NAME,
            )
            user.displayName?.take(120)?.let { payload["displayName"] = it }

            FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.uid)
                .set(payload)
                .await()

            _state.update {
                it.copy(
                    isBusy = false,
                    lastBackupMs = now,
                    lastError = null,
                )
            }
            CloudSyncResult.Success(updatedAtMs = now, unlockedLevel = save.unlockedLevel)
        } catch (e: Exception) {
            _state.update { it.copy(isBusy = false, lastError = e.localizedMessage) }
            CloudSyncResult.Error(e.localizedMessage ?: "Yedekleme başarısız.")
        }
    }

    suspend fun restoreFromCloud(): CloudSyncResult {
        if (!isFirebaseConfigured()) return CloudSyncResult.NotConfigured
        val user = FirebaseAuth.getInstance().currentUser ?: return CloudSyncResult.NotSignedIn

        _state.update { it.copy(isBusy = true, lastError = null) }
        return try {
            val snapshot = FirebaseFirestore.getInstance()
                .collection("users")
                .document(user.uid)
                .get()
                .await()

            if (!snapshot.exists()) {
                _state.update { it.copy(isBusy = false) }
                return CloudSyncResult.NoCloudBackup
            }

            val rawJson = snapshot.getString("saveJson")
            if (rawJson.isNullOrBlank()) {
                _state.update { it.copy(isBusy = false) }
                return CloudSyncResult.NoCloudBackup
            }

            val restored = json.decodeFromString<SaveData>(rawJson)
            progressRepository.replaceSaveData(restored)
            val updatedAtMs = snapshot.getLong("updatedAtMs") ?: System.currentTimeMillis()
            _state.update {
                it.copy(
                    isBusy = false,
                    lastBackupMs = updatedAtMs,
                    lastError = null,
                )
            }
            CloudSyncResult.Success(updatedAtMs = updatedAtMs, unlockedLevel = restored.unlockedLevel)
        } catch (e: Exception) {
            _state.update { it.copy(isBusy = false, lastError = e.localizedMessage) }
            CloudSyncResult.Error(e.localizedMessage ?: "Geri yükleme başarısız.")
        }
    }

    suspend fun autoBackupIfSignedIn() {
        if (!isFirebaseConfigured()) return
        val user = try {
            FirebaseAuth.getInstance().currentUser
        } catch (_: Throwable) {
            null
        } ?: return
        if (user.uid.isNotBlank()) {
            backupNow()
        }
    }

    fun scheduleAutoBackup() {
        ioScope.launch {
            autoBackupIfSignedIn()
        }
    }
}
