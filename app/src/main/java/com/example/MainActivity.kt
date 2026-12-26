package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import com.example.ui.components.SocialBottomNavigation
import com.example.ui.components.SocialTopBar
import com.example.ui.screens.*
import com.example.ui.theme.FacebookTheme
import com.example.ui.viewmodel.ScreenDestination
import com.example.ui.viewmodel.SocialViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SocialAppRoot()
        }
    }
}

@Composable
fun SocialAppRoot(viewModel: SocialViewModel = viewModel()) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val allPosts by viewModel.allPosts.collectAsStateWithLifecycle()
    val savedPosts by viewModel.savedPosts.collectAsStateWithLifecycle()
    val allStories by viewModel.allStories.collectAsStateWithLifecycle()
    val allReels by viewModel.allReels.collectAsStateWithLifecycle()
    val conversations by viewModel.conversations.collectAsStateWithLifecycle()
    val groups by viewModel.groups.collectAsStateWithLifecycle()
    val marketplaceListings by viewModel.marketplaceListings.collectAsStateWithLifecycle()
    val events by viewModel.events.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val freeFireStats by viewModel.freeFireStats.collectAsStateWithLifecycle()
    val freeFireSquads by viewModel.freeFireSquads.collectAsStateWithLifecycle()
    val freeFireMatches by viewModel.freeFireMatches.collectAsStateWithLifecycle()
    val freeFireWeapons by viewModel.freeFireWeapons.collectAsStateWithLifecycle()
    val claimedRewards by viewModel.claimedRewards.collectAsStateWithLifecycle()
    val statusNotes by viewModel.statusNotes.collectAsStateWithLifecycle()
    val hiddenPostIds by viewModel.hiddenPostIds.collectAsStateWithLifecycle()
    val postSummaries by viewModel.postSummaries.collectAsStateWithLifecycle()
    val summarizingPostId by viewModel.summarizingPostId.collectAsStateWithLifecycle()
    val showCreateStorySheet by viewModel.showCreateStorySheet.collectAsStateWithLifecycle()

    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val feedTab by viewModel.feedTab.collectAsStateWithLifecycle()
    val activeCommentsPostId by viewModel.activeCommentsPostId.collectAsStateWithLifecycle()
    val activeStoryViewer by viewModel.activeStoryViewer.collectAsStateWithLifecycle()
    val activeConversation by viewModel.activeConversation.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val uiScope = rememberCoroutineScope()

    val isCallActive by viewModel.isCallActive.collectAsStateWithLifecycle()
    val callPartnerName by viewModel.callPartnerName.collectAsStateWithLifecycle()
    val isCallVideo by viewModel.isCallVideo.collectAsStateWithLifecycle()
    val isMicMuted by viewModel.isMicMuted.collectAsStateWithLifecycle()
    val isCameraOn by viewModel.isCameraOn.collectAsStateWithLifecycle()

    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchFilter by viewModel.searchFilter.collectAsStateWithLifecycle()

    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val selectedAccentIndex by viewModel.selectedAccentIndex.collectAsStateWithLifecycle()
    val isAiLoading by viewModel.isAiLoading.collectAsStateWithLifecycle()

    val accentColors = listOf(
        Color(0xFF2563EB), // Electric Blue
        Color(0xFF9333EA), // Royal Violet
        Color(0xFF10B981), // Emerald Green
        Color(0xFFF97316)  // Sunset Orange
    )
    val customAccent = accentColors.getOrElse(selectedAccentIndex) { Color(0xFF2563EB) }

    FacebookTheme(
        darkTheme = isDarkMode,
        customPrimaryColor = customAccent
    ) {
        // BackHandler for sub-screens
        if (currentScreen != ScreenDestination.HOME) {
            BackHandler {
                if (currentScreen == ScreenDestination.MESSAGES && activeConversation != null) {
                    viewModel.closeConversation()
                } else {
                    viewModel.navigateTo(ScreenDestination.HOME)
                }
            }
        }

        val unreadNotifications = notifications.count { !it.isRead }
        val unreadMessages = conversations.sumOf { it.unreadCount }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                if (currentScreen != ScreenDestination.CREATE &&
                    currentScreen != ScreenDestination.FREE_FIRE &&
                    !(currentScreen == ScreenDestination.MESSAGES && activeConversation != null)
                ) {
                    SocialTopBar(
                        currentScreen = currentScreen,
                        unreadNotificationsCount = unreadNotifications,
                        unreadMessagesCount = unreadMessages,
                        isDarkMode = isDarkMode,
                        onToggleDarkMode = { viewModel.toggleDarkMode() },
                        onNavigate = { dest -> viewModel.navigateTo(dest) }
                    )
                }
            },
            bottomBar = {
                if (currentScreen != ScreenDestination.CREATE &&
                    currentScreen != ScreenDestination.FREE_FIRE &&
                    !(currentScreen == ScreenDestination.MESSAGES && activeConversation != null)
                ) {
                    SocialBottomNavigation(
                        currentScreen = currentScreen,
                        onNavigate = { dest -> viewModel.navigateTo(dest) }
                    )
                }
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                when (currentScreen) {
                    ScreenDestination.HOME -> {
                        FeedScreen(
                            currentUser = currentUser,
                            posts = allPosts,
                            stories = allStories,
                            activeFeedTab = feedTab,
                            onTabSelected = { tab -> viewModel.setFeedTab(tab) },
                            onReaction = { postId, r -> viewModel.toggleReaction(postId, r) },
                            onSavePost = { postId -> viewModel.toggleSave(postId) },
                            onVotePoll = { postId, opt -> viewModel.votePoll(postId, opt) },
                            onStoryClick = { story -> viewModel.openStory(story) },
                            onAddStoryClick = { viewModel.openCreateStory() },
                            onCreatePostClick = { viewModel.navigateTo(ScreenDestination.CREATE) },
                            onOpenComments = { postId -> viewModel.openComments(postId) },
                            activeCommentsPostId = activeCommentsPostId,
                            commentsFlowProvider = { postId -> viewModel.getCommentsFlow(postId) },
                            onAddComment = { postId, text -> viewModel.addComment(postId, text) },
                            onCloseComments = { viewModel.closeComments() },
                            onNavigate = { dest -> viewModel.navigateTo(dest) },
                            statusNotes = statusNotes,
                            onUpdateStatusNote = { mood, note ->
                                viewModel.updateStatusNote(mood, note)
                                uiScope.launch {
                                    snackbarHostState.showSnackbar("Mood note updated!")
                                }
                            },
                            hiddenPostIds = hiddenPostIds,
                            onSharePost = { postId -> viewModel.sharePost(postId) },
                            onHidePost = { postId -> viewModel.hidePost(postId) },
                            onUnhidePost = { postId -> viewModel.unhidePost(postId) },
                            onDeletePost = { postId -> viewModel.deletePost(postId) },
                            postSummaries = postSummaries,
                            summarizingPostId = summarizingPostId,
                            onSummarizePost = { post -> viewModel.summarizePost(post) },
                            onDismissSummary = { postId -> viewModel.dismissPostSummary(postId) },
                            onShowMessage = { message, actionLabel, onAction ->
                                uiScope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    val result = snackbarHostState.showSnackbar(
                                        message = message,
                                        actionLabel = actionLabel,
                                        duration = SnackbarDuration.Short
                                    )
                                    if (result == SnackbarResult.ActionPerformed) {
                                        onAction?.invoke()
                                    }
                                }
                            }
                        )
                    }

                    ScreenDestination.EXPLORE -> {
                        ExploreScreen(
                            searchQuery = searchQuery,
                            onSearchQueryChange = { q -> viewModel.searchQuery.value = q },
                            activeFilter = searchFilter,
                            onFilterChange = { f -> viewModel.searchFilter.value = f },
                            allUsers = listOfNotNull(currentUser),
                            allPosts = allPosts,
                            allGroups = groups,
                            allMarketplace = marketplaceListings,
                            onNavigate = { dest -> viewModel.navigateTo(dest) }
                        )
                    }

                    ScreenDestination.CREATE -> {
                        CreatePostScreen(
                            currentUser = currentUser,
                            onPublish = { content, mediaUrl, mediaType, tags, location, pollOptions ->
                                viewModel.createPost(content, mediaUrl, mediaType, tags, location, pollOptions)
                            },
                            onBack = { viewModel.navigateTo(ScreenDestination.HOME) },
                            onAiGenerate = { prompt, actionType, onDone ->
                                viewModel.generateWithAi(prompt, actionType, onDone)
                            },
                            isAiLoading = isAiLoading
                        )
                    }

                    ScreenDestination.REELS -> {
                        ReelsScreen(
                            reels = allReels,
                            onToggleLike = { reel -> viewModel.toggleReelLike(reel) },
                            onToggleSave = { reel -> viewModel.toggleReelSave(reel) },
                            onAuthorClick = { viewModel.navigateTo(ScreenDestination.PROFILE) }
                        )
                    }

                    ScreenDestination.MESSAGES -> {
                        MessagesScreen(
                            conversations = conversations,
                            activeConversation = activeConversation,
                            onOpenConversation = { conv -> viewModel.openConversation(conv) },
                            onCloseConversation = { viewModel.closeConversation() },
                            messagesFlowProvider = { convId -> viewModel.getMessagesFlow(convId) },
                            onSendMessage = { convId, text -> viewModel.sendMessage(convId, text) },
                            onStartCall = { partner, isVideo -> viewModel.startCall(partner, isVideo) },
                            currentUser = currentUser
                        )
                    }

                    ScreenDestination.NOTIFICATIONS -> {
                        NotificationsScreen(
                            notifications = notifications,
                            onMarkAllRead = { viewModel.markNotificationsRead() },
                            onNavigate = { dest -> viewModel.navigateTo(dest) }
                        )
                    }

                    ScreenDestination.GROUPS -> {
                        GroupsScreen(
                            groups = groups,
                            onToggleJoin = { grp -> viewModel.toggleGroupJoin(grp) }
                        )
                    }

                    ScreenDestination.MARKETPLACE -> {
                        MarketplaceScreen(
                            listings = marketplaceListings,
                            onToggleFavorite = { item -> viewModel.toggleMarketplaceFavorite(item) },
                            onAddListing = { title, desc, price, cat, cond, loc, img ->
                                viewModel.addMarketplaceListing(title, desc, price, cat, cond, loc, img)
                            }
                        )
                    }

                    ScreenDestination.EVENTS -> {
                        EventsScreen(
                            events = events,
                            onToggleRsvp = { evt, type -> viewModel.toggleEventRsvp(evt, type) }
                        )
                    }

                    ScreenDestination.FREE_FIRE -> {
                        FreeFireScreen(
                            currentUser = currentUser,
                            stats = freeFireStats,
                            squads = freeFireSquads,
                            matches = freeFireMatches,
                            weapons = freeFireWeapons,
                            claimedRewards = claimedRewards,
                            onBack = { viewModel.navigateTo(ScreenDestination.HOME) },
                            onMatchCompleted = { kills, headshots, isBooyah, zone, weaponName, characterName ->
                                viewModel.recordFreeFireMatch(
                                    kills = kills,
                                    headshots = headshots,
                                    isBooyah = isBooyah,
                                    zone = zone,
                                    weaponName = weaponName,
                                    characterName = characterName
                                )
                            },
                            onUpgradeWeapon = { weapon, onResult ->
                                viewModel.upgradeFreeFireWeapon(weapon, onResult)
                            },
                            onRedeemCode = { code, onResult ->
                                viewModel.redeemFreeFireCode(code, onResult)
                            },
                            onClaimDailyReward = { reward, onResult ->
                                viewModel.claimDailyReward(
                                    dayKey = reward.key,
                                    diamonds = reward.diamonds,
                                    gold = reward.gold,
                                    label = reward.rewardLabel,
                                    onResult = onResult
                                )
                            },
                            onToggleJoinSquad = { squad ->
                                viewModel.toggleJoinSquad(squad)
                            },
                            onCreateSquad = { title, mode, rankReq, micReq ->
                                viewModel.createFreeFireSquad(title, mode, rankReq, micReq)
                            },
                            onShareBooyahToFeed = { kills, rank, mode ->
                                viewModel.shareBooyahPostToFeed(kills, rank, mode)
                            }
                        )
                    }

                    ScreenDestination.PROFILE, ScreenDestination.SAVED -> {
                        ProfileScreen(
                            currentUser = currentUser,
                            userPosts = allPosts,
                            savedPosts = savedPosts,
                            isDarkMode = isDarkMode,
                            onToggleDarkMode = { viewModel.toggleDarkMode() },
                            selectedAccentIndex = selectedAccentIndex,
                            onSelectAccent = { idx -> viewModel.setAccentIndex(idx) },
                            onUpdateProfile = { name, bio, loc, web ->
                                viewModel.updateProfile(name, bio, loc, web)
                            },
                            onReaction = { postId, r -> viewModel.toggleReaction(postId, r) },
                            onSavePost = { postId -> viewModel.toggleSave(postId) },
                            onOpenComments = { postId -> viewModel.openComments(postId) },
                            onVotePoll = { postId, opt -> viewModel.votePoll(postId, opt) },
                            onSharePost = { postId -> viewModel.sharePost(postId) },
                            onDeletePost = { postId -> viewModel.deletePost(postId) },
                            initialTab = if (currentScreen == ScreenDestination.SAVED) 1 else 0
                        )
                    }
                }

                // Fullscreen Story Viewer Dialog
                activeStoryViewer?.let { story ->
                    StoryViewerDialog(
                        story = story,
                        allStories = allStories,
                        onSelectStory = { next -> viewModel.openStory(next) },
                        onReply = { target, reply -> viewModel.replyToStory(target, reply) },
                        onDismiss = { viewModel.closeStory() }
                    )
                }

                // Create Story Composer Dialog
                if (showCreateStorySheet) {
                    CreateStoryDialog(
                        onDismiss = { viewModel.closeCreateStory() },
                        onPostStory = { mediaUrl, caption ->
                            viewModel.addStory(mediaUrl, caption)
                            viewModel.closeCreateStory()
                            uiScope.launch {
                                snackbarHostState.showSnackbar("Story shared!")
                            }
                        }
                    )
                }

                // Voice / Video Call Dialog
                if (isCallActive) {
                    CallDialog(
                        partnerName = callPartnerName,
                        isVideo = isCallVideo,
                        isMicMuted = isMicMuted,
                        isCameraOn = isCameraOn,
                        onToggleMic = { viewModel.toggleMic() },
                        onToggleCamera = { viewModel.toggleCamera() },
                        onEndCall = { viewModel.endCall() }
                    )
                }
            }
        }
    }
}
