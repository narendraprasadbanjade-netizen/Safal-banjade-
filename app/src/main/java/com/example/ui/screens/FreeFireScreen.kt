package com.example.ui.screens

import android.os.Build
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.ClaimedRewardEntity
import com.example.data.local.FreeFireMatchEntity
import com.example.data.local.FreeFireSquadEntity
import com.example.data.local.FreeFireStatsEntity
import com.example.data.local.FreeFireWeaponEntity
import com.example.data.local.UserEntity
import com.example.ui.components.SocialAvatar
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class BattleState {
    LOBBY,
    DROPPING,
    COMBAT,
    BOOYAH,
    DEFEAT
}

data class FFCharacter(
    val id: String,
    val name: String,
    val title: String,
    val skillName: String,
    val skillDesc: String,
    val iconEmoji: String,
    val avatarUrl: String
)

data class FFWeapon(
    val name: String,
    val type: String,
    val damage: Int,
    val fireRate: String,
    val icon: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FreeFireScreen(
    currentUser: UserEntity?,
    stats: FreeFireStatsEntity?,
    squads: List<FreeFireSquadEntity>,
    matches: List<FreeFireMatchEntity> = emptyList(),
    weapons: List<FreeFireWeaponEntity> = emptyList(),
    claimedRewards: List<ClaimedRewardEntity> = emptyList(),
    onBack: () -> Unit,
    onMatchCompleted: (kills: Int, headshots: Int, isBooyah: Boolean, zone: String, weaponName: String, characterName: String) -> Unit,
    onUpgradeWeapon: (FreeFireWeaponEntity, (String) -> Unit) -> Unit = { _, _ -> },
    onRedeemCode: (String, (Boolean, String) -> Unit) -> Unit = { _, _ -> },
    onClaimDailyReward: (DailyRewardDef, (Boolean, String) -> Unit) -> Unit = { _, _ -> },
    onToggleJoinSquad: (FreeFireSquadEntity) -> Unit,
    onCreateSquad: (title: String, mode: String, rankReq: String, micReq: Boolean) -> Unit,
    onShareBooyahToFeed: (kills: Int, rank: String, matchMode: String) -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    var selectedTab by remember { mutableStateOf(0) } // 0: Play Arena, 1: Squads & Guilds, 2: Streams, 3: Redeem
    val tabs = listOf("Play Arena", "Squads", "Live Streams", "Armory & Rewards")

    // State for Create Squad Dialog
    var showCreateSquadDialog by remember { mutableStateOf(false) }

    // Redeem code / feedback state
    var redeemCodeInput by remember { mutableStateOf("") }
    var redeemFeedback by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    val safeStats = stats ?: FreeFireStatsEntity()
    val claimedKeys = remember(claimedRewards) { claimedRewards.map { it.rewardKey }.toSet() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "🔥 FREE FIRE",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            ),
                            color = Color(0xFFFF6D00)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFFFFD600),
                            modifier = Modifier.padding(horizontal = 4.dp)
                        ) {
                            Text(
                                text = "ARENA",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                color = Color.Black,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("freefire_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Dolphin 🐬 Book"
                        )
                    }
                },
                actions = {
                    // Diamonds & Gold quick display
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1E293B),
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("💎", fontSize = 12.sp)
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "${safeStats.diamonds}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF38BDF8)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("🪙", fontSize = 12.sp)
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "${safeStats.goldCoins}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFFFFD700)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Player Stats Header Banner
            FreeFireHeroBanner(stats = safeStats)

            // Tabs Selector
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = Color(0xFFFF6D00)
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                }
            }

            // Tab Content
            when (selectedTab) {
                0 -> {
                    FreeFirePlayArena(
                        stats = safeStats,
                        armoryWeapons = weapons,
                        recentMatches = matches,
                        onMatchCompleted = onMatchCompleted,
                        onShareBooyahToFeed = onShareBooyahToFeed
                    )
                }
                1 -> {
                    FreeFireSquadsTab(
                        squads = squads,
                        onToggleJoinSquad = onToggleJoinSquad,
                        onCreateSquadClick = { showCreateSquadDialog = true }
                    )
                }
                2 -> {
                    FreeFireStreamsTab()
                }
                3 -> {
                    FreeFireRedeemTab(
                        redeemCode = redeemCodeInput,
                        onCodeChange = { redeemCodeInput = it },
                        feedback = redeemFeedback,
                        claimedKeys = claimedKeys,
                        armoryWeapons = weapons,
                        goldBalance = safeStats.goldCoins,
                        onUpgradeWeapon = { weapon ->
                            onUpgradeWeapon(weapon) { msg ->
                                redeemFeedback = !msg.startsWith("Need") to msg
                                coroutineScope.launch {
                                    delay(3500)
                                    redeemFeedback = null
                                }
                            }
                        },
                        onClaimDaily = { reward ->
                            onClaimDailyReward(reward) { ok, msg ->
                                redeemFeedback = ok to msg
                                coroutineScope.launch {
                                    delay(3500)
                                    redeemFeedback = null
                                }
                            }
                        },
                        onClaimCode = {
                            onRedeemCode(redeemCodeInput) { ok, msg ->
                                redeemFeedback = ok to msg
                                if (ok) redeemCodeInput = ""
                                coroutineScope.launch {
                                    delay(4000)
                                    redeemFeedback = null
                                }
                            }
                        }
                    )
                }
            }
        }
    }

    // Dialog for creating squad recruitment
    if (showCreateSquadDialog) {
        CreateSquadDialog(
            onDismiss = { showCreateSquadDialog = false },
            onCreate = { title, mode, rankReq, micReq ->
                onCreateSquad(title, mode, rankReq, micReq)
                showCreateSquadDialog = false
            }
        )
    }
}

@Composable
fun FreeFireHeroBanner(stats: FreeFireStatsEntity) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Background image with gradient scrim
            Image(
                painter = painterResource(id = R.drawable.free_fire_banner),
                contentDescription = "Free Fire Banner",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.90f),
                                Color.Black.copy(alpha = 0.70f),
                                Color.Transparent
                            )
                        )
                    )
            )

            // Content
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Rank icon badge
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFFF6D00),
                    border = BorderStroke(2.dp, Color(0xFFFFD600)),
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = when (stats.rank) {
                                "Grandmaster" -> "👑"
                                "Heroic" -> "🏆"
                                "Diamond" -> "💎"
                                "Platinum" -> "⭐"
                                else -> "🔥"
                            },
                            fontSize = 26.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stats.inGameName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = Color(0xFFFF6D00).copy(alpha = 0.3f),
                            border = BorderStroke(1.dp, Color(0xFFFF6D00))
                        ) {
                            Text(
                                text = "Lv.${stats.level}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFFFF9E80),
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                    }

                    Text(
                        text = "${stats.rank} (${stats.rankPoints} pts) • Guild: ${stats.guildName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFCBD5E1)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Booyahs: ${stats.booyahCount}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = Color(0xFFFFD600)
                        )
                        Text(
                            text = "Kills: ${stats.totalKills}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = Color(0xFFFF5252)
                        )
                        Text(
                            text = "HS Rate: ${stats.headshotRate}%",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = Color(0xFF40C4FF)
                        )
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// Interactive Play Arena: Battle Royale Survival Mini-Game
// -------------------------------------------------------------
@Composable
fun FreeFirePlayArena(
    stats: FreeFireStatsEntity,
    armoryWeapons: List<FreeFireWeaponEntity> = emptyList(),
    recentMatches: List<FreeFireMatchEntity> = emptyList(),
    onMatchCompleted: (kills: Int, headshots: Int, isBooyah: Boolean, zone: String, weaponName: String, characterName: String) -> Unit,
    onShareBooyahToFeed: (kills: Int, rank: String, matchMode: String) -> Unit
) {
    val characters = remember {
        listOf(
            FFCharacter(
                "alok", "DJ Alok", "Beat Survivor", "Drop the Beat",
                "Creates a 5m aura that restores 15 HP/sec for 10 sec", "🎧",
                "https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?auto=format&fit=crop&w=400&q=80"
            ),
            FFCharacter(
                "chrono", "Chrono", "Time Lord", "Time Turner",
                "Deploys a force field that blocks 600 damage", "⚡",
                "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=400&q=80"
            ),
            FFCharacter(
                "kelly", "Kelly", "Swift Striker", "Dash",
                "Increases sprint speed by 10% and instant damage", "🏃‍♀️",
                "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=400&q=80"
            ),
            FFCharacter(
                "hayato", "Hayato", "Samurai Edge", "Bushido",
                "Max HP loss boosts armor penetration by 30%", "🗡️",
                "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=400&q=80"
            )
        )
    }

    val weapons = remember(armoryWeapons) {
        if (armoryWeapons.isNotEmpty()) {
            armoryWeapons.map { w ->
                FFWeapon(w.name, "Lv.${w.level} ${w.type}", w.effectiveDamage, w.fireRate, w.icon)
            }
        } else {
            listOf(
                FFWeapon("MP40", "SMG", 38, "Ultra Fast", "🔫"),
                FFWeapon("AK47", "AR", 62, "High Damage", "💥"),
                FFWeapon("AWM", "Sniper", 150, "One-Shot Crit", "🎯"),
                FFWeapon("Katana", "Melee", 85, "Close Combat", "⚔️")
            )
        }
    }

    val zones = remember {
        listOf("Clock Tower", "Peak", "Factory", "Pochinok", "Bimasakti Strip", "Mill")
    }

    var selectedCharacter by remember { mutableStateOf(characters[0]) }
    var selectedWeaponName by remember { mutableStateOf(weapons[0].name) }
    val selectedWeapon = weapons.firstOrNull { it.name == selectedWeaponName } ?: weapons[0]
    var selectedZone by remember { mutableStateOf(zones[0]) }

    var battleState by remember { mutableStateOf(BattleState.LOBBY) }

    // In-game battle parameters
    var playerHp by remember { mutableIntStateOf(200) }
    val maxHp = 200
    var playerArmor by remember { mutableIntStateOf(100) }
    var glooWalls by remember { mutableIntStateOf(3) }
    var isGlooWallActive by remember { mutableStateOf(false) }
    var medkits by remember { mutableIntStateOf(2) }
    var skillActive by remember { mutableStateOf(false) }

    var aliveCount by remember { mutableIntStateOf(50) }
    var matchKills by remember { mutableIntStateOf(0) }
    var matchHeadshots by remember { mutableIntStateOf(0) }
    var targetHp by remember { mutableIntStateOf(100) }
    var targetOffset by remember { mutableFloatStateOf(0f) }
    var targetDistance by remember { mutableIntStateOf(45) }
    var combatMessage by remember { mutableStateOf("Enemy spotted! Aim and fire!") }
    var safeZoneTimer by remember { mutableIntStateOf(30) }

    val coroutineScope = rememberCoroutineScope()

    // Zone timer effect when in combat
    LaunchedEffect(battleState) {
        if (battleState == BattleState.COMBAT) {
            safeZoneTimer = 35
            while (battleState == BattleState.COMBAT && safeZoneTimer > 0) {
                delay(1000)
                safeZoneTimer--
                if (safeZoneTimer == 15) {
                    combatMessage = "⚠️ SAFE ZONE SHRINKING! Electric storm closing in!"
                }
            }
        }
    }

    // Auto-enemy fire loop when in combat
    LaunchedEffect(battleState, isGlooWallActive) {
        if (battleState == BattleState.COMBAT) {
            while (battleState == BattleState.COMBAT && playerHp > 0) {
                delay(2200)
                if (battleState != BattleState.COMBAT) break
                if (isGlooWallActive) {
                    combatMessage = "🛡️ Enemy bullet absorbed by Gloo Wall!"
                } else {
                    val incomingDamage = Random.nextInt(15, 30)
                    if (playerArmor > 0) {
                        playerArmor = maxOf(0, playerArmor - incomingDamage)
                        playerHp = maxOf(0, playerHp - (incomingDamage / 2))
                    } else {
                        playerHp = maxOf(0, playerHp - incomingDamage)
                    }
                    combatMessage = "💥 Hit taken! -$incomingDamage HP! Use Gloo Wall or Medkit!"
                    if (playerHp <= 0) {
                        battleState = BattleState.DEFEAT
                        onMatchCompleted(matchKills, matchHeadshots, false, selectedZone, selectedWeapon.name, selectedCharacter.name)
                    }
                }
            }
        }
    }

    when (battleState) {
        BattleState.LOBBY -> {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "SELECT YOUR SURVIVOR",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(characters) { char ->
                            val isSelected = selectedCharacter.id == char.id
                            Card(
                                onClick = { selectedCharacter = char },
                                modifier = Modifier
                                    .width(140.dp)
                                    .testTag("char_${char.id}"),
                                shape = RoundedCornerShape(14.dp),
                                border = if (isSelected) BorderStroke(2.dp, Color(0xFFFF6D00)) else null,
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) Color(0xFFFF6D00).copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF334155)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(char.iconEmoji, fontSize = 28.sp)
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = char.name,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 1
                                    )
                                    Text(
                                        text = char.skillName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFFF6D00),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "CHOOSE PRIMARY WEAPON",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(weapons) { weapon ->
                            val isSelected = selectedWeapon.name == weapon.name
                            Card(
                                onClick = { selectedWeaponName = weapon.name },
                                modifier = Modifier.width(130.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = if (isSelected) BorderStroke(2.dp, Color(0xFFFF6D00)) else null,
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) Color(0xFFFF6D00).copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(weapon.icon, fontSize = 26.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = weapon.name,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = "DMG ${weapon.damage}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFFF5252)
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "DROP LOCATION (BERMUDA MAP)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(zones) { zone ->
                            val isSelected = selectedZone == zone
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedZone = zone },
                                label = { Text("📍 $zone") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFFFF6D00),
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }

                // Start Match Big Action Button
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            // Reset battle
                            playerHp = maxHp
                            playerArmor = 100
                            glooWalls = 3
                            medkits = 2
                            isGlooWallActive = false
                            skillActive = false
                            aliveCount = 50
                            matchKills = 0
                            matchHeadshots = 0
                            targetHp = 100
                            battleState = BattleState.DROPPING
                            coroutineScope.launch {
                                delay(2200)
                                battleState = BattleState.COMBAT
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("start_match_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFF6D00)
                        )
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🔥", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "DROP INTO BATTLE ROYALE",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.sp
                                ),
                                color = Color.White
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Recent Match History Section inside Lobby
                if (recentMatches.isNotEmpty()) {
                    item {
                        Text(
                            text = "RECENT MATCH HISTORY",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    items(recentMatches.take(5), key = { it.id }) { match ->
                        FreeFireMatchHistoryRow(match = match)
                    }
                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }

        BattleState.DROPPING -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0B0F19)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text("🪂", fontSize = 64.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "DROPPING ONTO $selectedZone!",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                        color = Color(0xFFFFD600)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "50 Survivors left in aircraft • Deploying parachute...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF94A3B8)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    CircularProgressIndicator(color = Color(0xFFFF6D00))
                }
            }
        }

        BattleState.COMBAT -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0F172A))
                    .padding(14.dp)
            ) {
                // Battle HUD Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Alive Counter
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF1E293B),
                        border = BorderStroke(1.dp, Color(0xFF334155))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("👥", fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Alive: $aliveCount",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }

                    // Kills Counter
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFFF5252).copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, Color(0xFFFF5252))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("💀", fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Kills: $matchKills",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFFFF5252)
                            )
                        }
                    }

                    // Safe Zone Timer
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF0284C7).copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, Color(0xFF0284C7))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("⏱️", fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${safeZoneTimer}s",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF38BDF8)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Combat Arena Window
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    border = BorderStroke(1.dp, if (isGlooWallActive) Color(0xFF38BDF8) else Color(0xFF334155))
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Battlefield visual background
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Enemy target box
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color.Black.copy(alpha = 0.5f),
                                    modifier = Modifier.padding(bottom = 6.dp)
                                ) {
                                    Text(
                                        text = "TARGET: Enemy Survivor ($targetDistance m)",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color(0xFFFF5252),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }

                                // Target HP Bar
                                LinearProgressIndicator(
                                    progress = { targetHp / 100f },
                                    modifier = Modifier
                                        .width(160.dp)
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = Color(0xFFFF5252),
                                    trackColor = Color(0xFF475569)
                                )

                                Spacer(modifier = Modifier.height(18.dp))

                                // Target Avatar
                                Box(
                                    modifier = Modifier
                                        .size(76.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFDC2626).copy(alpha = 0.2f))
                                        .border(2.dp, Color(0xFFFF5252), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("🎯", fontSize = 36.sp)
                                }
                            }

                            // Dynamic combat notification banner
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color.Black.copy(alpha = 0.6f),
                                modifier = Modifier.padding(horizontal = 8.dp)
                            ) {
                                Text(
                                    text = combatMessage,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                    color = Color(0xFFFFD600),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }

                            // Gloo Wall Shield Active Notification
                            if (isGlooWallActive) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(0xFF0284C7).copy(alpha = 0.3f),
                                    border = BorderStroke(1.5.dp, Color(0xFF38BDF8))
                                ) {
                                    Text(
                                        text = "🛡️ GLOO WALL ACTIVE: BLOCKS ALL DAMAGE",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                                        color = Color(0xFF38BDF8),
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Player Health & Armor Bars
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "❤️ HP: $playerHp / $maxHp",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFFFF5252)
                        )
                        Text(
                            text = "🛡️ Vest Lv3: $playerArmor%",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF38BDF8)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    LinearProgressIndicator(
                        progress = { playerHp / maxHp.toFloat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = Color(0xFFFF5252),
                        trackColor = Color(0xFF334155)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Tactical Action Controls: Gloo Wall, Medkit, Character Skill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Gloo Wall Button
                    OutlinedButton(
                        onClick = {
                            if (glooWalls > 0 && !isGlooWallActive) {
                                glooWalls--
                                isGlooWallActive = true
                                coroutineScope.launch {
                                    delay(4000)
                                    isGlooWallActive = false
                                }
                            }
                        },
                        enabled = glooWalls > 0 && !isGlooWallActive,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFF38BDF8)
                        )
                    ) {
                        Text("🛡️ Gloo ($glooWalls)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    // Medkit Button
                    OutlinedButton(
                        onClick = {
                            if (medkits > 0 && playerHp < maxHp) {
                                medkits--
                                playerHp = minOf(maxHp, playerHp + 75)
                                combatMessage = "🩹 Medkit applied! +75 HP restored."
                            }
                        },
                        enabled = medkits > 0 && playerHp < maxHp,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFF4ADE80)
                        )
                    ) {
                        Text("🩹 Medkit ($medkits)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    // Character Skill Button (e.g. Alok Aura)
                    Button(
                        onClick = {
                            if (!skillActive) {
                                skillActive = true
                                playerHp = minOf(maxHp, playerHp + 50)
                                combatMessage = "✨ ${selectedCharacter.skillName} activated! +50 HP & Speed Boost!"
                                coroutineScope.launch {
                                    delay(8000)
                                    skillActive = false
                                }
                            }
                        },
                        enabled = !skillActive,
                        modifier = Modifier.weight(1.2f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFF6D00)
                        )
                    ) {
                        Text(
                            text = if (skillActive) "Cooldown..." else "⚡ ${selectedCharacter.name}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Primary Shoot & Fire Trigger
                Button(
                    onClick = {
                        val isHeadshot = Random.nextInt(100) < 35
                        val damage = if (isHeadshot) selectedWeapon.damage * 2 else selectedWeapon.damage
                        targetHp = maxOf(0, targetHp - damage)

                        if (isHeadshot) {
                            matchHeadshots++
                            combatMessage = "💥 HEADSHOT! Critical hit -$damage DMG with ${selectedWeapon.name}!"
                        } else {
                            combatMessage = "🎯 Hit! -$damage DMG with ${selectedWeapon.name}!"
                        }

                        if (targetHp <= 0) {
                            matchKills++
                            aliveCount = maxOf(1, aliveCount - Random.nextInt(4, 9))

                            if (aliveCount <= 1) {
                                // BOOYAH VICTORY!
                                battleState = BattleState.BOOYAH
                                onMatchCompleted(matchKills, matchHeadshots, true, selectedZone, selectedWeapon.name, selectedCharacter.name)
                            } else {
                                targetHp = 100
                                targetDistance = Random.nextInt(20, 80)
                                combatMessage = "💀 Opponent eliminated! Next challenger approaching!"
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .testTag("fire_weapon_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFDC2626)
                    )
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🎯", fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "FIRE ${selectedWeapon.name}",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            ),
                            color = Color.White
                        )
                    }
                }
            }
        }

        BattleState.BOOYAH -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0F172A))
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    border = BorderStroke(2.dp, Color(0xFFFFD600))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🏆", fontSize = 56.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "BOOYAH!",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 2.sp
                            ),
                            color = Color(0xFFFFD600)
                        )
                        Text(
                            text = "#1 SURVIVOR • $selectedZone",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFFFF9E80)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Match Results Table
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF0F172A)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Eliminations", color = Color(0xFF94A3B8))
                                    Text("$matchKills Kills (💀)", fontWeight = FontWeight.Bold, color = Color.White)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Headshot Count", color = Color(0xFF94A3B8))
                                    Text("$matchHeadshots Headshots (🎯)", fontWeight = FontWeight.Bold, color = Color.White)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Rank Score", color = Color(0xFF94A3B8))
                                    Text("+${45 + matchKills * 5} pts (Rank UP)", fontWeight = FontWeight.Bold, color = Color(0xFF4ADE80))
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Bounty Rewards", color = Color(0xFF94A3B8))
                                    Text("+100 💎  +500 🪙", fontWeight = FontWeight.Bold, color = Color(0xFFFFD600))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Share to Dolphin 🐬 Book Feed Button
                        Button(
                            onClick = {
                                onShareBooyahToFeed(matchKills, stats.rank, "Bermuda Battle Royale")
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("share_booyah_feed_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Share, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Share Booyah to Dolphin 🐬 Book", fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Return to Lobby Button
                        OutlinedButton(
                            onClick = { battleState = BattleState.LOBBY },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Return to Arena Lobby")
                        }
                    }
                }
            }
        }

        BattleState.DEFEAT -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0F172A))
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    border = BorderStroke(1.dp, Color(0xFFFF5252))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("💀", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "ELIMINATED",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                            color = Color(0xFFFF5252)
                        )
                        Text(
                            text = "Ranked #$aliveCount • Kills: $matchKills",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF94A3B8)
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = { battleState = BattleState.LOBBY },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6D00))
                        ) {
                            Text("Try Again (Lobby)", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// Free Fire Squads & Guilds Tab
// -------------------------------------------------------------
@Composable
fun FreeFireSquadsTab(
    squads: List<FreeFireSquadEntity>,
    onToggleJoinSquad: (FreeFireSquadEntity) -> Unit,
    onCreateSquadClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ACTIVE SQUADS & RECRUITMENT",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Team up with fellow Dolphin 🐬 Book players for Ranked BR",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = onCreateSquadClick,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6D00)),
                    modifier = Modifier.testTag("create_squad_button")
                ) {
                    Text("+ Squad", fontWeight = FontWeight.Bold)
                }
            }
        }

        if (squads.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🎮", fontSize = 36.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No active squads currently", fontWeight = FontWeight.Bold)
                        Text("Be the first to create a squad recruitment post!", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        } else {
            items(squads) { squad ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("squad_${squad.id}"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (squad.isJoined) Color(0xFFFF6D00).copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (squad.isJoined) Color(0xFFFF6D00) else MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SocialAvatar(
                                imageUrl = squad.leaderAvatar,
                                displayName = squad.leaderName,
                                size = 42.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = squad.title,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Leader: ${squad.leaderName} • ${squad.mode}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            // Join / Leave Button
                            Button(
                                onClick = { onToggleJoinSquad(squad) },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (squad.isJoined) MaterialTheme.colorScheme.error else Color(0xFFFF6D00)
                                ),
                                modifier = Modifier.testTag("join_squad_${squad.id}")
                            ) {
                                Text(
                                    text = if (squad.isJoined) "Leave" else "Join",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SuggestionChip(
                                onClick = {},
                                label = { Text("Members: ${squad.currentMembers}/${squad.maxMembers}") }
                            )
                            SuggestionChip(
                                onClick = {},
                                label = { Text("Rank: ${squad.rankRequired}+") }
                            )
                            if (squad.micRequired) {
                                SuggestionChip(
                                    onClick = {},
                                    label = { Text("🎙️ Mic ON") }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// Free Fire Live Streams Tab
// -------------------------------------------------------------
@Composable
fun FreeFireStreamsTab() {
    var reactionCount by remember { mutableIntStateOf(1420) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "FEATURED TOURNAMENT BROADCAST",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Main Live Stream Featured Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
            ) {
                Column {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.free_fire_banner),
                            contentDescription = "Stream Preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                        )

                        // LIVE tag
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFFDC2626),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "LIVE",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                    color = Color.White
                                )
                            }
                        }

                        // Viewers Counter
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color.Black.copy(alpha = 0.6f),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                        ) {
                            Text(
                                text = "👀 184.2K watching",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Free Fire World Championship - Grand Finals Day 3 (Map: Bermuda / Purgatory)",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Official Free Fire Esports broadcast • 12 top squads competing for the Trophy",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF94A3B8)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Interactive Chat Reactions row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("🔥", "🏆", "👏", "⚡").forEach { emoji ->
                                    IconButton(
                                        onClick = { reactionCount++ },
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(Color(0xFF1E293B), CircleShape)
                                    ) {
                                        Text(emoji, fontSize = 16.sp)
                                    }
                                }
                            }

                            Text(
                                text = "❤️ $reactionCount cheers",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFFFFD600)
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "COMMUNITY CREATOR STREAMS",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
        }

        // List of creator streams
        items(
            listOf(
                Triple("Nobru Gaming", "Solo vs Squad Road to Grandmaster 🔥", "42K"),
                Triple("Aura_Clutch", "Clash Squad 1v4 Insane Highlights 🎯", "18K"),
                Triple("Viper_FF", "New Alok Ability Guide & Gameplay ⚡", "9.5K")
            )
        ) { stream ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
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
                            .clip(CircleShape)
                            .background(Color(0xFFFF6D00).copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🎮", fontSize = 24.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stream.second,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${stream.first} • 👀 ${stream.third} viewers",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// Free Fire Redeem Codes & Shop Tab
// -------------------------------------------------------------
@Composable
fun FreeFireRedeemTab(
    redeemCode: String,
    onCodeChange: (String) -> Unit,
    feedback: Pair<Boolean, String>?,
    claimedKeys: Set<String> = emptySet(),
    armoryWeapons: List<FreeFireWeaponEntity> = emptyList(),
    goldBalance: Int = 0,
    onUpgradeWeapon: (FreeFireWeaponEntity) -> Unit = {},
    onClaimDaily: (DailyRewardDef) -> Unit = {},
    onClaimCode: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (armoryWeapons.isNotEmpty()) {
            item {
                Text(
                    text = "WEAPON ARMORY UPGRADES",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Spend gold coins to permanently boost damage in Battle Royale",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            items(armoryWeapons, key = { it.name }) { weapon ->
                FreeFireWeaponArmoryCard(
                    weapon = weapon,
                    goldBalance = goldBalance,
                    onUpgrade = onUpgradeWeapon
                )
            }
        }

        item {
            Text(
                text = "FREE FIRE REWARD REDEMPTION",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Enter Gift or Event Code",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Valid codes: FFBOOYAH2026, FREEFIRE777, BOOYAHPRO",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = redeemCode,
                        onValueChange = onCodeChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("redeem_code_input"),
                        placeholder = { Text("e.g. FFBOOYAH2026") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = onClaimCode,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("claim_code_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6D00))
                    ) {
                        Text("REDEEM CODE", fontWeight = FontWeight.Bold)
                    }

                    if (feedback != null) {
                        val (isSuccess, message) = feedback
                        val accentColor = if (isSuccess) Color(0xFF22C55E) else MaterialTheme.colorScheme.error
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = accentColor.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, accentColor),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = message,
                                color = accentColor,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "DAILY LOGIN REWARDS",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Tap any unclaimed reward card to add diamonds & gold instantly",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            FreeFireDailyRewardsRow(
                claimedKeys = claimedKeys,
                onClaimDay = onClaimDaily
            )
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

// -------------------------------------------------------------
// Create Squad Recruitment Dialog
// -------------------------------------------------------------
@Composable
fun CreateSquadDialog(
    onDismiss: () -> Unit,
    onCreate: (title: String, mode: String, rankReq: String, micReq: Boolean) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedMode by remember { mutableStateOf("BR Ranked (Bermuda)") }
    var selectedRank by remember { mutableStateOf("Diamond") }
    var micRequired by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Squad Recruitment") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Squad Title / Objective") },
                    placeholder = { Text("e.g. Grandmaster Push • Need Rusher") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Game Mode", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("BR Ranked", "Clash Squad").forEach { m ->
                        FilterChip(
                            selected = selectedMode.startsWith(m),
                            onClick = { selectedMode = m },
                            label = { Text(m) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Mic Required", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = micRequired, onCheckedChange = { micRequired = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onCreate(title, selectedMode, selectedRank, micRequired)
                    }
                },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6D00))
            ) {
                Text("Post Squad")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
