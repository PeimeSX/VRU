package com.example.data

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

/**
 * จัดเก็บข้อมูลในเครื่องแบบออฟไลน์ 100% (SharedPreferences + JSON)
 * รองรับ Export/Import โค้ดเซฟสั้นๆ พร้อมตัวตรวจความถูกต้อง (Checksum)
 */
class SaveRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): PlayerSaveData {
        return try {
            val raw = prefs.getString(KEY_SAVE_JSON, null)
            val parsed = if (raw.isNullOrBlank()) PlayerSaveData() else jsonToSave(JSONObject(raw))
            ensureDailyMission(parsed)
        } catch (_: Exception) {
            ensureDailyMission(PlayerSaveData())
        }
    }

    fun save(data: PlayerSaveData) {
        try {
            prefs.edit().putString(KEY_SAVE_JSON, saveToJson(data).toString()).apply()
        } catch (_: Exception) {
            // ป้องกันแอปค้างหากพื้นที่เขียนเต็ม
        }
    }

    fun resetAll(): PlayerSaveData {
        val fresh = ensureDailyMission(PlayerSaveData())
        save(fresh)
        return fresh
    }

    fun exportSaveCode(data: PlayerSaveData): String {
        val jsonStr = saveToJson(data).toString()
        val encoded = Base64.encodeToString(
            jsonStr.toByteArray(Charsets.UTF_8),
            Base64.NO_WRAP or Base64.URL_SAFE
        )
        val checksum = abs(encoded.hashCode() % 9999).toString().padStart(4, '0')
        return "VRU61-$checksum-$encoded"
    }

    fun importSaveCode(code: String): Result<PlayerSaveData> {
        return try {
            val trimmed = code.trim().replace("\n", "").replace(" ", "")
            val parts = trimmed.split("-", limit = 3)
            if (parts.size != 3 || parts[0] != "VRU61") {
                return Result.failure(IllegalArgumentException("รูปแบบโค้ดไม่ถูกต้อง (ต้องขึ้นต้นด้วย VRU61-)"))
            }
            val expectedChecksum = abs(parts[2].hashCode() % 9999).toString().padStart(4, '0')
            if (parts[1] != expectedChecksum) {
                return Result.failure(IllegalArgumentException("โค้ดเซฟเสียหายหรือไม่สมบูรณ์"))
            }
            val jsonBytes = Base64.decode(parts[2], Base64.NO_WRAP or Base64.URL_SAFE)
            val jsonStr = String(jsonBytes, Charsets.UTF_8)
            val restored = ensureDailyMission(jsonToSave(JSONObject(jsonStr)))
            save(restored)
            Result.success(restored)
        } catch (_: Exception) {
            Result.failure(IllegalArgumentException("ไม่สามารถอ่านโค้ดเซฟได้ กรุณาตรวจสอบอีกครั้ง"))
        }
    }

    private fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun ensureDailyMission(data: PlayerSaveData): PlayerSaveData {
        val today = todayKey()
        if (data.dailyMission.dateKey == today &&
            GameConfig.DAILY_MISSION_POOL.any { it.id == data.dailyMission.missionId }
        ) {
            return data
        }
        val poolIndex = abs(today.hashCode()) % GameConfig.DAILY_MISSION_POOL.size
        val template = GameConfig.DAILY_MISSION_POOL[poolIndex]
        val updated = data.copy(
            dailyMission = DailyMissionState(
                dateKey = today,
                missionId = template.id,
                progress = 0,
                claimed = false
            )
        )
        save(updated)
        return updated
    }

    private fun saveToJson(data: PlayerSaveData): JSONObject {
        val obj = JSONObject()
        obj.put("nickname", data.nickname)
        obj.put("avatarEmoji", data.avatarEmoji)
        obj.put("selectedCharacterId", data.selectedCharacterId)
        obj.put("isProfileConfigured", data.isProfileConfigured)
        obj.put("globalHighScore", data.globalHighScore)
        obj.put("totalRankXp", data.totalRankXp)
        obj.put("coins", data.coins)
        obj.put("soundEnabled", data.soundEnabled)
        obj.put("hapticEnabled", data.hapticEnabled)
        obj.put("equippedSkinId", data.equippedSkinId)
        obj.put("equippedThemeId", data.equippedThemeId)
        obj.put("equippedFrameId", data.equippedFrameId)

        obj.put("ownedItemIds", JSONArray(data.ownedItemIds.toList()))
        obj.put("unlockedStampIds", JSONArray(data.unlockedStampIds.toList()))
        obj.put("unlockedCardIds", JSONArray(data.unlockedCardIds.toList()))

        val recordsObj = JSONObject()
        data.modeRecords.forEach { (key, rec) ->
            val recObj = JSONObject()
            recObj.put("highScore", rec.highScore)
            recObj.put("bestTimeMs", rec.bestTimeMs)
            recObj.put("playCount", rec.playCount)
            recordsObj.put(key, recObj)
        }
        obj.put("modeRecords", recordsObj)

        val dmObj = JSONObject()
        dmObj.put("dateKey", data.dailyMission.dateKey)
        dmObj.put("missionId", data.dailyMission.missionId)
        dmObj.put("progress", data.dailyMission.progress)
        dmObj.put("claimed", data.dailyMission.claimed)
        obj.put("dailyMission", dmObj)
        return obj
    }

    private fun jsonToSave(obj: JSONObject): PlayerSaveData {
        val owned = obj.optJSONArray("ownedItemIds").toStringSet() +
            setOf("skin_neon", "theme_dark", "frame_basic")
        val stamps = obj.optJSONArray("unlockedStampIds").toStringSet()
        val cards = obj.optJSONArray("unlockedCardIds").toStringSet() +
            setOf("ome", "august", "way", "tefan")

        val records = mutableMapOf<String, ModeRecord>()
        val recObj = obj.optJSONObject("modeRecords")
        if (recObj != null) {
            val keys = recObj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val item = recObj.optJSONObject(key)
                if (item != null) {
                    records[key] = ModeRecord(
                        highScore = item.optInt("highScore", 0),
                        bestTimeMs = item.optLong("bestTimeMs", 0L),
                        playCount = item.optInt("playCount", 0)
                    )
                }
            }
        }

        val dmObj = obj.optJSONObject("dailyMission")
        val dm = if (dmObj != null) {
            DailyMissionState(
                dateKey = dmObj.optString("dateKey", ""),
                missionId = dmObj.optString("missionId", "dm_play3"),
                progress = dmObj.optInt("progress", 0),
                claimed = dmObj.optBoolean("claimed", false)
            )
        } else {
            DailyMissionState()
        }

        val selectedChar = obj.optString("selectedCharacterId", "ome")
            .takeIf { id -> GameConfig.CHARACTERS.any { it.id == id } } ?: "ome"

        return PlayerSaveData(
            nickname = obj.optString("nickname", ""),
            avatarEmoji = obj.optString("avatarEmoji", "🎮"),
            selectedCharacterId = selectedChar,
            isProfileConfigured = obj.optBoolean("isProfileConfigured", false),
            globalHighScore = obj.optInt("globalHighScore", 0),
            totalRankXp = obj.optInt("totalRankXp", 0),
            coins = obj.optInt("coins", 80),
            soundEnabled = obj.optBoolean("soundEnabled", true),
            hapticEnabled = obj.optBoolean("hapticEnabled", true),
            equippedSkinId = obj.optString("equippedSkinId", "skin_neon"),
            equippedThemeId = obj.optString("equippedThemeId", "theme_dark"),
            equippedFrameId = obj.optString("equippedFrameId", "frame_basic"),
            ownedItemIds = owned,
            unlockedStampIds = stamps,
            unlockedCardIds = cards,
            modeRecords = records,
            dailyMission = dm
        )
    }

    private fun JSONArray?.toStringSet(): Set<String> {
        if (this == null) return emptySet()
        val out = mutableSetOf<String>()
        for (i in 0 until length()) {
            val s = optString(i)
            if (s.isNotBlank()) out.add(s)
        }
        return out
    }

    companion object {
        private const val PREFS_NAME = "vru61_arcade_save"
        private const val KEY_SAVE_JSON = "save_json_v1"
    }
}
