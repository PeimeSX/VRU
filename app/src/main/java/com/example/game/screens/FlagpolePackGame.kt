package com.example.game.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CharacterDef
import com.example.data.GameConfig
import com.example.data.GameModeId
import com.example.data.SkillId
import com.example.game.GameViewModel
import kotlinx.coroutines.delay
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.random.Random

private data class ArenaItem(
    val id: Int,
    val label: String,
    val emoji: String,
    val isAllowed: Boolean,
    val isBonus: Boolean,
    val x: Float, // 0.1..0.9
    val y: Float, // 0.1..0.88
    val vx: Float,
    val vy: Float
)

/**
 * 5) มินิเกมเก็บของหน้าเสาธง / ก่อนเข้าแถว (Real 2D Touch Arena)
 */
@Composable
fun FlagpolePackGame(
    vm: GameViewModel,
    character: CharacterDef,
    isPractice: Boolean,
    onRequestExit: () -> Unit
) {
    val startSeconds = 40 + if (character.skillId == SkillId.SPEED_COLLECT) 6 else 0
    val magnetRadius = if (character.skillId == SkillId.MAGNET_SWEEP) 0.17f else 0.0f
    val showBonusGlow = character.skillId == SkillId.BONUS_VISION

    var wave by remember { mutableIntStateOf(1) }
    var timeLeftMs by remember { mutableLongStateOf(startSeconds * 1000L) }
    var score by remember { mutableIntStateOf(0) }
    var hearts by remember { mutableIntStateOf(3) }
    var shieldReady by remember { mutableStateOf(character.skillId == SkillId.HEART_SHIELD) }
    var combo by remember { mutableIntStateOf(if (character.skillId == SkillId.HEAD_START) 2 else 0) }
    var maxCombo by remember { mutableIntStateOf(combo) }
    var feedback by remember { mutableStateOf("แตะเก็บของที่ต้องใช้ • หลบของต้องห้าม!") }
    var finished by remember { mutableStateOf(false) }
    val items = remember { mutableStateListOf<ArenaItem>() }

    fun spawnWave(nextWave: Int) {
        items.clear()
        val goodCount = (4 + nextWave.coerceAtMost(3))
        val badCount = (3 + (nextWave / 2).coerceAtMost(3))
        val goodPick = GameConfig.FLAGPOLE_GOOD_ITEMS.shuffled().take(goodCount)
        val badPick = GameConfig.FLAGPOLE_BAD_ITEMS.shuffled().take(badCount)
        val speedFactor = if (character.skillId == SkillId.SPEED_COLLECT) 0.0085f else 0.011f
        var idCounter = nextWave * 100

        goodPick.forEachIndexed { idx, p ->
            val isBonus = idx == 0
            items.add(
                ArenaItem(
                    id = idCounter++,
                    label = p.label,
                    emoji = if (isBonus) "⭐" else p.emoji,
                    isAllowed = true,
                    isBonus = isBonus,
                    x = 0.14f + Random.nextFloat() * 0.72f,
                    y = 0.16f + Random.nextFloat() * 0.68f,
                    vx = (if (Random.nextBoolean()) 1f else -1f) * speedFactor * (0.7f + Random.nextFloat() * 0.6f),
                    vy = (if (Random.nextBoolean()) 1f else -1f) * speedFactor * (0.7f + Random.nextFloat() * 0.6f)
                )
            )
        }
        badPick.forEach { p ->
            items.add(
                ArenaItem(
                    id = idCounter++,
                    label = p.label,
                    emoji = p.emoji,
                    isAllowed = false,
                    isBonus = false,
                    x = 0.14f + Random.nextFloat() * 0.72f,
                    y = 0.16f + Random.nextFloat() * 0.68f,
                    vx = (if (Random.nextBoolean()) 1f else -1f) * speedFactor * (0.8f + Random.nextFloat() * 0.6f),
                    vy = (if (Random.nextBoolean()) 1f else -1f) * speedFactor * (0.8f + Random.nextFloat() * 0.6f)
                )
            )
        }
    }

    fun finishRound() {
        if (finished) return
        finished = true
        val skillNote = when (character.skillId) {
            SkillId.SPEED_COLLECT -> "เวย์ สายลัดทาง +เวลา 15%"
            SkillId.MAGNET_SWEEP -> "ปังปอนด์ ดูดของใกล้ตัวระยะกว้าง"
            SkillId.BONUS_VISION -> "โกลบ มองเห็นของโบนัสชัดขึ้น"
            else -> null
        }
        vm.recordGameFinished(
            mode = GameModeId.FLAGPOLE_PACK,
            rawScore = score,
            timeMs = (startSeconds * 1000L) - timeLeftMs,
            maxCombo = maxCombo,
            heartsLeft = hearts,
            maxHearts = 3,
            isPractice = isPractice,
            skillNote = skillNote
        )
    }

    LaunchedEffect(Unit) {
        spawnWave(1)
        while (!finished && timeLeftMs > 0L) {
            delay(50L)
            timeLeftMs = (timeLeftMs - 50L).coerceAtLeast(0L)
            for (i in items.indices) {
                val it = items[i]
                var nx = it.x + it.vx
                var ny = it.y + it.vy
                var nvx = it.vx
                var nvy = it.vy
                if (nx < 0.09f || nx > 0.91f) {
                    nvx = -nvx
                    nx = nx.coerceIn(0.09f, 0.91f)
                }
                if (ny < 0.12f || ny > 0.88f) {
                    nvy = -nvy
                    ny = ny.coerceIn(0.12f, 0.88f)
                }
                items[i] = it.copy(x = nx, y = ny, vx = nvx, vy = nvy)
            }
            if (timeLeftMs <= 0L) finishRound()
        }
    }

    val remainingGood = items.count { it.isAllowed }

    Column(modifier = Modifier.fillMaxSize()) {
        ArcadeTopHud(
            mode = GameModeId.FLAGPOLE_PACK,
            character = character,
            hearts = hearts,
            shieldReady = shieldReady,
            isPractice = isPractice,
            timerText = "${timeLeftMs / 1000L} วิ",
            scoreText = "$score แต้ม",
            combo = combo,
            extraBadge = "รอบ $wave • เหลือ $remainingGood",
            onExit = onRequestExit
        )
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = feedback,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp, horizontal = 12.dp)
            )
        }
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(10.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surface)
        ) {
            val density = LocalDensity.current
            val widthPx = with(density) { maxWidth.toPx() }
            val heightPx = with(density) { maxHeight.toPx() }
            val bubbleSize = 72.dp
            val bubblePx = with(density) { bubbleSize.toPx() }

            items.toList().forEach { item ->
                val isHighlightedBonus = item.isBonus && showBonusGlow
                val ringColor = when {
                    !item.isAllowed -> Color(0xFFFF3B5C)
                    item.isBonus -> Color(0xFFFFB703)
                    else -> Color(0xFF00C9A7)
                }
                Surface(
                    shape = CircleShape,
                    color = if (isHighlightedBonus) Color(0xFFFFB703).copy(alpha = 0.28f) else ringColor.copy(alpha = 0.16f),
                    border = BorderStroke(if (isHighlightedBonus) 3.5.dp else 2.dp, ringColor),
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (item.x * widthPx - bubblePx / 2f).roundToInt(),
                                y = (item.y * heightPx - bubblePx / 2f).roundToInt()
                            )
                        }
                        .size(bubbleSize)
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            if (finished) return@clickable
                            if (item.isAllowed) {
                                // สกิล ปังปอนด์: ดูดของดีใกล้ตัวพร้อมกันได้
                                val collected = mutableListOf(item)
                                if (magnetRadius > 0f) {
                                    items.filter { other ->
                                        other.id != item.id && other.isAllowed &&
                                            hypot(other.x - item.x, other.y - item.y) <= magnetRadius
                                    }.forEach { collected.add(it) }
                                }
                                items.removeAll { it in collected }
                                combo += collected.size
                                if (combo > maxCombo) maxCombo = combo
                                val isFinale = character.skillId == SkillId.FINALE_BOOST && timeLeftMs <= 10_000L
                                val rawGain = collected.sumOf { if (it.isBonus) 45 else 20 } + (combo.coerceAtMost(6) * 2)
                                val gain = if (isFinale) (rawGain * 1.5f).toInt() else rawGain
                                score += gain
                                feedback = if (collected.size > 1) "🧲 ดูดเรียบ ${collected.size} ชิ้น! +$gain"
                                else if (item.isBonus) "⭐ ของโบนัส! +$gain"
                                else "เก็บ ${item.label} +$gain"
                                vm.sound.playCombo(combo)
                                if (items.none { it.isAllowed }) {
                                    wave++
                                    score += 35
                                    feedback = "🎉 ขึ้นรอบ $wave (+35 แต้ม!)"
                                    spawnWave(wave)
                                }
                            } else {
                                items.remove(item)
                                combo = 0
                                if (isPractice) {
                                    feedback = "อุ๊ย! ${item.label} ห้ามเก็บ (โหมดซ้อม)"
                                    vm.sound.playWrong()
                                } else if (shieldReady) {
                                    shieldReady = false
                                    feedback = "🛡️ โล่เตฟานกัน ${item.label}!"
                                    vm.sound.playShieldSave()
                                } else {
                                    hearts = (hearts - 1).coerceAtLeast(0)
                                    feedback = "โดนของต้องห้าม: ${item.label}!"
                                    vm.sound.playHeartLost()
                                    if (hearts <= 0) finishRound()
                                }
                            }
                        }
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(4.dp)
                    ) {
                        Text(item.emoji, fontSize = 24.sp)
                        Text(
                            text = item.label.take(6),
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            maxLines = 1,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
    }
}
