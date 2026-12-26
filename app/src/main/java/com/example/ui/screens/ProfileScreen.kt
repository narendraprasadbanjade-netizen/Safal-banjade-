package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import android.content.Intent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.local.PostEntity
import com.example.data.local.UserEntity
import com.example.ui.components.EmptyStateView
import com.example.ui.components.PostCard
import com.example.ui.components.SocialAvatar

@Composable
fun ProfileScreen(
    currentUser: UserEntity?,
    userPosts: List<PostEntity>,
    savedPosts: List<PostEntity>,
    isDarkMode: Boolean,
    onToggleDarkMode: () -> Unit,
    selectedAccentIndex: Int,
    onSelectAccent: (Int) -> Unit,
    onUpdateProfile: (name: String, bio: String, location: String, website: String) -> Unit,
    onReaction: (postId: String, reaction: String) -> Unit,
    onSavePost: (postId: String) -> Unit,
    onOpenComments: (String) -> Unit,
    onVotePoll: (postId: String, optionIndex: Int) -> Unit,
    onSharePost: (String) -> Unit = {},
    onDeletePost: (String) -> Unit = {},
    initialTab: Int = 0,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val user = currentUser ?: return
    var selectedTab by remember(initialTab) { mutableStateOf(initialTab) } // 0: Posts, 1: Saved, 2: About & Settings
    var showEditDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("profile_screen"),
        contentPadding = PaddingValues(bottom = 90.dp)
    ) {
        // Cover and Avatar
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
            ) {
                AsyncImage(
                    model = user.coverUrl,
                    contentDescription = "Cover Image",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    contentScale = ContentScale.Crop
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(94.dp)
                            .border(3.dp, MaterialTheme.colorScheme.surface, CircleShape)
                            .clip(CircleShape)
                    ) {
                        SocialAvatar(
                            imageUrl = user.avatarUrl,
                            displayName = user.displayName,
                            size = 94.dp
                        )
                    }
                }
            }
        }

        // Profile details
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = user.displayName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                    if (user.isVerified) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Verified",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Text(
                    text = "@${user.username}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = user.bio,
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Location & Website
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = user.location,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Icon(
                        imageVector = Icons.Outlined.Link,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = user.website,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Stats: Followers, Following, Friends
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .padding(vertical = 10.dp, horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    ProfileStatItem(count = "${user.followersCount}", label = "Followers")
                    ProfileStatItem(count = "${user.followingCount}", label = "Following")
                    ProfileStatItem(count = "${user.friendsCount}", label = "Connections")
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Action buttons: Edit Profile & Share
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { showEditDialog = true },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Edit Profile")
                    }

                    OutlinedButton(
                        onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(
                                    Intent.EXTRA_TEXT,
                                    "Connect with ${user.displayName} (@${user.username}) on Dolphin 🐬 Book!"
                                )
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share profile"))
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(imageVector = Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share")
                    }
                }
            }
        }

        // Tabs: Posts, Saved, About & Settings
        item {
            val tabs = listOf("Posts", "Saved", "Settings")
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal) }
                    )
                }
            }
        }

        // Tab Content
        when (selectedTab) {
            0 -> {
                val myPosts = userPosts.filter { it.authorId == user.id }
                if (myPosts.isEmpty()) {
                    item {
                        EmptyStateView(
                            icon = Icons.Outlined.PostAdd,
                            title = "No posts yet",
                            description = "Share your first update, thought, or photo!"
                        )
                    }
                } else {
                    items(myPosts, key = { it.id }) { post ->
                        PostCard(
                            post = post,
                            onReaction = { r -> onReaction(post.id, r) },
                            onCommentClick = { onOpenComments(post.id) },
                            onShareClick = {
                                onSharePost(post.id)
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "${post.authorName} on Dolphin 🐬 Book:\n\n${post.content}")
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share post"))
                            },
                            onSaveClick = { onSavePost(post.id) },
                            onVotePoll = { opt -> onVotePoll(post.id, opt) },
                            onAuthorClick = {},
                            isOwnPost = true,
                            onDeleteClick = { onDeletePost(post.id) }
                        )
                    }
                }
            }
            1 -> {
                if (savedPosts.isEmpty()) {
                    item {
                        EmptyStateView(
                            icon = Icons.Outlined.BookmarkBorder,
                            title = "No saved posts",
                            description = "Bookmark interesting articles, photos, and discussions to read later."
                        )
                    }
                } else {
                    items(savedPosts, key = { it.id }) { post ->
                        PostCard(
                            post = post,
                            onReaction = { r -> onReaction(post.id, r) },
                            onCommentClick = { onOpenComments(post.id) },
                            onShareClick = {
                                onSharePost(post.id)
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "${post.authorName} on Dolphin 🐬 Book:\n\n${post.content}")
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share post"))
                            },
                            onSaveClick = { onSavePost(post.id) },
                            onVotePoll = { opt -> onVotePoll(post.id, opt) },
                            onAuthorClick = {},
                            isOwnPost = post.authorId == user.id,
                            onDeleteClick = { onDeletePost(post.id) }
                        )
                    }
                }
            }
            2 -> {
                item {
                    SettingsAndThemeSection(
                        isDarkMode = isDarkMode,
                        onToggleDarkMode = onToggleDarkMode,
                        selectedAccentIndex = selectedAccentIndex,
                        onSelectAccent = onSelectAccent
                    )
                }
            }
        }
    }

    // Edit Profile Modal Dialog
    if (showEditDialog) {
        var nameInput by remember { mutableStateOf(user.displayName) }
        var bioInput by remember { mutableStateOf(user.bio) }
        var locationInput by remember { mutableStateOf(user.location) }
        var websiteInput by remember { mutableStateOf(user.website) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit Profile", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Display Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = bioInput,
                        onValueChange = { bioInput = it },
                        label = { Text("Bio") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = locationInput,
                        onValueChange = { locationInput = it },
                        label = { Text("Location") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = websiteInput,
                        onValueChange = { websiteInput = it },
                        label = { Text("Website") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateProfile(nameInput, bioInput, locationInput, websiteInput)
                        showEditDialog = false
                    }
                ) {
                    Text("Save Changes")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun ProfileStatItem(count: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = count, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SettingsAndThemeSection(
    isDarkMode: Boolean,
    onToggleDarkMode: () -> Unit,
    selectedAccentIndex: Int,
    onSelectAccent: (Int) -> Unit
) {
    val accents = listOf(
        Pair(Color(0xFF2563EB), "Electric Blue"),
        Pair(Color(0xFF9333EA), "Royal Violet"),
        Pair(Color(0xFF10B981), "Emerald Green"),
        Pair(Color(0xFFF97316), "Sunset Orange")
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Appearance & Theme", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isDarkMode) Icons.Default.DarkMode else Icons.Default.LightMode,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Dark Mode", fontWeight = FontWeight.Bold)
                        Text(
                            if (isDarkMode) "OLED-friendly dark theme enabled" else "Crisp light theme enabled",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(checked = isDarkMode, onCheckedChange = { onToggleDarkMode() })
            }
        }

        // Custom accent color selection
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("Custom Brand Accent Color", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    accents.forEachIndexed { index, (color, name) ->
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (selectedAccentIndex == index) 3.dp else 0.dp,
                                    color = if (selectedAccentIndex == index) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { onSelectAccent(index) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selectedAccentIndex == index) {
                                Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }

        // Privacy and Security summary
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("Privacy & Security", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Your personal data is encrypted and persistent locally. Control your audience for every post directly when publishing.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
