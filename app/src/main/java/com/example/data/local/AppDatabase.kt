package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        PostEntity::class,
        CommentEntity::class,
        StoryEntity::class,
        ReelEntity::class,
        ConversationEntity::class,
        MessageEntity::class,
        GroupEntity::class,
        PageEntity::class,
        MarketplaceEntity::class,
        EventEntity::class,
        NotificationEntity::class,
        FreeFireStatsEntity::class,
        FreeFireSquadEntity::class,
        FreeFireMatchEntity::class,
        FreeFireWeaponEntity::class,
        ClaimedRewardEntity::class,
        StatusNoteEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun socialDao(): SocialDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "facebook_social.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
