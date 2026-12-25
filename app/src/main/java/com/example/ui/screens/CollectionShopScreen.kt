package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameConfig
import com.example.data.PlayerSaveData
import com.example.data.ShopCategory
import com.example.game.GameViewModel
import com.example.ui.components.FramedAvatar
import com.example.ui.components.JoyConDividerBar
import com.example.ui.theme.LocalConsoleAccents
import com.example.ui.theme.SwitchGold

@Composable
fun CollectionShopScreen(
    vm: GameViewModel,
    save: PlayerSaveData,
    modifier: Modifier = Modifier
) {
    BackHandler { vm.goHome() }
    var tabIndex by remember { mutableIntStateOf(0) }
    val accents = LocalConsoleAccents.current
    val tabs = listOf("ตราประทับ", "การ์ดเพื่อน", "ร้านค้า")

    Column(modifier = modifier.fillMaxSize()) {
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 3.dp) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                IconButton(onClick = { vm.goHome() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "กลับหน้าแรก")
                }
                Text("สมุดตรา การ์ด และร้านค้า", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SwitchGold.copy(alpha = 0.2f),
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text(
                        text = "🪙 ${save.coins}",
                        style = MaterialTheme.typography.labelLarge,
                        color = SwitchGold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
        JoyConDividerBar()
        PrimaryTabRow(selectedTabIndex = tabIndex) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = tabIndex == idx,
                    onClick = {
                        vm.sound.playTap()
                        tabIndex = idx
                    },
                    text = { Text(label, fontWeight = FontWeight.Bold) }
                )
            }
        }

        when (tabIndex) {
            // --- สมุดตราประทับความสำเร็จ ---
            0 -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    Text(
                        text = "เก็บแล้ว ${save.unlockedStampIds.size} / ${GameConfig.STAMPS.size} ดวง",
                        style = MaterialTheme.typography.titleMedium,
                        color = SwitchGold,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(GameConfig.STAMPS, key = { it.id }) { st ->
                    val unlocked = st.id in save.unlockedStampIds
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (unlocked) Color(0xFF00C9A7).copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.5.dp, if (unlocked) Color(0xFF00C9A7) else MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (unlocked) 1f else 0.7f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(if (unlocked) Color(0xFF00C9A7).copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Text(if (unlocked) st.emoji else "❔", fontSize = 24.sp)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(st.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(st.conditionDesc, style = MaterialTheme.typography.bodyMedium, color = accents.mutedText)
                                Text("+${st.bonusXp} XP • +${st.rewardCoins} เหรียญ", style = MaterialTheme.typography.labelSmall, color = SwitchGold)
                            }
                            if (unlocked) Icon(Icons.Filled.CheckCircle, "ได้ตราแล้ว", tint = Color(0xFF00C9A7))
                        }
                    }
                }
            }

            // --- การ์ดสะสมเพื่อนในห้อง ---
            1 -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    Text(
                        text = "สะสมแล้ว ${save.unlockedCardIds.size} / ${GameConfig.CHARACTERS.size} ใบ",
                        style = MaterialTheme.typography.titleMedium,
                        color = accents.rightNeon,
                        fontWeight = FontWeight.Bold
                    )
                }
                val pairs = GameConfig.CHARACTERS.chunked(2)
                items(pairs.size) { rowIdx ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        pairs[rowIdx].forEach { c ->
                            val owned = c.id in save.unlockedCardIds
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = if (owned) 2.dp else 1.dp,
                                    color = if (owned) c.accentColor else MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .alpha(if (owned) 1f else 0.6f)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(14.dp)
                                ) {
                                    FramedAvatar(
                                        emoji = if (owned) c.avatarEmoji else "🔒",
                                        size = 56.dp,
                                        customFrameA = c.accentColor,
                                        customFrameB = c.secondaryColor
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = if (owned) c.nameTh else "???",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (owned) c.title else "คะแนน ≥ ${c.unlockScoreRequired}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (owned) c.accentColor else accents.mutedText,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                        if (pairs[rowIdx].size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }

            // --- ร้านค้าแลกสกิน/ธีม/กรอบโปรไฟล์ ---
            2 -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                ShopCategory.entries.forEach { cat ->
                    item {
                        Text(
                            text = cat.titleTh,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    val itemsInCat = GameConfig.SHOP_ITEMS.filter { it.category == cat }
                    items(itemsInCat, key = { it.id }) { shopItem ->
                        val owned = shopItem.id in save.ownedItemIds
                        val equipped = shopItem.id == save.equippedSkinId ||
                            shopItem.id == save.equippedThemeId ||
                            shopItem.id == save.equippedFrameId
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                width = if (equipped) 2.5.dp else 1.2.dp,
                                color = if (equipped) SwitchGold else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(14.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            Brush.linearGradient(listOf(shopItem.primaryPreview, shopItem.secondaryPreview))
                                        )
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(shopItem.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(shopItem.desc, style = MaterialTheme.typography.labelSmall, color = accents.mutedText)
                                }
                                Spacer(Modifier.width(8.dp))
                                Button(
                                    onClick = { vm.buyOrEquipShopItem(shopItem) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = when {
                                            equipped -> Color(0xFF00C9A7)
                                            owned -> accents.rightNeon
                                            else -> SwitchGold
                                        }
                                    )
                                ) {
                                    Text(
                                        text = when {
                                            equipped -> "ใช้อยู่"
                                            owned -> "สวมใส่"
                                            else -> "🪙 ${shopItem.costCoins}"
                                        },
                                        color = Color(0xFF0E131B),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
