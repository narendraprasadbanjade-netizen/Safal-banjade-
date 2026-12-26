package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.GeminiSocialAssistant
import com.example.data.local.*
import com.example.data.repository.SocialRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class ScreenDestination {
    HOME,
    EXPLORE,
    CREATE,
    REELS,
    MESSAGES,
    NOTIFICATIONS,
    GROUPS,
    MARKETPLACE,
    EVENTS,
    PROFILE,
    SAVED,
    FREE_FIRE
}

class SocialViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: SocialRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = SocialRepository(database.socialDao())
        viewModelScope.launch {
            repository.checkAndSeedData()
        }
    }

    // Flows from DB
    val currentUser = repository.currentUser.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val allPosts = repository.allPosts.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val savedPosts = repository.savedPosts.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allStories = repository.allStories.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allReels = repository.allReels.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val conversations = repository.conversations.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val groups = repository.groups.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val pages = repository.pages.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val marketplaceListings = repository.marketplaceListings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val events = repository.events.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val notifications = repository.notifications.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val freeFireStats = repository.freeFireStats.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val freeFireSquads = repository.freeFireSquads.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val freeFireMatches = repository.freeFireMatches.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val freeFireWeapons = repository.freeFireWeapons.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val claimedRewards = repository.claimedRewards.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val statusNotes = repository.statusNotes.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Hidden posts (session undoable) & AI post summaries
    private val _hiddenPostIds = MutableStateFlow<Set<String>>(emptySet())
    val hiddenPostIds: StateFlow<Set<String>> = _hiddenPostIds.asStateFlow()

    private val _postSummaries = MutableStateFlow<Map<String, String>>(emptyMap())
    val postSummaries: StateFlow<Map<String, String>> = _postSummaries.asStateFlow()

    private val _summarizingPostId = MutableStateFlow<String?>(null)
    val summarizingPostId: StateFlow<String?> = _summarizingPostId.asStateFlow()

    private val _showCreateStorySheet = MutableStateFlow(false)
    val showCreateStorySheet: StateFlow<Boolean> = _showCreateStorySheet.asStateFlow()

    // Navigation and sub-screen state
    private val _currentScreen = MutableStateFlow(ScreenDestination.HOME)
    val currentScreen: StateFlow<ScreenDestination> = _currentScreen.asStateFlow()

    private val _feedTab = MutableStateFlow("For You")
    val feedTab: StateFlow<String> = _feedTab.asStateFlow()

    private val _activeCommentsPostId = MutableStateFlow<String?>(null)
    val activeCommentsPostId: StateFlow<String?> = _activeCommentsPostId.asStateFlow()

    private val _activeStoryViewer = MutableStateFlow<StoryEntity?>(null)
    val activeStoryViewer: StateFlow<StoryEntity?> = _activeStoryViewer.asStateFlow()

    private val _activeConversation = MutableStateFlow<ConversationEntity?>(null)
    val activeConversation: StateFlow<ConversationEntity?> = _activeConversation.asStateFlow()

    private val _isCallActive = MutableStateFlow(false)
    val isCallActive: StateFlow<Boolean> = _isCallActive.asStateFlow()
    val callPartnerName = MutableStateFlow("Sophia Chen")
    val isCallVideo = MutableStateFlow(true)
    val isMicMuted = MutableStateFlow(false)
    val isCameraOn = MutableStateFlow(true)

    // Search and Explore State
    val searchQuery = MutableStateFlow("")
    val searchFilter = MutableStateFlow("All")

    // Theme settings
    val isDarkMode = MutableStateFlow(false)
    val selectedAccentIndex = MutableStateFlow(0) // 0: Blue, 1: Violet, 2: Emerald, 3: Sunset Orange

    // AI Assistant State
    val aiGeneratedContent = MutableStateFlow("")
    val isAiLoading = MutableStateFlow(false)

    fun navigateTo(destination: ScreenDestination) {
        _currentScreen.value = destination
    }

    fun setFeedTab(tab: String) {
        _feedTab.value = tab
    }

    fun openComments(postId: String) {
        _activeCommentsPostId.value = postId
    }

    fun closeComments() {
        _activeCommentsPostId.value = null
    }

    fun openStory(story: StoryEntity) {
        _activeStoryViewer.value = story
        viewModelScope.launch {
            repository.markStoryViewed(story.id)
        }
    }

    fun closeStory() {
        _activeStoryViewer.value = null
    }

    fun openCreateStory() {
        _showCreateStorySheet.value = true
    }

    fun closeCreateStory() {
        _showCreateStorySheet.value = false
    }

    fun openConversation(conv: ConversationEntity) {
        _activeConversation.value = conv
    }

    fun closeConversation() {
        _activeConversation.value = null
    }

    fun startCall(partnerName: String, isVideo: Boolean) {
        callPartnerName.value = partnerName
        isCallVideo.value = isVideo
        _isCallActive.value = true
        isMicMuted.value = false
        isCameraOn.value = true
    }

    fun endCall() {
        _isCallActive.value = false
    }

    fun toggleMic() {
        isMicMuted.value = !isMicMuted.value
    }

    fun toggleCamera() {
        isCameraOn.value = !isCameraOn.value
    }

    fun toggleDarkMode() {
        isDarkMode.value = !isDarkMode.value
    }

    fun setAccentIndex(index: Int) {
        selectedAccentIndex.value = index
    }

    fun toggleReaction(postId: String, reactionType: String) {
        viewModelScope.launch {
            repository.togglePostReaction(postId, reactionType)
        }
    }

    fun toggleSave(postId: String) {
        viewModelScope.launch {
            repository.toggleSavePost(postId)
        }
    }

    fun addComment(postId: String, text: String) {
        val user = currentUser.value ?: return
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.addComment(postId, text.trim(), user)
        }
    }

    fun votePoll(postId: String, optionIndex: Int) {
        viewModelScope.launch {
            repository.votePoll(postId, optionIndex)
        }
    }

    fun createPost(
        content: String,
        mediaUrl: String? = null,
        mediaType: String = "NONE",
        tags: String = "",
        location: String? = null,
        pollOptions: List<String>? = null
    ) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            repository.createPost(user, content, mediaUrl, mediaType, tags, location, pollOptions)
            _currentScreen.value = ScreenDestination.HOME
        }
    }

    fun addStory(mediaUrl: String, caption: String) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            repository.addStory(user, mediaUrl, caption)
        }
    }

    fun sendMessage(convId: String, text: String) {
        val user = currentUser.value ?: return
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.sendMessage(convId, user, text.trim(), viewModelScope)
        }
    }

    fun toggleGroupJoin(group: GroupEntity) {
        viewModelScope.launch {
            repository.toggleGroupJoin(group)
        }
    }

    fun togglePageFollow(page: PageEntity) {
        viewModelScope.launch {
            repository.togglePageFollow(page)
        }
    }

    fun toggleEventRsvp(event: EventEntity, type: String) {
        viewModelScope.launch {
            repository.toggleEventRsvp(event, type)
        }
    }

    fun toggleMarketplaceFavorite(listing: MarketplaceEntity) {
        viewModelScope.launch {
            repository.toggleMarketplaceFavorite(listing)
        }
    }

    fun addMarketplaceListing(
        title: String,
        description: String,
        price: Double,
        category: String,
        condition: String,
        location: String,
        imageUrl: String
    ) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            repository.addMarketplaceListing(user, title, description, price, category, condition, location, imageUrl)
        }
    }

    fun toggleReelLike(reel: ReelEntity) {
        viewModelScope.launch {
            repository.toggleReelLike(reel)
        }
    }

    fun toggleReelSave(reel: ReelEntity) {
        viewModelScope.launch {
            repository.toggleReelSave(reel)
        }
    }

    fun updateProfile(displayName: String, bio: String, location: String, website: String) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            repository.updateCurrentUser(
                user.copy(
                    displayName = displayName,
                    bio = bio,
                    location = location,
                    website = website
                )
            )
        }
    }

    fun markNotificationsRead() {
        viewModelScope.launch {
            repository.markNotificationsRead()
        }
    }

    fun generateWithAi(promptOrDraft: String, actionType: String, onDone: (String) -> Unit) {
        isAiLoading.value = true
        viewModelScope.launch {
            val result = GeminiSocialAssistant.generatePostEnhancement(promptOrDraft, actionType)
            aiGeneratedContent.value = result
            isAiLoading.value = false
            onDone(result)
        }
    }

    fun getCommentsFlow(postId: String): Flow<List<CommentEntity>> {
        return repository.getCommentsForPost(postId)
    }

    fun getMessagesFlow(convId: String): Flow<List<MessageEntity>> {
        return repository.getMessagesForConversation(convId)
    }

    fun recordFreeFireMatch(
        kills: Int,
        headshots: Int,
        isBooyah: Boolean,
        zone: String = "Clock Tower",
        weaponName: String = "MP40",
        characterName: String = "DJ Alok"
    ) {
        viewModelScope.launch {
            repository.recordFreeFireMatch(
                kills = kills,
                isBooyah = isBooyah,
                headshots = headshots,
                zone = zone,
                weaponName = weaponName,
                characterName = characterName
            )
        }
    }

    fun upgradeFreeFireWeapon(weapon: FreeFireWeaponEntity, onResult: (String) -> Unit) {
        viewModelScope.launch {
            val message = repository.upgradeFreeFireWeapon(weapon)
            onResult(message)
        }
    }

    fun redeemFreeFireCode(code: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val (ok, message) = repository.redeemFreeFireCode(code)
            onResult(ok, message)
        }
    }

    fun claimDailyReward(dayKey: String, diamonds: Int, gold: Int, label: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val (ok, message) = repository.claimDailyReward(dayKey, diamonds, gold, label)
            onResult(ok, message)
        }
    }

    fun sharePost(postId: String) {
        viewModelScope.launch {
            repository.incrementPostShare(postId)
        }
    }

    fun hidePost(postId: String) {
        _hiddenPostIds.value = _hiddenPostIds.value + postId
    }

    fun unhidePost(postId: String) {
        _hiddenPostIds.value = _hiddenPostIds.value - postId
    }

    fun deletePost(postId: String) {
        viewModelScope.launch {
            repository.deletePost(postId)
        }
    }

    fun summarizePost(post: PostEntity) {
        if (_postSummaries.value.containsKey(post.id) || _summarizingPostId.value == post.id) return
        _summarizingPostId.value = post.id
        viewModelScope.launch {
            val summary = GeminiSocialAssistant.generatePostEnhancement(post.content, "SUMMARIZE")
            _postSummaries.value = _postSummaries.value + (post.id to summary)
            _summarizingPostId.value = null
        }
    }

    fun dismissPostSummary(postId: String) {
        _postSummaries.value = _postSummaries.value - postId
    }

    fun replyToStory(story: StoryEntity, text: String) {
        val user = currentUser.value ?: return
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.replyToStory(story, text.trim(), user)
        }
    }

    fun updateStatusNote(moodEmoji: String, noteText: String) {
        val user = currentUser.value ?: return
        if (noteText.isBlank()) return
        viewModelScope.launch {
            repository.updateStatusNote(user, moodEmoji, noteText)
        }
    }

    fun toggleJoinSquad(squad: FreeFireSquadEntity) {
        viewModelScope.launch {
            repository.toggleJoinSquad(squad)
        }
    }

    fun createFreeFireSquad(title: String, mode: String, rankReq: String, micReq: Boolean) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            repository.createFreeFireSquad(user, title, mode, rankReq, micReq)
        }
    }

    fun shareBooyahPostToFeed(kills: Int, rank: String, matchMode: String) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            repository.createPost(
                currentUser = user,
                content = "🏆 BOOYAH! Just dominated a $matchMode match with $kills kills! Sitting at $rank rank in Free Fire. Who's teaming up for the next squad drop? 🔥🎯 #FreeFire #Booyah #Gaming #Clutch",
                mediaUrl = "https://images.unsplash.com/photo-1542751371-adc38448a05e?auto=format&fit=crop&w=1000&q=80",
                mediaType = "IMAGE",
                tags = "FreeFire,Booyah,Gaming,Esports",
                location = "Bermuda Clock Tower",
                pollOptions = null
            )
            _currentScreen.value = ScreenDestination.HOME
        }
    }
}
