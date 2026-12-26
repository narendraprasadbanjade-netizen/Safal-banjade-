package com.example.ui.screens

import android.text.format.DateUtils
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.NotificationEntity
import com.example.ui.components.PillBadge
import com.example.ui.components.SocialAvatar
import com.example.ui.theme.ReactionLove
import com.example.ui.viewmodel.ScreenDestination

@Composable
fun NotificationsScreen(
    notifications: List<NotificationEntity>,
    onMarkAllRead: () -> Unit,
    onNavigate: (ScreenDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf("All", "Social", "Messages", "Groups", "Events")

    val filtered = remember(notifications, selectedCategory) {
        when (selectedCategory) {
            "Social" -> notifications.filter { it.type == "REACTION" || it.type == "COMMENT" || it.type == "FOLLOW" }
            "Messages" -> notifications.filter { it.type == "MESSAGE" }
            "Groups" -> notifications.filter { it.type == "GROUP" }
            "Events" -> notifications.filter { it.type == "EVENT" }
            else -> notifications
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("notifications_screen")
    ) {
        // Header actions
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Notifications",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            TextButton(onClick = onMarkAllRead) {
                Icon(imageVector = Icons.Outlined.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Mark all read", style = MaterialTheme.typography.labelMedium)
            }
        }

        // Category pills
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { cat ->
                PillBadge(
                    text = cat,
                    isSelected = selectedCategory == cat,
                    onClick = { selectedCategory = cat }
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Notifications List
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(filtered, key = { it.id }) { notif ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (notif.type == "MESSAGE") onNavigate(ScreenDestination.MESSAGES)
                            else if (notif.type == "EVENT") onNavigate(ScreenDestination.EVENTS)
                            else onNavigate(ScreenDestination.HOME)
                        },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (!notif.isRead)
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                        else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(contentAlignment = Alignment.BottomEnd) {
                            SocialAvatar(
                                imageUrl = notif.avatarUrl,
                                displayName = notif.title,
                                size = 46.dp
                            )
                            val (badgeIcon, badgeColor) = when (notif.type) {
                                "REACTION" -> Pair(Icons.Default.Favorite, ReactionLove)
                                "COMMENT" -> Pair(Icons.AutoMirrored.Filled.Comment, MaterialTheme.colorScheme.primary)
                                "FOLLOW" -> Pair(Icons.Default.PersonAdd, Color(0xFF10B981))
                                "EVENT" -> Pair(Icons.Default.Event, Color(0xFFF59E0B))
                                else -> Pair(Icons.Default.Notifications, MaterialTheme.colorScheme.primary)
                            }
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .background(badgeColor, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = badgeIcon,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(11.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = notif.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (!notif.isRead) FontWeight.Bold else FontWeight.SemiBold
                            )
                            if (notif.message.isNotBlank()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = notif.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            val timeAgo = DateUtils.getRelativeTimeSpanString(
                                notif.timestamp,
                                System.currentTimeMillis(),
                                DateUtils.MINUTE_IN_MILLIS
                            ).toString()
                            Text(
                                text = timeAgo,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        if (!notif.isRead) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(MaterialTheme.colorScheme.primary, CircleShape)
                            )
                        }
                    }
                }
            }
        }
    }
}
