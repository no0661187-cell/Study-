package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val uid: String,
    val displayName: String,
    val username: String,
    val connectxId: String,
    val bio: String,
    val avatarColor: String,
    val statusText: String,
    val isOnlineVisible: Boolean = true,
    val notificationsEnabled: Boolean = true
)

@Entity(tableName = "conversations")
data class ConversationEntity(
    @PrimaryKey val chatId: String,
    val title: String,
    val username: String,
    val avatarInitials: String,
    val avatarColor: String,
    val isGroup: Boolean = false,
    val isNearbyChannel: Boolean = false,
    val isOnline: Boolean = false,
    val lastSeenText: String = "",
    val lastMessage: String = "",
    val lastMessageTime: Long = System.currentTimeMillis(),
    val unreadCount: Int = 0,
    val memberCount: Int = 2
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey val messageId: String,
    val chatId: String,
    val senderId: String,
    val senderName: String,
    val text: String,
    val msgType: String = "text", // text, image, document, nearby
    val attachmentName: String = "",
    val attachmentUri: String = "",
    val replyToText: String = "",
    val status: String = "sent", // queued, sent, delivered, read
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "friends")
data class FriendEntity(
    @PrimaryKey val friendId: String,
    val displayName: String,
    val username: String,
    val connectxId: String,
    val bio: String,
    val avatarInitials: String,
    val avatarColor: String,
    val isOnline: Boolean = false,
    val lastSeenText: String = "Recently",
    val relationship: String = "friend" // friend, pending_incoming, pending_outgoing, blocked
)

@Entity(tableName = "nearby_history")
data class NearbyHistoryEntity(
    @PrimaryKey val endpointId: String,
    val endpointName: String,
    val status: String,
    val lastConnectedAt: Long = System.currentTimeMillis()
)
