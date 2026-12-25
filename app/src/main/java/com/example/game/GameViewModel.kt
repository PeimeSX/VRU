package com.example.game

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundAndHaptic
import com.example.data.CharacterDef
import com.example.data.GameConfig
import com.example.data.GameModeId
import com.example.data.GameResultSummary
import com.example.data.ModeRecord
import com.example.data.PlayerSaveData
import com.example.data.SaveRepository
import com.example.data.ShopCategory
import com.example.data.ShopItemDef
import com.example.data.SkillId
import com.example.data.UnlockPopup
import com.example.share.ShareCardGenerator
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface AppScreen {
    data object Home : AppScreen
    data object Characters : AppScreen
    data object RankMissions : AppScreen
    data object CollectionShop : AppScreen
    data object Settings : AppScreen
    data class Playing(
        val mode: GameModeId,
        val isPractice: Boolean = false,
        val sessionId: Long = System.currentTimeMillis(),
        val p1Name: String = "P1",
        val p2Name: String = "P2"
    ) : AppScreen
}

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = SaveRepository(application.applicationContext)
    val sound = SoundAndHaptic(application.applicationContext)

    private val _save = MutableStateFlow(repo.load())
    val save: StateFlow<PlayerSaveData> = _save.asStateFlow()

    private val _screen = MutableStateFlow<AppScreen>(AppScreen.Home)
    val screen: StateFlow<AppScreen> = _screen.asStateFlow()

    private val _isBooting = MutableStateFlow(true)
    val isBooting: StateFlow<Boolean> = _isBooting.asStateFlow()

    private val _showProfileDialog = MutableStateFlow(false)
    val showProfileDialog: StateFlow<Boolean> = _showProfileDialog.asStateFlow()

    private val _showPracticePicker = MutableStateFlow(false)
    val showPracticePicker: StateFlow<Boolean> = _showPracticePicker.asStateFlow()

    private val _showPassPlayDialog = MutableStateFlow(false)
    val showPassPlayDialog: StateFlow<Boolean> = _showPassPlayDialog.asStateFlow()

    private val _lastResult = MutableStateFlow<GameResultSummary?>(null)
    val lastResult: StateFlow<GameResultSummary?> = _lastResult.asStateFlow()

    private val _activePopup = MutableStateFlow<UnlockPopup?>(null)
    val activePopup: StateFlow<UnlockPopup?> = _activePopup.asStateFlow()

    private val popupQueue = ArrayDeque<UnlockPopup>()
    private var popupJob: Job? = null

    init {
        sound.soundEnabled = _save.value.soundEnabled
        sound.hapticEnabled = _save.value.hapticEnabled
        viewModelScope.launch {
            delay(850L)
            _isBooting.value = false
            if (!_save.value.isProfileConfigured) {
                _showProfileDialog.value = true
            }
        }
    }

    fun activeCharacter(): CharacterDef =
        GameConfig.characterById(_save.value.selectedCharacterId)

    fun navigateTo(target: AppScreen) {
        sound.playTap()
        _lastResult.value = null
        _screen.value = target
    }

    fun goHome() {
        sound.playTap()
        _lastResult.value = null
        _screen.value = AppScreen.Home
    }

    fun openProfileEditor() {
        sound.playTap()
        _showProfileDialog.value = true
    }

    fun dismissProfileEditor() {
        _showProfileDialog.value = false
    }

    fun saveProfile(nickname: String, avatarEmoji: String, characterId: String) {
        sound.playCorrect()
        val cleanName = nickname.trim().ifBlank { "นักเรียน 6/1" }.take(16)
        val validChar = if (characterId in _save.value.unlockedCardIds) characterId else _save.value.selectedCharacterId
        updateSave {
            it.copy(
                nickname = cleanName,
                avatarEmoji = avatarEmoji,
                selectedCharacterId = validChar,
                isProfileConfigured = true
            )
        }
        _showProfileDialog.value = false
    }

    fun launchMode(mode: GameModeId) {
        sound.playTap()
        when (mode) {
            GameModeId.PRACTICE -> _showPracticePicker.value = true
            GameModeId.PASS_AND_PLAY -> _showPassPlayDialog.value = true
            else -> {
                _lastResult.value = null
                _screen.value = AppScreen.Playing(mode = mode, isPractice = false)
            }
        }
    }

    fun dismissPracticePicker() {
        _showPracticePicker.value = false
    }

    fun startPractice(targetMode: GameModeId) {
        sound.playTap()
        _showPracticePicker.value = false
        _lastResult.value = null
        _screen.value = AppScreen.Playing(mode = targetMode, isPractice = true)
    }

    fun dismissPassPlayDialog() {
        _showPassPlayDialog.value = false
    }

    fun startPassAndPlay(p1Name: String, p2Name: String) {
        sound.playTap()
        _showPassPlayDialog.value = false
        _lastResult.value = null
        _screen.value = AppScreen.Playing(
            mode = GameModeId.PASS_AND_PLAY,
            isPractice = false,
            p1Name = p1Name.trim().ifBlank { "ผู้เล่น 1" }.take(12),
            p2Name = p2Name.trim().ifBlank { "ผู้เล่น 2" }.take(12)
        )
    }

    fun replayCurrentMode() {
        val current = _screen.value
        if (current is AppScreen.Playing) {
            sound.playTap()
            _lastResult.value = null
            _screen.value = current.copy(sessionId = System.currentTimeMillis())
        }
    }

    fun toggleSound() {
        val next = !_save.value.soundEnabled
        sound.soundEnabled = next
        updateSave { it.copy(soundEnabled = next) }
        if (next) sound.playTap()
    }

    fun toggleHaptic() {
        val next = !_save.value.hapticEnabled
        sound.hapticEnabled = next
        updateSave { it.copy(hapticEnabled = next) }
        if (next) sound.playTap()
    }

    fun selectCharacter(characterId: String) {
        if (characterId !in _save.value.unlockedCardIds) {
            sound.playWrong()
            return
        }
        sound.playCorrect()
        updateSave { it.copy(selectedCharacterId = characterId) }
        val c = GameConfig.characterById(characterId)
        enqueuePopup(
            UnlockPopup(
                id = System.nanoTime(),
                emoji = c.avatarEmoji,
                title = "เลือก ${c.nameTh} แล้ว!",
                subtitle = "สกิล: ${c.title}"
            )
        )
    }

    fun buyOrEquipShopItem(item: ShopItemDef) {
        val cur = _save.value
        if (item.id in cur.ownedItemIds) {
            sound.playTap()
            updateSave {
                when (item.category) {
                    ShopCategory.BUTTON_SKIN -> it.copy(equippedSkinId = item.id)
                    ShopCategory.SCREEN_THEME -> it.copy(equippedThemeId = item.id)
                    ShopCategory.PROFILE_FRAME -> it.copy(equippedFrameId = item.id)
                }
            }
            return
        }
        if (cur.coins < item.costCoins) {
            sound.playWrong()
            enqueuePopup(
                UnlockPopup(
                    id = System.nanoTime(),
                    emoji = "🪙",
                    title = "เหรียญไม่พอ",
                    subtitle = "เล่นมินิเกมเพิ่มเพื่อเก็บเหรียญนะ"
                )
            )
            return
        }
        sound.playUnlock()
        updateSave {
            val owned = it.ownedItemIds + item.id
            when (item.category) {
                ShopCategory.BUTTON_SKIN -> it.copy(coins = it.coins - item.costCoins, ownedItemIds = owned, equippedSkinId = item.id)
                ShopCategory.SCREEN_THEME -> it.copy(coins = it.coins - item.costCoins, ownedItemIds = owned, equippedThemeId = item.id)
                ShopCategory.PROFILE_FRAME -> it.copy(coins = it.coins - item.costCoins, ownedItemIds = owned, equippedFrameId = item.id)
            }
        }
        enqueuePopup(
            UnlockPopup(
                id = System.nanoTime(),
                emoji = "🛍️",
                title = "ปลดล็อก ${item.title}!",
                subtitle = "ติดตั้งเรียบร้อยแล้ว"
            )
        )
    }

    fun claimDailyMission() {
        val cur = _save.value
        val template = GameConfig.DAILY_MISSION_POOL.firstOrNull { it.id == cur.dailyMission.missionId } ?: return
        if (cur.dailyMission.claimed || cur.dailyMission.progress < template.goalCount) return

        val char = GameConfig.characterById(cur.selectedCharacterId)
        val alphaBonus = if (char.skillId == SkillId.HEAD_START) 25 else 0
        val fansBonus = if (char.skillId == SkillId.COLLECTOR_LUCK) 15 else 0
        val gainXp = template.rewardXp + alphaBonus
        val gainCoins = template.rewardCoins + fansBonus

        val oldRank = GameConfig.rankForXp(cur.totalRankXp)
        var newStamps = cur.unlockedStampIds
        var extraXp = 0
        var extraCoins = 0
        if ("mission_done" !in newStamps) {
            newStamps = newStamps + "mission_done"
            val st = GameConfig.STAMPS.first { it.id == "mission_done" }
            extraXp += st.bonusXp
            extraCoins += st.rewardCoins
            enqueuePopup(
                UnlockPopup(
                    id = System.nanoTime(),
                    emoji = st.emoji,
                    title = "ตราประทับใหม่: ${st.title}",
                    subtitle = "+${st.bonusXp} XP • +${st.rewardCoins} เหรียญ"
                )
            )
        }
        val nextXp = cur.totalRankXp + gainXp + extraXp
        val newRank = GameConfig.rankForXp(nextXp)
        if (newRank.level > oldRank.level) {
            enqueuePopup(
                UnlockPopup(
                    id = System.nanoTime(),
                    emoji = newRank.badgeEmoji,
                    title = "เลื่อนขั้น! ${newRank.title}",
                    subtitle = newRank.perkHint,
                    isRankUp = true
                )
            )
        }
        sound.playUnlock()
        updateSave {
            it.copy(
                totalRankXp = nextXp,
                coins = it.coins + gainCoins + extraCoins,
                unlockedStampIds = newStamps,
                dailyMission = it.dailyMission.copy(claimed = true)
            )
        }
    }

    /**
     * บันทึกผลการเล่น ตรวจจับสถิติรายโหมด แรงก์ การ์ดสะสม ตราประทับ และภารกิจรายวัน
     */
    fun recordGameFinished(
        mode: GameModeId,
        rawScore: Int,
        timeMs: Long,
        maxCombo: Int,
        heartsLeft: Int,
        maxHearts: Int,
        isPractice: Boolean,
        skillNote: String? = null,
        isPassAndPlay: Boolean = false,
        p1Name: String = "",
        p2Name: String = "",
        p1Score: Int = 0,
        p2Score: Int = 0
    ) {
        val cur = _save.value
        val character = GameConfig.characterById(cur.selectedCharacterId)
        var finalScore = rawScore
        var bonusNote = skillNote

        // สกิลครูแอน: ไม่เสียหัวใจรับโบนัสพิเศษ +60
        if (character.skillId == SkillId.TEACHER_MASTER && !isPractice && heartsLeft == maxHearts && !mode.isSpeedRun && !isPassAndPlay) {
            finalScore += 60
            bonusNote = "โบนัสครูแอน ไร้รอยขีดข่วน +60"
        }

        val passedTarget = when {
            isPassAndPlay -> true
            mode.isSpeedRun -> finalScore >= mode.targetScore && timeMs <= mode.targetTimeMs + 3500L
            else -> finalScore >= mode.targetScore
        }

        val prevRecord = cur.modeRecords[mode.name] ?: ModeRecord()
        val isNewRecord = when {
            isPractice -> false
            isPassAndPlay -> maxOf(p1Score, p2Score) > prevRecord.highScore
            mode.isSpeedRun -> finalScore >= mode.targetScore && (prevRecord.bestTimeMs == 0L || timeMs < prevRecord.bestTimeMs)
            else -> finalScore > prevRecord.highScore
        }

        val updatedRecord = if (isPractice) prevRecord else ModeRecord(
            highScore = if (isPassAndPlay) maxOf(prevRecord.highScore, maxOf(p1Score, p2Score))
            else maxOf(prevRecord.highScore, finalScore),
            bestTimeMs = if (mode.isSpeedRun && finalScore >= mode.targetScore) {
                if (prevRecord.bestTimeMs == 0L) timeMs else minOf(prevRecord.bestTimeMs, timeMs)
            } else prevRecord.bestTimeMs,
            playCount = prevRecord.playCount + 1
        )
        val newRecords = cur.modeRecords + (mode.name to updatedRecord)
        val newGlobalHigh = if (isPractice || mode.isSpeedRun) cur.globalHighScore
        else maxOf(cur.globalHighScore, if (isPassAndPlay) maxOf(p1Score, p2Score) else finalScore)

        // คำนวณ XP และเหรียญ
        val collectorMult = if (character.skillId == SkillId.COLLECTOR_LUCK) 1.2f else 1.0f
        val oldRank = GameConfig.rankForXp(cur.totalRankXp)
        val rankCoinMult = if (oldRank.level >= 3) 1.1f else 1.0f

        var xpGained = when {
            isPractice -> 12
            isPassAndPlay -> 40
            mode.isSpeedRun -> if (passedTarget) 75 else 35
            else -> (finalScore / 5).coerceIn(20, 110) + if (passedTarget) 25 else 0
        }
        var coinsGained = when {
            isPractice -> 8
            isPassAndPlay -> 25
            mode.isSpeedRun -> if (passedTarget) 40 else 18
            else -> ((finalScore / 8).coerceIn(10, 60) * rankCoinMult).toInt()
        }
        if (character.skillId == SkillId.COLLECTOR_LUCK && !isPractice) {
            xpGained = (xpGained * collectorMult).toInt()
            coinsGained = (coinsGained * collectorMult).toInt()
        }

        // ปลดล็อกการ์ดเพื่อน/ครูตามคะแนนสะสมหรือคะแนนสูงสุด
        val totalProgressMetric = maxOf(newGlobalHigh, cur.totalRankXp + xpGained)
        val newlyCards = mutableListOf<CharacterDef>()
        val newCards = cur.unlockedCardIds.toMutableSet()
        GameConfig.CHARACTERS.forEach { c ->
            if (c.id !in newCards && (newGlobalHigh >= c.unlockScoreRequired || totalProgressMetric >= c.unlockScoreRequired * 2)) {
                newCards.add(c.id)
                newlyCards.add(c)
            }
        }

        // ตรวจตราประทับความสำเร็จ
        val newlyStamps = mutableListOf<com.example.data.StampDef>()
        val newStamps = cur.unlockedStampIds.toMutableSet()
        fun tryUnlockStamp(stampId: String, condition: Boolean) {
            if (condition && stampId !in newStamps) {
                val st = GameConfig.STAMPS.firstOrNull { it.id == stampId } ?: return
                newStamps.add(stampId)
                newlyStamps.add(st)
                xpGained += st.bonusXp
                coinsGained += st.rewardCoins
            }
        }

        val mainModes = listOf(
            GameModeId.TIME_ATTACK,
            GameModeId.SPEED_RUN,
            GameModeId.FLAGPOLE_PACK,
            GameModeId.SCHEDULE_SPOTTER,
            GameModeId.CLEANING_DUTY,
            GameModeId.BOSS_PERIOD
        )
        tryUnlockStamp("first_play", !isPractice)
        tryUnlockStamp("all_modes", mainModes.all { (newRecords[it.name]?.playCount ?: 0) > 0 })
        tryUnlockStamp("combo_5", maxCombo >= 5)
        tryUnlockStamp("combo_10", maxCombo >= 10)
        tryUnlockStamp("no_damage", !isPractice && !isPassAndPlay && heartsLeft == maxHearts && finalScore >= 60)
        tryUnlockStamp("speed_demon", !isPractice && mode == GameModeId.SPEED_RUN && finalScore >= mode.targetScore && timeMs < 20_000L)
        tryUnlockStamp("boss_clear", !isPractice && mode == GameModeId.BOSS_PERIOD && finalScore >= 250)
        tryUnlockStamp("duel_play", isPassAndPlay)
        tryUnlockStamp("score_300", !isPractice && !mode.isSpeedRun && finalScore >= 300)
        tryUnlockStamp("collector_5", newCards.size >= 5)
        tryUnlockStamp("all_cards", newCards.size >= GameConfig.CHARACTERS.size)

        // อัปเดตภารกิจรายวัน
        val dmTemplate = GameConfig.DAILY_MISSION_POOL.firstOrNull { it.id == cur.dailyMission.missionId }
        val updatedDm = if (dmTemplate != null && !cur.dailyMission.claimed && !isPractice) {
            val newProg = when (dmTemplate.type) {
                "PLAY_ANY" -> cur.dailyMission.progress + 1
                "PLAY_MODE" -> if (dmTemplate.targetMode == mode) cur.dailyMission.progress + 1 else cur.dailyMission.progress
                "COMBO" -> maxOf(cur.dailyMission.progress, maxCombo)
                "SCORE" -> maxOf(cur.dailyMission.progress, if (mode.isSpeedRun) 0 else finalScore)
                else -> cur.dailyMission.progress
            }.coerceAtMost(dmTemplate.goalCount)
            cur.dailyMission.copy(progress = newProg)
        } else cur.dailyMission

        val newTotalXp = cur.totalRankXp + xpGained
        val newRank = GameConfig.rankForXp(newTotalXp)

        updateSave {
            it.copy(
                globalHighScore = newGlobalHigh,
                totalRankXp = newTotalXp,
                coins = it.coins + coinsGained,
                modeRecords = newRecords,
                unlockedStampIds = newStamps,
                unlockedCardIds = newCards,
                dailyMission = updatedDm
            )
        }

        // แสดงเอฟเฟกต์เสียงและป๊อปอัปไม่ขัดจังหวะ
        if (passedTarget) sound.playLevelClear() else sound.playTap()
        newlyStamps.forEach { st ->
            enqueuePopup(
                UnlockPopup(
                    id = System.nanoTime(),
                    emoji = st.emoji,
                    title = "ตราประทับใหม่: ${st.title}",
                    subtitle = "+${st.bonusXp} XP • +${st.rewardCoins} เหรียญ"
                )
            )
        }
        newlyCards.forEach { c ->
            enqueuePopup(
                UnlockPopup(
                    id = System.nanoTime(),
                    emoji = c.avatarEmoji,
                    title = "การ์ดเพื่อนใหม่: ${c.nameTh}",
                    subtitle = "ฉายา: ${c.title}"
                )
            )
        }
        if (newRank.level > oldRank.level) {
            enqueuePopup(
                UnlockPopup(
                    id = System.nanoTime(),
                    emoji = newRank.badgeEmoji,
                    title = "เลื่อนขั้น! ${newRank.title}",
                    subtitle = newRank.perkHint,
                    isRankUp = true
                )
            )
        }

        _lastResult.value = GameResultSummary(
            mode = mode,
            score = finalScore,
            timeMs = timeMs,
            maxCombo = maxCombo,
            heartsLeft = heartsLeft,
            maxHearts = maxHearts,
            isPractice = isPractice,
            passedTarget = passedTarget,
            isNewRecord = isNewRecord,
            xpGained = xpGained,
            coinsGained = coinsGained,
            skillBonusNote = bonusNote,
            newlyUnlockedStamps = newlyStamps,
            newlyUnlockedCards = newlyCards,
            oldRank = oldRank,
            newRank = newRank,
            isPassAndPlay = isPassAndPlay,
            p1Name = p1Name,
            p2Name = p2Name,
            p1Score = p1Score,
            p2Score = p2Score
        )
    }

    fun exportSaveCode(): String = repo.exportSaveCode(_save.value)

    fun importSaveCode(code: String): Result<String> {
        val result = repo.importSaveCode(code)
        return result.fold(
            onSuccess = { restored ->
                _save.value = restored
                sound.soundEnabled = restored.soundEnabled
                sound.hapticEnabled = restored.hapticEnabled
                sound.playUnlock()
                Result.success("กู้คืนเซฟของ ${restored.nickname.ifBlank { "นักเรียน 6/1" }} สำเร็จ!")
            },
            onFailure = { e ->
                sound.playWrong()
                Result.failure(e)
            }
        )
    }

    fun resetAllData() {
        sound.playWrong()
        val fresh = repo.resetAll()
        _save.value = fresh
        sound.soundEnabled = fresh.soundEnabled
        sound.hapticEnabled = fresh.hapticEnabled
        _lastResult.value = null
        _screen.value = AppScreen.Home
        _showProfileDialog.value = true
    }

    fun shareLastResult(context: Context): Boolean {
        val res = _lastResult.value ?: return false
        sound.playTap()
        return ShareCardGenerator.shareResultCard(context, _save.value, res)
    }

    private fun updateSave(transform: (PlayerSaveData) -> PlayerSaveData) {
        val next = transform(_save.value)
        _save.value = next
        repo.save(next)
    }

    private fun enqueuePopup(popup: UnlockPopup) {
        popupQueue.addLast(popup)
        if (popupJob?.isActive == true) return
        popupJob = viewModelScope.launch {
            while (popupQueue.isNotEmpty()) {
                val item = popupQueue.removeFirst()
                _activePopup.value = item
                delay(2800L)
                _activePopup.value = null
                delay(260L)
            }
        }
    }
}
