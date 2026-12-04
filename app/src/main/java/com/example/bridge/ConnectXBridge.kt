package com.example.bridge

import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.widget.Toast
import com.example.BuildConfig
import com.example.data.local.AppDatabase
import com.example.data.local.ConversationEntity
import com.example.data.local.FriendEntity
import com.example.data.local.MessageEntity
import com.example.data.local.UserProfileEntity
import com.example.nearby.NearbyConnectionsManager
import com.example.network.NetworkMonitor
import com.example.permissions.PermissionGroup
import com.example.permissions.PermissionHelper
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

interface NativeBridgeHost {
    fun requestPermissionGroup(group: PermissionGroup)
    fun launchPhotoPicker(mediaType: String)
    fun launchDocumentPicker()
    fun onLanguageUpdated(languageCode: String)
    fun onThemeUpdated(theme: String)
}

class ConnectXBridge(
    private val context: Context,
    private val webView: WebView,
    private val networkMonitor: NetworkMonitor,
    private val database: AppDatabase,
    private val nearbyManager: NearbyConnectionsManager,
    private val host: NativeBridgeHost
) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    @JavascriptInterface
    fun getBootstrapData(): String = runCatching {
        runBlocking(Dispatchers.IO) {
            database.ensureSeeded()
            val profile = database.userProfileDao().getProfile()
            val conversations = database.conversationDao().getAllConversations()
            val friends = database.friendDao().getAllFriends()
            val nearbyHistory = database.nearbyHistoryDao().getRecentHistory()

            JSONObject().apply {
                put("deviceInfo", JSONObject(getDeviceInfo()))
                put("nearbyCapabilities", JSONObject(getNearbyCapabilities()))
                put("nearbyState", nearbyManager.getStateJson())
                put("profile", profile?.toJson() ?: JSONObject())
                put("conversations", JSONArray().apply { conversations.forEach { put(it.toJson()) } })
                put("friends", JSONArray().apply { friends.forEach { put(it.toJson()) } })
                put("nearbyHistory", JSONArray().apply {
                    nearbyHistory.forEach { item ->
                        put(
                            JSONObject().apply {
                                put("endpointId", item.endpointId)
                                put("endpointName", item.endpointName)
                                put("status", item.status)
                                put("lastConnectedAt", item.lastConnectedAt)
                            }
                        )
                    }
                })
                put("language", getLanguage())
                put("theme", getTheme())
            }.toString()
        }
    }.getOrElse { "{}" }

    @JavascriptInterface
    fun getMessages(chatId: String): String = runCatching {
        runBlocking(Dispatchers.IO) {
            val list = database.messageDao().getMessagesForChat(chatId)
            JSONArray().apply { list.forEach { put(it.toJson()) } }.toString()
        }
    }.getOrElse { "[]" }

    @JavascriptInterface
    fun sendMessage(
        chatId: String,
        text: String,
        replyToText: String,
        msgType: String,
        attachmentName: String,
        attachmentUri: String
    ): String = runCatching {
        runBlocking(Dispatchers.IO) {
            val cleanText = text.trim()
            if (cleanText.isEmpty() && attachmentName.isEmpty()) return@runBlocking "{}"

            val profile = database.userProfileDao().getProfile()
            val senderName = profile?.displayName ?: "Me"
            val now = System.currentTimeMillis()
            val online = runCatching { networkMonitor.currentStatus().online }.getOrDefault(false)

            val message = MessageEntity(
                messageId = "msg_${UUID.randomUUID().toString().take(8)}",
                chatId = chatId,
                senderId = "local_me",
                senderName = senderName,
                text = cleanText.ifEmpty { attachmentName },
                msgType = msgType.ifBlank { "text" },
                attachmentName = attachmentName,
                attachmentUri = attachmentUri,
                replyToText = replyToText,
                status = if (chatId.startsWith("nearby_")) "delivered" else if (online) "sent" else "queued",
                timestamp = now
            )
            database.messageDao().insertMessage(message)

            val preview = if (attachmentName.isNotEmpty() && cleanText.isEmpty()) {
                "Attachment: $attachmentName"
            } else {
                cleanText
            }
            database.conversationDao().updateLastMessage(chatId, preview, now)

            if (chatId.startsWith("nearby_")) {
                val endpointId = chatId.removePrefix("nearby_")
                nearbyManager.sendTextMessage(endpointId, senderName, cleanText, isGroup = false)
            }

            message.toJson().toString()
        }
    }.getOrElse { "{}" }

    @JavascriptInterface
    fun deleteMessage(messageId: String): Boolean = runCatching {
        runBlocking(Dispatchers.IO) {
            database.messageDao().deleteMessage(messageId)
            true
        }
    }.getOrDefault(false)

    @JavascriptInterface
    fun markChatRead(chatId: String): Boolean = runCatching {
        runBlocking(Dispatchers.IO) {
            database.conversationDao().markRead(chatId)
            true
        }
    }.getOrDefault(false)

    @JavascriptInterface
    fun openOrCreateDirectChat(friendId: String): String = runCatching {
        runBlocking(Dispatchers.IO) {
            val friend = database.friendDao().getById(friendId) ?: return@runBlocking "{}"
            val chatId = "chat_${friend.friendId.removePrefix("usr_")}"
            val existing = database.conversationDao().getById(chatId)
            val conv = existing ?: ConversationEntity(
                chatId = chatId,
                title = friend.displayName,
                username = friend.username,
                avatarInitials = friend.avatarInitials,
                avatarColor = friend.avatarColor,
                isGroup = false,
                isNearbyChannel = false,
                isOnline = friend.isOnline,
                lastSeenText = friend.lastSeenText,
                lastMessage = "Start a conversation with ${friend.displayName}",
                lastMessageTime = System.currentTimeMillis(),
                unreadCount = 0,
                memberCount = 2
            ).also { database.conversationDao().upsertConversation(it) }
            conv.toJson().toString()
        }
    }.getOrElse { "{}" }

    @JavascriptInterface
    fun createGroup(title: String, memberCount: Int): String = runCatching {
        runBlocking(Dispatchers.IO) {
            val cleanTitle = title.trim().ifEmpty { "ConnectX Group" }
            val now = System.currentTimeMillis()
            val initials = cleanTitle.split(" ").filter { it.isNotBlank() }.take(2)
                .joinToString("") { it.first().uppercaseChar().toString() }.ifEmpty { "CX" }
            val conv = ConversationEntity(
                chatId = "grp_${UUID.randomUUID().toString().take(6)}",
                title = cleanTitle,
                username = "group_chat",
                avatarInitials = initials,
                avatarColor = "#00B8FF",
                isGroup = true,
                isNearbyChannel = false,
                isOnline = true,
                lastSeenText = "${memberCount.coerceAtLeast(2)} members • Admin: You",
                lastMessage = "Group created on ConnectX",
                lastMessageTime = now,
                unreadCount = 0,
                memberCount = memberCount.coerceAtLeast(2)
            )
            database.conversationDao().upsertConversation(conv)
            conv.toJson().toString()
        }
    }.getOrElse { "{}" }

    @JavascriptInterface
    fun updateProfile(displayName: String, username: String, bio: String, statusText: String): String =
        runCatching {
            runBlocking(Dispatchers.IO) {
                val current = database.userProfileDao().getProfile()
                val updated = (current ?: UserProfileEntity(
                    uid = "local_me",
                    displayName = "ConnectX User",
                    username = "connectx_user",
                    connectxId = "CX-4821-BD",
                    bio = "",
                    avatarColor = "#00C896",
                    statusText = "Available"
                )).copy(
                    displayName = displayName.trim().ifEmpty { current?.displayName ?: "ConnectX User" },
                    username = username.trim().lowercase().replace(" ", "_").ifEmpty { current?.username ?: "connectx_user" },
                    bio = bio.trim(),
                    statusText = statusText.trim().ifEmpty { "Available" }
                )
                database.userProfileDao().upsertProfile(updated)
                updated.toJson().toString()
            }
        }.getOrElse { "{}" }

    @JavascriptInterface
    fun addFriend(displayName: String, username: String, connectxId: String): String =
        runCatching {
            runBlocking(Dispatchers.IO) {
                val cleanName = displayName.trim().ifEmpty { username.trim() }
                val cleanUser = username.trim().lowercase().replace(" ", "_")
                if (cleanName.isEmpty() || cleanUser.isEmpty()) return@runBlocking "{}"
                val initials = cleanName.split(" ").filter { it.isNotBlank() }.take(2)
                    .joinToString("") { it.first().uppercaseChar().toString() }.ifEmpty { "CX" }
                val colors = listOf("#00B8FF", "#00FF9D", "#8B5CF6", "#EC4899", "#F59E0B")
                val color = colors[kotlin.math.abs(cleanUser.hashCode()) % colors.size]
                val friend = FriendEntity(
                    friendId = "usr_${UUID.randomUUID().toString().take(6)}",
                    displayName = cleanName,
                    username = cleanUser,
                    connectxId = connectxId.trim().uppercase().ifEmpty {
                        "CX-${(1000..9999).random()}-BD"
                    },
                    bio = "Added on ConnectX Messenger",
                    avatarInitials = initials,
                    avatarColor = color,
                    isOnline = true,
                    lastSeenText = "Active now",
                    relationship = "friend"
                )
                database.friendDao().upsertFriend(friend)
                friend.toJson().toString()
            }
        }.getOrElse { "{}" }

    @JavascriptInterface
    fun friendAction(friendId: String, action: String): Boolean = runCatching {
        runBlocking(Dispatchers.IO) {
            when (action.lowercase()) {
                "accept", "unblock" -> database.friendDao().updateRelationship(friendId, "friend")
                "block" -> database.friendDao().updateRelationship(friendId, "blocked")
                "reject", "remove" -> database.friendDao().deleteFriend(friendId)
                "report" -> database.friendDao().updateRelationship(friendId, "blocked")
            }
            true
        }
    }.getOrDefault(false)

    @JavascriptInterface
    fun startNearbyScan() {
        mainHandler.post {
            if (!PermissionHelper.isGroupGranted(context, PermissionGroup.NEARBY)) {
                host.requestPermissionGroup(PermissionGroup.NEARBY)
                return@post
            }
            nearbyManager.startDiscovery()
        }
    }

    @JavascriptInterface
    fun stopNearbyScan() {
        mainHandler.post { nearbyManager.stopDiscovery() }
    }

    @JavascriptInterface
    fun startNearbyAdvertise() {
        val localName = runCatching {
            runBlocking(Dispatchers.IO) {
                database.userProfileDao().getProfile()?.username ?: Build.MODEL
            }
        }.getOrDefault(Build.MODEL)
        mainHandler.post {
            if (!PermissionHelper.isGroupGranted(context, PermissionGroup.NEARBY)) {
                host.requestPermissionGroup(PermissionGroup.NEARBY)
                return@post
            }
            nearbyManager.startAdvertising(localName)
        }
    }

    @JavascriptInterface
    fun stopNearbyAdvertise() {
        mainHandler.post { nearbyManager.stopAdvertising() }
    }

    @JavascriptInterface
    fun connectNearbyPeer(endpointId: String) {
        val localName = runCatching {
            runBlocking(Dispatchers.IO) {
                database.userProfileDao().getProfile()?.username ?: Build.MODEL
            }
        }.getOrDefault(Build.MODEL)
        mainHandler.post { nearbyManager.requestConnection(endpointId, localName) }
    }

    @JavascriptInterface
    fun acceptNearbyPeer(endpointId: String) {
        mainHandler.post { nearbyManager.acceptConnection(endpointId) }
    }

    @JavascriptInterface
    fun rejectNearbyPeer(endpointId: String) {
        mainHandler.post { nearbyManager.rejectConnection(endpointId) }
    }

    @JavascriptInterface
    fun disconnectNearbyPeer(endpointId: String) {
        mainHandler.post { nearbyManager.disconnectEndpoint(endpointId) }
    }

    @JavascriptInterface
    fun sendNearbyMessage(endpointId: String, text: String): Boolean {
        val cleanText = text.trim()
        if (cleanText.isEmpty()) return false
        val localName = runCatching {
            runBlocking(Dispatchers.IO) {
                database.userProfileDao().getProfile()?.displayName ?: Build.MODEL
            }
        }.getOrDefault(Build.MODEL)
        return nearbyManager.sendTextMessage(endpointId, localName, cleanText, isGroup = false)
    }

    @JavascriptInterface
    fun broadcastNearbyMessage(text: String): Int {
        val cleanText = text.trim()
        if (cleanText.isEmpty()) return 0
        val localName = runCatching {
            runBlocking(Dispatchers.IO) {
                database.userProfileDao().getProfile()?.displayName ?: Build.MODEL
            }
        }.getOrDefault(Build.MODEL)
        return nearbyManager.broadcastGroupMessage(localName, cleanText)
    }

    @JavascriptInterface
    fun getDeviceInfo(): String = runCatching {
        val net = networkMonitor.currentStatus()
        JSONObject().apply {
            put("manufacturer", Build.MANUFACTURER)
            put("model", Build.MODEL)
            put("sdkInt", Build.VERSION.SDK_INT)
            put("androidVersion", Build.VERSION.RELEASE)
            put("appVersion", BuildConfig.VERSION_NAME)
            put("language", getLanguage())
            put("theme", getTheme())
            put("online", net.online)
            put("transport", net.transport)
            put("permissions", PermissionHelper.getPermissionStatusJson(context))
        }.toString()
    }.getOrElse { "{}" }

    @JavascriptInterface
    fun getPermissionStatus(): String = runCatching {
        PermissionHelper.getPermissionStatusJson(context).toString()
    }.getOrElse { "{}" }

    @JavascriptInterface
    fun requestPermissions(groupName: String) {
        val group = PermissionGroup.fromString(groupName) ?: return
        mainHandler.post { host.requestPermissionGroup(group) }
    }

    @JavascriptInterface
    fun openPhotoPicker(mediaType: String) {
        val sanitized = when (mediaType.lowercase()) {
            "image", "video", "all" -> mediaType.lowercase()
            else -> "all"
        }
        mainHandler.post { host.launchPhotoPicker(sanitized) }
    }

    @JavascriptInterface
    fun openDocumentPicker() {
        mainHandler.post { host.launchDocumentPicker() }
    }

    @JavascriptInterface
    fun checkNetworkStatus(): String = runCatching {
        networkMonitor.currentStatus().toJson().toString()
    }.getOrElse { "{\"online\":false,\"transport\":\"none\"}" }

    @JavascriptInterface
    fun getNearbyCapabilities(): String = runCatching {
        val pm = context.packageManager
        val hasBluetooth = pm.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH)
        val hasWifiDirect = pm.hasSystemFeature(PackageManager.FEATURE_WIFI_DIRECT)
        val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val bluetoothEnabled = runCatching { bluetoothManager?.adapter?.isEnabled == true }.getOrDefault(false)
        val playServicesAvailable = runCatching {
            GoogleApiAvailability.getInstance()
                .isGooglePlayServicesAvailable(context) == ConnectionResult.SUCCESS
        }.getOrDefault(false)

        JSONObject().apply {
            put("bluetoothSupported", hasBluetooth)
            put("bluetoothEnabled", bluetoothEnabled)
            put("wifiDirectSupported", hasWifiDirect)
            put("playServicesAvailable", playServicesAvailable)
            put("nearbyPermissionGranted", PermissionHelper.isGroupGranted(context, PermissionGroup.NEARBY))
            put("strategy", "P2P_CLUSTER")
        }.toString()
    }.getOrElse { "{\"strategy\":\"P2P_CLUSTER\"}" }

    @JavascriptInterface
    fun getLanguage(): String {
        val saved = prefs.getString(KEY_LANGUAGE, "en") ?: "en"
        return if (saved == "bn") "bn" else "en"
    }

    @JavascriptInterface
    fun setLanguage(languageCode: String) {
        val normalized = if (languageCode.equals("bn", ignoreCase = true)) "bn" else "en"
        prefs.edit().putString(KEY_LANGUAGE, normalized).apply()
        mainHandler.post {
            host.onLanguageUpdated(normalized)
            emitEvent("languageChanged", JSONObject().put("language", normalized))
        }
    }

    @JavascriptInterface
    fun getTheme(): String {
        val saved = prefs.getString(KEY_THEME, "dark") ?: "dark"
        return if (saved == "light") "light" else "dark"
    }

    @JavascriptInterface
    fun setTheme(theme: String) {
        val normalized = if (theme.equals("light", ignoreCase = true)) "light" else "dark"
        prefs.edit().putString(KEY_THEME, normalized).apply()
        mainHandler.post {
            host.onThemeUpdated(normalized)
            emitEvent("themeChanged", JSONObject().put("theme", normalized))
        }
    }

    @JavascriptInterface
    fun vibrate(durationMs: Long) {
        val safeDuration = durationMs.coerceIn(10L, 400L)
        mainHandler.post {
            runCatching {
                val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                    manager?.defaultVibrator
                } else {
                    @Suppress("DEPRECATION")
                    context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                }
                vibrator?.let {
                    if (it.hasVibrator()) {
                        it.vibrate(VibrationEffect.createOneShot(safeDuration, VibrationEffect.DEFAULT_AMPLITUDE))
                    }
                }
            }
        }
    }

    @JavascriptInterface
    fun showNativeToast(message: String) {
        val clipped = message.take(120)
        if (clipped.isBlank()) return
        mainHandler.post {
            Toast.makeText(context, clipped, Toast.LENGTH_SHORT).show()
        }
    }

    fun emitEvent(eventName: String, payload: JSONObject) {
        val quotedEvent = JSONObject.quote(eventName)
        val script = "window.ConnectXNativeDispatch && window.ConnectXNativeDispatch($quotedEvent, $payload);"
        mainHandler.post {
            webView.evaluateJavascript(script, null)
        }
    }

    companion object {
        const val JS_INTERFACE_NAME = "ConnectXNative"
        private const val PREFS_NAME = "connectx_prefs"
        private const val KEY_LANGUAGE = "ui_language"
        private const val KEY_THEME = "ui_theme"
    }
}

private fun UserProfileEntity.toJson(): JSONObject = JSONObject().apply {
    put("uid", uid)
    put("displayName", displayName)
    put("username", username)
    put("connectxId", connectxId)
    put("bio", bio)
    put("avatarColor", avatarColor)
    put("statusText", statusText)
    put("isOnlineVisible", isOnlineVisible)
    put("notificationsEnabled", notificationsEnabled)
}

private fun ConversationEntity.toJson(): JSONObject = JSONObject().apply {
    put("chatId", chatId)
    put("title", title)
    put("username", username)
    put("avatarInitials", avatarInitials)
    put("avatarColor", avatarColor)
    put("isGroup", isGroup)
    put("isNearbyChannel", isNearbyChannel)
    put("isOnline", isOnline)
    put("lastSeenText", lastSeenText)
    put("lastMessage", lastMessage)
    put("lastMessageTime", lastMessageTime)
    put("unreadCount", unreadCount)
    put("memberCount", memberCount)
}

private fun MessageEntity.toJson(): JSONObject = JSONObject().apply {
    put("messageId", messageId)
    put("chatId", chatId)
    put("senderId", senderId)
    put("senderName", senderName)
    put("text", text)
    put("msgType", msgType)
    put("attachmentName", attachmentName)
    put("attachmentUri", attachmentUri)
    put("replyToText", replyToText)
    put("status", status)
    put("timestamp", timestamp)
}

private fun FriendEntity.toJson(): JSONObject = JSONObject().apply {
    put("friendId", friendId)
    put("displayName", displayName)
    put("username", username)
    put("connectxId", connectxId)
    put("bio", bio)
    put("avatarInitials", avatarInitials)
    put("avatarColor", avatarColor)
    put("isOnline", isOnline)
    put("lastSeenText", lastSeenText)
    put("relationship", relationship)
}
