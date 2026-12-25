package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameConfig
import com.example.data.PlayerSaveData
import com.example.game.GameViewModel
import com.example.ui.components.FramedAvatar
import com.example.ui.components.JoyConDividerBar
import com.example.ui.theme.LocalConsoleAccents
import com.example.ui.theme.SwitchGold

@Composable
fun CharacterSelectScreen(
    vm: GameViewModel,
    save: PlayerSaveData,
    modifier: Modifier = Modifier
) {
    BackHandler { vm.goHome() }
    val accents = LocalConsoleAccents.current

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
                Column(modifier = Modifier.weight(1f)) {
                    Text("ตัวละครห้อง ป.6/1 (13 คน)", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        text = "ปลดล็อกแล้ว ${save.unlockedCardIds.size}/${GameConfig.CHARACTERS.size} คน",
                        style = MaterialTheme.typography.labelSmall,
                        color = accents.mutedText
                    )
                }
            }
        }
        JoyConDividerBar()

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(GameConfig.CHARACTERS, key = { it.id }) { c ->
                val unlocked = c.id in save.unlockedCardIds
                val selected = c.id == save.selectedCharacterId
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = if (selected) c.accentColor.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = if (selected) 2.5.dp else 1.5.dp,
                        color = when {
                            selected -> c.accentColor
                            c.isTeacher && unlocked -> SwitchGold
                            else -> MaterialTheme.colorScheme.outline
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(if (unlocked) 1f else 0.72f)
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { vm.selectCharacter(c.id) }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(14.dp)
                    ) {
                        FramedAvatar(
                            emoji = if (unlocked) c.avatarEmoji else "🔒",
                            size = 56.dp,
                            customFrameA = c.accentColor,
                            customFrameB = c.secondaryColor
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${c.nameTh} (${c.nameEn})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                if (c.isTeacher) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = SwitchGold.copy(alpha = 0.25f)
                                    ) {
                                        Text(
                                            text = "ครู",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SwitchGold,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "ฉายา: ${c.title}",
                                style = MaterialTheme.typography.labelLarge,
                                color = c.accentColor
                            )
                            Text(
                                text = if (unlocked) "สกิล: ${c.skillDesc}"
                                else "ปลดล็อกเมื่อคะแนนสูงสุด ≥ ${c.unlockScoreRequired} (หรือ XP ≥ ${c.unlockScoreRequired * 2})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = accents.mutedText
                            )
                            if (unlocked) {
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "\"${c.quote}\"",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accents.mutedText
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        when {
                            selected -> Icon(Icons.Filled.CheckCircle, "เลือกอยู่", tint = c.accentColor)
                            !unlocked -> Icon(Icons.Filled.Lock, "ยังล็อกอยู่", tint = accents.mutedText)
                        }
                    }
                }
            }
        }
    }
}
