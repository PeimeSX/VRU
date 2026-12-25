package com.example.share

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.GameConfig
import com.example.data.GameResultSummary
import com.example.data.PlayerSaveData
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

/**
 * สร้างการ์ดสรุปคะแนน + แรงก์เป็นไฟล์รูปภาพ PNG แล้วเปิดหน้าต่างแชร์ของ Android
 */
object ShareCardGenerator {

    fun shareResultCard(
        context: Context,
        save: PlayerSaveData,
        result: GameResultSummary
    ): Boolean {
        return try {
            val bitmap = renderCardBitmap(context, save, result)
            val shareDir = File(context.cacheDir, "share").apply { mkdirs() }
            val outFile = File(shareDir, "vru61_score_${System.currentTimeMillis()}.png")
            FileOutputStream(outFile).use { fos ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, fos)
            }
            bitmap.recycle()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(
                    Intent.EXTRA_TEXT,
                    "คะแนนโหมด ${result.mode.titleTh} ของ ${save.nickname.ifBlank { "นักเรียน 6/1" }} ในเกม ห้อง ป.6/1 สาธิต VRU!"
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "แชร์การ์ดคะแนน ป.6/1 สาธิต VRU")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun renderCardBitmap(
        context: Context,
        save: PlayerSaveData,
        result: GameResultSummary
    ): Bitmap {
        val w = 1080
        val h = 1350
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)

        val displayFont: Typeface =
            ResourcesCompat.getFont(context, R.font.chakra_petch) ?: Typeface.DEFAULT_BOLD
        val bodyFont: Typeface =
            ResourcesCompat.getFont(context, R.font.kanit) ?: Typeface.DEFAULT

        // Background gradient
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, w.toFloat(), h.toFloat(),
                intArrayOf(Color.parseColor("#11131B"), Color.parseColor("#1B2130"), Color.parseColor("#131520")),
                null,
                Shader.TileMode.CLAMP
            )
        }
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

        // Left Neon Red & Right Neon Blue Switch side strips
        val leftStrip = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FF3B5C") }
        val rightStrip = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#00D2FF") }
        c.drawRoundRect(RectF(0f, 0f, 44f, h.toFloat()), 0f, 0f, leftStrip)
        c.drawRoundRect(RectF(w - 44f, 0f, w.toFloat(), h.toFloat()), 0f, 0f, rightStrip)

        // Top Title
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 64f
            typeface = Typeface.create(displayFont, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        c.drawText("ห้อง ป.6/1 สาธิต VRU", w / 2f, 150f, titlePaint)

        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#94A3B8")
            textSize = 36f
            typeface = bodyFont
            textAlign = Paint.Align.CENTER
        }
        c.drawText("ARCADE MINI-GAME SCORE CARD", w / 2f, 210f, subtitlePaint)

        // Main card box
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1F2433")
        }
        val cardRect = RectF(96f, 270f, w - 96f, 1080f)
        c.drawRoundRect(cardRect, 48f, 48f, cardPaint)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 6f
            shader = LinearGradient(
                cardRect.left, cardRect.top, cardRect.right, cardRect.bottom,
                Color.parseColor("#FF3B5C"), Color.parseColor("#00D2FF"), Shader.TileMode.CLAMP
            )
        }
        c.drawRoundRect(cardRect, 48f, 48f, borderPaint)

        val character = GameConfig.characterById(save.selectedCharacterId)
        val playerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 52f
            typeface = Typeface.create(bodyFont, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val displayName = save.nickname.ifBlank { "นักเรียน ป.6/1" }
        c.drawText("${save.avatarEmoji}  $displayName", w / 2f, 385f, playerPaint)

        val charPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            textSize = 34f
            typeface = bodyFont
            textAlign = Paint.Align.CENTER
        }
        c.drawText("ตัวละคร: ${character.nameTh} (${character.title})", w / 2f, 445f, charPaint)

        // Mode pill
        val modePillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#2B3247")
        }
        c.drawRoundRect(RectF(240f, 495f, w - 240f, 575f), 40f, 40f, modePillPaint)
        val modeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#00D2FF")
            textSize = 38f
            typeface = Typeface.create(bodyFont, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        c.drawText("${result.mode.emoji} ${result.mode.titleTh}", w / 2f, 549f, modeTextPaint)

        // Main Big Score or Time
        val bigValue = if (result.mode.isSpeedRun) {
            formatTimeMs(result.timeMs)
        } else if (result.isPassAndPlay) {
            "${result.p1Score} : ${result.p2Score}"
        } else {
            "${result.score}"
        }
        val bigLabel = if (result.mode.isSpeedRun) "เวลาที่ทำได้"
        else if (result.isPassAndPlay) "${result.p1Name} VS ${result.p2Name}"
        else "คะแนนรวม"

        val bigPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FFB703")
            textSize = 148f
            typeface = Typeface.create(displayFont, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        c.drawText(bigValue, w / 2f, 755f, bigPaint)

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#94A3B8")
            textSize = 36f
            typeface = bodyFont
            textAlign = Paint.Align.CENTER
        }
        c.drawText(bigLabel, w / 2f, 815f, labelPaint)

        // Stats row
        val statPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 36f
            typeface = bodyFont
            textAlign = Paint.Align.CENTER
        }
        val heartsText = "❤️".repeat(result.heartsLeft.coerceAtLeast(0)) + "🤍".repeat((result.maxHearts - result.heartsLeft).coerceAtLeast(0))
        c.drawText("คอมโบสูงสุด x${result.maxCombo}   •   $heartsText", w / 2f, 905f, statPaint)

        // Rank Badge Footer inside card
        val rank = GameConfig.rankForXp(save.totalRankXp)
        val rankPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#00E5FF")
            textSize = 42f
            typeface = Typeface.create(bodyFont, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        c.drawText("${rank.badgeEmoji} แรงก์: ${rank.title}", w / 2f, 995f, rankPaint)

        // Bottom caption
        val footPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 30f
            typeface = bodyFont
            textAlign = Paint.Align.CENTER
        }
        c.drawText("เล่นออฟไลน์ได้ทุกที่ • ห้อง ป.6/1 สาธิต VRU", w / 2f, 1185f, footPaint)

        if (result.isNewRecord) {
            val recPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#FF3B5C")
                textSize = 42f
                typeface = Typeface.create(displayFont, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            c.drawText("★ NEW RECORD! ★", w / 2f, 1255f, recPaint)
        }

        return bmp
    }

    fun formatTimeMs(ms: Long): String {
        val clamped = ms.coerceAtLeast(0L)
        val totalSec = clamped / 1000L
        val millis = clamped % 1000L
        return String.format(Locale.US, "%02d.%03ds", totalSec, millis)
    }
}
