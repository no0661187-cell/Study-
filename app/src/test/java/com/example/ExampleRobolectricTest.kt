package com.example

import android.content.Context
import android.webkit.WebView
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.bridge.ConnectXBridge
import com.example.bridge.NativeBridgeHost
import com.example.data.local.AppDatabase
import com.example.data.local.MessageEntity
import com.example.nearby.NearbyConnectionsManager
import com.example.network.NetworkMonitor
import com.example.permissions.PermissionGroup
import kotlinx.coroutines.test.runTest
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ExampleRobolectricTest {

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("ConnectX Messenger", appName)
    }

    @Test
    fun `room database seeds at least 8 conversations and persists sent messages`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        db.ensureSeeded()
        val conversations = db.conversationDao().getAllConversations()
        val friends = db.friendDao().getAllFriends()
        val profile = db.userProfileDao().getProfile()

        assertTrue("Expected >= 8 conversations", conversations.size >= 8)
        assertTrue("Expected >= 8 friends", friends.size >= 8)
        assertEquals("Tariqul Islam", profile?.displayName)

        db.messageDao().insertMessage(
            MessageEntity(
                messageId = "test_msg_1",
                chatId = "chat_ayan",
                senderId = "local_me",
                senderName = "Tariqul Islam",
                text = "Test persistence message",
                status = "sent",
                timestamp = System.currentTimeMillis()
            )
        )
        val chatMsgs = db.messageDao().getMessagesForChat("chat_ayan")
        assertTrue(chatMsgs.any { it.messageId == "test_msg_1" && it.text == "Test persistence message" })

        db.close()
    }

    @Test
    fun `connectx bridge bootstrap returns valid json with conversations theme and language`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val webView = WebView(context)
        val networkMonitor = NetworkMonitor(context) {}
        val nearbyManager = NearbyConnectionsManager(context) { _, _ -> }
        val host = object : NativeBridgeHost {
            override fun requestPermissionGroup(group: PermissionGroup) = Unit
            override fun launchPhotoPicker(mediaType: String) = Unit
            override fun launchDocumentPicker() = Unit
            override fun onLanguageUpdated(languageCode: String) = Unit
            override fun onThemeUpdated(theme: String) = Unit
        }
        val bridge = ConnectXBridge(context, webView, networkMonitor, db, nearbyManager, host)

        val bootstrap = JSONObject(bridge.getBootstrapData())
        assertTrue(bootstrap.getJSONArray("conversations").length() >= 8)
        assertTrue(bootstrap.getJSONArray("friends").length() >= 8)
        assertEquals("en", bootstrap.getString("language"))
        assertEquals("dark", bootstrap.getString("theme"))

        bridge.setTheme("light")
        assertEquals("light", bridge.getTheme())

        val sent = JSONObject(bridge.sendMessage("chat_ayan", "Hello Bridge!", "", "text", "", ""))
        assertEquals("Hello Bridge!", sent.getString("text"))

        db.close()
    }
}
