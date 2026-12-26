package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import android.content.Intent
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CommentEntity
import com.example.data.local.PostEntity
import com.example.data.local.StoryEntity
import com.example.data.local.UserEntity
import com.example.ui.components.*
import com.example.ui.viewmodel.ScreenDestination
import kotlinx.coroutines.flow.Flow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    currentUser: UserEntity?,
    posts: List<PostEntity>,
    stories: List<StoryEntity>,
    activeFeedTab: String,
    onTabSelected: (String) -> Unit,
    onReaction: (postId: String, reaction: String) -> Unit,
    onSavePost: (postId: String) -> Unit,
    onVotePoll: (postId: String, optionIndex: Int) -> Unit,
    onStoryClick: (StoryEntity) -> Unit,
    onAddStoryClick: () -> Unit,
    onCreatePostClick: () -> Unit,
    onOpenComments: (String) -> Unit,
    activeCommentsPostId: String?,
    commentsFlowProvider: (String) -> Flow<List<CommentEntity>>,
    onAddComment: (postId: String, text: String) -> Unit,
    onCloseComments: () -> Unit,
    onNavigate: (ScreenDestination) -> Unit,
    statusNotes: List<com.example.data.local.StatusNoteEntity> = emptyList(),
    onUpdateStatusNote: ((moodEmoji: String, noteText: String) -> Unit)? = null,
    hiddenPostIds: Set<String> = emptySet(),
    onSharePost: (String) -> Unit = {},
    onHidePost: (String) -> Unit = {},
    onUnhidePost: (String) -> Unit = {},
    onDeletePost: (String) -> Unit = {},
    postSummaries: Map<String, String> = emptyMap(),
    summarizingPostId: String? = null,
    onSummarizePost: (PostEntity) -> Unit = {},
    onDismissSummary: (String) -> Unit = {},
    onShowMessage: (message: String, actionLabel: String?, onAction: (() -> Unit)?) -> Unit = { _, _, _ -> },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val filteredPosts = remember(posts, activeFeedTab, hiddenPostIds) {
        val visible = posts.filterNot { it.id in hiddenPostIds }
        when (activeFeedTab) {
            "Following" -> visible.filter { it.category == "following" || it.authorId != "user_me" }
            "Trending" -> visible.sortedByDescending { it.likesCount + it.commentsCount }
            "Friends" -> visible.filter { it.category == "friends" || it.authorId == "user_liam" || it.authorId == "user_sophia" }
            else -> visible
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("feed_lazy_column"),
            contentPadding = PaddingValues(bottom = 90.dp)
        ) {
            // Stories carousel + live status notes
            item {
                StoryBar(
                    currentUser = currentUser,
                    stories = stories,
                    onAddStoryClick = onAddStoryClick,
                    onStoryClick = onStoryClick,
                    statusNotes = statusNotes,
                    onUpdateStatusNote = onUpdateStatusNote
                )
            }

            // "What's on your mind?" create post launcher card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .clickable(onClick = onCreatePostClick)
                        .testTag("feed_create_post_launcher"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SocialAvatar(
                            imageUrl = currentUser?.avatarUrl,
                            displayName = currentUser?.displayName ?: "Me",
                            size = 40.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = "What's happening, ${currentUser?.displayName?.split(" ")?.firstOrNull() ?: "there"}?",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        IconButton(onClick = onCreatePostClick) {
                            Icon(
                                imageVector = Icons.Outlined.PhotoLibrary,
                                contentDescription = "Add Photo",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // Quick Community Hub Navigation Chips (Groups, Marketplace, Events, Free Fire, Saved)
            item {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        HubShortcutChip(
                            icon = Icons.Filled.SportsEsports,
                            title = "🔥 Free Fire",
                            onClick = { onNavigate(ScreenDestination.FREE_FIRE) }
                        )
                    }
                    item {
                        HubShortcutChip(
                            icon = Icons.Outlined.Group,
                            title = "Groups",
                            onClick = { onNavigate(ScreenDestination.GROUPS) }
                        )
                    }
                    item {
                        HubShortcutChip(
                            icon = Icons.Outlined.Storefront,
                            title = "Marketplace",
                            onClick = { onNavigate(ScreenDestination.MARKETPLACE) }
                        )
                    }
                    item {
                        HubShortcutChip(
                            icon = Icons.Outlined.Event,
                            title = "Events",
                            onClick = { onNavigate(ScreenDestination.EVENTS) }
                        )
                    }
                    item {
                        HubShortcutChip(
                            icon = Icons.Outlined.Bookmark,
                            title = "Saved",
                            onClick = { onNavigate(ScreenDestination.SAVED) }
                        )
                    }
                }
            }

            // Free Fire Arena Featured Banner Card in Feed
            item {
                Card(
                    onClick = { onNavigate(ScreenDestination.FREE_FIRE) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                        .testTag("feed_freefire_banner"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, androidx.compose.ui.graphics.Color(0xFFFF6D00).copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = androidx.compose.ui.graphics.Color(0xFFFF6D00),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("🔥", fontSize = 24.sp)
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "FREE FIRE BATTLE ARENA",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                                    color = androidx.compose.ui.graphics.Color(0xFFFF6D00)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = androidx.compose.ui.graphics.Color(0xFFDC2626)
                                ) {
                                    Text(
                                        text = "LIVE",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = androidx.compose.ui.graphics.Color.White,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Survive Bermuda, recruit squads & push rank!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = { onNavigate(ScreenDestination.FREE_FIRE) },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = androidx.compose.ui.graphics.Color(0xFFFF6D00)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("Play", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Feed Category Tabs: For You, Following, Trending, Friends
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val tabs = listOf("For You", "Following", "Trending", "Friends")
                    tabs.forEach { tab ->
                        PillBadge(
                            text = tab,
                            isSelected = activeFeedTab == tab,
                            onClick = { onTabSelected(tab) }
                        )
                    }
                }
            }

            // Posts stream
            if (filteredPosts.isEmpty()) {
                item {
                    EmptyStateView(
                        icon = Icons.Outlined.DynamicFeed,
                        title = "No posts in this feed yet",
                        description = "Be the first to share an update with your community!",
                        actionText = "Create Post",
                        onActionClick = onCreatePostClick
                    )
                }
            } else {
                items(filteredPosts, key = { it.id }) { post ->
                    PostCard(
                        post = post,
                        onReaction = { reaction -> onReaction(post.id, reaction) },
                        onCommentClick = { onOpenComments(post.id) },
                        onShareClick = {
                            onSharePost(post.id)
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "${post.authorName} on Dolphin 🐬 Book:\n\n${post.content}"
                                )
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share post"))
                        },
                        onSaveClick = {
                            onSavePost(post.id)
                            onShowMessage(
                                if (post.isSaved) "Removed from Saved" else "Saved to your bookmarks",
                                null,
                                null
                            )
                        },
                        onVotePoll = { optionIdx -> onVotePoll(post.id, optionIdx) },
                        onAuthorClick = { onNavigate(ScreenDestination.PROFILE) },
                        isOwnPost = post.authorId == currentUser?.id,
                        onCopyLinkClick = {
                            clipboardManager.setText(
                                AnnotatedString("https://dolphinbook.app/post/${post.id}")
                            )
                            onShowMessage("Post link copied!", null, null)
                        },
                        onHideClick = {
                            onHidePost(post.id)
                            onShowMessage("Post hidden from feed", "Undo") {
                                onUnhidePost(post.id)
                            }
                        },
                        onDeleteClick = {
                            onDeletePost(post.id)
                            onShowMessage("Post deleted", null, null)
                        },
                        summaryText = postSummaries[post.id],
                        isSummarizing = summarizingPostId == post.id,
                        onSummarizeClick = { onSummarizePost(post) },
                        onDismissSummary = { onDismissSummary(post.id) }
                    )
                }
            }
        }

        // Comments Bottom Sheet
        if (activeCommentsPostId != null) {
            val commentsList by commentsFlowProvider(activeCommentsPostId).collectAsState(initial = emptyList())
            var commentInput by remember { mutableStateOf("") }

            ModalBottomSheet(
                onDismissRequest = onCloseComments,
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 24.dp)
                ) {
                    Text(
                        text = "Comments (${commentsList.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Comments list
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .heightIn(max = 350.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (commentsList.isEmpty()) {
                            item {
                                Text(
                                    text = "No comments yet. Start the conversation!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(vertical = 16.dp)
                                )
                            }
                        } else {
                            items(commentsList) { comment ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    SocialAvatar(
                                        imageUrl = comment.authorAvatar,
                                        displayName = comment.authorName,
                                        size = 36.dp
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .background(
                                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                                RoundedCornerShape(12.dp)
                                            )
                                            .padding(10.dp)
                                    ) {
                                        Text(
                                            text = comment.authorName,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = comment.content,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Comment input bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = commentInput,
                            onValueChange = { commentInput = it },
                            placeholder = { Text("Write a comment...") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(24.dp),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                if (commentInput.isNotBlank()) {
                                    onAddComment(activeCommentsPostId, commentInput)
                                    commentInput = ""
                                }
                            }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .background(MaterialTheme.colorScheme.primary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Send comment",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HubShortcutChip(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = title, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}
