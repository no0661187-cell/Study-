package com.example.permissions

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.R
import org.json.JSONObject

enum class PermissionGroup {
    NEARBY,
    CAMERA,
    MICROPHONE,
    NOTIFICATIONS;

    companion object {
        fun fromString(value: String?): PermissionGroup? {
            return entries.firstOrNull { it.name.equals(value?.trim(), ignoreCase = true) }
        }
    }
}

object PermissionHelper {

    fun getPermissionsForGroup(group: PermissionGroup): List<String> {
        return when (group) {
            PermissionGroup.NEARBY -> {
                when {
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> listOf(
                        Manifest.permission.BLUETOOTH_ADVERTISE,
                        Manifest.permission.BLUETOOTH_CONNECT,
                        Manifest.permission.BLUETOOTH_SCAN,
                        Manifest.permission.NEARBY_WIFI_DEVICES
                    )
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> listOf(
                        Manifest.permission.BLUETOOTH_ADVERTISE,
                        Manifest.permission.BLUETOOTH_CONNECT,
                        Manifest.permission.BLUETOOTH_SCAN,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    )
                    else -> listOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                }
            }
            PermissionGroup.CAMERA -> listOf(Manifest.permission.CAMERA)
            PermissionGroup.MICROPHONE -> listOf(Manifest.permission.RECORD_AUDIO)
            PermissionGroup.NOTIFICATIONS -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    listOf(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    emptyList()
                }
            }
        }
    }

    fun isGroupGranted(context: Context, group: PermissionGroup): Boolean {
        val permissions = getPermissionsForGroup(group)
        if (permissions.isEmpty()) return true
        return permissions.all { permission ->
            ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
        }
    }

    fun getPermissionStatusJson(context: Context): JSONObject {
        return JSONObject().apply {
            put("nearby", isGroupGranted(context, PermissionGroup.NEARBY))
            put("camera", isGroupGranted(context, PermissionGroup.CAMERA))
            put("microphone", isGroupGranted(context, PermissionGroup.MICROPHONE))
            put("notifications", isGroupGranted(context, PermissionGroup.NOTIFICATIONS))
        }
    }

    fun getRationaleMessageRes(group: PermissionGroup): Int {
        return when (group) {
            PermissionGroup.NEARBY -> R.string.permission_rationale_nearby
            PermissionGroup.CAMERA -> R.string.permission_rationale_camera
            PermissionGroup.MICROPHONE -> R.string.permission_rationale_mic
            PermissionGroup.NOTIFICATIONS -> R.string.permission_rationale_notifications
        }
    }
}
