package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.ScreenDestination

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SocialTopBar(
    currentScreen: ScreenDestination,
    unreadNotificationsCount: Int,
    unreadMessagesCount: Int,
    isDarkMode: Boolean,
    onToggleDarkMode: () -> Unit,
    onNavigate: (ScreenDestination) -> Unit
) {
    TopAppBar(
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onNavigate(ScreenDestination.HOME) }
            ) {
                Text(
                    text = "Dolphin 🐬 Book",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.5).sp
                    ),
                    maxLines = 1,
                    softWrap = false,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        actions = {
            // Free Fire Gaming Arena
            IconButton(
                onClick = { onNavigate(ScreenDestination.FREE_FIRE) },
                modifier = Modifier.testTag("topbar_freefire_button")
            ) {
                BadgedBox(
                    badge = {
                        Badge(
                            containerColor = Color(0xFFFF6D00),
                            contentColor = Color.White
                        ) {
                            Text("FF", fontWeight = FontWeight.Black, fontSize = 9.sp)
                        }
                    }
                ) {
                    Icon(
                        imageVector = if (currentScreen == ScreenDestination.FREE_FIRE) Icons.Filled.SportsEsports else Icons.Outlined.SportsEsports,
                        contentDescription = "Free Fire Gaming Arena",
                        tint = if (currentScreen == ScreenDestination.FREE_FIRE) Color(0xFFFF6D00) else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Search button
            IconButton(
                onClick = { onNavigate(ScreenDestination.EXPLORE) },
                modifier = Modifier.testTag("topbar_search_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }

            // Dark Mode toggle
            IconButton(
                onClick = onToggleDarkMode,
                modifier = Modifier.testTag("topbar_theme_toggle")
            ) {
                Icon(
                    imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                    contentDescription = "Toggle Theme",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }

            // Notifications with badge
            IconButton(
                onClick = { onNavigate(ScreenDestination.NOTIFICATIONS) },
                modifier = Modifier.testTag("topbar_notifications_button")
            ) {
                BadgedBox(
                    badge = {
                        if (unreadNotificationsCount > 0) {
                            Badge(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = Color.White
                            ) {
                                Text("$unreadNotificationsCount")
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = if (currentScreen == ScreenDestination.NOTIFICATIONS) Icons.Filled.Notifications else Icons.Outlined.Notifications,
                        contentDescription = "Notifications",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Messages with badge
            IconButton(
                onClick = { onNavigate(ScreenDestination.MESSAGES) },
                modifier = Modifier.testTag("topbar_messages_button")
            ) {
                BadgedBox(
                    badge = {
                        if (unreadMessagesCount > 0) {
                            Badge(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = Color.White
                            ) {
                                Text("$unreadMessagesCount")
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = if (currentScreen == ScreenDestination.MESSAGES) Icons.AutoMirrored.Filled.Chat else Icons.Outlined.ChatBubbleOutline,
                        contentDescription = "Messages",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            scrolledContainerColor = MaterialTheme.colorScheme.surface
        ),
        windowInsets = WindowInsets.statusBars
    )
}
