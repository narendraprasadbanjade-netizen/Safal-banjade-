package com.example.ui.screens

import android.text.format.DateUtils
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.FreeFireMatchEntity
import com.example.data.local.FreeFireWeaponEntity

data class DailyRewardDef(
    val key: String,
    val dayTitle: String,
    val rewardLabel: String,
    val diamonds: Int,
    val gold: Int
)

val FREE_FIRE_DAILY_REWARDS = listOf(
    DailyRewardDef("daily_day_1", "Day 1", "50 💎", diamonds = 50, gold = 0),
    DailyRewardDef("daily_day_2", "Day 2", "250 🪙", diamonds = 0, gold = 250),
    DailyRewardDef("daily_day_3", "Day 3", "75 💎 + 200 🪙", diamonds = 75, gold = 200),
    DailyRewardDef("daily_day_4", "Day 4", "100 💎", diamonds = 100, gold = 0),
    DailyRewardDef("daily_day_5", "Day 5", "150 💎", diamonds = 150, gold = 0),
    DailyRewardDef("daily_day_6", "Day 6", "600 🪙", diamonds = 0, gold = 600),
    DailyRewardDef("daily_day_7", "Day 7", "250 💎 + 500 🪙", diamonds = 250, gold = 500)
)

@Composable
fun FreeFireWeaponArmoryCard(
    weapon: FreeFireWeaponEntity,
    goldBalance: Int,
    onUpgrade: (FreeFireWeaponEntity) -> Unit
) {
    val isMaxed = weapon.level >= weapon.maxLevel
    val canAfford = goldBalance >= weapon.upgradeCost

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("armory_weapon_${weapon.name}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFFF6D00).copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Text(weapon.icon, fontSize = 24.sp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = weapon.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFFFF6D00).copy(alpha = 0.18f)
                    ) {
                        Text(
                            text = "Lv.${weapon.level}/${weapon.maxLevel}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFF6D00),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = "${weapon.type} • DMG ${weapon.effectiveDamage} • ${weapon.fireRate}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { weapon.level / weapon.maxLevel.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = Color(0xFFFF6D00),
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Button(
                onClick = { onUpgrade(weapon) },
                enabled = !isMaxed && canAfford,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isMaxed) MaterialTheme.colorScheme.surfaceVariant else Color(0xFFFF6D00)
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                modifier = Modifier.testTag("upgrade_weapon_${weapon.name}")
            ) {
                Text(
                    text = if (isMaxed) "MAX" else "🪙 ${weapon.upgradeCost}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun FreeFireMatchHistoryRow(match: FreeFireMatchEntity) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ff_match_${match.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.dp,
            if (match.isBooyah) Color(0xFFFFD600).copy(alpha = 0.7f) else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (match.isBooyah) Color(0xFFFFD600).copy(alpha = 0.2f) else Color(0xFFEF4444).copy(alpha = 0.14f),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(if (match.isBooyah) "🏆" else "💀", fontSize = 20.sp)
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (match.isBooyah) "BOOYAH! • ${match.zone}" else "Eliminated • ${match.zone}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (match.isBooyah) Color(0xFFD97706) else MaterialTheme.colorScheme.onSurface
                )
                val timeAgo = DateUtils.getRelativeTimeSpanString(
                    match.playedAt,
                    System.currentTimeMillis(),
                    DateUtils.MINUTE_IN_MILLIS
                ).toString()
                Text(
                    text = "${match.characterName} • ${match.weaponName} • $timeAgo",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${match.kills}K / ${match.headshots}HS",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "+${match.rankPointsDelta} pts",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF16A34A)
                )
            }
        }
    }
}

@Composable
fun FreeFireDailyRewardsRow(
    claimedKeys: Set<String>,
    onClaimDay: (DailyRewardDef) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(FREE_FIRE_DAILY_REWARDS, key = { it.key }) { reward ->
            val isClaimed = reward.key in claimedKeys
            Card(
                onClick = { if (!isClaimed) onClaimDay(reward) },
                enabled = !isClaimed,
                modifier = Modifier
                    .width(108.dp)
                    .testTag("daily_reward_${reward.key}"),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isClaimed) {
                        Color(0xFF22C55E).copy(alpha = 0.14f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    }
                ),
                border = if (isClaimed) BorderStroke(1.dp, Color(0xFF22C55E)) else null
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        reward.dayTitle,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(if (isClaimed) "✅" else "🎁", fontSize = 24.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isClaimed) "Claimed" else reward.rewardLabel,
                        style = MaterialTheme.typography.labelSmall,
                        textAlign = TextAlign.Center,
                        color = if (isClaimed) Color(0xFF15803D) else Color(0xFFFF6D00),
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2
                    )
                }
            }
        }
    }
}
