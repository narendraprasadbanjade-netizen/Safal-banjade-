package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val username: String,
    val displayName: String,
    val bio: String,
    val avatarUrl: String,
    val coverUrl: String,
    val location: String,
    val website: String,
    val joinedDate: String,
    val followersCount: Int,
    val followingCount: Int,
    val friendsCount: Int,
    val isVerified: Boolean = false,
    val isCurrentUser: Boolean = false
)

@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey val id: String,
    val authorId: String,
    val authorName: String,
    val authorUsername: String,
    val authorAvatar: String,
    val content: String,
    val mediaUrl: String? = null,
    val mediaType: String = "NONE", // NONE, IMAGE, POLL, VIDEO
    val createdAt: Long = System.currentTimeMillis(),
    val likesCount: Int = 0,
    val loveCount: Int = 0,
    val commentsCount: Int = 0,
    val sharesCount: Int = 0,
    val userReaction: String? = null, // LIKE, LOVE, HAHA, WOW, SAD, ANGRY
    val isSaved: Boolean = false,
    val tags: String = "", // comma-separated
    val location: String? = null,
    val pollOptionsJson: String? = null,
    val pollVotesJson: String? = null,
    val category: String = "general" // general, trending, friends, following
)

@Entity(tableName = "comments")
data class CommentEntity(
    @PrimaryKey val id: String,
    val postId: String,
    val authorId: String,
    val authorName: String,
    val authorAvatar: String,
    val content: String,
    val createdAt: Long = System.currentTimeMillis(),
    val likesCount: Int = 0,
    val isLiked: Boolean = false
)

@Entity(tableName = "stories")
data class StoryEntity(
    @PrimaryKey val id: String,
    val authorId: String,
    val authorName: String,
    val authorAvatar: String,
    val mediaUrl: String,
    val caption: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val isViewed: Boolean = false
)

@Entity(tableName = "reels")
data class ReelEntity(
    @PrimaryKey val id: String,
    val authorId: String,
    val authorName: String,
    val authorUsername: String,
    val authorAvatar: String,
    val videoUrl: String,
    val description: String,
    val musicTitle: String,
    val likesCount: Int = 0,
    val commentsCount: Int = 0,
    val sharesCount: Int = 0,
    val isLiked: Boolean = false,
    val isSaved: Boolean = false
)

@Entity(tableName = "conversations")
data class ConversationEntity(
    @PrimaryKey val id: String,
    val participantId: String,
    val participantName: String,
    val participantAvatar: String,
    val participantUsername: String,
    val lastMessage: String,
    val lastMessageTimestamp: Long = System.currentTimeMillis(),
    val unreadCount: Int = 0,
    val isOnline: Boolean = true
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey val id: String,
    val conversationId: String,
    val senderId: String,
    val senderName: String,
    val senderAvatar: String,
    val text: String,
    val mediaUrl: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = true,
    val messageType: String = "TEXT" // TEXT, IMAGE, VOICE, CALL
)

@Entity(tableName = "groups")
data class GroupEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val coverUrl: String,
    val category: String,
    val membersCount: Int,
    val isPrivate: Boolean = false,
    val isJoined: Boolean = false,
    val rules: String = "Be respectful. No spam. Keep discussions on topic."
)

@Entity(tableName = "pages")
data class PageEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val coverUrl: String,
    val avatarUrl: String,
    val description: String,
    val followersCount: Int,
    val isFollowing: Boolean = false,
    val website: String = "",
    val contactEmail: String = ""
)

@Entity(tableName = "marketplace")
data class MarketplaceEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val price: Double,
    val currency: String = "USD",
    val category: String, // Electronics, Vehicles, Apparel, Furniture, Gaming
    val condition: String = "Used - Like New",
    val location: String,
    val imageUrl: String,
    val sellerId: String,
    val sellerName: String,
    val sellerAvatar: String,
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val date: String,
    val time: String,
    val location: String,
    val coverUrl: String,
    val organizerName: String,
    val attendeesCount: Int,
    val isGoing: Boolean = false,
    val isInterested: Boolean = false
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val type: String, // REACTION, COMMENT, FOLLOW, MESSAGE, GROUP, EVENT
    val title: String,
    val message: String,
    val avatarUrl: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val targetId: String? = null
)

@Entity(tableName = "free_fire_stats")
data class FreeFireStatsEntity(
    @PrimaryKey val id: String = "player_stats",
    val inGameName: String = "Viper_FF",
    val rank: String = "Heroic", // Bronze, Silver, Gold, Platinum, Diamond, Heroic, Grandmaster
    val rankPoints: Int = 3450,
    val booyahCount: Int = 42,
    val totalMatches: Int = 118,
    val totalKills: Int = 380,
    val headshotRate: Int = 48,
    val diamonds: Int = 1250,
    val goldCoins: Int = 18400,
    val guildName: String = "Nexus Elite",
    val level: Int = 58
)

@Entity(tableName = "free_fire_squads")
data class FreeFireSquadEntity(
    @PrimaryKey val id: String,
    val leaderName: String,
    val leaderAvatar: String,
    val title: String,
    val mode: String, // "BR Ranked (Bermuda)", "Clash Squad (CS)", "Lone Wolf"
    val rankRequired: String,
    val currentMembers: Int = 3,
    val maxMembers: Int = 4,
    val micRequired: Boolean = true,
    val region: String = "Asia / Global",
    val isJoined: Boolean = false
)

@Entity(tableName = "free_fire_matches")
data class FreeFireMatchEntity(
    @PrimaryKey val id: String,
    val zone: String,
    val weaponName: String,
    val characterName: String,
    val kills: Int,
    val headshots: Int,
    val isBooyah: Boolean,
    val rankPointsDelta: Int,
    val playedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "free_fire_weapons")
data class FreeFireWeaponEntity(
    @PrimaryKey val name: String,
    val type: String,
    val baseDamage: Int,
    val fireRate: String,
    val icon: String,
    val level: Int = 1,
    val maxLevel: Int = 5
) {
    val effectiveDamage: Int get() = baseDamage + (level - 1) * 12
    val upgradeCost: Int get() = 350 * level
}

@Entity(tableName = "claimed_rewards")
data class ClaimedRewardEntity(
    @PrimaryKey val rewardKey: String,
    val rewardLabel: String,
    val claimedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "status_notes")
data class StatusNoteEntity(
    @PrimaryKey val userId: String,
    val userName: String,
    val userAvatar: String,
    val moodEmoji: String,
    val noteText: String,
    val updatedAt: Long = System.currentTimeMillis()
)

