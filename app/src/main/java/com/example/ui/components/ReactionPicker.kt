package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class ReactionItem(
    val type: String,
    val emoji: String,
    val label: String
)

val AvailableReactions = listOf(
    ReactionItem("LIKE", "👍", "Like"),
    ReactionItem("LOVE", "❤️", "Love"),
    ReactionItem("HAHA", "😆", "Haha"),
    ReactionItem("WOW", "😮", "Wow"),
    ReactionItem("SAD", "😢", "Sad"),
    ReactionItem("ANGRY", "😡", "Angry")
)

@Composable
fun ReactionPickerPopup(
    isVisible: Boolean,
    onReactionSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically()
    ) {
        Surface(
            modifier = modifier
                .shadow(12.dp, RoundedCornerShape(32.dp)),
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AvailableReactions.forEach { reaction ->
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clickable { onReactionSelected(reaction.type) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = reaction.emoji,
                            fontSize = 24.sp
                        )
                    }
                }
            }
        }
    }
}
