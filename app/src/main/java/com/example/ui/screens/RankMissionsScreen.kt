package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.GameConfig
import com.example.data.GameModeId
import com.example.data.PlayerSaveData
import com.example.game.GameViewModel
import com.example.share.ShareCardGenerator
import com.example.ui.components.JoyConDividerBar
import com.example.ui.theme.LocalConsoleAccents
import com.example.ui.theme.SwitchGold

@Composable
fun RankMissionsScreen(
    vm: GameViewModel,
    save: PlayerSaveData,
    modifier: Modifier = Modifier
) {
    BackHandler { vm.goHome() }
    val accents = LocalConsoleAccents.current
    val currentRank = GameConfig.rankForXp(save.totalRankXp)
    val nextRank = GameConfig.nextRankAfter(save.totalRankXp)
    val dmTemplate = GameConfig.DAILY_MISSION_POOL.firstOrNull { it.id == save.dailyMission.missionId }
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_trophy_badge) else null

    Column(modifier = modifier.fillMaxSize()) {
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 3.dp) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                IconButton(onClick = { vm.goHome() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "กลับหน้าแรก")
                }
                Text("แรงก์ ภารกิจ และสถิติรายโหมด", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }
        JoyConDividerBar()

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Current Rank Hero Card
            item {
                val baseXp = currentRank.minXp
                val targetXp = nextRank?.minXp ?: currentRank.minXp.coerceAtLeast(1)
                val progress = if (nextRank == null) 1f else ((save.totalRankXp - baseXp).toFloat() / (targetXp - baseXp)).coerceIn(0f, 1f)
                val remaining = nextRank?.let { (it.minXp - save.totalRankXp).coerceAtLeast(0) } ?: 0

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(2.dp, currentRank.color),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        AsyncImage(
                            model = R.drawable.img_trophy_badge,
                            contentDescription = "ตรายศแรงก์",
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(78.dp)
                                .clip(RoundedCornerShape(18.dp))
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${currentRank.badgeEmoji} ${currentRank.title}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = currentRank.color,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "XP รวม: ${save.totalRankXp} แต้ม",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                color = currentRank.color,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (nextRank != null) "ขาดอีก $remaining XP ถึงยศ ${nextRank.title}"
                                else "ครบทุกขั้นแล้ว — ตำนานสาธิต VRU!",
                                style = MaterialTheme.typography.labelSmall,
                                color = accents.mutedText
                            )
                        }
                    }
                }
            }

            // Daily Mission Card
            if (dmTemplate != null) {
                item {
                    val prog = save.dailyMission.progress.coerceAtMost(dmTemplate.goalCount)
                    val readyToClaim = prog >= dmTemplate.goalCount && !save.dailyMission.claimed
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.5.dp, if (readyToClaim) SwitchGold else accents.rightNeon),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("📅 ภารกิจรายวัน", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text(dmTemplate.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "รางวัล: +${dmTemplate.rewardXp} XP • +${dmTemplate.rewardCoins} เหรียญ",
                                style = MaterialTheme.typography.labelSmall,
                                color = SwitchGold
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                LinearProgressIndicator(
                                    progress = { prog / dmTemplate.goalCount.toFloat() },
                                    color = if (readyToClaim) SwitchGold else accents.rightNeon,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(9.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                )
                                Text("$prog/${dmTemplate.goalCount}", fontWeight = FontWeight.Bold)
                            }
                            if (readyToClaim) {
                                Spacer(Modifier.height(10.dp))
                                Button(
                                    onClick = { vm.claimDailyMission() },
                                    colors = ButtonDefaults.buttonColors(containerColor = SwitchGold),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("รับรางวัลภารกิจ!", color = Color(0xFF1F1600), fontWeight = FontWeight.Bold)
                                }
                            } else if (save.dailyMission.claimed) {
                                Spacer(Modifier.height(6.dp))
                                Text("รับรางวัลของวันนี้เรียบร้อยแล้ว ✓", color = Color(0xFF00C9A7), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Rank Roadmap Table
            item {
                Text("📈 ตารางอัปแรงก์ (Rank Roadmap)", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            items(GameConfig.RANKS, key = { it.level }) { tier ->
                val reached = save.totalRankXp >= tier.minXp
                val missing = (tier.minXp - save.totalRankXp).coerceAtLeast(0)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (tier.level == currentRank.level) tier.color.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(if (tier.level == currentRank.level) 2.dp else 1.dp, if (reached) tier.color else MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text(tier.badgeEmoji, fontSize = 26.sp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ขั้น ${tier.level}: ${tier.title}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (reached) tier.color else MaterialTheme.colorScheme.onSurface
                            )
                            Text(tier.perkHint, style = MaterialTheme.typography.labelSmall, color = accents.mutedText)
                        }
                        if (reached) {
                            Icon(Icons.Filled.CheckCircle, "ผ่านแล้ว", tint = tier.color)
                        } else {
                            Column(horizontalAlignment = Alignment.End) {
                                Text("${tier.minXp} XP", style = MaterialTheme.typography.labelLarge)
                                Text("ขาด $missing", style = MaterialTheme.typography.labelSmall, color = accents.leftNeon)
                            }
                        }
                    }
                }
            }

            // Mode Records Table
            item {
                Spacer(Modifier.height(6.dp))
                Text("🏅 สถิติรายโหมด (Mode Records)", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            items(GameModeId.entries.filter { it != GameModeId.PRACTICE }, key = { it.name }) { mode ->
                val rec = save.modeRecords[mode.name]
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text(mode.emoji, fontSize = 24.sp)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(mode.titleTh, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("เล่นแล้ว ${rec?.playCount ?: 0} รอบ", style = MaterialTheme.typography.labelSmall, color = accents.mutedText)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            val bestLabel = if (mode.isSpeedRun) {
                                if ((rec?.bestTimeMs ?: 0L) > 0L) ShareCardGenerator.formatTimeMs(rec!!.bestTimeMs) else "--"
                            } else {
                                "${rec?.highScore ?: 0} แต้ม"
                            }
                            Text(bestLabel, style = MaterialTheme.typography.labelLarge, color = SwitchGold)
                            Text(if (mode.isSpeedRun) "เวลาดีที่สุด" else "คะแนนสูงสุด", style = MaterialTheme.typography.labelSmall, color = accents.mutedText)
                        }
                    }
                }
            }
        }
    }
}
