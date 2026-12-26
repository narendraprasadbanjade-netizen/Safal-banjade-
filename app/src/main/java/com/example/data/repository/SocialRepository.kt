package com.example.data.repository

import com.example.data.local.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.util.UUID

class SocialRepository(private val dao: SocialDao) {

    val currentUser: Flow<UserEntity?> = dao.getCurrentUser()
    val allPosts: Flow<List<PostEntity>> = dao.getAllPosts()
    val savedPosts: Flow<List<PostEntity>> = dao.getSavedPosts()
    val allStories: Flow<List<StoryEntity>> = dao.getAllStories()
    val allReels: Flow<List<ReelEntity>> = dao.getAllReels()
    val conversations: Flow<List<ConversationEntity>> = dao.getConversations()
    val groups: Flow<List<GroupEntity>> = dao.getGroups()
    val pages: Flow<List<PageEntity>> = dao.getPages()
    val marketplaceListings: Flow<List<MarketplaceEntity>> = dao.getMarketplaceListings()
    val events: Flow<List<EventEntity>> = dao.getEvents()
    val notifications: Flow<List<NotificationEntity>> = dao.getNotifications()
    val freeFireStats: Flow<FreeFireStatsEntity?> = dao.getFreeFireStats()
    val freeFireSquads: Flow<List<FreeFireSquadEntity>> = dao.getFreeFireSquads()
    val freeFireMatches: Flow<List<FreeFireMatchEntity>> = dao.getFreeFireMatches()
    val freeFireWeapons: Flow<List<FreeFireWeaponEntity>> = dao.getFreeFireWeapons()
    val claimedRewards: Flow<List<ClaimedRewardEntity>> = dao.getClaimedRewards()
    val statusNotes: Flow<List<StatusNoteEntity>> = dao.getStatusNotes()

    fun getOtherUsers(currentUserId: String): Flow<List<UserEntity>> = dao.getOtherUsers(currentUserId)
    fun getCommentsForPost(postId: String): Flow<List<CommentEntity>> = dao.getCommentsForPost(postId)
    fun getMessagesForConversation(convId: String): Flow<List<MessageEntity>> = dao.getMessagesForConversation(convId)
    fun getPostsByAuthor(authorId: String): Flow<List<PostEntity>> = dao.getPostsByAuthor(authorId)

    suspend fun checkAndSeedData() {
        val current = dao.getCurrentUserDirect()
        if (current == null) {
            seedInitialData()
        }
        ensureNewFeatureSeeds()
    }

    private suspend fun ensureNewFeatureSeeds() {
        if (dao.getAnyFreeFireWeapon() == null) {
            dao.insertFreeFireWeapons(
                listOf(
                    FreeFireWeaponEntity(name = "MP40", type = "SMG", baseDamage = 38, fireRate = "Ultra Fast", icon = "🔫", level = 1),
                    FreeFireWeaponEntity(name = "AK47", type = "AR", baseDamage = 62, fireRate = "High Damage", icon = "💥", level = 1),
                    FreeFireWeaponEntity(name = "Katana", type = "Melee", baseDamage = 85, fireRate = "Close Combat", icon = "⚔️", level = 1),
                    FreeFireWeaponEntity(name = "AWM", type = "Sniper", baseDamage = 150, fireRate = "One-Shot Crit", icon = "🎯", level = 1)
                )
            )
        }
        if (dao.getAnyStatusNote() == null) {
            dao.insertStatusNotes(
                listOf(
                    StatusNoteEntity(
                        userId = "user_me",
                        userName = "Alex Rivera",
                        userAvatar = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=400&q=80",
                        moodEmoji = "🚀",
                        noteText = "Shipping cool updates",
                        updatedAt = System.currentTimeMillis() - 15 * 60_000L
                    ),
                    StatusNoteEntity(
                        userId = "user_sophia",
                        userName = "Sophia Chen",
                        userAvatar = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=400&q=80",
                        moodEmoji = "☕",
                        noteText = "Golden hour shoot",
                        updatedAt = System.currentTimeMillis() - 40 * 60_000L
                    ),
                    StatusNoteEntity(
                        userId = "user_marcus",
                        userName = "Marcus Vance",
                        userAvatar = "https://images.unsplash.com/photo-1570295999919-56ceb5ecca61?auto=format&fit=crop&w=400&q=80",
                        moodEmoji = "🎧",
                        noteText = "Deep focus mode",
                        updatedAt = System.currentTimeMillis() - 75 * 60_000L
                    ),
                    StatusNoteEntity(
                        userId = "user_elena",
                        userName = "Elena Rostova",
                        userAvatar = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=400&q=80",
                        moodEmoji = "🔥",
                        noteText = "Ranked squad tonight?",
                        updatedAt = System.currentTimeMillis() - 120 * 60_000L
                    )
                )
            )
        }
    }

    private suspend fun seedInitialData() {
        val users = listOf(
            UserEntity(
                id = "user_me",
                username = "alex_rivera",
                displayName = "Alex Rivera",
                bio = "Creative technologist & digital artist 🚀 Building the next wave of open social experiences. Coffee enthusiast ☕",
                avatarUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=400&q=80",
                coverUrl = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?auto=format&fit=crop&w=1000&q=80",
                location = "San Francisco, CA",
                website = "https://alexrivera.dev",
                joinedDate = "March 2024",
                followersCount = 1420,
                followingCount = 482,
                friendsCount = 319,
                isVerified = true,
                isCurrentUser = true
            ),
            UserEntity(
                id = "user_sophia",
                username = "sophia_chen",
                displayName = "Sophia Chen",
                bio = "Architectural photographer & urban explorer 📷 Documenting skylines & sustainable design.",
                avatarUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=400&q=80",
                coverUrl = "https://images.unsplash.com/photo-1513694203232-719a280e022f?auto=format&fit=crop&w=1000&q=80",
                location = "Seattle, WA",
                website = "https://sophiachen.photo",
                joinedDate = "January 2023",
                followersCount = 9820,
                followingCount = 612,
                friendsCount = 540,
                isVerified = true,
                isCurrentUser = false
            ),
            UserEntity(
                id = "user_marcus",
                username = "marcus_vance",
                displayName = "Marcus Vance",
                bio = "Founder @ NeoLabs | AI researcher & open-source advocate | Let's shape human-centric tech.",
                avatarUrl = "https://images.unsplash.com/photo-1570295999919-56ceb5ecca61?auto=format&fit=crop&w=400&q=80",
                coverUrl = "https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?auto=format&fit=crop&w=1000&q=80",
                location = "Austin, TX",
                website = "https://neolabs.ai",
                joinedDate = "June 2023",
                followersCount = 24100,
                followingCount = 310,
                friendsCount = 890,
                isVerified = true,
                isCurrentUser = false
            ),
            UserEntity(
                id = "user_elena",
                username = "elena_rostova",
                displayName = "Elena Rostova",
                bio = "Indie Game Developer & Pixel Artist 🎮 Crafting cyber worlds & cozy retro experiences.",
                avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=400&q=80",
                coverUrl = "https://images.unsplash.com/photo-1550745165-9bc0b252726f?auto=format&fit=crop&w=1000&q=80",
                location = "Toronto, Canada",
                website = "https://elenadreamgames.io",
                joinedDate = "November 2023",
                followersCount = 5320,
                followingCount = 410,
                friendsCount = 412,
                isVerified = false,
                isCurrentUser = false
            ),
            UserEntity(
                id = "user_liam",
                username = "liam_patel",
                displayName = "Liam Patel",
                bio = "Culinary artist & food science experimenter 🍳 Michelin trained, street food obsessed.",
                avatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=400&q=80",
                coverUrl = "https://images.unsplash.com/photo-1504674900247-0877df9cc836?auto=format&fit=crop&w=1000&q=80",
                location = "London, UK",
                website = "https://liamcooks.co.uk",
                joinedDate = "February 2024",
                followersCount = 18400,
                followingCount = 740,
                friendsCount = 620,
                isVerified = true,
                isCurrentUser = false
            )
        )
        dao.insertUsers(users)

        val stories = listOf(
            StoryEntity(
                id = "story_me",
                authorId = "user_me",
                authorName = "Alex Rivera",
                authorAvatar = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=400&q=80",
                mediaUrl = "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=800&q=80",
                caption = "Morning sunrise brainstorming session! 🌅",
                isViewed = false
            ),
            StoryEntity(
                id = "story_sophia",
                authorId = "user_sophia",
                authorName = "Sophia Chen",
                authorAvatar = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=400&q=80",
                mediaUrl = "https://images.unsplash.com/photo-1486406146926-c627a92ad1ab?auto=format&fit=crop&w=800&q=80",
                caption = "Geometry of glass and sky in downtown Seattle.",
                isViewed = false
            ),
            StoryEntity(
                id = "story_marcus",
                authorId = "user_marcus",
                authorName = "Marcus Vance",
                authorAvatar = "https://images.unsplash.com/photo-1570295999919-56ceb5ecca61?auto=format&fit=crop&w=400&q=80",
                mediaUrl = "https://images.unsplash.com/photo-1518770660439-4636190af475?auto=format&fit=crop&w=800&q=80",
                caption = "Deep neural compute cluster setup complete! ⚡",
                isViewed = false
            ),
            StoryEntity(
                id = "story_elena",
                authorId = "user_elena",
                authorName = "Elena Rostova",
                authorAvatar = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=400&q=80",
                mediaUrl = "https://images.unsplash.com/photo-1511512578047-dfb367046420?auto=format&fit=crop&w=800&q=80",
                caption = "Testing lighting shaders for level 3 tonight ✨",
                isViewed = false
            ),
            StoryEntity(
                id = "story_liam",
                authorId = "user_liam",
                authorName = "Liam Patel",
                authorAvatar = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=400&q=80",
                mediaUrl = "https://images.unsplash.com/photo-1555396273-367ea4eb4db5?auto=format&fit=crop&w=800&q=80",
                caption = "Artisan sourdough straight from the wood oven 🔥",
                isViewed = false
            )
        )
        dao.insertStories(stories)

        val posts = listOf(
            PostEntity(
                id = "post_1",
                authorId = "user_sophia",
                authorName = "Sophia Chen",
                authorUsername = "sophia_chen",
                authorAvatar = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=400&q=80",
                content = "Golden hour reflecting across modern geometric architecture in downtown. Always looking for that harmonious interplay between glass, light, and organic perspective. What do you think of this composition? ✨",
                mediaUrl = "https://images.unsplash.com/photo-1513694203232-719a280e022f?auto=format&fit=crop&w=1000&q=80",
                mediaType = "IMAGE",
                createdAt = System.currentTimeMillis() - (1000 * 60 * 35),
                likesCount = 342,
                loveCount = 120,
                commentsCount = 28,
                sharesCount = 14,
                userReaction = "LOVE",
                isSaved = true,
                tags = "architecture,photography,goldenhour,design",
                location = "Seattle, Washington",
                category = "trending"
            ),
            PostEntity(
                id = "post_2",
                authorId = "user_marcus",
                authorName = "Marcus Vance",
                authorUsername = "marcus_vance",
                authorAvatar = "https://images.unsplash.com/photo-1570295999919-56ceb5ecca61?auto=format&fit=crop&w=400&q=80",
                content = "Quick community question for all developers and creators: Which developer paradigm will drive the biggest leap forward in 2026? Vote below and share your reasoning in comments!",
                mediaType = "POLL",
                createdAt = System.currentTimeMillis() - (1000 * 60 * 120),
                likesCount = 512,
                loveCount = 45,
                commentsCount = 84,
                sharesCount = 37,
                userReaction = "LIKE",
                isSaved = false,
                tags = "tech,ai,future,coding",
                pollOptionsJson = "Local Device AI & Edge Models|Autonomous Agent Workflows|Quantum Computing Prototypes|Spatial & Augmented Reality",
                pollVotesJson = "324|412|88|154",
                category = "trending"
            ),
            PostEntity(
                id = "post_3",
                authorId = "user_elena",
                authorName = "Elena Rostova",
                authorUsername = "elena_rostova",
                authorAvatar = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=400&q=80",
                content = "After 18 months of solo development, our cyberpunk action RPG demo is finally running smoothly on mobile hardware at 60fps! Huge milestone for our indie studio. Check out the environment rendering!",
                mediaUrl = "https://images.unsplash.com/photo-1550745165-9bc0b252726f?auto=format&fit=crop&w=1000&q=80",
                mediaType = "IMAGE",
                createdAt = System.currentTimeMillis() - (1000 * 60 * 240),
                likesCount = 890,
                loveCount = 310,
                commentsCount = 67,
                sharesCount = 52,
                userReaction = null,
                isSaved = false,
                tags = "gamedev,indiegame,cyberpunk,pixelart",
                location = "CyberCraft Studio",
                category = "following"
            ),
            PostEntity(
                id = "post_4",
                authorId = "user_liam",
                authorName = "Liam Patel",
                authorUsername = "liam_patel",
                authorAvatar = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=400&q=80",
                content = "Smoked duck breast with wild blackberry reduction and crispy rosemary polenta. Experimenting with seasonal autumn flavors for our upcoming pop-up supper club in London! 🍷🍽️",
                mediaUrl = "https://images.unsplash.com/photo-1504674900247-0877df9cc836?auto=format&fit=crop&w=1000&q=80",
                mediaType = "IMAGE",
                createdAt = System.currentTimeMillis() - (1000 * 60 * 500),
                likesCount = 429,
                loveCount = 88,
                commentsCount = 19,
                sharesCount = 11,
                userReaction = null,
                isSaved = true,
                tags = "foodie,culinary,gourmet,london",
                location = "Soho, London",
                category = "friends"
            ),
            PostEntity(
                id = "post_5",
                authorId = "user_me",
                authorName = "Alex Rivera",
                authorUsername = "alex_rivera",
                authorAvatar = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=400&q=80",
                content = "Designing modern social software should empower genuine relationships, creative discovery, and privacy by default. Excited to share what we've built here! Welcome to the new Dolphin 🐬 Book experience 🌟",
                mediaType = "TEXT",
                createdAt = System.currentTimeMillis() - (1000 * 60 * 900),
                likesCount = 210,
                loveCount = 95,
                commentsCount = 34,
                sharesCount = 22,
                userReaction = "LIKE",
                isSaved = false,
                tags = "social,openweb,design,community",
                category = "general"
            )
        )
        dao.insertPosts(posts)

        val comments = listOf(
            CommentEntity(
                id = "comment_1",
                postId = "post_1",
                authorId = "user_marcus",
                authorName = "Marcus Vance",
                authorAvatar = "https://images.unsplash.com/photo-1570295999919-56ceb5ecca61?auto=format&fit=crop&w=400&q=80",
                content = "The refraction on that corner facade is sensational Sophia! What focal length did you use?",
                createdAt = System.currentTimeMillis() - (1000 * 60 * 20),
                likesCount = 14,
                isLiked = true
            ),
            CommentEntity(
                id = "comment_2",
                postId = "post_1",
                authorId = "user_me",
                authorName = "Alex Rivera",
                authorAvatar = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=400&q=80",
                content = "Stunning contrast! The warm dusk tone really elevates the modern industrial lines.",
                createdAt = System.currentTimeMillis() - (1000 * 60 * 15),
                likesCount = 8,
                isLiked = false
            ),
            CommentEntity(
                id = "comment_3",
                postId = "post_2",
                authorId = "user_elena",
                authorName = "Elena Rostova",
                authorAvatar = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=400&q=80",
                content = "Voted for Autonomous Agent Workflows! In gaming, NPCs with procedural cognitive agents make the world feel alive.",
                createdAt = System.currentTimeMillis() - (1000 * 60 * 80),
                likesCount = 22,
                isLiked = true
            )
        )
        dao.insertComments(comments)

        val reels = listOf(
            ReelEntity(
                id = "reel_1",
                authorId = "user_sophia",
                authorName = "Sophia Chen",
                authorUsername = "sophia_chen",
                authorAvatar = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=400&q=80",
                videoUrl = "https://images.unsplash.com/photo-1513694203232-719a280e022f?auto=format&fit=crop&w=1000&q=80",
                description = "Sunset hyperlapse over the skyline bridge 🌆 4K optical capture #photography #sunset #urban",
                musicTitle = "Lofi Beats - Chill Sunset Vibes",
                likesCount = 14200,
                commentsCount = 680,
                sharesCount = 1920,
                isLiked = false,
                isSaved = false
            ),
            ReelEntity(
                id = "reel_2",
                authorId = "user_liam",
                authorName = "Liam Patel",
                authorUsername = "liam_patel",
                authorAvatar = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=400&q=80",
                videoUrl = "https://images.unsplash.com/photo-1555396273-367ea4eb4db5?auto=format&fit=crop&w=1000&q=80",
                description = "30-second secret to crispier Neapolitan pizza crust in home ovens! 🍕🔥 #cooking #recipe #cheflife",
                musicTitle = "Liam Patel - Kitchen Rhythms",
                likesCount = 28900,
                commentsCount = 1420,
                sharesCount = 4500,
                isLiked = true,
                isSaved = true
            ),
            ReelEntity(
                id = "reel_3",
                authorId = "user_elena",
                authorName = "Elena Rostova",
                authorUsername = "elena_rostova",
                authorAvatar = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=400&q=80",
                videoUrl = "https://images.unsplash.com/photo-1511512578047-dfb367046420?auto=format&fit=crop&w=1000&q=80",
                description = "Building a dynamic weather particle system in under 60 seconds! ⚡🎮 #indiedev #unity #gamedesign",
                musicTitle = "Synthwave Odyssey - Neon Drift",
                likesCount = 19500,
                commentsCount = 890,
                sharesCount = 2300,
                isLiked = false,
                isSaved = false
            )
        )
        dao.insertReels(reels)

        val conversations = listOf(
            ConversationEntity(
                id = "conv_sophia",
                participantId = "user_sophia",
                participantName = "Sophia Chen",
                participantAvatar = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=400&q=80",
                participantUsername = "sophia_chen",
                lastMessage = "That photo series you shared looks fantastic!",
                lastMessageTimestamp = System.currentTimeMillis() - (1000 * 60 * 10),
                unreadCount = 1,
                isOnline = true
            ),
            ConversationEntity(
                id = "conv_marcus",
                participantId = "user_marcus",
                participantName = "Marcus Vance",
                participantAvatar = "https://images.unsplash.com/photo-1570295999919-56ceb5ecca61?auto=format&fit=crop&w=400&q=80",
                participantUsername = "marcus_vance",
                lastMessage = "Are you joining the AI summit panel on Thursday?",
                lastMessageTimestamp = System.currentTimeMillis() - (1000 * 60 * 95),
                unreadCount = 0,
                isOnline = false
            ),
            ConversationEntity(
                id = "conv_elena",
                participantId = "user_elena",
                participantName = "Elena Rostova",
                participantAvatar = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=400&q=80",
                participantUsername = "elena_rostova",
                lastMessage = "Sent you the beta testing APK link!",
                lastMessageTimestamp = System.currentTimeMillis() - (1000 * 60 * 240),
                unreadCount = 0,
                isOnline = true
            )
        )
        dao.insertConversations(conversations)

        val messages = listOf(
            MessageEntity(
                id = "msg_1",
                conversationId = "conv_sophia",
                senderId = "user_sophia",
                senderName = "Sophia Chen",
                senderAvatar = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=400&q=80",
                text = "Hey Alex! Did you get a chance to see the new architecture exhibition?",
                timestamp = System.currentTimeMillis() - (1000 * 60 * 30),
                isRead = true
            ),
            MessageEntity(
                id = "msg_2",
                conversationId = "conv_sophia",
                senderId = "user_me",
                senderName = "Alex Rivera",
                senderAvatar = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=400&q=80",
                text = "Yes, absolutely mind blowing! The kinetic pavilions were incredible.",
                timestamp = System.currentTimeMillis() - (1000 * 60 * 20),
                isRead = true
            ),
            MessageEntity(
                id = "msg_3",
                conversationId = "conv_sophia",
                senderId = "user_sophia",
                senderName = "Sophia Chen",
                senderAvatar = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=400&q=80",
                text = "That photo series you shared looks fantastic!",
                timestamp = System.currentTimeMillis() - (1000 * 60 * 10),
                isRead = false
            )
        )
        dao.insertMessages(messages)

        val groups = listOf(
            GroupEntity(
                id = "group_1",
                name = "Modern Mobile Engineers & Architects",
                description = "Deep dive into Kotlin Multiplatform, Compose, Swift, and reactive system design.",
                coverUrl = "https://images.unsplash.com/photo-1517694712202-14dd9538aa97?auto=format&fit=crop&w=800&q=80",
                category = "Technology",
                membersCount = 42800,
                isPrivate = false,
                isJoined = true
            ),
            GroupEntity(
                id = "group_2",
                name = "Pacific Northwest Photographers Hub",
                description = "Sharing locations, landscape secrets, gear critiques, and meetups in WA and OR.",
                coverUrl = "https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=800&q=80",
                category = "Art & Photography",
                membersCount = 18600,
                isPrivate = false,
                isJoined = false
            ),
            GroupEntity(
                id = "group_3",
                name = "Indie Hackers & Founders Circle",
                description = "Bootstrapping software products to revenue. Real transparent metrics & growth experiments.",
                coverUrl = "https://images.unsplash.com/photo-1522071820081-009f0129c71c?auto=format&fit=crop&w=800&q=80",
                category = "Business & Startups",
                membersCount = 31200,
                isPrivate = true,
                isJoined = true
            ),
            GroupEntity(
                id = "group_free_fire",
                name = "Free Fire Global Esports & Guild Hub 🔥",
                description = "Official community for Free Fire players! Guild scrims, Bermuda tips, headshot sensitivity, and CS Ranked squad recruitment.",
                coverUrl = "https://images.unsplash.com/photo-1542751371-adc38448a05e?auto=format&fit=crop&w=800&q=80",
                category = "Gaming & Esports",
                membersCount = 184500,
                isPrivate = false,
                isJoined = true
            )
        )
        dao.insertGroups(groups)

        val pages = listOf(
            PageEntity(
                id = "page_free_fire",
                name = "Garena Free Fire Official",
                category = "Video Game • Esports",
                coverUrl = "https://images.unsplash.com/photo-1542751371-adc38448a05e?auto=format&fit=crop&w=800&q=80",
                avatarUrl = "https://images.unsplash.com/photo-1563089145-599997674d42?auto=format&fit=crop&w=400&q=80",
                description = "Welcome to Garena Free Fire on Dolphin 🐬 Book! Battle in style, conquer Bermuda, and claim your Booyah!",
                followersCount = 28500000,
                isFollowing = true,
                website = "https://ff.garena.com",
                contactEmail = "support@freefire.garena.com"
            ),
            PageEntity(
                id = "page_1",
                name = "NeoLabs AI",
                category = "Artificial Intelligence Research",
                coverUrl = "https://images.unsplash.com/photo-1518770660439-4636190af475?auto=format&fit=crop&w=800&q=80",
                avatarUrl = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?auto=format&fit=crop&w=400&q=80",
                description = "Pioneering next-generation ambient intelligence models and ethical agent frameworks.",
                followersCount = 125000,
                isFollowing = true,
                website = "https://neolabs.ai",
                contactEmail = "hello@neolabs.ai"
            ),
            PageEntity(
                id = "page_2",
                name = "Chronicle Design Magazine",
                category = "Media & Design Journal",
                coverUrl = "https://images.unsplash.com/photo-1507238691740-187a5b1d37b8?auto=format&fit=crop&w=800&q=80",
                avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=400&q=80",
                description = "Curating the finest digital aesthetics, typography, and industrial craftsmanship worldwide.",
                followersCount = 89000,
                isFollowing = false,
                website = "https://chronicledesign.org",
                contactEmail = "editors@chronicledesign.org"
            )
        )
        dao.insertPages(pages)

        val listings = listOf(
            MarketplaceEntity(
                id = "item_1",
                title = "Sony Alpha A7 IV Mirrorless Camera (Mint)",
                description = "Shutter count under 3,500. Includes 28-70mm lens, 2 original batteries, and Peak Design strap.",
                price = 1850.0,
                category = "Electronics",
                condition = "Like New",
                location = "San Francisco, CA (Pickup or Ship)",
                imageUrl = "https://images.unsplash.com/photo-1516035069371-29a1b244cc32?auto=format&fit=crop&w=600&q=80",
                sellerId = "user_sophia",
                sellerName = "Sophia Chen",
                sellerAvatar = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=400&q=80",
                isFavorite = true
            ),
            MarketplaceEntity(
                id = "item_2",
                title = "Herman Miller Aeron Chair - Fully Loaded (Size B)",
                description = "Forward tilt, posture fit SL, lumbar support, polished aluminum base. Excellent ergonomic condition.",
                price = 680.0,
                category = "Furniture",
                condition = "Good",
                location = "San Jose, CA (Local Pickup)",
                imageUrl = "https://images.unsplash.com/photo-1580481077195-c3a8864f7772?auto=format&fit=crop&w=600&q=80",
                sellerId = "user_marcus",
                sellerName = "Marcus Vance",
                sellerAvatar = "https://images.unsplash.com/photo-1570295999919-56ceb5ecca61?auto=format&fit=crop&w=400&q=80",
                isFavorite = false
            ),
            MarketplaceEntity(
                id = "item_3",
                title = "Custom Mechanical Keyboard (TKL Aluminum)",
                description = "Lubed Holy Panda switches, GMK keycaps, tape modded, custom brass weight. Sounds like thocky raindrops.",
                price = 240.0,
                category = "Electronics",
                condition = "Brand New",
                location = "Oakland, CA",
                imageUrl = "https://images.unsplash.com/photo-1587829741301-dc798b83add3?auto=format&fit=crop&w=600&q=80",
                sellerId = "user_elena",
                sellerName = "Elena Rostova",
                sellerAvatar = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=400&q=80",
                isFavorite = true
            )
        )
        dao.insertMarketplaceListings(listings)

        val events = listOf(
            EventEntity(
                id = "event_1",
                title = "Global Creators & Tech Summit 2026",
                description = "Annual gathering for founders, designers, and AI engineers. Keynotes, workshops, and networking lounge.",
                date = "Oct 18, 2026",
                time = "10:00 AM - 6:00 PM PST",
                location = "Moscone Center, San Francisco",
                coverUrl = "https://images.unsplash.com/photo-1540575467063-178a50c2df87?auto=format&fit=crop&w=800&q=80",
                organizerName = "NeoLabs Community",
                attendeesCount = 1250,
                isGoing = true,
                isInterested = false
            ),
            EventEntity(
                id = "event_2",
                title = "Urban Night Photography Walk & Critique",
                description = "Explore neon alleys, reflections, and long-exposure light trails. Bring tripods & prime lenses.",
                date = "Oct 24, 2026",
                time = "7:30 PM - 10:30 PM",
                location = "Pioneer Square, Seattle",
                coverUrl = "https://images.unsplash.com/photo-1514565131-fce0801e5785?auto=format&fit=crop&w=800&q=80",
                organizerName = "Sophia Chen Photography",
                attendeesCount = 84,
                isGoing = false,
                isInterested = true
            )
        )
        dao.insertEvents(events)

        val notifications = listOf(
            NotificationEntity(
                id = "notif_1",
                type = "REACTION",
                title = "Sophia Chen loved your post",
                message = "\"Designing modern social software should empower genuine relationships...\"",
                avatarUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=400&q=80",
                timestamp = System.currentTimeMillis() - (1000 * 60 * 12),
                isRead = false,
                targetId = "post_5"
            ),
            NotificationEntity(
                id = "notif_2",
                type = "COMMENT",
                title = "Marcus Vance commented on your post",
                message = "\"Local models with edge caching will revolutionize responsive apps!\"",
                avatarUrl = "https://images.unsplash.com/photo-1570295999919-56ceb5ecca61?auto=format&fit=crop&w=400&q=80",
                timestamp = System.currentTimeMillis() - (1000 * 60 * 45),
                isRead = false,
                targetId = "post_5"
            ),
            NotificationEntity(
                id = "notif_3",
                type = "FOLLOW",
                title = "Elena Rostova started following you",
                message = "Check out their profile and connect.",
                avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=400&q=80",
                timestamp = System.currentTimeMillis() - (1000 * 60 * 180),
                isRead = true,
                targetId = "user_elena"
            ),
            NotificationEntity(
                id = "notif_4",
                type = "EVENT",
                title = "Reminder: Global Creators Summit",
                message = "The event starts in 3 weeks. Check the speaker schedule.",
                avatarUrl = "https://images.unsplash.com/photo-1540575467063-178a50c2df87?auto=format&fit=crop&w=400&q=80",
                timestamp = System.currentTimeMillis() - (1000 * 60 * 360),
                isRead = true,
                targetId = "event_1"
            )
        )
        dao.insertNotifications(notifications)

        // Seed Free Fire Gaming Stats & Squads
        val initialStats = FreeFireStatsEntity(
            id = "player_stats",
            inGameName = "Viper_FF",
            rank = "Heroic",
            rankPoints = 3450,
            booyahCount = 42,
            totalMatches = 118,
            totalKills = 380,
            headshotRate = 48,
            diamonds = 1250,
            goldCoins = 18400,
            guildName = "Nexus Elite",
            level = 58
        )
        dao.insertFreeFireStats(initialStats)

        val initialSquads = listOf(
            FreeFireSquadEntity(
                id = "squad_1",
                leaderName = "ThunderStrike_FF",
                leaderAvatar = "https://images.unsplash.com/photo-1570295999919-56ceb5ecca61?auto=format&fit=crop&w=400&q=80",
                title = "Rank Push to Grandmaster (Need 1 Rusher)",
                mode = "BR Ranked (Bermuda)",
                rankRequired = "Heroic or Diamond IV+",
                currentMembers = 3,
                maxMembers = 4,
                micRequired = true,
                region = "Asia / Global",
                isJoined = false
            ),
            FreeFireSquadEntity(
                id = "squad_2",
                leaderName = "AuraQueen",
                leaderAvatar = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=400&q=80",
                title = "Clash Squad (CS) Win-Streak Grind 🔥",
                mode = "Clash Squad (CS)",
                rankRequired = "Master / Heroic",
                currentMembers = 2,
                maxMembers = 4,
                micRequired = true,
                region = "Global",
                isJoined = true
            ),
            FreeFireSquadEntity(
                id = "squad_3",
                leaderName = "GhostSniper_99",
                leaderAvatar = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=400&q=80",
                title = "Weekend Tournament Practice & Scrims",
                mode = "Custom Room (Bermuda)",
                rankRequired = "Diamond I+",
                currentMembers = 3,
                maxMembers = 4,
                micRequired = false,
                region = "North America / Global",
                isJoined = false
            )
        )
        dao.insertFreeFireSquads(initialSquads)
    }

    suspend fun recordFreeFireMatch(
        kills: Int,
        isBooyah: Boolean,
        headshots: Int,
        zone: String = "Clock Tower",
        weaponName: String = "MP40",
        characterName: String = "DJ Alok"
    ) {
        val currentStats = dao.getFreeFireStatsDirect() ?: FreeFireStatsEntity()
        val newMatches = currentStats.totalMatches + 1
        val newKills = currentStats.totalKills + kills
        val newBooyahs = if (isBooyah) currentStats.booyahCount + 1 else currentStats.booyahCount
        val ptsGained = if (isBooyah) (45 + kills * 5) else maxOf(10, kills * 3)
        val newPoints = currentStats.rankPoints + ptsGained
        val newDiamonds = currentStats.diamonds + (if (isBooyah) 100 else 25)
        val newGold = currentStats.goldCoins + (if (isBooyah) 500 else 150)

        val updatedRank = when {
            newPoints >= 4200 -> "Grandmaster"
            newPoints >= 3200 -> "Heroic"
            newPoints >= 2600 -> "Diamond"
            newPoints >= 2000 -> "Platinum"
            newPoints >= 1500 -> "Gold"
            else -> "Silver"
        }

        val updated = currentStats.copy(
            totalMatches = newMatches,
            totalKills = newKills,
            booyahCount = newBooyahs,
            rankPoints = newPoints,
            rank = updatedRank,
            diamonds = newDiamonds,
            goldCoins = newGold,
            headshotRate = if (newKills > 0) minOf(95, maxOf(20, (currentStats.headshotRate + headshots * 2) / 2)) else currentStats.headshotRate
        )
        dao.updateFreeFireStats(updated)

        dao.insertFreeFireMatch(
            FreeFireMatchEntity(
                id = "match_${UUID.randomUUID()}",
                zone = zone,
                weaponName = weaponName,
                characterName = characterName,
                kills = kills,
                headshots = headshots,
                isBooyah = isBooyah,
                rankPointsDelta = ptsGained
            )
        )
    }

    suspend fun upgradeFreeFireWeapon(weapon: FreeFireWeaponEntity): String {
        if (weapon.level >= weapon.maxLevel) return "${weapon.name} is already maxed out!"
        val stats = dao.getFreeFireStatsDirect() ?: FreeFireStatsEntity()
        val cost = weapon.upgradeCost
        if (stats.goldCoins < cost) {
            return "Need $cost gold coins to upgrade ${weapon.name}."
        }
        dao.updateFreeFireStats(stats.copy(goldCoins = stats.goldCoins - cost))
        dao.updateFreeFireWeapon(weapon.copy(level = weapon.level + 1))
        return "⚡ ${weapon.name} upgraded to Lv.${weapon.level + 1}! (+12 DMG)"
    }

    suspend fun redeemFreeFireCode(rawCode: String): Pair<Boolean, String> {
        val code = rawCode.trim().uppercase()
        if (code.isBlank()) return false to "Please enter a valid redeem code."
        val key = "code_$code"
        if (dao.getClaimedReward(key) != null) {
            return false to "Code $code has already been redeemed."
        }
        val (diamonds, gold, label) = when (code) {
            "FFBOOYAH2026" -> Triple(500, 1000, "+500 Diamonds & +1,000 Gold")
            "FREEFIRE777" -> Triple(300, 1500, "+300 Diamonds & +1,500 Gold")
            "BOOYAHPRO" -> Triple(250, 800, "+250 Diamonds & +800 Gold")
            else -> return false to "Invalid code. Try FFBOOYAH2026, FREEFIRE777, or BOOYAHPRO."
        }
        val stats = dao.getFreeFireStatsDirect() ?: FreeFireStatsEntity()
        dao.updateFreeFireStats(
            stats.copy(
                diamonds = stats.diamonds + diamonds,
                goldCoins = stats.goldCoins + gold
            )
        )
        dao.insertClaimedReward(ClaimedRewardEntity(rewardKey = key, rewardLabel = label))
        return true to "🎉 Redeemed $code! $label added."
    }

    suspend fun claimDailyReward(dayKey: String, diamonds: Int, gold: Int, label: String): Pair<Boolean, String> {
        if (dao.getClaimedReward(dayKey) != null) {
            return false to "Already claimed $dayKey reward."
        }
        val stats = dao.getFreeFireStatsDirect() ?: FreeFireStatsEntity()
        dao.updateFreeFireStats(
            stats.copy(
                diamonds = stats.diamonds + diamonds,
                goldCoins = stats.goldCoins + gold
            )
        )
        dao.insertClaimedReward(ClaimedRewardEntity(rewardKey = dayKey, rewardLabel = label))
        return true to "🎁 Claimed $label!"
    }

    suspend fun toggleJoinSquad(squad: FreeFireSquadEntity) {
        val isJoined = !squad.isJoined
        val newCount = if (isJoined) minOf(squad.maxMembers, squad.currentMembers + 1) else maxOf(1, squad.currentMembers - 1)
        dao.updateFreeFireSquad(squad.copy(isJoined = isJoined, currentMembers = newCount))
    }

    suspend fun createFreeFireSquad(
        leader: UserEntity,
        title: String,
        mode: String,
        rankReq: String,
        micReq: Boolean
    ) {
        val newSquad = FreeFireSquadEntity(
            id = "squad_${UUID.randomUUID()}",
            leaderName = leader.displayName,
            leaderAvatar = leader.avatarUrl,
            title = title,
            mode = mode,
            rankRequired = rankReq,
            currentMembers = 1,
            maxMembers = 4,
            micRequired = micReq,
            region = "Global",
            isJoined = true
        )
        dao.insertFreeFireSquad(newSquad)
    }

    suspend fun togglePostReaction(postId: String, reactionType: String) {
        val post = dao.getPostById(postId) ?: return
        val currentReaction = post.userReaction
        val newReaction = if (currentReaction == reactionType) null else reactionType

        var newLikes = post.likesCount
        if (currentReaction == null && newReaction != null) {
            newLikes += 1
        } else if (currentReaction != null && newReaction == null) {
            newLikes = maxOf(0, newLikes - 1)
        }

        val updated = post.copy(
            userReaction = newReaction,
            likesCount = newLikes
        )
        dao.updatePost(updated)
    }

    suspend fun toggleSavePost(postId: String) {
        val post = dao.getPostById(postId) ?: return
        dao.updatePost(post.copy(isSaved = !post.isSaved))
    }

    suspend fun addComment(postId: String, text: String, currentUser: UserEntity) {
        val comment = CommentEntity(
            id = "comment_${UUID.randomUUID()}",
            postId = postId,
            authorId = currentUser.id,
            authorName = currentUser.displayName,
            authorAvatar = currentUser.avatarUrl,
            content = text,
            createdAt = System.currentTimeMillis()
        )
        dao.insertComment(comment)
        val post = dao.getPostById(postId)
        if (post != null) {
            dao.updatePost(post.copy(commentsCount = post.commentsCount + 1))
        }
    }

    suspend fun createPost(
        currentUser: UserEntity,
        content: String,
        mediaUrl: String? = null,
        mediaType: String = "NONE",
        tags: String = "",
        location: String? = null,
        pollOptions: List<String>? = null
    ) {
        val pollOptionsStr = if (pollOptions.isNullOrEmpty()) null else pollOptions.joinToString("|")
        val pollVotesStr = if (pollOptions.isNullOrEmpty()) null else pollOptions.map { 0 }.joinToString("|")

        val post = PostEntity(
            id = "post_${UUID.randomUUID()}",
            authorId = currentUser.id,
            authorName = currentUser.displayName,
            authorUsername = currentUser.username,
            authorAvatar = currentUser.avatarUrl,
            content = content,
            mediaUrl = mediaUrl,
            mediaType = if (!pollOptions.isNullOrEmpty()) "POLL" else mediaType,
            createdAt = System.currentTimeMillis(),
            likesCount = 0,
            commentsCount = 0,
            sharesCount = 0,
            userReaction = null,
            isSaved = false,
            tags = tags,
            location = location,
            pollOptionsJson = pollOptionsStr,
            pollVotesJson = pollVotesStr,
            category = "general"
        )
        dao.insertPost(post)
    }

    suspend fun votePoll(postId: String, optionIndex: Int) {
        val post = dao.getPostById(postId) ?: return
        val votes = post.pollVotesJson?.split("|")?.map { it.toIntOrNull() ?: 0 }?.toMutableList() ?: return
        if (optionIndex in votes.indices) {
            votes[optionIndex] = votes[optionIndex] + 1
            dao.updatePost(post.copy(pollVotesJson = votes.joinToString("|")))
        }
    }

    suspend fun addStory(currentUser: UserEntity, mediaUrl: String, caption: String) {
        val story = StoryEntity(
            id = "story_${UUID.randomUUID()}",
            authorId = currentUser.id,
            authorName = currentUser.displayName,
            authorAvatar = currentUser.avatarUrl,
            mediaUrl = mediaUrl,
            caption = caption,
            createdAt = System.currentTimeMillis(),
            isViewed = false
        )
        dao.insertStory(story)
    }

    suspend fun sendMessage(
        conversationId: String,
        sender: UserEntity,
        text: String,
        scope: CoroutineScope
    ) {
        val msg = MessageEntity(
            id = "msg_${UUID.randomUUID()}",
            conversationId = conversationId,
            senderId = sender.id,
            senderName = sender.displayName,
            senderAvatar = sender.avatarUrl,
            text = text,
            timestamp = System.currentTimeMillis(),
            isRead = true
        )
        dao.insertMessage(msg)

        // Update conversation last message
        val conv = dao.getConversations() // Flow
        // Find conv from DB
        // Let's create an automated simulated response for high-fidelity chat experience!
        scope.launch(Dispatchers.IO) {
            delay(1500)
            val replyText = when {
                text.contains("hello", ignoreCase = true) || text.contains("hi", ignoreCase = true) ->
                    "Hey ${sender.displayName}! Great to connect here. How are your projects coming along?"
                text.contains("photo", ignoreCase = true) || text.contains("camera", ignoreCase = true) ->
                    "I was just reviewing some captures from this week! Lighting has been magical lately."
                text.contains("coffee", ignoreCase = true) ->
                    "Count me in! There's a great roastery right around the corner."
                text.contains("call", ignoreCase = true) ->
                    "Sure thing, feel free to hit the video or voice call button on top anytime!"
                else ->
                    "Thanks for sharing that! Really love where this discussion is heading."
            }

            val replyMsg = MessageEntity(
                id = "msg_${UUID.randomUUID()}",
                conversationId = conversationId,
                senderId = "participant",
                senderName = "Friend",
                senderAvatar = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=400&q=80",
                text = replyText,
                timestamp = System.currentTimeMillis(),
                isRead = false
            )
            dao.insertMessage(replyMsg)
        }
    }

    suspend fun toggleGroupJoin(group: GroupEntity) {
        val isJoined = !group.isJoined
        val members = if (isJoined) group.membersCount + 1 else maxOf(1, group.membersCount - 1)
        dao.updateGroup(group.copy(isJoined = isJoined, membersCount = members))
    }

    suspend fun togglePageFollow(page: PageEntity) {
        val isFollowing = !page.isFollowing
        val followers = if (isFollowing) page.followersCount + 1 else maxOf(0, page.followersCount - 1)
        dao.updatePage(page.copy(isFollowing = isFollowing, followersCount = followers))
    }

    suspend fun toggleEventRsvp(event: EventEntity, type: String) {
        if (type == "GOING") {
            val isGoing = !event.isGoing
            val count = if (isGoing) event.attendeesCount + 1 else maxOf(0, event.attendeesCount - 1)
            dao.updateEvent(event.copy(isGoing = isGoing, isInterested = if (isGoing) false else event.isInterested, attendeesCount = count))
        } else {
            val isInterested = !event.isInterested
            dao.updateEvent(event.copy(isInterested = isInterested, isGoing = if (isInterested) false else event.isGoing))
        }
    }

    suspend fun toggleMarketplaceFavorite(listing: MarketplaceEntity) {
        dao.updateMarketplaceListing(listing.copy(isFavorite = !listing.isFavorite))
    }

    suspend fun addMarketplaceListing(
        currentUser: UserEntity,
        title: String,
        description: String,
        price: Double,
        category: String,
        condition: String,
        location: String,
        imageUrl: String
    ) {
        val item = MarketplaceEntity(
            id = "item_${UUID.randomUUID()}",
            title = title,
            description = description,
            price = price,
            category = category,
            condition = condition,
            location = location,
            imageUrl = imageUrl,
            sellerId = currentUser.id,
            sellerName = currentUser.displayName,
            sellerAvatar = currentUser.avatarUrl,
            isFavorite = false,
            createdAt = System.currentTimeMillis()
        )
        dao.insertMarketplaceListing(item)
    }

    suspend fun toggleReelLike(reel: ReelEntity) {
        val isLiked = !reel.isLiked
        val likes = if (isLiked) reel.likesCount + 1 else maxOf(0, reel.likesCount - 1)
        dao.updateReel(reel.copy(isLiked = isLiked, likesCount = likes))
    }

    suspend fun toggleReelSave(reel: ReelEntity) {
        dao.updateReel(reel.copy(isSaved = !reel.isSaved))
    }

    suspend fun updateCurrentUser(user: UserEntity) {
        dao.updateUser(user)
    }

    suspend fun markNotificationsRead() {
        dao.markAllNotificationsAsRead()
    }

    suspend fun incrementPostShare(postId: String) {
        dao.incrementPostShares(postId)
    }

    suspend fun deletePost(postId: String) {
        dao.deletePostById(postId)
    }

    suspend fun markStoryViewed(storyId: String) {
        dao.markStoryAsViewed(storyId)
    }

    suspend fun replyToStory(story: StoryEntity, replyText: String, currentUser: UserEntity) {
        dao.insertNotification(
            NotificationEntity(
                id = "notif_${UUID.randomUUID()}",
                type = "MESSAGE",
                title = "Replied to ${story.authorName}'s story",
                message = "${currentUser.displayName}: $replyText",
                avatarUrl = story.authorAvatar,
                timestamp = System.currentTimeMillis(),
                isRead = true,
                targetId = story.id
            )
        )
    }

    suspend fun updateStatusNote(user: UserEntity, moodEmoji: String, noteText: String) {
        dao.insertStatusNote(
            StatusNoteEntity(
                userId = user.id,
                userName = user.displayName,
                userAvatar = user.avatarUrl,
                moodEmoji = moodEmoji,
                noteText = noteText.trim(),
                updatedAt = System.currentTimeMillis()
            )
        )
    }
}

