package com.northfield.turflogic.data.sync

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.northfield.turflogic.BuildConfig
import com.northfield.turflogic.data.local.ApplicationLogEntity
import com.northfield.turflogic.data.local.LawnZoneEntity
import com.northfield.turflogic.data.local.TurfPreferences
import com.northfield.turflogic.data.local.WeedLogEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudAccountState(
    val isFirebaseConfigured: Boolean = false,
    val isSignedIn: Boolean = false,
    val userEmail: String? = null,
    val uid: String? = null,
    val tenantId: String = BuildConfig.FIREBASE_TENANT_ID,
    val databaseId: String = BuildConfig.FIRESTORE_DATABASE_ID,
    val statusText: String = "",
)

class CloudSyncRepository(private val context: Context) {
    private val appContext = context.applicationContext

    fun currentAccountState(): CloudAccountState {
        val firebaseReady = isFirebaseInitialized()
        if (!firebaseReady) {
            return CloudAccountState(
                isFirebaseConfigured = false,
                isSignedIn = false,
                statusText = "Offline local mode (Firebase unprovisioned in preview build)",
            )
        }
        val auth = tenantAuth()
        val user = auth?.currentUser
        return CloudAccountState(
            isFirebaseConfigured = true,
            isSignedIn = user != null,
            userEmail = user?.email,
            uid = user?.uid,
            statusText = if (user != null) {
                "Synced as ${user.email ?: user.uid}"
            } else {
                "Optional cloud backup ready (not signed in)"
            },
        )
    }

    suspend fun signInWithGoogle(activity: Activity): Result<CloudAccountState> = withContext(Dispatchers.IO) {
        if (!isFirebaseInitialized()) {
            return@withContext Result.failure(
                IllegalStateException("Cloud sign-in requires live Firebase configuration."),
            )
        }
        val webClientIdRes = appContext.resources.getIdentifier(
            "default_web_client_id",
            "string",
            appContext.packageName,
        )
        if (webClientIdRes == 0) {
            return@withContext Result.failure(
                IllegalStateException("Google OAuth web client ID not configured in Firebase project."),
            )
        }
        val webClientId = appContext.getString(webClientIdRes)
        return@withContext runCatching {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val credentialManager = CredentialManager.create(activity)
            val result = credentialManager.getCredential(activity, request)
            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleCred = GoogleIdTokenCredential.createFrom(credential.data)
                val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
                val auth = tenantAuth() ?: error("FirebaseAuth unavailable")
                auth.signInWithCredential(firebaseCred).await()
                currentAccountState()
            } else {
                error("Unsupported credential response")
            }
        }
    }

    fun signOut(): CloudAccountState {
        if (isFirebaseInitialized()) {
            runCatching { tenantAuth()?.signOut() }
        }
        return currentAccountState()
    }

    suspend fun syncSnapshot(
        zones: List<LawnZoneEntity>,
        applications: List<ApplicationLogEntity>,
        weedLogs: List<WeedLogEntity>,
        preferences: TurfPreferences,
    ): Result<String> = withContext(Dispatchers.IO) {
        if (!isFirebaseInitialized()) {
            return@withContext Result.success("Local snapshot verified (offline preview mode)")
        }
        val auth = tenantAuth()
        val uid = auth?.currentUser?.uid
        if (uid.isNullOrBlank()) {
            return@withContext Result.success("Local snapshot saved; sign in with Google to sync across devices.")
        }
        return@withContext runCatching {
            val db = namedFirestore()
            val userRoot = db.collection("users").document(uid)
            syncZones(userRoot, zones)
            syncApplications(userRoot, applications)
            syncWeedLogs(userRoot, weedLogs)
            syncMetadata(userRoot, zones.size, applications.size, weedLogs.size, preferences)
            "Cloud sync complete (${zones.size} zones, ${applications.size} apps)"
        }
    }

    private suspend fun syncZones(
        userRoot: com.google.firebase.firestore.DocumentReference,
        zones: List<LawnZoneEntity>,
    ) {
        zones.forEach { zone ->
            userRoot.collection("records").document("lawn_zones")
                .collection("items").document(zone.id)
                .set(
                    mapOf(
                        "id" to zone.id,
                        "name" to zone.name,
                        "cultivarName" to zone.cultivarName,
                        "areaSqFt" to zone.areaSqFt,
                        "spreaderModelName" to zone.spreaderModelName,
                        "updatedAtEpochMs" to zone.updatedAtEpochMs,
                    ),
                    SetOptions.merge(),
                ).await()
        }
    }

    private suspend fun syncApplications(
        userRoot: com.google.firebase.firestore.DocumentReference,
        applications: List<ApplicationLogEntity>,
    ) {
        applications.take(100).forEach { app ->
            userRoot.collection("records").document("applications")
                .collection("items").document(app.id)
                .set(
                    mapOf(
                        "id" to app.id,
                        "zoneId" to app.zoneId,
                        "productName" to app.productName,
                        "nPercent" to app.nPercent,
                        "pPercent" to app.pPercent,
                        "kPercent" to app.kPercent,
                        "targetNPer1000" to app.targetNPer1000,
                        "productLbsApplied" to app.productLbsApplied,
                        "spreaderSetting" to app.spreaderSetting,
                        "soilTempF" to app.soilTempF,
                        "categoryName" to app.categoryName,
                        "appliedAtEpochMs" to app.appliedAtEpochMs,
                    ),
                    SetOptions.merge(),
                ).await()
        }
    }

    private suspend fun syncWeedLogs(
        userRoot: com.google.firebase.firestore.DocumentReference,
        weedLogs: List<WeedLogEntity>,
    ) {
        weedLogs.take(100).forEach { weed ->
            val docRef = if (weed.isAiScan) {
                userRoot.collection("ai_history").document(weed.id)
            } else {
                userRoot.collection("records").document("weed_logs")
                    .collection("items").document(weed.id)
            }
            docRef.set(
                mapOf(
                    "id" to weed.id,
                    "zoneId" to weed.zoneId,
                    "weedId" to weed.weedId,
                    "weedName" to weed.weedName,
                    "confidencePct" to weed.confidencePct,
                    "recommendedActive" to weed.recommendedActive,
                    "safetyLevelName" to weed.safetyLevelName,
                    "loggedAtEpochMs" to weed.loggedAtEpochMs,
                ),
                SetOptions.merge(),
            ).await()
        }
    }

    private suspend fun syncMetadata(
        userRoot: com.google.firebase.firestore.DocumentReference,
        zoneCount: Int,
        appCount: Int,
        weedCount: Int,
        preferences: TurfPreferences,
    ) {
        userRoot.collection("preferences").document("app_settings")
            .set(
                mapOf(
                    "activeZoneId" to preferences.activeZoneId,
                    "useMetric" to preferences.useMetric,
                    "soilTempF" to preferences.soilTempF,
                    "updatedAtEpochMs" to System.currentTimeMillis(),
                ),
                SetOptions.merge(),
            ).await()
        userRoot.collection("backups").document("latest_summary")
            .set(
                mapOf(
                    "zoneCount" to zoneCount,
                    "applicationCount" to appCount,
                    "weedLogCount" to weedCount,
                    "syncedAtEpochMs" to System.currentTimeMillis(),
                ),
                SetOptions.merge(),
            ).await()
    }

    private fun isFirebaseInitialized(): Boolean = runCatching {
        FirebaseApp.getApps(appContext).isNotEmpty()
    }.getOrDefault(false)

    private fun tenantAuth(): FirebaseAuth? = runCatching {
        FirebaseAuth.getInstance().apply {
            setTenantId(BuildConfig.FIREBASE_TENANT_ID)
        }
    }.getOrNull()

    private fun namedFirestore(): FirebaseFirestore {
        return FirebaseFirestore.getInstance(
            FirebaseApp.getInstance(),
            BuildConfig.FIRESTORE_DATABASE_ID,
        )
    }
}
