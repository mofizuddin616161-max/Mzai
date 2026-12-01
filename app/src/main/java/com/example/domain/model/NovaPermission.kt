package com.example.domain.model

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.core.content.ContextCompat

enum class PermissionCategory(val title: String) {
    CORE_AI("Core AI & Sensory"),
    AUTOMATION("Device Automation"),
    SPECIAL_SYSTEM("Special System Access")
}

enum class SpecialPermissionType {
    NONE,
    OVERLAY,
    DO_NOT_DISTURB,
    ACCESSIBILITY,
    BATTERY_OPTIMIZATION
}

data class NovaPermissionItem(
    val id: String,
    val title: String,
    val description: String,
    val usedInPhase: String,
    val category: PermissionCategory,
    val manifestPermissions: List<String> = emptyList(),
    val specialType: SpecialPermissionType = SpecialPermissionType.NONE,
    val isGranted: Boolean = false,
    val isRequiredOnCurrentApi: Boolean = true
)

object NovaPermissionChecker {

    fun loadAllPermissions(context: Context): List<NovaPermissionItem> {
        val items = mutableListOf<NovaPermissionItem>()

        items += NovaPermissionItem(
            id = "mic",
            title = "Microphone",
            description = "Needed for voice commands, Bangla/English/Hindi dictation, and 'Hey Nova' wake word.",
            usedInPhase = "Phase 3",
            category = PermissionCategory.CORE_AI,
            manifestPermissions = listOf(Manifest.permission.RECORD_AUDIO),
            isGranted = isRuntimeGranted(context, Manifest.permission.RECORD_AUDIO)
        )

        items += NovaPermissionItem(
            id = "camera",
            title = "Camera",
            description = "Powers Neural Lens live object detection, OCR text scan, and QR/barcode scanning.",
            usedInPhase = "Phase 5",
            category = PermissionCategory.CORE_AI,
            manifestPermissions = listOf(Manifest.permission.CAMERA),
            isGranted = isRuntimeGranted(context, Manifest.permission.CAMERA)
        )

        val notificationsRequired = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
        val notificationsGranted = if (notificationsRequired) {
            isRuntimeGranted(context, Manifest.permission.POST_NOTIFICATIONS)
        } else {
            true
        }
        items += NovaPermissionItem(
            id = "notifications",
            title = "Notifications",
            description = "Required for background wake-word service status, timers, and research progress alerts.",
            usedInPhase = "Phase 3 & 6",
            category = PermissionCategory.CORE_AI,
            manifestPermissions = if (notificationsRequired) {
                listOf(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                emptyList()
            },
            isGranted = notificationsGranted,
            isRequiredOnCurrentApi = notificationsRequired
        )

        items += NovaPermissionItem(
            id = "location",
            title = "Approximate Location",
            description = "Used for local weather updates, prayer times, and regional news briefings.",
            usedInPhase = "Phase 6",
            category = PermissionCategory.CORE_AI,
            manifestPermissions = listOf(Manifest.permission.ACCESS_COARSE_LOCATION),
            isGranted = isRuntimeGranted(context, Manifest.permission.ACCESS_COARSE_LOCATION)
        )

        items += NovaPermissionItem(
            id = "phone",
            title = "Phone Calls",
            description = "Allows NOVA AI to place phone calls directly when you give a voice command.",
            usedInPhase = "Phase 4",
            category = PermissionCategory.AUTOMATION,
            manifestPermissions = listOf(Manifest.permission.CALL_PHONE),
            isGranted = isRuntimeGranted(context, Manifest.permission.CALL_PHONE)
        )

        items += NovaPermissionItem(
            id = "contacts",
            title = "Contacts",
            description = "Matches contact names like 'Call Rafiq' without needing to speak the phone number.",
            usedInPhase = "Phase 4",
            category = PermissionCategory.AUTOMATION,
            manifestPermissions = listOf(Manifest.permission.READ_CONTACTS),
            isGranted = isRuntimeGranted(context, Manifest.permission.READ_CONTACTS)
        )

        val calendarGranted = isRuntimeGranted(context, Manifest.permission.READ_CALENDAR) &&
            isRuntimeGranted(context, Manifest.permission.WRITE_CALENDAR)
        items += NovaPermissionItem(
            id = "calendar",
            title = "Calendar",
            description = "Creates reminders, daily schedules, and calendar events by voice or chat.",
            usedInPhase = "Phase 4",
            category = PermissionCategory.AUTOMATION,
            manifestPermissions = listOf(
                Manifest.permission.READ_CALENDAR,
                Manifest.permission.WRITE_CALENDAR
            ),
            isGranted = calendarGranted
        )

        val btRequired = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
        val btGranted = if (btRequired) {
            isRuntimeGranted(context, Manifest.permission.BLUETOOTH_CONNECT)
        } else {
            true
        }
        items += NovaPermissionItem(
            id = "bluetooth",
            title = "Bluetooth Connect",
            description = "Reads and toggles paired audio/Bluetooth devices during automation routines.",
            usedInPhase = "Phase 4",
            category = PermissionCategory.AUTOMATION,
            manifestPermissions = if (btRequired) {
                listOf(Manifest.permission.BLUETOOTH_CONNECT)
            } else {
                emptyList()
            },
            isGranted = btGranted,
            isRequiredOnCurrentApi = btRequired
        )

        items += NovaPermissionItem(
            id = "overlay",
            title = "Display Over Other Apps",
            description = "Enables the floating NOVA AI bubble assistant across any open app.",
            usedInPhase = "Phase 7",
            category = PermissionCategory.SPECIAL_SYSTEM,
            specialType = SpecialPermissionType.OVERLAY,
            isGranted = Settings.canDrawOverlays(context)
        )

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        items += NovaPermissionItem(
            id = "dnd",
            title = "Do Not Disturb Access",
            description = "Lets routines silence or restore phone ringer modes automatically.",
            usedInPhase = "Phase 4",
            category = PermissionCategory.SPECIAL_SYSTEM,
            specialType = SpecialPermissionType.DO_NOT_DISTURB,
            isGranted = nm?.isNotificationPolicyAccessGranted == true
        )

        items += NovaPermissionItem(
            id = "accessibility",
            title = "Accessibility Service",
            description = "Powers screen reading ('What is on my screen?') and hands-free tap/scroll control. Configured in Phase 4.",
            usedInPhase = "Phase 4",
            category = PermissionCategory.SPECIAL_SYSTEM,
            specialType = SpecialPermissionType.ACCESSIBILITY,
            isGranted = isAccessibilityEnabledForPackage(context)
        )

        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        items += NovaPermissionItem(
            id = "battery",
            title = "Unrestricted Battery",
            description = "Keeps the 'Hey Nova' foreground service reliable without aggressive OS killing.",
            usedInPhase = "Phase 3",
            category = PermissionCategory.SPECIAL_SYSTEM,
            specialType = SpecialPermissionType.BATTERY_OPTIMIZATION,
            isGranted = pm?.isIgnoringBatteryOptimizations(context.packageName) == true
        )

        return items
    }

    private fun isRuntimeGranted(context: Context, permission: String): Boolean {
        return ContextCompat.checkSelfPermission(context, permission) ==
            PackageManager.PERMISSION_GRANTED
    }

    private fun isAccessibilityEnabledForPackage(context: Context): Boolean {
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        return enabledServices.contains(context.packageName, ignoreCase = true)
    }

    fun buildSpecialSettingsIntent(context: Context, type: SpecialPermissionType): Intent {
        return when (type) {
            SpecialPermissionType.OVERLAY -> Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:${context.packageName}")
            )
            SpecialPermissionType.DO_NOT_DISTURB -> Intent(
                Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS
            )
            SpecialPermissionType.ACCESSIBILITY -> Intent(
                Settings.ACTION_ACCESSIBILITY_SETTINGS
            )
            SpecialPermissionType.BATTERY_OPTIMIZATION -> Intent(
                Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS
            )
            SpecialPermissionType.NONE -> Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:${context.packageName}")
            )
        }.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
}
