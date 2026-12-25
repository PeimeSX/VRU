package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.GameConfig
import com.example.data.GameModeId
import com.example.data.PlayerSaveData
import com.example.game.AppScreen
import com.example.game.GameViewModel
import com.example.share.ShareCardGenerator
import com.example.ui.components.ConsoleTileButton
import com.example.ui.components.FramedAvatar
import com.example.ui.components.JoyConDividerBar
import com.example.ui.theme.LocalConsoleAccents
import com.example.ui.theme.SwitchGold

@Composable
fun HomeScreen(
    vm: GameViewModel,
    save: PlayerSaveData,
    modifier: Modifier = Modifier
) {
    val accents = LocalConsoleAccents.current
    val char = GameConfig.characterById(save.selectedCharacterId)
    val rank = GameConfig.rankForXp(save.totalRankXp)
    val nextRank = GameConfig.nextRankAfter(save.totalRankXp)
    val dmTemplate = GameConfig.DAILY_MISSION_POOL.firstOrNull { it.id == save.dailyMission.missionId }
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_hero_classroom) else null

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 600.dp
        val columns = if (isWide) 3 else 2

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // --- Header: Profile + Quick Sound / Haptic toggles ---
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(28.dp))
                            .testTag("profile_pill")
                            .clickable { vm.openProfileEditor() }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            FramedAvatar(emoji = save.avatarEmoji, size = 44.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = save.nickname.ifBlank { "ตั้งชื่อเล่นก่อนเล่น" },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${rank.badgeEmoji} ${rank.title} • 🪙 ${save.coins}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accents.mutedText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Quick Sound Toggle
                    Surface(
                        shape = CircleShape,
                        color = if (save.soundEnabled) accents.rightNeon.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.5.dp, if (save.soundEnabled) accents.rightNeon else MaterialTheme.colorScheme.outline)
                    ) {
                        IconButton(
                            onClick = { vm.toggleSound() },
                            modifier = Modifier.testTag("toggle_sound_button")
                        ) {
                            Icon(
                                imageVector = if (save.soundEnabled) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
                                contentDescription = if (save.soundEnabled) "ปิดเสียง" else "เปิดเสียง",
                                tint = if (save.soundEnabled) accents.rightNeon else accents.mutedText
                            )
                        }
                    }

                    // Quick Haptic Toggle
                    Surface(
                        shape = CircleShape,
                        color = if (save.hapticEnabled) accents.leftNeon.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.5.dp, if (save.hapticEnabled) accents.leftNeon else MaterialTheme.colorScheme.outline)
                    ) {
                        IconButton(
                            onClick = { vm.toggleHaptic() },
                            modifier = Modifier.testTag("toggle_haptic_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Vibration,
                                contentDescription = if (save.hapticEnabled) "ปิดสั่น" else "เปิดสั่น",
                                tint = if (save.hapticEnabled) accents.leftNeon else accents.mutedText
                            )
                        }
                    }
                }
            }

            // --- Switch Hero Banner ---
            item {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = Color(0xFF141722),
                    border = BorderStroke(
                        2.dp,
                        Brush.horizontalGradient(listOf(accents.leftNeon, accents.rightNeon))
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (isWide) 185.dp else 160.dp)
                    ) {
                        AsyncImage(
                            model = R.drawable.img_hero_classroom,
                            contentDescription = "แบนเนอร์ห้อง ป.6/1 สาธิต VRU",
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0x33000000), Color(0xDF10131C))
                                    )
                                )
                        )
                        Column(
                            verticalArrangement = Arrangement.Bottom,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = accents.leftNeon
                                ) {
                                    Text(
                                        text = "OFFLINE APK",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = accents.rightNeon
                                ) {
                                    Text(
                                        text = "สถิติสูงสุด ${save.globalHighScore}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF06202B),
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "ห้อง ป.6/1 สาธิต VRU",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "ตัวละครตอนนี้: ${char.avatarEmoji} ${char.nameTh} (${char.title})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFE2E8F0)
                            )
                        }
                    }
                }
            }

            // --- Compact Quick Row: Character, Rank, Shop, Settings ---
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    QuickHubChip(
                        icon = { Icon(Icons.Filled.Groups, null, tint = accents.leftNeon, modifier = Modifier.size(18.dp)) },
                        label = "13 ตัวละคร",
                        accent = accents.leftNeon,
                        modifier = Modifier.weight(1f).testTag("hub_characters"),
                        onClick = { vm.navigateTo(AppScreen.Characters) }
                    )
                    QuickHubChip(
                        icon = { Icon(Icons.Filled.EmojiEvents, null, tint = SwitchGold, modifier = Modifier.size(18.dp)) },
                        label = "แรงก์/สถิติ",
                        accent = SwitchGold,
                        modifier = Modifier.weight(1f).testTag("hub_rank"),
                        onClick = { vm.navigateTo(AppScreen.RankMissions) }
                    )
                    QuickHubChip(
                        icon = { Icon(Icons.Filled.Storefront, null, tint = accents.rightNeon, modifier = Modifier.size(18.dp)) },
                        label = "ตรา/ร้านค้า",
                        accent = accents.rightNeon,
                        modifier = Modifier.weight(1f).testTag("hub_shop"),
                        onClick = { vm.navigateTo(AppScreen.CollectionShop) }
                    )
                    QuickHubChip(
                        icon = { Icon(Icons.Filled.Settings, null, tint = accents.mutedText, modifier = Modifier.size(18.dp)) },
                        label = "เซฟ/ตั้งค่า",
                        accent = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.weight(1f).testTag("hub_settings"),
                        onClick = { vm.navigateTo(AppScreen.Settings) }
                    )
                }
            }

            // --- Daily Mission Strip ---
            if (dmTemplate != null) {
                item {
                    val prog = save.dailyMission.progress.coerceAtMost(dmTemplate.goalCount)
                    val done = prog >= dmTemplate.goalCount
                    val needXp = nextRank?.let { it.minXp - save.totalRankXp } ?: 0
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.5.dp,
                            if (done && !save.dailyMission.claimed) SwitchGold else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable {
                                if (done && !save.dailyMission.claimed) vm.claimDailyMission()
                                else vm.navigateTo(AppScreen.RankMissions)
                            }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "📅 ภารกิจวันนี้: ${dmTemplate.title}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = when {
                                        save.dailyMission.claimed -> "รับแล้ว ✓"
                                        done -> "แตะรับรางวัล!"
                                        else -> "$prog/${dmTemplate.goalCount}"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (done) SwitchGold else accents.rightNeon
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { prog / dmTemplate.goalCount.toFloat() },
                                color = if (done) SwitchGold else accents.rightNeon,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (nextRank != null) "ขาดอีก $needXp XP ถึงยศ ${nextRank.badgeEmoji} ${nextRank.title}"
                                else "คุณขึ้นถึงยศสูงสุด ตำนานสาธิต VRU แล้ว!",
                                style = MaterialTheme.typography.labelSmall,
                                color = accents.mutedText
                            )
                        }
                    }
                }
            }

            // --- Game Modes Grid (Nintendo Switch Large Clear Buttons) ---
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "เลือกโหมดเกม (${GameModeId.entries.size} โหมด)",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(12.dp))
                    JoyConDividerBar(modifier = Modifier.weight(1f))
                }
            }

            val rows = GameModeId.entries.chunked(columns)
            items(rows.size) { rowIndex ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    rows[rowIndex].forEachIndexed { colIdx, mode ->
                        val record = save.modeRecords[mode.name]
                        val tileAccent = when {
                            (rowIndex + colIdx) % 2 == 0 -> mode.primaryColor
                            else -> mode.primaryColor
                        }
                        val bestText = when {
                            record == null || record.playCount == 0 -> "ยังไม่เคยเล่น"
                            mode.isSpeedRun && record.bestTimeMs > 0L -> "ไวสุด ${ShareCardGenerator.formatTimeMs(record.bestTimeMs)}"
                            else -> "สูงสุด ${record.highScore}"
                        }
                        ConsoleTileButton(
                            onClick = { vm.launchMode(mode) },
                            accentColor = tileAccent,
                            testTag = "mode_${mode.name.lowercase()}",
                            modifier = Modifier.weight(1f)
                        ) {
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(mode.emoji, fontSize = 28.sp)
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = tileAccent.copy(alpha = 0.2f)
                                    ) {
                                        Text(
                                            text = mode.shortTag,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = tileAccent,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = mode.titleTh,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = mode.subtitleTh,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accents.mutedText,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = bestText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (record != null && record.playCount > 0) SwitchGold else accents.mutedText,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    if (rows[rowIndex].size < columns) {
                        repeat(columns - rows[rowIndex].size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun QuickHubChip(
    icon: @Composable () -> Unit,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.55f)),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
        ) {
            icon()
            Spacer(Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
