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
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.CharacterDef
import com.example.data.GameConfig
import com.example.data.GameModeId
import com.example.data.SkillId
import com.example.game.GameViewModel
import kotlinx.coroutines.delay
import kotlin.random.Random

/**
 * 6) โหมดจับผิดตารางเรียน / กฎประจำห้อง
 * จำตาราง 4 วินาที -> หาช่องที่ถูกสลับหรือผิดกฎให้ทัน!
 */
@Composable
fun ScheduleSpotterGame(
    vm: GameViewModel,
    character: CharacterDef,
    isPractice: Boolean,
    onRequestExit: () -> Unit
) {
    val totalRounds = 5
    var round by remember { mutableIntStateOf(1) }
    var isMemorizePhase by remember { mutableStateOf(true) }
    var phaseTimeMs by remember { mutableLongStateOf(4000L) }
    var score by remember { mutableIntStateOf(0) }
    var hearts by remember { mutableIntStateOf(3) }
    var shieldReady by remember { mutableStateOf(character.skillId == SkillId.HEART_SHIELD) }
    var combo by remember { mutableIntStateOf(if (character.skillId == SkillId.HEAD_START) 2 else 0) }
    var maxCombo by remember { mutableIntStateOf(combo) }
    var boardIndex by remember { mutableIntStateOf(0) }
    var boardsOrder by remember { mutableStateOf(GameConfig.SCHEDULE_BOARDS.shuffled()) }
    var wrongCellIndex by remember { mutableIntStateOf(Random.nextInt(6)) }
    var feedback by remember { mutableStateOf("จำตารางเรียนด้านล่างให้แม่น!") }
    var finished by remember { mutableStateOf(false) }

    val board = boardsOrder[boardIndex % boardsOrder.size]
    val showAugustHint = character.skillId == SkillId.SPOTTER_HINT && !isMemorizePhase && (round == 1 || phaseTimeMs <= 5500L)

    fun finishRound() {
        if (finished) return
        finished = true
        vm.recordGameFinished(
            mode = GameModeId.SCHEDULE_SPOTTER,
            rawScore = score,
            timeMs = round * 10_000L,
            maxCombo = maxCombo,
            heartsLeft = hearts,
            maxHearts = 3,
            isPractice = isPractice,
            skillNote = if (character.skillId == SkillId.SPOTTER_HINT) "ออกัส เรดาร์จับผิดไฮไลต์จุดเปลี่ยน!" else null
        )
    }

    fun nextRound() {
        if (round >= totalRounds) {
            finishRound()
            return
        }
        round++
        boardIndex++
        wrongCellIndex = Random.nextInt(6)
        isMemorizePhase = true
        phaseTimeMs = 4000L
        feedback = "จำตารางรอบที่ $round ให้ดี!"
    }

    LaunchedEffect(round, isMemorizePhase, finished) {
        while (!finished && phaseTimeMs > 0L) {
            delay(100L)
            phaseTimeMs = (phaseTimeMs - 100L).coerceAtLeast(0L)
            if (phaseTimeMs <= 0L) {
                if (isMemorizePhase) {
                    isMemorizePhase = false
                    phaseTimeMs = 8000L
                    feedback = "แตะช่องที่เปลี่ยนไปจากเดิม!"
                } else {
                    combo = 0
                    if (!isPractice && !shieldReady) {
                        hearts = (hearts - 1).coerceAtLeast(0)
                        vm.sound.playHeartLost()
                        if (hearts <= 0) {
                            finishRound()
                            break
                        }
                    } else if (shieldReady) {
                        shieldReady = false
                        vm.sound.playShieldSave()
                    }
                    nextRound()
                    break
                }
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ArcadeTopHud(
            mode = GameModeId.SCHEDULE_SPOTTER,
            character = character,
            hearts = hearts,
            shieldReady = shieldReady,
            isPractice = isPractice,
            timerText = "${(phaseTimeMs / 1000f).let { String.format("%.1f", it) }} วิ",
            scoreText = "$score แต้ม",
            combo = combo,
            extraBadge = "รอบ $round/$totalRounds",
            onExit = onRequestExit
        )
        LinearProgressIndicator(
            progress = {
                val total = if (isMemorizePhase) 4000f else 8000f
                (phaseTimeMs / total).coerceIn(0f, 1f)
            },
            color = if (isMemorizePhase) Color(0xFF00D2FF) else Color(0xFF7B61FF),
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (isMemorizePhase) Color(0xFF00D2FF).copy(alpha = 0.16f) else Color(0xFF7B61FF).copy(alpha = 0.2f),
                border = BorderStroke(1.5.dp, if (isMemorizePhase) Color(0xFF00D2FF) else Color(0xFF7B61FF)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(12.dp)
                ) {
                    Text(
                        text = board.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (showAugustHint) "🔎 เรดาร์ออกัสกำลังชี้จุดผิด!" else feedback,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (showAugustHint) Color(0xFFFFB703) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            val displayedCells = if (isMemorizePhase) {
                board.cells
            } else {
                board.cells.mapIndexed { idx, original ->
                    if (idx == wrongCellIndex) board.swappedAlternatives[idx] ?: original else original
                }
            }
            val rows = displayedCells.chunked(2)
            rows.forEachIndexed { rIdx, pair ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                ) {
                    pair.forEachIndexed { cIdx, text ->
                        val cellIndex = rIdx * 2 + cIdx
                        val isHinted = showAugustHint && cellIndex == wrongCellIndex
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (isHinted) Color(0xFFFFB703).copy(alpha = 0.25f) else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                width = if (isHinted) 3.dp else 1.5.dp,
                                color = if (isHinted) Color(0xFFFFB703) else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 84.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable(enabled = !isMemorizePhase && !finished) {
                                    if (cellIndex == wrongCellIndex) {
                                        combo++
                                        if (combo > maxCombo) maxCombo = combo
                                        val speedBonus = (phaseTimeMs / 400L).toInt()
                                        val gain = 40 + speedBonus + (combo * 5)
                                        score += gain
                                        feedback = "🎯 ตาไวมาก! +$gain"
                                        vm.sound.playCombo(combo)
                                        nextRound()
                                    } else {
                                        combo = 0
                                        if (isPractice) {
                                            feedback = "ไม่ใช่ช่องนั้นนะ ลองดูใหม่!"
                                            vm.sound.playWrong()
                                        } else if (shieldReady) {
                                            shieldReady = false
                                            feedback = "🛡️ โล่เตฟานช่วยกันพลาด!"
                                            vm.sound.playShieldSave()
                                        } else {
                                            hearts = (hearts - 1).coerceAtLeast(0)
                                            feedback = "ผิดช่อง! เสียหัวใจ"
                                            vm.sound.playHeartLost()
                                            if (hearts <= 0) finishRound()
                                        }
                                    }
                                }
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Text(
                                    text = text,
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
