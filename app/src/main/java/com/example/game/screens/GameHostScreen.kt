package com.example.game.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CharacterDef
import com.example.data.GameModeId
import com.example.data.GameResultSummary
import com.example.game.GameViewModel
import com.example.ui.components.HeartsBar
import com.example.ui.components.JoyConDividerBar
import com.example.ui.screens.ResultOverlay

/**
 * หน้าจอโครงสร้างหลักสำหรับทุกมินิเกม (HUD + Exit confirm + Result Overlay)
 */
@Composable
fun GameHostScreen(
    vm: GameViewModel,
    mode: GameModeId,
    isPractice: Boolean,
    sessionId: Long,
    character: CharacterDef,
    p1Name: String,
    p2Name: String,
    result: GameResultSummary?,
    modifier: Modifier = Modifier
) {
    var confirmExit by remember { mutableStateOf(false) }

    BackHandler {
        if (result != null) vm.goHome() else confirmExit = true
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        key(sessionId, mode, isPractice) {
            when (mode) {
                GameModeId.TIME_ATTACK -> TimeAttackGame(
                    vm = vm,
                    character = character,
                    isPractice = isPractice,
                    onRequestExit = { confirmExit = true }
                )

                GameModeId.SPEED_RUN -> SpeedRunGame(
                    vm = vm,
                    character = character,
                    isPractice = isPractice,
                    onRequestExit = { confirmExit = true }
                )

                GameModeId.FLAGPOLE_PACK -> FlagpolePackGame(
                    vm = vm,
                    character = character,
                    isPractice = isPractice,
                    onRequestExit = { confirmExit = true }
                )

                GameModeId.SCHEDULE_SPOTTER -> ScheduleSpotterGame(
                    vm = vm,
                    character = character,
                    isPractice = isPractice,
                    onRequestExit = { confirmExit = true }
                )

                GameModeId.CLEANING_DUTY -> CleaningDutyGame(
                    vm = vm,
                    character = character,
                    isPractice = isPractice,
                    onRequestExit = { confirmExit = true }
                )

                GameModeId.BOSS_PERIOD -> BossPeriodGame(
                    vm = vm,
                    character = character,
                    isPractice = isPractice,
                    onRequestExit = { confirmExit = true }
                )

                GameModeId.PASS_AND_PLAY -> PassAndPlayGame(
                    vm = vm,
                    character = character,
                    p1Name = p1Name,
                    p2Name = p2Name,
                    onRequestExit = { confirmExit = true }
                )

                GameModeId.PRACTICE -> TimeAttackGame(
                    vm = vm,
                    character = character,
                    isPractice = true,
                    onRequestExit = { confirmExit = true }
                )
            }
        }

        if (result != null) {
            ResultOverlay(
                result = result,
                character = character,
                onReplay = { vm.replayCurrentMode() },
                onHome = { vm.goHome() },
                onShare = { ctx -> vm.shareLastResult(ctx) }
            )
        }
    }

    if (confirmExit) {
        AlertDialog(
            onDismissRequest = { confirmExit = false },
            title = { Text("ออกจากด่านนี้หรือไม่?") },
            text = { Text("ความคืบหน้าของรอบนี้จะยังไม่ถูกบันทึก") },
            confirmButton = {
                Button(
                    onClick = {
                        confirmExit = false
                        vm.goHome()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF3B5C))
                ) {
                    Text("ออกเลย")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmExit = false }) {
                    Text("เล่นต่อ")
                }
            }
        )
    }
}

@Composable
fun ArcadeTopHud(
    mode: GameModeId,
    character: CharacterDef,
    hearts: Int,
    shieldReady: Boolean,
    isPractice: Boolean,
    timerText: String,
    scoreText: String,
    combo: Int,
    onExit: () -> Unit,
    extraBadge: String? = null
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(
                        onClick = onExit,
                        modifier = Modifier.testTag("game_exit_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "ออกจากเกม"
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${mode.emoji} ${mode.titleTh}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${character.avatarEmoji} ${character.nameTh} • ${character.title}",
                            style = MaterialTheme.typography.labelSmall,
                            color = character.accentColor
                        )
                    }
                    HeartsBar(
                        hearts = hearts,
                        maxHearts = 3,
                        shieldReady = shieldReady,
                        infinite = isPractice
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = timerText,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFF00D2FF),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    if (extraBadge != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFFFB703).copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, Color(0xFFFFB703))
                        ) {
                            Text(
                                text = extraBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFFB703),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    } else if (combo >= 2) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFFF3B5C).copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, Color(0xFFFF3B5C))
                        ) {
                            Text(
                                text = "COMBO x$combo",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFF3B5C),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = scoreText,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFFFB703),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
        JoyConDividerBar()
    }
}
