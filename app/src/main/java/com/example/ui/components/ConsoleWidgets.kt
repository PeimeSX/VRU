package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UnlockPopup
import com.example.ui.theme.LocalConsoleAccents
import com.example.ui.theme.SwitchGold
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * ปุ่มสไตล์ Nintendo Switch Joy-Con พร้อมเอฟเฟกต์กดยุบแบบเด้ง
 */
@Composable
fun ConsoleTileButton(
    onClick: () -> Unit,
    accentColor: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String = "",
    content: @Composable () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.95f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 500f),
        label = "tile_press"
    )
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (pressed) 2.5.dp else 1.5.dp,
            color = if (pressed) accentColor else accentColor.copy(alpha = 0.55f)
        ),
        tonalElevation = 4.dp,
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(22.dp))
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .clickable(
                enabled = enabled,
                interactionSource = interaction,
                indication = androidx.compose.material3.ripple(color = accentColor),
                onClick = onClick
            )
    ) {
        Box {
            // แถบสีด้านซ้ายสไตล์ Joy-Con
            Box(
                modifier = Modifier
                    .width(7.dp)
                    .matchParentSize()
                    .background(accentColor)
                    .align(Alignment.CenterStart)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 14.dp, top = 14.dp, bottom = 14.dp)
            ) {
                content()
            }
        }
    }
}

/**
 * แสดงหัวใจ 3 ดวง + โล่กันพลาดของเตฟาน
 */
@Composable
fun HeartsBar(
    hearts: Int,
    maxHearts: Int = 3,
    shieldReady: Boolean = false,
    infinite: Boolean = false,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (infinite) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF38BDF8).copy(alpha = 0.2f),
                border = BorderStroke(1.dp, Color(0xFF38BDF8))
            ) {
                Text(
                    text = "∞ ซ้อม",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF38BDF8),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        } else {
            for (i in 0 until maxHearts) {
                val filled = i < hearts
                Icon(
                    imageVector = if (filled) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = if (filled) "หัวใจเต็ม" else "หัวใจว่าง",
                    tint = if (filled) Color(0xFFFF3B5C) else Color(0xFF64748B),
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        if (shieldReady && !infinite) {
            Spacer(Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Filled.Shield,
                contentDescription = "โล่เตฟานพร้อมกันพลาด",
                tint = Color(0xFF38BDF8),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/**
 * ไอคอนโปรไฟล์พร้อมกรอบเรืองแสงจากร้านค้า
 */
@Composable
fun FramedAvatar(
    emoji: String,
    size: Dp = 48.dp,
    borderWidth: Dp = 2.5.dp,
    customFrameA: Color? = null,
    customFrameB: Color? = null
) {
    val accents = LocalConsoleAccents.current
    val a = customFrameA ?: accents.frameA
    val b = customFrameB ?: accents.frameB
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(listOf(a, b))
            )
            .padding(borderWidth)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Text(
            text = emoji,
            fontSize = (size.value * 0.48f).sp
        )
    }
}

/**
 * ป๊อปอัปแจ้งเตือนฉายา/ตราประทับ/เลื่อนขั้น มุมบนจอแบบไม่ขัดจังหวะการเล่น
 */
@Composable
fun UnlockPopupBanner(
    popup: UnlockPopup?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = popup != null,
        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
        modifier = modifier
    ) {
        if (popup != null) {
            val borderCol = if (popup.isRankUp) SwitchGold else LocalConsoleAccents.current.rightNeon
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xF0171A24),
                border = BorderStroke(2.dp, borderCol),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(borderCol.copy(alpha = 0.2f))
                    ) {
                        Text(popup.emoji, fontSize = 20.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = popup.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = borderCol,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = popup.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * เอฟเฟกต์ Confetti ฉลองตอนจบด่านเมื่อทำคะแนนถึงเกณฑ์เท่านั้น
 */
@Composable
fun ConfettiOverlay(
    active: Boolean,
    modifier: Modifier = Modifier
) {
    if (!active) return
    val progress = remember { Animatable(0f) }
    val particles = remember {
        val rng = Random(42)
        val palette = listOf(
            Color(0xFFFF3B5C),
            Color(0xFF00D2FF),
            Color(0xFFFFB703),
            Color(0xFF00C9A7),
            Color(0xFFEC4899),
            Color(0xFFFFFFFF)
        )
        List(70) {
            ConfettiPiece(
                xRatio = rng.nextFloat(),
                speed = 0.65f + rng.nextFloat() * 0.9f,
                drift = (rng.nextFloat() - 0.5f) * 140f,
                spin = rng.nextFloat() * 720f - 360f,
                sizePx = 10f + rng.nextFloat() * 14f,
                color = palette[rng.nextInt(palette.size)],
                delay = rng.nextFloat() * 0.35f
            )
        }
    }

    LaunchedEffect(active) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(durationMillis = 3600, easing = LinearEasing))
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val t = progress.value
        particles.forEach { p ->
            val local = ((t - p.delay) / (1f - p.delay)).coerceIn(0f, 1f)
            if (local > 0f && local < 1f) {
                val x = p.xRatio * size.width + sin(local * 6f) * p.drift * 0.4f
                val y = -40f + local * (size.height + 140f) * p.speed
                val alpha = (1f - local * 0.85f).coerceIn(0f, 1f)
                rotate(degrees = p.spin * local, pivot = Offset(x, y)) {
                    drawRect(
                        color = p.color.copy(alpha = alpha),
                        topLeft = Offset(x - p.sizePx / 2f, y - p.sizePx / 4f),
                        size = Size(p.sizePx, p.sizePx * 0.55f)
                    )
                }
            }
        }
    }
}

private data class ConfettiPiece(
    val xRatio: Float,
    val speed: Float,
    val drift: Float,
    val spin: Float,
    val sizePx: Float,
    val color: Color,
    val delay: Float
)

/**
 * หน้าจอโหลดสั้นๆ สไตล์ Nintendo Switch Boot
 */
@Composable
fun ConsoleBootSplash(
    modifier: Modifier = Modifier
) {
    val inf = rememberInfiniteTransition(label = "boot")
    val pulse by inf.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
        label = "joy_snap"
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF12141B))
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 36.dp, height = 74.dp)
                        .padding(top = (pulse.coerceAtLeast(0f)).dp)
                        .clip(RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp, topEnd = 6.dp, bottomEnd = 6.dp))
                        .background(Color(0xFFFF3B5C))
                )
                Box(
                    modifier = Modifier
                        .size(width = 36.dp, height = 74.dp)
                        .padding(bottom = ((-pulse).coerceAtLeast(0f)).dp)
                        .clip(RoundedCornerShape(topEnd = 20.dp, bottomEnd = 20.dp, topStart = 6.dp, bottomStart = 6.dp))
                        .background(Color(0xFF00D2FF))
                )
            }
            Spacer(Modifier.height(22.dp))
            Text(
                text = "ห้อง ป.6/1 สาธิต VRU",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "กำลังเปิดเครื่องเกมพกพา...",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF94A3B8)
            )
        }
    }
}

/**
 * แถบชื่อหัวจอยสไตล์คอนโซล
 */
@Composable
fun JoyConDividerBar(modifier: Modifier = Modifier) {
    val accents = LocalConsoleAccents.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(5.dp)
            .clip(RoundedCornerShape(3.dp))
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
                .background(accents.leftNeon)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
                .background(accents.rightNeon)
        )
    }
}
