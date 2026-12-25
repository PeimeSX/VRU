package com.example.data

import androidx.compose.ui.graphics.Color

/**
 * ไฟล์รวมข้อมูลหลักของเกม "ห้อง ป.6/1 สาธิต VRU"
 * แก้ไขรายชื่อตัวละคร ฉายา สกิล เกณฑ์แรงก์ และเนื้อหาด่านได้ที่ไฟล์นี้ไฟล์เดียว
 */

enum class SkillId {
    COMBO_GRACE,        // โอม: รักษาคอมโบได้นานขึ้น +1.5 วินาที
    SPOTTER_HINT,       // ออกัส: ไฮไลต์จุดผิดในโหมดจับผิดตารางเรียนไวขึ้นรอบแรก
    SPEED_COLLECT,      // เวย์: เก็บของหน้าเสาธงเร็วขึ้น 15% ไม่ติดขอบ
    HEART_SHIELD,       // เตฟาน: กันการเสียหัวใจ 1 ครั้งต่อรอบ
    FINALE_BOOST,       // สไปรท์: ช่วง 10 วินาทีสุดท้ายได้คะแนน x1.5
    BONUS_VISION,       // โกลบ: มองเห็นไอเท็มโบนัสในโหมดเก็บของ/เวรชัดขึ้น
    EXTRA_TIME,         // โอโซน: เพิ่มเวลาโหมด 60 วิ / บอส +3 วินาที
    PERFECT_TIMING,     // ปิ๊ง: กดแตะตรงจังหวะได้แต้มโบนัส "เป๊ะ!" เพิ่มขึ้น
    HEAD_START,         // แอลฟ่า: เริ่มรอบด้วยคอมโบ x2 และแต้มภารกิจรายวันเพิ่ม
    COLLECTOR_LUCK,     // ฟานส์: เก็บตราประทับ/การ์ดสะสมได้แต้มโบนัสปลดล็อกไวขึ้น
    MAGNET_SWEEP,       // ปังปอนด์: ดูด/เก็บของใกล้ตัวในระยะกว้างขึ้น
    PENALTY_CUT,        // ฟาส: Speed Run ลดโทษเวลาพลาด
    TEACHER_MASTER      // ครูแอน: ซ้อมบอสเห็นจุดอ่อน + โบนัสพิเศษไม่เสียหัวใจ
}

data class CharacterDef(
    val id: String,
    val nameTh: String,
    val nameEn: String,
    val title: String,
    val skillDesc: String,
    val skillId: SkillId,
    val avatarEmoji: String,
    val accentColor: Color,
    val secondaryColor: Color,
    val isTeacher: Boolean = false,
    val unlockScoreRequired: Int = 0, // 0 = ปลดล็อกตั้งแต่ต้น
    val quote: String
)

enum class GameModeId(
    val titleTh: String,
    val subtitleTh: String,
    val shortTag: String,
    val emoji: String,
    val primaryColor: Color,
    val isSpeedRun: Boolean = false,
    val isPracticeAvailable: Boolean = true,
    val targetScore: Int = 100,
    val targetTimeMs: Long = 22_000L
) {
    TIME_ATTACK(
        titleTh = "เล่นเร็ว 60 วิ",
        subtitleTh = "แข่งทำแต้มสูงสุดใน 1 นาที",
        shortTag = "60 วิ",
        emoji = "⏱️",
        primaryColor = Color(0xFFFF3B5C),
        targetScore = 260
    ),
    SPEED_RUN(
        titleTh = "สปีดรัน (ms)",
        subtitleTh = "เคลียร์ 10 ข้อให้ไวที่สุด",
        shortTag = "SPEED",
        emoji = "⚡",
        primaryColor = Color(0xFF00D2FF),
        isSpeedRun = true,
        targetScore = 10,
        targetTimeMs = 19_000L
    ),
    FLAGPOLE_PACK(
        titleTh = "เก็บของหน้าเสาธง",
        subtitleTh = "เก็บของต้องใช้ ห้ามแตะของต้องห้าม",
        shortTag = "เข้าแถว",
        emoji = "🎒",
        primaryColor = Color(0xFFFF6B35),
        targetScore = 220
    ),
    SCHEDULE_SPOTTER(
        titleTh = "จับผิดตารางเรียน",
        subtitleTh = "จำตาราง/กฎ แล้วแตะจุดที่เปลี่ยน",
        shortTag = "จับผิด",
        emoji = "🔍",
        primaryColor = Color(0xFF7B61FF),
        targetScore = 210
    ),
    CLEANING_DUTY(
        titleTh = "ส่งเวรทำความสะอาด",
        subtitleTh = "ทำตามลำดับเวรให้ไวและเป๊ะ",
        shortTag = "เวรห้อง",
        emoji = "🧹",
        primaryColor = Color(0xFF00C9A7),
        targetScore = 220
    ),
    BOSS_PERIOD(
        titleTh = "บอสประจำคาบ",
        subtitleTh = "เคลียร์งานค้าง & คำถามรัวๆ",
        shortTag = "BOSS",
        emoji = "👑",
        primaryColor = Color(0xFFFFB703),
        targetScore = 300
    ),
    PRACTICE(
        titleTh = "โหมดซ้อมด่าน",
        subtitleTh = "ไม่หักหัวใจ ฝึกจังหวะก่อนลุยจริง",
        shortTag = "ซ้อม",
        emoji = "🎯",
        primaryColor = Color(0xFF38BDF8),
        isPracticeAvailable = false,
        targetScore = 100
    ),
    PASS_AND_PLAY(
        titleTh = "ดวล 2 คน (เครื่องเดียว)",
        subtitleTh = "ผลัดกันเล่น 30 วิ แข่งแซงแต้ม",
        shortTag = "2P VS",
        emoji = "🎮",
        primaryColor = Color(0xFFEC4899),
        isPracticeAvailable = false,
        targetScore = 150
    )
}

data class RankTier(
    val level: Int,
    val title: String,
    val minXp: Int,
    val badgeEmoji: String,
    val color: Color,
    val perkHint: String
)

data class StampDef(
    val id: String,
    val title: String,
    val conditionDesc: String,
    val emoji: String,
    val rewardCoins: Int,
    val bonusXp: Int
)

enum class ShopCategory(val titleTh: String) {
    BUTTON_SKIN("สีปุ่มคอนโซล"),
    SCREEN_THEME("ธีมหน้าจอ"),
    PROFILE_FRAME("กรอบโปรไฟล์")
}

data class ShopItemDef(
    val id: String,
    val title: String,
    val desc: String,
    val category: ShopCategory,
    val costCoins: Int,
    val primaryPreview: Color,
    val secondaryPreview: Color,
    val defaultOwned: Boolean = false
)

data class DailyMissionTemplate(
    val id: String,
    val title: String,
    val targetMode: GameModeId?,
    val goalCount: Int,
    val rewardXp: Int,
    val rewardCoins: Int,
    val type: String // "PLAY_ANY", "PLAY_MODE", "SCORE", "COMBO"
)

object GameConfig {

    val AVATAR_ICONS = listOf(
        "🎮", "⭐", "🚀", "🎨", "⚽", "🎧", "📚", "🏆", "🧩", "⚡", "🐱", "🐼", "🦊", "🦖", "🌈", "🔥"
    )

    // --- 13 ตัวละคร (นักเรียน 12 คน + ครู 1 คน) ---
    val CHARACTERS: List<CharacterDef> = listOf(
        CharacterDef(
            id = "ome", nameTh = "โอม", nameEn = "Ome",
            title = "สายคุมจังหวะ",
            skillDesc = "รักษาคอมโบได้นานขึ้นอีก 1.5 วินาทีก่อนรีเซ็ต",
            skillId = SkillId.COMBO_GRACE,
            avatarEmoji = "🎵", accentColor = Color(0xFFFF3B5C), secondaryColor = Color(0xFFFF8FA3),
            unlockScoreRequired = 0, quote = "จับจังหวะดีๆ คอมโบไม่มีหลุด!"
        ),
        CharacterDef(
            id = "august", nameTh = "ออกัส", nameEn = "August",
            title = "เรดาร์จับผิด",
            skillDesc = "ไฮไลต์จุดผิดในโหมดจับผิดตารางเรียนไวขึ้นรอบแรก",
            skillId = SkillId.SPOTTER_HINT,
            avatarEmoji = "🔎", accentColor = Color(0xFF00D2FF), secondaryColor = Color(0xFF80E8FF),
            unlockScoreRequired = 0, quote = "ไม่มีอะไรรอดสายตาเราไปได้หรอก"
        ),
        CharacterDef(
            id = "way", nameTh = "เวย์", nameEn = "Way",
            title = "สายลัดทาง",
            skillDesc = "เก็บของหน้าเสาธงเร็วขึ้น 15% ไม่ติดขอบ",
            skillId = SkillId.SPEED_COLLECT,
            avatarEmoji = "👟", accentColor = Color(0xFFFF6B35), secondaryColor = Color(0xFFFFB48A),
            unlockScoreRequired = 0, quote = "ทางลัดหน้าเสาธงไว้ใจเรา!"
        ),
        CharacterDef(
            id = "tefan", nameTh = "เตฟาน", nameEn = "Tefan",
            title = "โล่กันพลาด",
            skillDesc = "กันการเสียหัวใจ 1 ครั้งต่อรอบ (คูลดาวน์ตามด่าน)",
            skillId = SkillId.HEART_SHIELD,
            avatarEmoji = "🛡️", accentColor = Color(0xFF3B82F6), secondaryColor = Color(0xFF93C5FD),
            unlockScoreRequired = 0, quote = "พลาดได้หนึ่งที เดี๋ยวโล่รับให้เอง"
        ),
        CharacterDef(
            id = "sprite", nameTh = "สไปรท์", nameEn = "Sprite",
            title = "พลังซ่าท้ายคาบ",
            skillDesc = "ช่วง 10 วินาทีสุดท้ายของรอบได้คะแนนคูณ 1.5 เท่า",
            skillId = SkillId.FINALE_BOOST,
            avatarEmoji = "🫧", accentColor = Color(0xFF06B6D4), secondaryColor = Color(0xFF67E8F9),
            unlockScoreRequired = 150, quote = "10 วิสุดท้ายนี่แหละ ช่วงพลิกเกม!"
        ),
        CharacterDef(
            id = "globe", nameTh = "โกลบ", nameEn = "Globe",
            title = "แผนที่รอบด้าน",
            skillDesc = "มองเห็นไอเท็มโบนัสในโหมดเก็บของ/เวรได้ชัดขึ้น",
            skillId = SkillId.BONUS_VISION,
            avatarEmoji = "🌍", accentColor = Color(0xFF10B981), secondaryColor = Color(0xFF6EE7B7),
            unlockScoreRequired = 200, quote = "ของแรร์อยู่ตรงไหน เรารู้หมด!"
        ),
        CharacterDef(
            id = "ozone", nameTh = "โอโซน", nameEn = "Ozone",
            title = "ลมหายใจสำรอง",
            skillDesc = "เพิ่มเวลาในโหมด 60 วิ / บอสประจำคาบ +3 วินาที",
            skillId = SkillId.EXTRA_TIME,
            avatarEmoji = "💨", accentColor = Color(0xFF38BDF8), secondaryColor = Color(0xFFBAE6FD),
            unlockScoreRequired = 260, quote = "หายใจลึกๆ เรายังมีเวลาเพิ่ม!"
        ),
        CharacterDef(
            id = "ping", nameTh = "ปิ๊ง", nameEn = "Ping",
            title = "ปฏิกิริยาไว",
            skillDesc = "กดแตะตรงจังหวะได้แต้มโบนัส \"เป๊ะ\" เพิ่มขึ้น",
            skillId = SkillId.PERFECT_TIMING,
            avatarEmoji = "✨", accentColor = Color(0xFFEC4899), secondaryColor = Color(0xFFF9A8D4),
            unlockScoreRequired = 340, quote = "ปิ๊ง! กดไวก็ได้แต้มเพิ่มไปเลย"
        ),
        CharacterDef(
            id = "alpha", nameTh = "แอลฟ่า", nameEn = "Alpha",
            title = "หัวหน้าแถวตัวจริง",
            skillDesc = "เริ่มรอบด้วยคอมโบ x2 และได้แต้มภารกิจรายวันเพิ่ม",
            skillId = SkillId.HEAD_START,
            avatarEmoji = "🚩", accentColor = Color(0xFFEF4444), secondaryColor = Color(0xFFFCA5A5),
            unlockScoreRequired = 420, quote = "จัดแถวให้ตรง แล้วออกตัวนำก่อน!"
        ),
        CharacterDef(
            id = "fans", nameTh = "ฟานส์", nameEn = "Fans",
            title = "ขวัญใจกองเชียร์",
            skillDesc = "เก็บตราประทับ/การ์ดสะสมได้แต้มโบนัสปลดล็อกไวขึ้น",
            skillId = SkillId.COLLECTOR_LUCK,
            avatarEmoji = "📣", accentColor = Color(0xFFF59E0B), secondaryColor = Color(0xFFFCD34D),
            unlockScoreRequired = 500, quote = "สู้ๆ เพื่อนๆ เดี๋ยวเชียร์ให้สุดเสียง!"
        ),
        CharacterDef(
            id = "pongpond", nameTh = "ปังปอนด์", nameEn = "Pong Pond",
            title = "สายเก็บเรียบ",
            skillDesc = "ดูด/เก็บของใกล้ตัวในระยะกว้างขึ้นในมินิเกม",
            skillId = SkillId.MAGNET_SWEEP,
            avatarEmoji = "🧲", accentColor = Color(0xFF8B5CF6), secondaryColor = Color(0xFFC4B5FD),
            unlockScoreRequired = 600, quote = "ใกล้แค่ไหนก็เก็บเรียบหมดโต๊ะ!"
        ),
        CharacterDef(
            id = "fast", nameTh = "ฟาส", nameEn = "Fast",
            title = "สปีดรันเนอร์",
            skillDesc = "จับเวลา Speed Run ลดโทษเวลาพลาดเล็กน้อย",
            skillId = SkillId.PENALTY_CUT,
            avatarEmoji = "⚡", accentColor = Color(0xFF14B8A6), secondaryColor = Color(0xFF5EEAD4),
            unlockScoreRequired = 700, quote = "สถิติวินาทีเดียวก็สำคัญนะ!"
        ),
        CharacterDef(
            id = "kru_ann", nameTh = "ครูแอน", nameEn = "Kru Ann",
            title = "ผู้คุมกฎระดับตำนาน",
            skillDesc = "ปลดล็อกโหมดซ้อมบอสแบบเห็นจุดอ่อน + ได้คะแนนโบนัสพิเศษเมื่อเคลียร์ด่านไม่เสียหัวใจ",
            skillId = SkillId.TEACHER_MASTER,
            avatarEmoji = "👑", accentColor = Color(0xFFFFB703), secondaryColor = Color(0xFFFDE68A),
            isTeacher = true, unlockScoreRequired = 900, quote = "เตรียมตัวให้พร้อม แล้วลุยให้เต็มที่ห้อง 6/1!"
        )
    )

    // --- ตารางยศ/แรงก์ร่วมสมัย ไม่เวอร์เกินไป ---
    val RANKS: List<RankTier> = listOf(
        RankTier(1, "น้องใหม่ห้อง 6/1", 0, "🌱", Color(0xFF94A3B8), "เริ่มต้นเส้นทางสาธิต VRU"),
        RankTier(2, "เพื่อนร่วมแถว", 200, "🎒", Color(0xFF38BDF8), "ปลดล็อกสกินใหม่ในร้านค้า"),
        RankTier(3, "นักสืบตารางเรียน", 500, "🔎", Color(0xFF818CF8), "รับโบนัสเหรียญประจำรอบ +10%"),
        RankTier(4, "หัวหน้าเวรดีเด่น", 950, "🧹", Color(0xFF2DD4BF), "กรอบโปรไฟล์เกรดพรีเมียม"),
        RankTier(5, "รองประธานห้อง", 1550, "⭐", Color(0xFFF59E0B), "ได้คะแนนเชียร์จากห้อง 6/1"),
        RankTier(6, "กัปตัน ป.6/1", 2300, "🏆", Color(0xFFFF3B5C), "ตัวเต็งทุกสนามแข่ง"),
        RankTier(7, "ตำนานสาธิต VRU", 3200, "👑", Color(0xFFFFB703), "เกียรติยศสูงสุดประจำรุ่น!")
    )

    // --- สมุดตราประทับความสำเร็จ (12 ตรา) ---
    val STAMPS: List<StampDef> = listOf(
        StampDef("first_play", "ก้าวแรกห้อง 6/1", "เล่นมินิเกมจบครบ 1 รอบ", "🎯", 25, 40),
        StampDef("all_modes", "ครบเครื่องเรื่อง 6/1", "เล่นครบทั้ง 6 โหมดหลัก", "🕹️", 80, 120),
        StampDef("combo_5", "จังหวะเป๊ะ", "ทำคอมโบต่อเนื่องถึง x5", "🔥", 30, 45),
        StampDef("combo_10", "ไฟลุกทั้งห้อง", "ทำคอมโบต่อเนื่องถึง x10", "💥", 60, 90),
        StampDef("no_damage", "ไร้รอยขีดข่วน", "เคลียร์รอบโดยไม่เสียหัวใจ", "🛡️", 50, 75),
        StampDef("speed_demon", "สายฟ้าสปีดรัน", "จบ Speed Run ต่ำกว่า 20 วินาที", "⚡", 60, 90),
        StampDef("boss_clear", "พิชิตคาบบอส", "ผ่านโหมดบอสประจำคาบด้วยคะแนน ≥ 250", "👑", 75, 110),
        StampDef("duel_play", "คู่หูเครื่องเดียว", "เล่นโหมดดวล 2 คน (Pass & Play)", "🤝", 35, 50),
        StampDef("mission_done", "ขยันประจำวัน", "เคลียร์ภารกิจรายวัน 1 ครั้ง", "📅", 30, 45),
        StampDef("score_300", "ตัวตึงประจำชั้น", "ทำคะแนนรอบเดียวแตะ 300 แต้ม", "🌟", 55, 85),
        StampDef("collector_5", "นักสะสมตัวยง", "ปลดล็อกการ์ดเพื่อนครบ 5 ใบ", "🃏", 45, 70),
        StampDef("all_cards", "รวมพลครบ 13 คน", "ปลดล็อกการ์ดเพื่อน+ครูครบทุกใบ", "🎓", 120, 180)
    )

    // --- ร้านค้าแลกสกิน/กรอบโปรไฟล์/ธีม ---
    val SHOP_ITEMS: List<ShopItemDef> = listOf(
        // Button Skins
        ShopItemDef("skin_neon", "นีออนแดง-น้ำเงิน", "สีคลาสสิกสไตล์เครื่องเกมพกพา", ShopCategory.BUTTON_SKIN, 0, Color(0xFFFF3B5C), Color(0xFF00D2FF), true),
        ShopItemDef("skin_mint", "มิ้นท์-เลมอน", "โทนสดใสสบายตาเหมือนสมุดใหม่", ShopCategory.BUTTON_SKIN, 60, Color(0xFF00C9A7), Color(0xFFFFD166)),
        ShopItemDef("skin_sunset", "ซันเซ็ต-ไวโอเล็ต", "โทนเย็นหน้าโรงเรียนตอนเลิกเรียน", ShopCategory.BUTTON_SKIN, 90, Color(0xFFFF6B35), Color(0xFF8B5CF6)),
        ShopItemDef("skin_gold", "ทอง-รอยัลบลู", "สีพิเศษสำหรับกัปตันห้อง 6/1", ShopCategory.BUTTON_SKIN, 150, Color(0xFFFFB703), Color(0xFF3B82F6)),
        // Screen Themes
        ShopItemDef("theme_dark", "ดาร์กคอนโซล", "พื้นเทาเข้มตัดปุ่มนีออนสุดเท่", ShopCategory.SCREEN_THEME, 0, Color(0xFF14161D), Color(0xFF1F2430), true),
        ShopItemDef("theme_light", "ไวท์คลาสสิก", "พื้นขาวสว่างอ่านง่ายกลางแดด", ShopCategory.SCREEN_THEME, 40, Color(0xFFF3F6FB), Color(0xFFFFFFFF)),
        ShopItemDef("theme_slate", "กระดานชนวน", "เขียวเข้มสไตล์กระดานดำหน้าห้อง", ShopCategory.SCREEN_THEME, 80, Color(0xFF122620), Color(0xFF1C3A30)),
        // Profile Frames
        ShopItemDef("frame_basic", "กรอบมาตรฐาน", "ขอบเรียบสะอาดตา", ShopCategory.PROFILE_FRAME, 0, Color(0xFF475569), Color(0xFF94A3B8), true),
        ShopItemDef("frame_joy", "กรอบจอยนีออน", "เส้นคู่แดง-ฟ้าเรืองแสง", ShopCategory.PROFILE_FRAME, 70, Color(0xFFFF3B5C), Color(0xFF00D2FF)),
        ShopItemDef("frame_star", "กรอบดาวเด่น 6/1", "กรอบทองสำหรับคนเก่งประจำห้อง", ShopCategory.PROFILE_FRAME, 120, Color(0xFFFFB703), Color(0xFFFF7A00)),
        ShopItemDef("frame_prism", "กรอบปริซึม", "ไล่สีม่วง-ฟ้าสไตล์อาร์เคด", ShopCategory.PROFILE_FRAME, 160, Color(0xFFEC4899), Color(0xFF00D2FF))
    )

    // --- ภารกิจรายวัน ---
    val DAILY_MISSION_POOL: List<DailyMissionTemplate> = listOf(
        DailyMissionTemplate("dm_play3", "เล่นมินิเกมให้ครบ 3 รอบ", null, 3, 75, 45, "PLAY_ANY"),
        DailyMissionTemplate("dm_flag", "เก็บของหน้าเสาธงให้ครบ 2 รอบ", GameModeId.FLAGPOLE_PACK, 2, 70, 40, "PLAY_MODE"),
        DailyMissionTemplate("dm_spot", "เล่นจับผิดตารางเรียน 2 รอบ", GameModeId.SCHEDULE_SPOTTER, 2, 70, 40, "PLAY_MODE"),
        DailyMissionTemplate("dm_clean", "ส่งเวรทำความสะอาด 2 รอบ", GameModeId.CLEANING_DUTY, 2, 70, 40, "PLAY_MODE"),
        DailyMissionTemplate("dm_speed", "ลุยสปีดรัน 2 รอบ", GameModeId.SPEED_RUN, 2, 80, 50, "PLAY_MODE"),
        DailyMissionTemplate("dm_combo", "ทำคอมโบให้ถึง x5 สัก 1 รอบ", null, 5, 85, 50, "COMBO"),
        DailyMissionTemplate("dm_score", "ทำแต้มรอบเดียวให้ถึง 200 แต้ม", null, 200, 90, 55, "SCORE")
    )

    // --- ข้อมูลมินิเกมเก็บของหน้าเสาธง ---
    data class PackItemData(val label: String, val emoji: String, val isAllowed: Boolean)

    val FLAGPOLE_GOOD_ITEMS = listOf(
        PackItemData("สมุดการบ้าน", "📓", true),
        PackItemData("บัตรนักเรียน", "🪪", true),
        PackItemData("กระติกน้ำ", "🥤", true),
        PackItemData("ดินสอ", "✏️", true),
        PackItemData("ยางลบ", "🧽", true),
        PackItemData("ไม้บรรทัด", "📏", true),
        PackItemData("ผ้าเช็ดหน้า", "🧻", true),
        PackItemData("หน้ากากอนามัย", "😷", true),
        PackItemData("ชุดลูกเสือ", "🧣", true),
        PackItemData("หนังสือวิทย์", "📘", true)
    )

    val FLAGPOLE_BAD_ITEMS = listOf(
        PackItemData("ลูกโป่งน้ำ", "💧", false),
        PackItemData("ขนมกรอบ", "🍟", false),
        PackItemData("สติกเกอร์ป่วน", "🤡", false),
        PackItemData("ก้อนหิน", "🪨", false),
        PackItemData("มือถือแอบเล่น", "📵", false),
        PackItemData("ของเล่นเสียงดัง", "🎺", false)
    )

    // --- ข้อมูลโหมดจับผิดตารางเรียน / กฎประจำห้อง ---
    data class ScheduleBoard(
        val title: String,
        val cells: List<String>, // 6 cells (3x2 grid)
        val swappedAlternatives: Map<Int, String>,
        val ruleLabel: String
    )

    val SCHEDULE_BOARDS = listOf(
        ScheduleBoard(
            title = "ตารางวันจันทร์ ป.6/1",
            cells = listOf("คาบ 1: ไทย", "คาบ 2: คณิต", "คาบ 3: วิทย์", "คาบ 4: อังกฤษ", "คาบ 5: ศิลปะ", "คาบ 6: ลูกเสือ"),
            swappedAlternatives = mapOf(
                0 to "คาบ 1: ว่ายน้ำ",
                1 to "คาบ 2: ดนตรี",
                2 to "คาบ 3: พละ",
                3 to "คาบ 4: ทำอาหาร",
                4 to "คาบ 5: เกษตร",
                5 to "คาบ 6: ชมรมเกม"
            ),
            ruleLabel = "จำตาราง 6 คาบนี้ไว้ให้ดี!"
        ),
        ScheduleBoard(
            title = "กฎทองห้อง ป.6/1",
            cells = listOf("เข้าแถว 07:50", "ไม่วิ่งบนอาคาร", "ส่งงานก่อนพัก", "แยกขยะ 3 ถัง", "ปิดไฟหลังเลิก", "พูดจาสุภาพ"),
            swappedAlternatives = mapOf(
                0 to "เข้าแถว 09:30",
                1 to "วิ่งรอบโต๊ะได้",
                2 to "ส่งงานปีหน้า",
                3 to "ทิ้งรวมทุกถัง",
                4 to "เปิดไฟทิ้งไว้",
                5 to "ตะโกนในห้อง"
            ),
            ruleLabel = "จำกฎประจำห้องให้แม่น!"
        ),
        ScheduleBoard(
            title = "ตารางวันพฤหัสฯ สาธิต VRU",
            cells = listOf("คาบ 1: คณิต", "คาบ 2: สังคม", "คาบ 3: คอมฯ", "คาบ 4: พละ", "คาบ 5: ไทย", "คาบ 6: แนะแนว"),
            swappedAlternatives = mapOf(
                0 to "คาบ 1: นอนพัก",
                1 to "คาบ 2: ทัศนศึกษา",
                2 to "คาบ 3: ปั่นจักรยาน",
                3 to "คาบ 4: เล่นการ์ด",
                4 to "คาบ 5: แข่งบิงโก",
                5 to "คาบ 6: ดูหนัง"
            ),
            ruleLabel = "ดูชื่อวิชาแต่ละคาบให้ชัด!"
        ),
        ScheduleBoard(
            title = "เวรประจำวันศุกร์",
            cells = listOf("กวาดหน้าห้อง: โอม", "ถูพื้น: ออกัส", "ลบกระดาน: เวย์", "จัดโต๊ะ: เตฟาน", "ทิ้งขยะ: สไปรท์", "ปิดพัดลม: โกลบ"),
            swappedAlternatives = mapOf(
                0 to "กวาดหน้าห้อง: หุ่นยนต์",
                1 to "ถูพื้น: แมวส้ม",
                2 to "ลบกระดาน: ลม",
                3 to "จัดโต๊ะ: กระต่าย",
                4 to "ทิ้งขยะ: เมฆ",
                5 to "ปิดพัดลม: หิมะ"
            ),
            ruleLabel = "จำว่าใครทำหน้าที่อะไร!"
        )
    )

    // --- ข้อมูลมินิเกมส่งเวรทำความสะอาด ---
    data class DutyStep(val emoji: String, val label: String)
    val CLEANING_SEQUENCES: List<List<DutyStep>> = listOf(
        listOf(
            DutyStep("🗑️", "เก็บขยะ"),
            DutyStep("🧹", "กวาดพื้น"),
            DutyStep("🪣", "ถูพื้น"),
            DutyStep("🧽", "เช็ดโต๊ะ"),
            DutyStep("📋", "ลบกระดาน")
        ),
        listOf(
            DutyStep("🪑", "ยกเก้าอี้"),
            DutyStep("🥤", "แยกขวดน้ำ"),
            DutyStep("🧹", "กวาดมุมห้อง"),
            DutyStep("🪟", "ปิดหน้าต่าง"),
            DutyStep("💡", "ปิดไฟห้อง")
        ),
        listOf(
            DutyStep("📚", "เรียงหนังสือ"),
            DutyStep("🗑️", "เทถังขยะ"),
            DutyStep("🪑", "จัดโต๊ะตรง"),
            DutyStep("📋", "ลบกระดาน"),
            DutyStep("🌀", "ปิดพัดลม")
        )
    )

    // --- ชุดคำถามเร็วสำหรับ Time Attack / Speed Run / Boss Period ---
    data class QuizQuestion(
        val prompt: String,
        val options: List<String>,
        val correctIndex: Int,
        val category: String
    )

    val QUIZ_BANK: List<QuizQuestion> = listOf(
        QuizQuestion("7 × 8 = เท่าไร?", listOf("54", "56", "64", "48"), 1, "คณิต"),
        QuizQuestion("12 × 6 = เท่าไร?", listOf("62", "72", "78", "66"), 1, "คณิต"),
        QuizQuestion("144 ÷ 12 = เท่าไร?", listOf("10", "11", "12", "14"), 2, "คณิต"),
        QuizQuestion("25 + 37 = เท่าไร?", listOf("52", "62", "64", "58"), 1, "คณิต"),
        QuizQuestion("100 - 46 = เท่าไร?", listOf("54", "56", "44", "64"), 0, "คณิต"),
        QuizQuestion("9 × 9 = เท่าไร?", listOf("72", "81", "99", "63"), 1, "คณิต"),
        QuizQuestion("คำว่า 'สาธิต' สะกดอย่างไร?", listOf("สาธิด", "สาธิต", "สาธิษ", "สาธิศ"), 1, "ไทย"),
        QuizQuestion("ดาวเคราะห์สีแดงคือดาวอะไร?", listOf("ดาวศุกร์", "ดาวอังคาร", "ดาวเสาร์", "ดาวพุธ"), 1, "วิทย์"),
        QuizQuestion("น้ำแข็งละลายกลายเป็นอะไร?", listOf("ไอน้ำ", "ของเหลว", "แก๊ส", "ควัน"), 1, "วิทย์"),
        QuizQuestion("สีเหลือง + สีน้ำเงิน = ?", listOf("สีส้ม", "สีเขียว", "สีม่วง", "สีชมพู"), 1, "ศิลปะ"),
        QuizQuestion("'Notebook' แปลว่าอะไร?", listOf("ยางลบ", "สมุดบันทึก", "กรรไกร", "กระดาน"), 1, "อังกฤษ"),
        QuizQuestion("'Library' คือสถานที่ใด?", listOf("โรงอาหาร", "ห้องสมุด", "สนามกีฬา", "ห้องพยาบาล"), 1, "อังกฤษ"),
        QuizQuestion("ถังขยะสีเขียวเหมาะกับขยะอะไร?", listOf("ขยะอินทรีย์", "ขยะอันตราย", "ขยะรีไซเคิล", "ขยะทั่วไป"), 0, "กฎห้อง"),
        QuizQuestion("ก่อนออกจากห้องควรทำอะไร?", listOf("เปิดไฟค้าง", "ปิดไฟ-พัดลม", "ทิ้งขยะไว้", "ลืมกระเป๋า"), 1, "กฎห้อง"),
        QuizQuestion("3 ชั่วโมง เท่ากับกี่นาที?", listOf("120", "150", "180", "210"), 2, "คณิต"),
        QuizQuestion("รูปห้าเหลี่ยมมีกี่ด้าน?", listOf("4", "5", "6", "7"), 1, "คณิต"),
        QuizQuestion("พืชสร้างอาหารด้วยส่วนใด?", listOf("ราก", "ใบ", "ดอก", "เมล็ด"), 1, "วิทย์"),
        QuizQuestion("'Pencil' แปลว่าอะไร?", listOf("ปากกา", "ดินสอ", "ไม้บรรทัด", "สีเทียน"), 1, "อังกฤษ"),
        QuizQuestion("15 × 4 = เท่าไร?", listOf("45", "55", "60", "65"), 2, "คณิต"),
        QuizQuestion("เมื่อเจอครูเดินผ่านควรทำอย่างไร?", listOf("เดินหนี", "ยกมือไหว้ทักทาย", "ตะโกน", "วิ่งผ่าน"), 1, "มารยาท")
    )

    val BOSS_TASKS = listOf(
        "ส่งใบงานคณิต!", "เคลียร์สมุดจดศัพท์!", "พับใบกิจกรรม!", "เก็บโต๊ะให้เรียบ!", "เซ็นชื่อรับเวร!"
    )

    fun characterById(id: String): CharacterDef =
        CHARACTERS.firstOrNull { it.id == id } ?: CHARACTERS.first()

    fun rankForXp(xp: Int): RankTier =
        RANKS.lastOrNull { xp >= it.minXp } ?: RANKS.first()

    fun nextRankAfter(xp: Int): RankTier? =
        RANKS.firstOrNull { it.minXp > xp }

    fun buttonSkinColors(skinId: String): Pair<Color, Color> {
        val item = SHOP_ITEMS.firstOrNull { it.id == skinId && it.category == ShopCategory.BUTTON_SKIN }
        return if (item != null) item.primaryPreview to item.secondaryPreview
        else Color(0xFFFF3B5C) to Color(0xFF00D2FF)
    }

    fun frameColors(frameId: String): Pair<Color, Color> {
        val item = SHOP_ITEMS.firstOrNull { it.id == frameId && it.category == ShopCategory.PROFILE_FRAME }
        return if (item != null) item.primaryPreview to item.secondaryPreview
        else Color(0xFF475569) to Color(0xFF94A3B8)
    }
}
