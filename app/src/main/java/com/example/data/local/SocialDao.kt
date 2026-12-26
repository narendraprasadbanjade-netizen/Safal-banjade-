package com.example.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SocialDao {
    // Users
    @Query("SELECT * FROM users WHERE isCurrentUser = 1 LIMIT 1")
    fun getCurrentUser(): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE isCurrentUser = 1 LIMIT 1")
    suspend fun getCurrentUserDirect(): UserEntity?

    @Query("SELECT * FROM users WHERE id != :currentUserId ORDER BY followersCount DESC")
    fun getOtherUsers(currentUserId: String): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(users: List<UserEntity>)

    @Update
    suspend fun updateUser(user: UserEntity)

    // Posts
    @Query("SELECT * FROM posts ORDER BY createdAt DESC")
    fun getAllPosts(): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts WHERE isSaved = 1 ORDER BY createdAt DESC")
    fun getSavedPosts(): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts WHERE authorId = :userId ORDER BY createdAt DESC")
    fun getPostsByAuthor(userId: String): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts WHERE id = :postId LIMIT 1")
    suspend fun getPostById(postId: String): PostEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: PostEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPosts(posts: List<PostEntity>)

    @Update
    suspend fun updatePost(post: PostEntity)

    @Delete
    suspend fun deletePost(post: PostEntity)

    // Comments
    @Query("SELECT * FROM comments WHERE postId = :postId ORDER BY createdAt ASC")
    fun getCommentsForPost(postId: String): Flow<List<CommentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: CommentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComments(comments: List<CommentEntity>)

    // Stories
    @Query("SELECT * FROM stories ORDER BY createdAt DESC")
    fun getAllStories(): Flow<List<StoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStory(story: StoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStories(stories: List<StoryEntity>)

    // Reels
    @Query("SELECT * FROM reels ORDER BY likesCount DESC")
    fun getAllReels(): Flow<List<ReelEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReels(reels: List<ReelEntity>)

    @Update
    suspend fun updateReel(reel: ReelEntity)

    // Conversations & Messages
    @Query("SELECT * FROM conversations ORDER BY lastMessageTimestamp DESC")
    fun getConversations(): Flow<List<ConversationEntity>>

    @Query("SELECT * FROM messages WHERE conversationId = :convId ORDER BY timestamp ASC")
    fun getMessagesForConversation(convId: String): Flow<List<MessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConversations(conversations: List<ConversationEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<MessageEntity>)

    @Update
    suspend fun updateConversation(conversation: ConversationEntity)

    // Groups
    @Query("SELECT * FROM groups ORDER BY membersCount DESC")
    fun getGroups(): Flow<List<GroupEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroups(groups: List<GroupEntity>)

    @Update
    suspend fun updateGroup(group: GroupEntity)

    // Pages
    @Query("SELECT * FROM pages ORDER BY followersCount DESC")
    fun getPages(): Flow<List<PageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPages(pages: List<PageEntity>)

    @Update
    suspend fun updatePage(page: PageEntity)

    // Marketplace
    @Query("SELECT * FROM marketplace ORDER BY createdAt DESC")
    fun getMarketplaceListings(): Flow<List<MarketplaceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMarketplaceListing(listing: MarketplaceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMarketplaceListings(listings: List<MarketplaceEntity>)

    @Update
    suspend fun updateMarketplaceListing(listing: MarketplaceEntity)

    // Events
    @Query("SELECT * FROM events ORDER BY date ASC")
    fun getEvents(): Flow<List<EventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(events: List<EventEntity>)

    @Update
    suspend fun updateEvent(event: EventEntity)

    // Notifications
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun getNotifications(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(notifications: List<NotificationEntity>)

    @Update
    suspend fun updateNotification(notification: NotificationEntity)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllNotificationsAsRead()

    // Free Fire Gaming & Stats
    @Query("SELECT * FROM free_fire_stats WHERE id = 'player_stats' LIMIT 1")
    fun getFreeFireStats(): Flow<FreeFireStatsEntity?>

    @Query("SELECT * FROM free_fire_stats WHERE id = 'player_stats' LIMIT 1")
    suspend fun getFreeFireStatsDirect(): FreeFireStatsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFreeFireStats(stats: FreeFireStatsEntity)

    @Update
    suspend fun updateFreeFireStats(stats: FreeFireStatsEntity)

    @Query("SELECT * FROM free_fire_squads")
    fun getFreeFireSquads(): Flow<List<FreeFireSquadEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFreeFireSquads(squads: List<FreeFireSquadEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFreeFireSquad(squad: FreeFireSquadEntity)

    @Update
    suspend fun updateFreeFireSquad(squad: FreeFireSquadEntity)

    // Stories viewed state
    @Query("UPDATE stories SET isViewed = 1 WHERE id = :storyId")
    suspend fun markStoryAsViewed(storyId: String)

    // Posts share & delete
    @Query("UPDATE posts SET sharesCount = sharesCount + 1 WHERE id = :postId")
    suspend fun incrementPostShares(postId: String)

    @Query("DELETE FROM posts WHERE id = :postId")
    suspend fun deletePostById(postId: String)

    // Free Fire Match History
    @Query("SELECT * FROM free_fire_matches ORDER BY playedAt DESC LIMIT 30")
    fun getFreeFireMatches(): Flow<List<FreeFireMatchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFreeFireMatch(match: FreeFireMatchEntity)

    // Free Fire Weapon Armory
    @Query("SELECT * FROM free_fire_weapons ORDER BY baseDamage ASC")
    fun getFreeFireWeapons(): Flow<List<FreeFireWeaponEntity>>

    @Query("SELECT * FROM free_fire_weapons LIMIT 1")
    suspend fun getAnyFreeFireWeapon(): FreeFireWeaponEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFreeFireWeapons(weapons: List<FreeFireWeaponEntity>)

    @Update
    suspend fun updateFreeFireWeapon(weapon: FreeFireWeaponEntity)

    // Claimed Rewards (redeem codes & daily login)
    @Query("SELECT * FROM claimed_rewards")
    fun getClaimedRewards(): Flow<List<ClaimedRewardEntity>>

    @Query("SELECT * FROM claimed_rewards WHERE rewardKey = :key LIMIT 1")
    suspend fun getClaimedReward(key: String): ClaimedRewardEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClaimedReward(reward: ClaimedRewardEntity)

    // Live Mood & Status Notes
    @Query("SELECT * FROM status_notes ORDER BY updatedAt DESC")
    fun getStatusNotes(): Flow<List<StatusNoteEntity>>

    @Query("SELECT * FROM status_notes LIMIT 1")
    suspend fun getAnyStatusNote(): StatusNoteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStatusNote(note: StatusNoteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStatusNotes(notes: List<StatusNoteEntity>)
}

