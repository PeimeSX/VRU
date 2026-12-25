package com.example.game.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.unit.sp
import com.example.data.CharacterDef
import com.example.data.GameConfig
import com.example.data.GameModeId
import com.example.data.SkillId
import com.example.game.GameViewModel
import com.example.share.ShareCardGenerator
import kotlinx.coroutines.delay
import kotlin.random.Random

/**
 * 1) โหมดเล่นเร็ว 60 วินาที (Time Attack)
 */
@Composable
fun TimeAttackGame(
    vm: GameViewModel,
    character: CharacterDef,
    isPractice: Boolean,
    onRequestExit: () -> Unit
) {
    val startSeconds = 60 + if (character.skillId == SkillId.EXTRA_TIME) 3 else 0
    val comboGraceMs = if (character.skillId == SkillId.COMBO_GRACE) 5500L else 4000L

    var timeLeftMs by remember { mutableLongStateOf(startSeconds * 1000L) }
    var score by remember { mutableIntStateOf(0) }
    var hearts by remember { mutableIntStateOf(3) }
    var shieldReady by remember { mutableStateOf(character.skillId == SkillId.HEART_SHIELD) }
    var combo by remember { mutableIntStateOf(if (character.skillId == SkillId.HEAD_START) 2 else 0) }
    var maxCombo by remember { mutableIntStateOf(combo) }
    var lastHitAt by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var qIndex by remember { mutableIntStateOf(Random.nextInt(GameConfig.QUIZ_BANK.size)) }
    var qShownAt by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var feedbackGood by remember { mutableStateOf(true) }
    var finished by remember { mutableStateOf(false) }

    val question = GameConfig.QUIZ_BANK[qIndex % GameConfig.QUIZ_BANK.size]
    val isFinaleBoost = character.skillId == SkillId.FINALE_BOOST && timeLeftMs <= 10_000L

    fun finishRound() {
        if (finished) return
        finished = true
        val skillNote = when (character.skillId) {
            SkillId.EXTRA_TIME -> "โอโซน +3 วิ"
            SkillId.FINALE_BOOST -> "สไปรท์ 10 วิสุดท้าย x1.5"
            SkillId.HEAD_START -> "แอลฟ่า เริ่มต้น x2"
            SkillId.COMBO_GRACE -> "โอม คอมโบนานขึ้น +1.5 วิ"
            SkillId.PERFECT_TIMING -> "ปิ๊ง โบนัสตอบเป๊ะ"
            else -> null
        }
        vm.recordGameFinished(
            mode = GameModeId.TIME_ATTACK,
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
        while (!finished && timeLeftMs > 0L) {
            delay(100L)
            timeLeftMs = (timeLeftMs - 100L).coerceAtLeast(0L)
            if (combo > 0 && System.currentTimeMillis() - lastHitAt > comboGraceMs) {
                combo = 0
            }
            if (timeLeftMs <= 0L) finishRound()
        }
    }

    LaunchedEffect(feedback) {
        if (feedback != null) {
            delay(650L)
            feedback = null
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ArcadeTopHud(
            mode = GameModeId.TIME_ATTACK,
            character = character,
            hearts = hearts,
            shieldReady = shieldReady,
            isPractice = isPractice,
            timerText = "${(timeLeftMs / 1000L)} วิ",
            scoreText = "$score แต้ม",
            combo = combo,
            extraBadge = if (isFinaleBoost) "x1.5 ซ่า!" else null,
            onExit = onRequestExit
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            QuizArenaCard(
                badge = "วิชา: ${question.category}",
                prompt = question.prompt,
                options = question.options,
                highlightCorrectIndex = null,
                feedback = feedback,
                feedbackGood = feedbackGood,
                accentColor = if (isFinaleBoost) Color(0xFF00D2FF) else Color(0xFFFF3B5C),
                onSelect = { chosen ->
                    if (finished) return@QuizArenaCard
                    val now = System.currentTimeMillis()
                    if (chosen == question.correctIndex) {
                        combo++
                        if (combo > maxCombo) maxCombo = combo
                        lastHitAt = now
                        val fastBonus = if (now - qShownAt <= 2200L) {
                            if (character.skillId == SkillId.PERFECT_TIMING) 18 else 10
                        } else 0
                        val base = 20 + (combo.coerceAtMost(8) * 3) + fastBonus
                        val gain = if (isFinaleBoost) (base * 1.5f).toInt() else base
                        score += gain
                        feedbackGood = true
                        feedback = if (fastBonus > 0) "เป๊ะ! +$gain" else "+$gain"
                        if (combo >= 3) vm.sound.playCombo(combo) else vm.sound.playCorrect()
                    } else {
                        combo = 0
                        feedbackGood = false
                        if (!isPractice) {
                            if (shieldReady) {
                                shieldReady = false
                                feedback = "โล่เตฟานกันพลาด!"
                                vm.sound.playShieldSave()
                            } else {
                                hearts = (hearts - 1).coerceAtLeast(0)
                                feedback = "พลาด! เสียหัวใจ"
                                vm.sound.playHeartLost()
                                if (hearts <= 0) {
                                    finishRound()
                                    return@QuizArenaCard
                                }
                            }
                        } else {
                            feedback = "พลาด (โหมดซ้อม)"
                            vm.sound.playWrong()
                        }
                    }
                    qIndex = (qIndex + 1 + Random.nextInt(3)) % GameConfig.QUIZ_BANK.size
                    qShownAt = now
                }
            )
        }
    }
}

/**
 * 2) โหมดท้าทายความเร็ว (Speed Run ms)
 */
@Composable
fun SpeedRunGame(
    vm: GameViewModel,
    character: CharacterDef,
    isPractice: Boolean,
    onRequestExit: () -> Unit
) {
    val totalSteps = 10
    val penaltyMs = if (character.skillId == SkillId.PENALTY_CUT) 900L else 1800L

    var startWallMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var elapsedMs by remember { mutableLongStateOf(0L) }
    var penaltyTotalMs by remember { mutableLongStateOf(0L) }
    var completed by remember { mutableIntStateOf(0) }
    var combo by remember { mutableIntStateOf(if (character.skillId == SkillId.HEAD_START) 2 else 0) }
    var maxCombo by remember { mutableIntStateOf(combo) }
    var hearts by remember { mutableIntStateOf(3) }
    var shieldReady by remember { mutableStateOf(character.skillId == SkillId.HEART_SHIELD) }
    var questionOrder by remember { mutableStateOf(GameConfig.QUIZ_BANK.shuffled().take(totalSteps)) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var feedbackGood by remember { mutableStateOf(true) }
    var finished by remember { mutableStateOf(false) }

    val currentQ = questionOrder.getOrElse(completed) { GameConfig.QUIZ_BANK.first() }

    LaunchedEffect(Unit) {
        startWallMs = System.currentTimeMillis()
        while (!finished) {
            delay(33L)
            elapsedMs = (System.currentTimeMillis() - startWallMs) + penaltyTotalMs
        }
    }

    LaunchedEffect(feedback) {
        if (feedback != null) {
            delay(500L)
            feedback = null
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ArcadeTopHud(
            mode = GameModeId.SPEED_RUN,
            character = character,
            hearts = hearts,
            shieldReady = shieldReady,
            isPractice = isPractice,
            timerText = ShareCardGenerator.formatTimeMs(elapsedMs),
            scoreText = "$completed/$totalSteps ข้อ",
            combo = combo,
            extraBadge = if (penaltyTotalMs > 0L) "+${penaltyTotalMs / 1000f}s โทษ" else null,
            onExit = onRequestExit
        )
        LinearProgressIndicator(
            progress = { completed / totalSteps.toFloat() },
            color = Color(0xFF00D2FF),
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            QuizArenaCard(
                badge = "ข้อที่ ${completed + 1} / $totalSteps",
                prompt = currentQ.prompt,
                options = currentQ.options,
                highlightCorrectIndex = null,
                feedback = feedback,
                feedbackGood = feedbackGood,
                accentColor = Color(0xFF00D2FF),
                onSelect = { chosen ->
                    if (finished) return@QuizArenaCard
                    if (chosen == currentQ.correctIndex) {
                        combo++
                        if (combo > maxCombo) maxCombo = combo
                        completed++
                        feedbackGood = true
                        feedback = "⚡ เร็วมาก!"
                        vm.sound.playCombo(combo)
                        if (completed >= totalSteps) {
                            finished = true
                            val finalTime = (System.currentTimeMillis() - startWallMs) + penaltyTotalMs
                            vm.recordGameFinished(
                                mode = GameModeId.SPEED_RUN,
                                rawScore = totalSteps,
                                timeMs = finalTime,
                                maxCombo = maxCombo,
                                heartsLeft = hearts,
                                maxHearts = 3,
                                isPractice = isPractice,
                                skillNote = if (character.skillId == SkillId.PENALTY_CUT) "ฟาส ลดโทษเวลาพลาดเหลือ +0.9s" else null
                            )
                        }
                    } else {
                        combo = 0
                        feedbackGood = false
                        if (isPractice) {
                            feedback = "พลาด (ไม่บวกเวลา)"
                            vm.sound.playWrong()
                        } else if (shieldReady) {
                            shieldReady = false
                            feedback = "โล่เตฟานกันโทษเวลา!"
                            vm.sound.playShieldSave()
                        } else {
                            penaltyTotalMs += penaltyMs
                            feedback = "+${penaltyMs / 1000f}s พลาด!"
                            vm.sound.playWrong()
                        }
                    }
                }
            )
        }
    }
}

/**
 * 3) บอสประจำคาบ (Boss Period)
 */
@Composable
fun BossPeriodGame(
    vm: GameViewModel,
    character: CharacterDef,
    isPractice: Boolean,
    onRequestExit: () -> Unit
) {
    val startSeconds = 50 + if (character.skillId == SkillId.EXTRA_TIME) 3 else 0
    val maxBossHp = 100
    var bossHp by remember { mutableIntStateOf(maxBossHp) }
    var timeLeftMs by remember { mutableLongStateOf(startSeconds * 1000L) }
    var score by remember { mutableIntStateOf(0) }
    var hearts by remember { mutableIntStateOf(3) }
    var shieldReady by remember { mutableStateOf(character.skillId == SkillId.HEART_SHIELD) }
    var combo by remember { mutableIntStateOf(if (character.skillId == SkillId.HEAD_START) 2 else 0) }
    var maxCombo by remember { mutableIntStateOf(combo) }
    var qIndex by remember { mutableIntStateOf(0) }
    var quizList by remember { mutableStateOf(GameConfig.QUIZ_BANK.shuffled()) }
    var taskLabel by remember { mutableStateOf(GameConfig.BOSS_TASKS.random()) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var feedbackGood by remember { mutableStateOf(true) }
    var finished by remember { mutableStateOf(false) }

    val q = quizList[qIndex % quizList.size]
    val showWeakPoint = character.skillId == SkillId.TEACHER_MASTER && isPractice

    fun endBoss() {
        if (finished) return
        finished = true
        val clearBonus = if (bossHp <= 0) 100 else 0
        vm.recordGameFinished(
            mode = GameModeId.BOSS_PERIOD,
            rawScore = score + clearBonus,
            timeMs = (startSeconds * 1000L) - timeLeftMs,
            maxCombo = maxCombo,
            heartsLeft = hearts,
            maxHearts = 3,
            isPractice = isPractice,
            skillNote = when {
                showWeakPoint -> "ครูแอนเปิดจุดอ่อนบอสในโหมดซ้อม"
                bossHp <= 0 -> "โค่นบอสสำเร็จ +100!"
                else -> null
            }
        )
    }

    LaunchedEffect(Unit) {
        while (!finished && timeLeftMs > 0L && bossHp > 0) {
            delay(100L)
            timeLeftMs = (timeLeftMs - 100L).coerceAtLeast(0L)
            if (timeLeftMs <= 0L) endBoss()
        }
    }

    LaunchedEffect(feedback) {
        if (feedback != null) {
            delay(650L)
            feedback = null
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ArcadeTopHud(
            mode = GameModeId.BOSS_PERIOD,
            character = character,
            hearts = hearts,
            shieldReady = shieldReady,
            isPractice = isPractice,
            timerText = "${timeLeftMs / 1000L} วิ",
            scoreText = "$score แต้ม",
            combo = combo,
            extraBadge = "HP บอส $bossHp%",
            onExit = onRequestExit
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Boss banner card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFF281822),
                border = BorderStroke(2.dp, Color(0xFFFFB703)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "👾 กองการบ้านยักษ์ & ข้อสอบด่วน",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color(0xFFFFB703),
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "ภารกิจบอส: $taskLabel",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFFDE68A)
                    )
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { bossHp / maxBossHp.toFloat() },
                        color = Color(0xFFFF3B5C),
                        trackColor = Color(0xFF475569),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp))
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            QuizArenaCard(
                badge = if (showWeakPoint) "👁️ จุดอ่อนเปิดเผย (ครูแอน)" else "โจมตีบอส • ${q.category}",
                prompt = q.prompt,
                options = q.options,
                highlightCorrectIndex = if (showWeakPoint) q.correctIndex else null,
                feedback = feedback,
                feedbackGood = feedbackGood,
                accentColor = Color(0xFFFFB703),
                onSelect = { chosen ->
                    if (finished) return@QuizArenaCard
                    if (chosen == q.correctIndex) {
                        combo++
                        if (combo > maxCombo) maxCombo = combo
                        val dmg = 14 + (combo.coerceAtMost(5) * 2)
                        val isFinale = character.skillId == SkillId.FINALE_BOOST && timeLeftMs <= 10_000L
                        val pts = if (isFinale) ((30 + dmg) * 1.5f).toInt() else (30 + dmg)
                        bossHp = (bossHp - dmg).coerceAtLeast(0)
                        score += pts
                        feedbackGood = true
                        feedback = "คริติคอล! บอส -$dmg HP"
                        vm.sound.playCombo(combo)
                        if (bossHp <= 0) {
                            endBoss()
                            return@QuizArenaCard
                        }
                    } else {
                        combo = 0
                        feedbackGood = false
                        if (!isPractice) {
                            if (shieldReady) {
                                shieldReady = false
                                feedback = "โล่เตฟานกันบอสโจมตี!"
                                vm.sound.playShieldSave()
                            } else {
                                hearts = (hearts - 1).coerceAtLeast(0)
                                feedback = "บอสสวนกลับ! เสียหัวใจ"
                                vm.sound.playHeartLost()
                                if (hearts <= 0) {
                                    endBoss()
                                    return@QuizArenaCard
                                }
                            }
                        } else {
                            feedback = "พลาด (โหมดซ้อม)"
                            vm.sound.playWrong()
                        }
                    }
                    qIndex++
                    taskLabel = GameConfig.BOSS_TASKS.random()
                }
            )
        }
    }
}

/**
 * 4) โหมดดวล 2 คนแบบ Pass & Play (มือถือเครื่องเดียว)
 */
@Composable
fun PassAndPlayGame(
    vm: GameViewModel,
    character: CharacterDef,
    p1Name: String,
    p2Name: String,
    onRequestExit: () -> Unit
) {
    // phase: 0 = intro P1, 1 = playing P1, 2 = handoff to P2, 3 = playing P2
    var phase by remember { mutableIntStateOf(0) }
    var timeLeftMs by remember { mutableLongStateOf(30_000L) }
    var p1Score by remember { mutableIntStateOf(0) }
    var p2Score by remember { mutableIntStateOf(0) }
    var combo by remember { mutableIntStateOf(0) }
    var maxCombo by remember { mutableIntStateOf(0) }
    var qIndex by remember { mutableIntStateOf(0) }
    var questions by remember { mutableStateOf(GameConfig.QUIZ_BANK.shuffled()) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var feedbackGood by remember { mutableStateOf(true) }

    val q = questions[qIndex % questions.size]

    LaunchedEffect(phase) {
        if (phase == 1 || phase == 3) {
            timeLeftMs = 30_000L
            combo = 0
            while ((phase == 1 || phase == 3) && timeLeftMs > 0L) {
                delay(100L)
                timeLeftMs = (timeLeftMs - 100L).coerceAtLeast(0L)
                if (timeLeftMs <= 0L) {
                    if (phase == 1) {
                        vm.sound.playCorrect()
                        phase = 2
                    } else {
                        vm.recordGameFinished(
                            mode = GameModeId.PASS_AND_PLAY,
                            rawScore = maxOf(p1Score, p2Score),
                            timeMs = 60_000L,
                            maxCombo = maxCombo,
                            heartsLeft = 3,
                            maxHearts = 3,
                            isPractice = false,
                            isPassAndPlay = true,
                            p1Name = p1Name,
                            p2Name = p2Name,
                            p1Score = p1Score,
                            p2Score = p2Score
                        )
                    }
                }
            }
        }
    }

    LaunchedEffect(feedback) {
        if (feedback != null) {
            delay(500L)
            feedback = null
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ArcadeTopHud(
            mode = GameModeId.PASS_AND_PLAY,
            character = character,
            hearts = 3,
            shieldReady = false,
            isPractice = true,
            timerText = if (phase == 1 || phase == 3) "${timeLeftMs / 1000L} วิ" else "เตรียมพร้อม",
            scoreText = "$p1Score : $p2Score",
            combo = combo,
            extraBadge = if (phase <= 1) "เทิร์น $p1Name" else "เทิร์น $p2Name",
            onExit = onRequestExit
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            if (phase == 0 || phase == 2) {
                val turnName = if (phase == 0) p1Name else p2Name
                val color = if (phase == 0) Color(0xFFFF3B5C) else Color(0xFF00D2FF)
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(2.5.dp, color),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 460.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(28.dp)
                    ) {
                        Text(if (phase == 0) "🔴 ตาของ $turnName" else "🔵 ส่งเครื่องให้ $turnName", style = MaterialTheme.typography.headlineMedium, color = color, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))
                        if (phase == 2) {
                            Text("$p1Name ทำได้ $p1Score แต้มแล้ว!", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(6.dp))
                        }
                        Text("ตอบให้ไวที่สุดใน 30 วินาที", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(22.dp))
                        Button(
                            onClick = {
                                vm.sound.playTap()
                                questions = GameConfig.QUIZ_BANK.shuffled()
                                qIndex = 0
                                phase = if (phase == 0) 1 else 3
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = color),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                        ) {
                            Text("พร้อมแล้ว! เริ่มจับเวลา", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            } else {
                val isP1 = phase == 1
                val turnColor = if (isP1) Color(0xFFFF3B5C) else Color(0xFF00D2FF)
                QuizArenaCard(
                    badge = if (isP1) "🔴 $p1Name • ${q.category}" else "🔵 $p2Name • ${q.category}",
                    prompt = q.prompt,
                    options = q.options,
                    highlightCorrectIndex = null,
                    feedback = feedback,
                    feedbackGood = feedbackGood,
                    accentColor = turnColor,
                    onSelect = { chosen ->
                        if (chosen == q.correctIndex) {
                            combo++
                            if (combo > maxCombo) maxCombo = combo
                            val gain = 20 + (combo.coerceAtMost(6) * 4)
                            if (isP1) p1Score += gain else p2Score += gain
                            feedbackGood = true
                            feedback = "+$gain"
                            vm.sound.playCombo(combo)
                        } else {
                            combo = 0
                            feedbackGood = false
                            feedback = "พลาด!"
                            vm.sound.playWrong()
                        }
                        qIndex++
                    }
                )
            }
        }
    }
}

@Composable
fun QuizArenaCard(
    badge: String,
    prompt: String,
    options: List<String>,
    highlightCorrectIndex: Int?,
    feedback: String?,
    feedbackGood: Boolean,
    accentColor: Color,
    onSelect: (Int) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(2.dp, accentColor.copy(alpha = 0.7f)),
        tonalElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(20.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = accentColor.copy(alpha = 0.18f)
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelLarge,
                    color = accentColor,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = prompt,
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.height(28.dp)
            ) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = feedback != null,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Text(
                        text = feedback.orEmpty(),
                        style = MaterialTheme.typography.titleMedium,
                        color = if (feedbackGood) Color(0xFF00C9A7) else Color(0xFFFF3B5C),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            val pairs = options.chunked(2)
            pairs.forEachIndexed { rowIdx, pair ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    pair.forEachIndexed { colIdx, label ->
                        val idx = rowIdx * 2 + colIdx
                        val isHint = highlightCorrectIndex == idx
                        Button(
                            onClick = { onSelect(idx) },
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isHint) Color(0xFF00C9A7) else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (isHint) Color(0xFF062019) else MaterialTheme.colorScheme.onSurface
                            ),
                            border = BorderStroke(1.5.dp, if (isHint) Color(0xFFFFB703) else accentColor.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 58.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}
