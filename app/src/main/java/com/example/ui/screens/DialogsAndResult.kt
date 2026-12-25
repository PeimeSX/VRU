package com.example.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.CharacterDef
import com.example.data.GameConfig
import com.example.data.GameModeId
import com.example.data.GameResultSummary
import com.example.data.PlayerSaveData
import com.example.share.ShareCardGenerator
import com.example.ui.components.ConfettiOverlay
import com.example.ui.components.FramedAvatar
import com.example.ui.components.HeartsBar
import com.example.ui.theme.LocalConsoleAccents
import com.example.ui.theme.SwitchGold

/**
 * หน้าต่างตั้งชื่อเล่นและไอคอนประจำตัว (Local Login ในเครื่อง)
 */
@Composable
fun ProfileSetupDialog(
    save: PlayerSaveData,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var name by remember(save.nickname) { mutableStateOf(save.nickname) }
    var emoji by remember(save.avatarEmoji) { mutableStateOf(save.avatarEmoji) }
    var charId by remember(save.selectedCharacterId) { mutableStateOf(save.selectedCharacterId) }
    val accents = LocalConsoleAccents.current
    val unlockedChars = GameConfig.CHARACTERS.filter { it.id in save.unlockedCardIds }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(2.dp, accents.rightNeon),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                FramedAvatar(emoji = emoji, size = 64.dp)
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "โปรไฟล์ห้อง ป.6/1",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "ตั้งชื่อเล่นและไอคอนเพื่อแสดงคู่คะแนนสูงสุด",
                    style = MaterialTheme.typography.bodyMedium,
                    color = accents.mutedText,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 16) name = it },
                    label = { Text("ชื่อเล่นในเครื่อง") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_name_input")
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "เลือกไอคอนประจำตัว",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(Modifier.height(6.dp))
                GameConfig.AVATAR_ICONS.chunked(4).forEach { row ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        row.forEach { icon ->
                            val selected = emoji == icon
                            Surface(
                                shape = CircleShape,
                                color = if (selected) accents.rightNeon.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) accents.rightNeon else Color.Transparent),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(CircleShape)
                                    .clickable { emoji = icon }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(icon, fontSize = 22.sp)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "ตัวละครเริ่มต้น",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(Modifier.height(6.dp))
                unlockedChars.chunked(2).forEach { pair ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        pair.forEach { c ->
                            val sel = c.id == charId
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (sel) c.accentColor.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(if (sel) 2.dp else 1.dp, if (sel) c.accentColor else Color.Transparent),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { charId = c.id }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(8.dp)
                                ) {
                                    Text(c.avatarEmoji, fontSize = 18.sp)
                                    Spacer(Modifier.width(6.dp))
                                    Text(c.nameTh, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(6.dp))
                }
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = { onSave(name, emoji, charId) },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accents.leftNeon),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("profile_save_button")
                ) {
                    Text("บันทึกโปรไฟล์ & ลุยเลย!", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

/**
 * หน้าต่างเลือกด่านสำหรับโหมดซ้อม (Practice Mode — ไม่หักหัวใจ)
 */
@Composable
fun PracticePickerDialog(
    onDismiss: () -> Unit,
    onPickMode: (GameModeId) -> Unit
) {
    val practiceModes = GameModeId.entries.filter { it.isPracticeAvailable }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("🎯 เลือกด่านที่อยากซ้อม") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("โหมดซ้อมจะไม่หักหัวใจ ใช้ฝึกจังหวะก่อนลงสนามจริงได้เต็มที่")
                practiceModes.forEach { m ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.2.dp, m.primaryColor.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onPickMode(m) }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Text(m.emoji, fontSize = 22.sp)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(m.titleTh, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                Text(m.subtitleTh, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("ปิด") }
        }
    )
}

/**
 * หน้าต่างตั้งชื่อผู้เล่น 2 คนสำหรับ Pass & Play
 */
@Composable
fun PassPlaySetupDialog(
    defaultP1: String,
    onDismiss: () -> Unit,
    onStart: (String, String) -> Unit
) {
    var p1 by remember { mutableStateOf(defaultP1.ifBlank { "ผู้เล่น 1" }) }
    var p2 by remember { mutableStateOf("ผู้เล่น 2") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("🎮 ดวล 2 คน (เครื่องเดียว)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("ผลัดกันตอบคำถาม 30 วินาที แข่งทำคะแนนให้แซงอีกฝั่ง!")
                OutlinedTextField(
                    value = p1,
                    onValueChange = { if (it.length <= 12) p1 = it },
                    label = { Text("🔴 ผู้เล่น 1") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = p2,
                    onValueChange = { if (it.length <= 12) p2 = it },
                    label = { Text("🔵 ผู้เล่น 2") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onStart(p1, p2) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC4899))
            ) {
                Text("เริ่มดวล!", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("ยกเลิก") }
        }
    )
}

/**
 * หน้าต่างสรุปผลหลังจบด่าน พร้อม Confetti (เฉพาะตอนทำถึงเกณฑ์/ผ่านด่าน) และปุ่มแชร์การ์ดภาพ
 */
@Composable
fun ResultOverlay(
    result: GameResultSummary,
    character: CharacterDef,
    onReplay: () -> Unit,
    onHome: () -> Unit,
    onShare: (Context) -> Boolean
) {
    val context = LocalContext.current
    val accents = LocalConsoleAccents.current
    val showConfetti = result.passedTarget

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xC80C0E14))
            .padding(18.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(2.5.dp, if (result.passedTarget) SwitchGold else accents.leftNeon),
            shadowElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp)
            ) {
                Text(
                    text = when {
                        result.isPassAndPlay -> when {
                            result.p1Score > result.p2Score -> "🏆 ${result.p1Name} ชนะ!"
                            result.p2Score > result.p1Score -> "🏆 ${result.p2Name} ชนะ!"
                            else -> "🤝 เสมอกันสุดมันส์!"
                        }
                        result.passedTarget -> "🎉 ผ่านเกณฑ์แล้ว!"
                        else -> "💪 ลองอีกนิดนะ!"
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    color = if (result.passedTarget) SwitchGold else accents.leftNeon,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                if (result.isNewRecord) {
                    Spacer(Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = accents.leftNeon.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = "★ สถิติใหม่ประจำโหมด! ★",
                            style = MaterialTheme.typography.labelLarge,
                            color = accents.leftNeon,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                val mainDisplay = when {
                    result.isPassAndPlay -> "${result.p1Score} : ${result.p2Score}"
                    result.mode.isSpeedRun -> ShareCardGenerator.formatTimeMs(result.timeMs)
                    else -> "${result.score}"
                }
                val mainCaption = when {
                    result.isPassAndPlay -> "${result.p1Name} VS ${result.p2Name}"
                    result.mode.isSpeedRun -> "เวลาที่ใช้ (รวมโทษพลาด)"
                    else -> "คะแนนรวม"
                }
                Text(
                    text = mainDisplay,
                    style = MaterialTheme.typography.displayLarge,
                    fontSize = 48.sp,
                    color = SwitchGold,
                    fontWeight = FontWeight.Bold
                )
                Text(mainCaption, style = MaterialTheme.typography.bodyMedium, color = accents.mutedText)
                Spacer(Modifier.height(12.dp))
                HeartsBar(hearts = result.heartsLeft, maxHearts = result.maxHearts, infinite = result.isPractice)
                Spacer(Modifier.height(12.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    StatChip(label = "คอมโบสูงสุด", value = "x${result.maxCombo}", modifier = Modifier.weight(1f))
                    StatChip(label = "รับ XP", value = "+${result.xpGained}", modifier = Modifier.weight(1f))
                    StatChip(label = "เหรียญ", value = "+${result.coinsGained}", modifier = Modifier.weight(1f))
                }
                if (result.skillBonusNote != null) {
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = character.accentColor.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = "${character.avatarEmoji} ${result.skillBonusNote}",
                            style = MaterialTheme.typography.labelLarge,
                            color = character.accentColor,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }
                if (result.newRank.level > result.oldRank.level) {
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SwitchGold.copy(alpha = 0.2f),
                        border = BorderStroke(1.5.dp, SwitchGold),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "⬆️ เลื่อนขั้นเป็น ${result.newRank.badgeEmoji} ${result.newRank.title}!",
                            style = MaterialTheme.typography.titleMedium,
                            color = SwitchGold,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = onReplay,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accents.leftNeon),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                ) {
                    Icon(Icons.Filled.Replay, null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("เล่นอีกครั้ง", fontWeight = FontWeight.Bold, color = Color.White)
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = {
                            val ok = onShare(context)
                            if (!ok) {
                                Toast.makeText(context, "ไม่สามารถสร้างการ์ดภาพได้", Toast.LENGTH_SHORT).show()
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Filled.Share, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("แชร์รูป", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onHome,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Filled.Home, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("หน้าแรก", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        ConfettiOverlay(active = showConfetti)
    }
}

@Composable
private fun StatChip(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
