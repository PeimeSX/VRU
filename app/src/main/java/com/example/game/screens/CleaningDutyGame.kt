package com.example.game.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CharacterDef
import com.example.data.GameConfig
import com.example.data.GameModeId
import com.example.data.SkillId
import com.example.game.GameViewModel
import kotlinx.coroutines.delay

/**
 * 7) มินิเกมส่งเวรทำความสะอาด (ทำตามลำดับให้ไวและเป๊ะ)
 */
@Composable
fun CleaningDutyGame(
    vm: GameViewModel,
    character: CharacterDef,
    isPractice: Boolean,
    onRequestExit: () -> Unit
) {
    val startSeconds = 45 + if (character.skillId == SkillId.EXTRA_TIME) 3 else 0
    val showBonusGuide = character.skillId == SkillId.BONUS_VISION

    var timeLeftMs by remember { mutableLongStateOf(startSeconds * 1000L) }
    var score by remember { mutableIntStateOf(0) }
    var hearts by remember { mutableIntStateOf(3) }
    var shieldReady by remember { mutableStateOf(character.skillId == SkillId.HEART_SHIELD) }
    var combo by remember { mutableIntStateOf(if (character.skillId == SkillId.HEAD_START) 2 else 0) }
    var maxCombo by remember { mutableIntStateOf(combo) }
    var setIdx by remember { mutableIntStateOf(0) }
    var stepIdx by remember { mutableIntStateOf(0) }
    var shuffledButtons by remember { mutableStateOf(GameConfig.CLEANING_SEQUENCES[0].shuffled()) }
    var feedback by remember { mutableStateOf("แตะขั้นตอนเวรเรียงจากซ้ายไปขวา!") }
    var finished by remember { mutableStateOf(false) }

    val currentSequence = GameConfig.CLEANING_SEQUENCES[setIdx % GameConfig.CLEANING_SEQUENCES.size]

    fun finishRound() {
        if (finished) return
        finished = true
        vm.recordGameFinished(
            mode = GameModeId.CLEANING_DUTY,
            rawScore = score,
            timeMs = (startSeconds * 1000L) - timeLeftMs,
            maxCombo = maxCombo,
            heartsLeft = hearts,
            maxHearts = 3,
            isPractice = isPractice,
            skillNote = if (showBonusGuide) "โกลบช่วยเน้นขั้นตอนถัดไป!" else null
        )
    }

    LaunchedEffect(Unit) {
        while (!finished && timeLeftMs > 0L) {
            delay(100L)
            timeLeftMs = (timeLeftMs - 100L).coerceAtLeast(0L)
            if (timeLeftMs <= 0L) finishRound()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ArcadeTopHud(
            mode = GameModeId.CLEANING_DUTY,
            character = character,
            hearts = hearts,
            shieldReady = shieldReady,
            isPractice = isPractice,
            timerText = "${timeLeftMs / 1000L} วิ",
            scoreText = "$score แต้ม",
            combo = combo,
            extraBadge = "เวรชุดที่ ${setIdx + 1}",
            onExit = onRequestExit
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // ลำดับเวรเป้าหมาย
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, Color(0xFF00C9A7)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(14.dp)
                ) {
                    Text(
                        text = feedback,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFF00C9A7),
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        currentSequence.forEachIndexed { i, step ->
                            val done = i < stepIdx
                            val current = i == stepIdx
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = when {
                                    done -> Color(0xFF00C9A7).copy(alpha = 0.25f)
                                    current -> Color(0xFFFFB703).copy(alpha = 0.25f)
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                },
                                border = BorderStroke(
                                    width = if (current) 2.dp else 1.dp,
                                    color = if (current) Color(0xFFFFB703) else Color.Transparent
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp)
                                ) {
                                    Text(if (done) "✅" else step.emoji, fontSize = 18.sp)
                                    Text(
                                        text = "${i + 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    val target = currentSequence.getOrNull(stepIdx)
                    if (target != null) {
                        Text(
                            text = "ต่อไป: ${target.emoji} ${target.label}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            // ปุ่มกดทำเวรแบบสลับตำแหน่ง
            shuffledButtons.chunked(2).forEach { pair ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                ) {
                    pair.forEach { btnStep ->
                        val originalIndex = currentSequence.indexOf(btnStep)
                        val alreadyDone = originalIndex < stepIdx
                        val isTargetGlow = showBonusGuide && originalIndex == stepIdx
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isTargetGlow) Color(0xFFFFB703).copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                width = if (isTargetGlow) 3.dp else 1.5.dp,
                                color = if (isTargetGlow) Color(0xFFFFB703) else Color(0xFF00C9A7).copy(alpha = 0.6f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 84.dp)
                                .alpha(if (alreadyDone) 0.35f else 1f)
                                .clip(RoundedCornerShape(20.dp))
                                .clickable(enabled = !alreadyDone && !finished) {
                                    val expected = currentSequence[stepIdx]
                                    if (btnStep == expected) {
                                        combo++
                                        if (combo > maxCombo) maxCombo = combo
                                        val isFinale = character.skillId == SkillId.FINALE_BOOST && timeLeftMs <= 10_000L
                                        val raw = 20 + (combo.coerceAtMost(8) * 3)
                                        val gain = if (isFinale) (raw * 1.5f).toInt() else raw
                                        score += gain
                                        stepIdx++
                                        vm.sound.playCombo(combo)
                                        if (stepIdx >= currentSequence.size) {
                                            score += 40
                                            setIdx++
                                            stepIdx = 0
                                            shuffledButtons = GameConfig.CLEANING_SEQUENCES[setIdx % GameConfig.CLEANING_SEQUENCES.size].shuffled()
                                            feedback = "✨ ส่งเวรผ่าน! +40 แต้มโบนัส"
                                        } else {
                                            feedback = "สะอาดเป๊ะ! +$gain"
                                        }
                                    } else {
                                        combo = 0
                                        if (isPractice) {
                                            feedback = "ข้ามขั้นตอนนะ! ต้องทำ ${expected.label} ก่อน"
                                            vm.sound.playWrong()
                                        } else if (shieldReady) {
                                            shieldReady = false
                                            feedback = "🛡️ โล่เตฟานกันคอมโบหลุด!"
                                            vm.sound.playShieldSave()
                                        } else {
                                            hearts = (hearts - 1).coerceAtLeast(0)
                                            feedback = "ผิดลำดับ! เสียหัวใจ"
                                            vm.sound.playHeartLost()
                                            if (hearts <= 0) finishRound()
                                        }
                                    }
                                }
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(10.dp)
                            ) {
                                Text(btnStep.emoji, fontSize = 28.sp)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = btnStep.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}
