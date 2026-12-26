package com.example.ui.components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.viewmodel.ScreenDestination

@Composable
fun SocialBottomNavigation(
    currentScreen: ScreenDestination,
    onNavigate: (ScreenDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier.testTag("social_bottom_navigation"),
        windowInsets = WindowInsets.navigationBars,
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp
    ) {
        // Home
        NavigationBarItem(
            selected = currentScreen == ScreenDestination.HOME,
            onClick = { onNavigate(ScreenDestination.HOME) },
            icon = {
                Icon(
                    imageVector = if (currentScreen == ScreenDestination.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                    contentDescription = "Home",
                    modifier = Modifier.size(24.dp)
                )
            },
            label = { Text("Home") },
            modifier = Modifier.testTag("nav_item_home")
        )

        // Explore / Discover
        NavigationBarItem(
            selected = currentScreen == ScreenDestination.EXPLORE,
            onClick = { onNavigate(ScreenDestination.EXPLORE) },
            icon = {
                Icon(
                    imageVector = if (currentScreen == ScreenDestination.EXPLORE) Icons.Filled.Explore else Icons.Outlined.Explore,
                    contentDescription = "Discover",
                    modifier = Modifier.size(24.dp)
                )
            },
            label = { Text("Discover") },
            modifier = Modifier.testTag("nav_item_explore")
        )

        // Create
        NavigationBarItem(
            selected = currentScreen == ScreenDestination.CREATE,
            onClick = { onNavigate(ScreenDestination.CREATE) },
            icon = {
                Icon(
                    imageVector = if (currentScreen == ScreenDestination.CREATE) Icons.Filled.AddCircle else Icons.Outlined.AddCircleOutline,
                    contentDescription = "Create",
                    modifier = Modifier.size(28.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            label = { Text("Create") },
            modifier = Modifier.testTag("nav_item_create")
        )

        // Reels / Short Videos
        NavigationBarItem(
            selected = currentScreen == ScreenDestination.REELS,
            onClick = { onNavigate(ScreenDestination.REELS) },
            icon = {
                Icon(
                    imageVector = if (currentScreen == ScreenDestination.REELS) Icons.Filled.PlayCircleFilled else Icons.Outlined.PlayCircleOutline,
                    contentDescription = "Reels",
                    modifier = Modifier.size(24.dp)
                )
            },
            label = { Text("Reels") },
            modifier = Modifier.testTag("nav_item_reels")
        )

        // Profile
        NavigationBarItem(
            selected = currentScreen == ScreenDestination.PROFILE,
            onClick = { onNavigate(ScreenDestination.PROFILE) },
            icon = {
                Icon(
                    imageVector = if (currentScreen == ScreenDestination.PROFILE) Icons.Filled.Person else Icons.Outlined.Person,
                    contentDescription = "Profile",
                    modifier = Modifier.size(24.dp)
                )
            },
            label = { Text("Profile") },
            modifier = Modifier.testTag("nav_item_profile")
        )
    }
}
