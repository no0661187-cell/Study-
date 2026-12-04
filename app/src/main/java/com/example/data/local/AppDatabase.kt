package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserProfileEntity::class,
        ConversationEntity::class,
        MessageEntity::class,
        FriendEntity::class,
        NearbyHistoryEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun conversationDao(): ConversationDao
    abstract fun messageDao(): MessageDao
    abstract fun friendDao(): FriendDao
    abstract fun nearbyHistoryDao(): NearbyHistoryDao

    suspend fun ensureSeeded() {
        val existingConversations = conversationDao().getAllConversations()
        if (userProfileDao().getProfile() != null && existingConversations.size >= 8) return

        val now = System.currentTimeMillis()

        if (userProfileDao().getProfile() == null) {
            userProfileDao().upsertProfile(
                UserProfileEntity(
                    uid = "local_me",
                    displayName = "Tariqul Islam",
                    username = "tariqul_cx",
                    connectxId = "CX-4821-BD",
                    bio = "Building resilient online & offline networks on ConnectX.",
                    avatarColor = "#00C896",
                    statusText = "Available • Online & Nearby Ready",
                    isOnlineVisible = true,
                    notificationsEnabled = true
                )
            )
        }

        val friends = listOf(
            FriendEntity("usr_ayan", "Ayan Rahman", "ayan_rahman", "CX-1904-DH", "Android & Kotlin Engineer • Dhaka", "AR", "#00B8FF", true, "Active now", "friend"),
            FriendEntity("usr_nadia", "Nadia Karim", "nadia_k", "CX-7350-CT", "UI Designer • Dark Neon Aesthetic", "NK", "#00FF9D", true, "Active now", "friend"),
            FriendEntity("usr_tanvir", "Tanvir Hasan", "tanvir_h", "CX-6112-SY", "Field Photographer • Offline Mesh Ready", "TH", "#6366F1", false, "12m ago", "friend"),
            FriendEntity("usr_sadia", "Sadia Islam", "sadia_i", "CX-9034-RJ", "Computer Science • Bengali & English", "SI", "#EC4899", true, "Active now", "friend"),
            FriendEntity("usr_mehedi", "Mehedi Hasan", "mehedi_hx", "CX-3381-KH", "Cybersecurity & P2P Mesh Architect", "MH", "#10B981", true, "Active now", "friend"),
            FriendEntity("usr_farhana", "Farhana Akter", "farhana_a", "CX-8420-BR", "Product Lead • ConnectX Community", "FA", "#F59E0B", false, "38m ago", "friend"),
            FriendEntity("usr_imran", "Imran Chowdhury", "imran_ch", "CX-2745-MY", "Embedded IoT & Bluetooth Low Energy", "IC", "#38BDF8", true, "Active now", "friend"),
            FriendEntity("usr_zoya", "Zoya Tabassum", "zoya_t", "CX-5198-DH", "Mobile QA & Connectivity Tester", "ZT", "#A855F7", false, "1h ago", "friend"),
            FriendEntity("usr_rafi", "Rafi Ahmed", "rafi_dev", "CX-5509-KH", "Sent you a ConnectX friend request", "RA", "#FB7185", true, "Active now", "pending_incoming")
        )
        friendDao().upsertAll(friends)

        val conversations = listOf(
            ConversationEntity("chat_ayan", "Ayan Rahman", "ayan_rahman", "AR", "#00B8FF", false, false, true, "Active now", "Nearby P2P_CLUSTER bridge is ready for testing!", now - 90_000L, 2, 2),
            ConversationEntity("chat_nadia", "Nadia Karim", "nadia_k", "NK", "#00FF9D", false, false, true, "Active now", "কেমন আছো? ConnectX ডার্ক থিমটা দারুণ লাগছে!", now - 320_000L, 1, 2),
            ConversationEntity("grp_dev_mesh", "ConnectX Core Group", "group_mesh", "CX", "#8B5CF6", true, false, true, "5 members online", "Sadia: File sharing & voice memo UI check complete.", now - 780_000L, 3, 5),
            ConversationEntity("chat_mehedi", "Mehedi Hasan", "mehedi_hx", "MH", "#10B981", false, false, true, "Active now", "Verified identity handshake succeeded on Bluetooth.", now - 1_400_000L, 0, 2),
            ConversationEntity("chat_sadia", "Sadia Islam", "sadia_i", "SI", "#EC4899", false, false, true, "Active now", "বাংলা ও ইংরেজি দুটোতেই সুন্দরভাবে কাজ করছে।", now - 2_300_000L, 1, 2),
            ConversationEntity("chat_tanvir", "Tanvir Hasan", "tanvir_h", "TH", "#6366F1", false, false, false, "Last seen 12m ago", "Send the doc when you have signal or nearby link.", now - 3_600_000L, 0, 2),
            ConversationEntity("chat_farhana", "Farhana Akter", "farhana_a", "FA", "#F59E0B", false, false, false, "Last seen 38m ago", "Let's review the release APK checklist tonight.", now - 5_400_000L, 0, 2),
            ConversationEntity("chat_imran", "Imran Chowdhury", "imran_ch", "IC", "#38BDF8", false, false, true, "Active now", "Testing Wi-Fi Direct range between two Android 14 devices.", now - 7_200_000L, 0, 2),
            ConversationEntity("chat_zoya", "Zoya Tabassum", "zoya_t", "ZT", "#A855F7", false, false, false, "Last seen 1h ago", "All 8 conversation threads synced to Room cache!", now - 10_800_000L, 0, 2),
            ConversationEntity("grp_dhaka_nearby", "Dhaka Nearby Mesh", "dhaka_mesh", "DM", "#06B6D4", true, true, true, "Offline P2P_CLUSTER Group", "Imran: Ready for offline multi-device relay.", now - 14_400_000L, 0, 4)
        )
        conversationDao().upsertAll(conversations)

        val messages = listOf(
            MessageEntity("msg_1", "chat_ayan", "usr_ayan", "Ayan Rahman", "Hey Tariqul! Welcome to ConnectX Messenger.", "text", "", "", "", "read", now - 240_000L),
            MessageEntity("msg_2", "chat_ayan", "local_me", "Tariqul Islam", "Thanks Ayan! Testing the hybrid online & offline Room cache now.", "text", "", "", "", "read", now - 180_000L),
            MessageEntity("msg_3", "chat_ayan", "usr_ayan", "Ayan Rahman", "Nearby P2P_CLUSTER bridge is ready for testing!", "text", "", "", "", "delivered", now - 90_000L),
            MessageEntity("msg_4", "chat_nadia", "usr_nadia", "Nadia Karim", "হ্যালো তারিকুল! নতুন UI কেমন চলছে?", "text", "", "", "", "read", now - 480_000L),
            MessageEntity("msg_5", "chat_nadia", "usr_nadia", "Nadia Karim", "কেমন আছো? ConnectX ডার্ক থিমটা দারুণ লাগছে!", "text", "", "", "", "delivered", now - 320_000L),
            MessageEntity("msg_6", "grp_dev_mesh", "usr_sadia", "Sadia Islam", "File sharing & voice memo UI check complete.", "text", "", "", "", "read", now - 780_000L),
            MessageEntity("msg_7", "chat_mehedi", "usr_mehedi", "Mehedi Hasan", "Verified identity handshake succeeded on Bluetooth.", "text", "", "", "", "read", now - 1_400_000L),
            MessageEntity("msg_8", "chat_sadia", "usr_sadia", "Sadia Islam", "বাংলা ও ইংরেজি দুটোতেই সুন্দরভাবে কাজ করছে।", "text", "", "", "", "delivered", now - 2_300_000L),
            MessageEntity("msg_9", "chat_tanvir", "usr_tanvir", "Tanvir Hasan", "Send the doc when you have signal or nearby link.", "text", "", "", "", "read", now - 3_600_000L),
            MessageEntity("msg_10", "chat_farhana", "usr_farhana", "Farhana Akter", "Let's review the release APK checklist tonight.", "text", "", "", "", "read", now - 5_400_000L),
            MessageEntity("msg_11", "chat_imran", "usr_imran", "Imran Chowdhury", "Testing Wi-Fi Direct range between two Android 14 devices.", "text", "", "", "", "read", now - 7_200_000L),
            MessageEntity("msg_12", "chat_zoya", "usr_zoya", "Zoya Tabassum", "All 8 conversation threads synced to Room cache!", "text", "", "", "", "read", now - 10_800_000L),
            MessageEntity("msg_13", "grp_dhaka_nearby", "usr_imran", "Imran Chowdhury", "Ready for offline multi-device relay.", "text", "", "", "", "read", now - 14_400_000L)
        )
        messageDao().insertAll(messages)
    }

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "connectx_messenger.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
