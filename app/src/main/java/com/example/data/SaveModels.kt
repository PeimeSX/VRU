package com.example.data

/**
 * โครงสร้างข้อมูลเซฟและสถานะเกม
 */
data class ModeRecord(
    val highScore: Int = 0,
    val bestTimeMs: Long = 0L, // 0 = ยังไม่มีสถิติ
    val playCount: Int = 0
)

data class DailyMissionState(
    val dateKey: String = "",
    val missionId: String = "dm_play3",
    val progress: Int = 0,
    val claimed: Boolean = false
)

data class PlayerSaveData(
    val nickname: String = "",
    val avatarEmoji: String = "🎮",
    val selectedCharacterId: String = "ome",
    val isProfileConfigured: Boolean = false,
    val globalHighScore: Int = 0,
    val totalRankXp: Int = 0,
    val coins: Int = 80,
    val soundEnabled: Boolean = true,
    val hapticEnabled: Boolean = true,
    val equippedSkinId: String = "skin_neon",
    val equippedThemeId: String = "theme_dark",
    val equippedFrameId: String = "frame_basic",
    val ownedItemIds: Set<String> = setOf("skin_neon", "theme_dark", "frame_basic"),
    val unlockedStampIds: Set<String> = emptySet(),
    val unlockedCardIds: Set<String> = setOf("ome", "august", "way", "tefan"),
    val modeRecords: Map<String, ModeRecord> = emptyMap(),
    val dailyMission: DailyMissionState = DailyMissionState()
)

data class UnlockPopup(
    val id: Long,
    val emoji: String,
    val title: String,
    val subtitle: String,
    val isRankUp: Boolean = false
)

data class GameResultSummary(
    val mode: GameModeId,
    val score: Int,
    val timeMs: Long,
    val maxCombo: Int,
    val heartsLeft: Int,
    val maxHearts: Int,
    val isPractice: Boolean,
    val passedTarget: Boolean,
    val isNewRecord: Boolean,
    val xpGained: Int,
    val coinsGained: Int,
    val skillBonusNote: String?,
    val newlyUnlockedStamps: List<StampDef>,
    val newlyUnlockedCards: List<CharacterDef>,
    val oldRank: RankTier,
    val newRank: RankTier,
    // สำหรับโหมดดวล 2 คน Pass & Play
    val isPassAndPlay: Boolean = false,
    val p1Name: String = "",
    val p2Name: String = "",
    val p1Score: Int = 0,
    val p2Score: Int = 0
)
