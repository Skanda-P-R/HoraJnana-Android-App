package com.hora.jnana.update

import android.app.Activity
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability

class InAppUpdateManager(
    private val activity: ComponentActivity
) {
    private val appUpdateManager: AppUpdateManager = AppUpdateManagerFactory.create(activity)

    var onFlexibleUpdateDownloadedListener: (() -> Unit)? = null
    var onUpdateResultListener: ((isAvailable: Boolean, message: String?) -> Unit)? = null

    private val installStateUpdatedListener = InstallStateUpdatedListener { state ->
        if (state.installStatus() == InstallStatus.DOWNLOADED) {
            Log.d(TAG, "Flexible update downloaded. Ready to install.")
            onFlexibleUpdateDownloadedListener?.invoke()
        }
    }

    private val updateLauncher: ActivityResultLauncher<IntentSenderRequest> =
        activity.registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
            if (result.resultCode != Activity.RESULT_OK) {
                Log.w(TAG, "Update flow failed or cancelled by user. Result code: ${result.resultCode}")
            }
        }

    init {
        appUpdateManager.registerListener(installStateUpdatedListener)
    }

    /**
     * Checks for available updates on Google Play.
     * @param preferredType Preferred AppUpdateType (FLEXIBLE or IMMEDIATE). Defaults to FLEXIBLE.
     * @param isManualCheck Whether this check was manually initiated by the user (e.g. from Settings).
     */
    fun checkForUpdates(
        preferredType: Int = AppUpdateType.FLEXIBLE,
        isManualCheck: Boolean = false
    ) {
        appUpdateManager.appUpdateInfo.addOnSuccessListener { appUpdateInfo ->
            if (appUpdateInfo.installStatus() == InstallStatus.DOWNLOADED) {
                Log.d(TAG, "Update is already downloaded.")
                onFlexibleUpdateDownloadedListener?.invoke()
                if (isManualCheck) {
                    onUpdateResultListener?.invoke(true, "Update downloaded and ready to install.")
                }
                return@addOnSuccessListener
            }

            val isAvailable = appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE
            if (isAvailable) {
                if (appUpdateInfo.isUpdateTypeAllowed(preferredType)) {
                    startUpdateFlow(appUpdateInfo, preferredType)
                    if (isManualCheck) {
                        onUpdateResultListener?.invoke(true, "Starting update...")
                    }
                } else if (preferredType == AppUpdateType.FLEXIBLE && appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)) {
                    startUpdateFlow(appUpdateInfo, AppUpdateType.IMMEDIATE)
                    if (isManualCheck) {
                        onUpdateResultListener?.invoke(true, "Starting update...")
                    }
                } else {
                    if (isManualCheck) {
                        onUpdateResultListener?.invoke(true, "Update available but cannot be installed automatically.")
                    }
                }
            } else {
                if (isManualCheck) {
                    onUpdateResultListener?.invoke(false, "You are using the latest version.")
                }
            }
        }.addOnFailureListener { e ->
            Log.e(TAG, "Failed to check for updates", e)
            if (isManualCheck) {
                onUpdateResultListener?.invoke(false, "Unable to check for updates: ${e.localizedMessage}")
            }
        }
    }

    /**
     * Starts the update UI flow provided by Google Play.
     */
    fun startUpdateFlow(appUpdateInfo: AppUpdateInfo, updateType: Int = AppUpdateType.FLEXIBLE) {
        try {
            appUpdateManager.startUpdateFlowForResult(
                appUpdateInfo,
                updateLauncher,
                AppUpdateOptions.newBuilder(updateType).build()
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error starting update flow", e)
        }
    }

    /**
     * Should be called in activity `onResume` to resume updates in progress or notify if downloaded.
     */
    fun resumeUpdateIfInProgress() {
        appUpdateManager.appUpdateInfo.addOnSuccessListener { appUpdateInfo ->
            if (appUpdateInfo.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS) {
                // Resume immediate update flow
                startUpdateFlow(appUpdateInfo, AppUpdateType.IMMEDIATE)
            } else if (appUpdateInfo.installStatus() == InstallStatus.DOWNLOADED) {
                onFlexibleUpdateDownloadedListener?.invoke()
            }
        }
    }

    /**
     * Triggers installation of a downloaded flexible update and restarts the app.
     */
    fun completeUpdate() {
        appUpdateManager.completeUpdate()
    }

    /**
     * Clean up listeners.
     */
    fun onDestroy() {
        appUpdateManager.unregisterListener(installStateUpdatedListener)
    }

    companion object {
        private const val TAG = "InAppUpdateManager"
    }
}
