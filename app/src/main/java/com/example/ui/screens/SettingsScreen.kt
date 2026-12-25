package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.PlayerSaveData
import com.example.game.GameViewModel
import com.example.ui.components.JoyConDividerBar
import com.example.ui.theme.LocalConsoleAccents

@Composable
fun SettingsScreen(
    vm: GameViewModel,
    save: PlayerSaveData,
    modifier: Modifier = Modifier
) {
    BackHandler { vm.goHome() }
    val context = LocalContext.current
    val accents = LocalConsoleAccents.current
    var showResetConfirm by remember { mutableStateOf(false) }
    var importInput by remember { mutableStateOf("") }
    var importStatus by remember { mutableStateOf<String?>(null) }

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
                Text("ตั้งค่า & สำรองเซฟ", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }
        JoyConDividerBar()

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("เสียงและการสั่น", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.VolumeUp, null, tint = accents.rightNeon)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("เสียง 8-bit ในเครื่อง", fontWeight = FontWeight.Bold)
                                Text("เสียงกดปุ่ม ถูก/ผิด และจบด่าน", style = MaterialTheme.typography.labelSmall, color = accents.mutedText)
                            }
                            Switch(checked = save.soundEnabled, onCheckedChange = { vm.toggleSound() })
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Vibration, null, tint = accents.leftNeon)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("ระบบสั่น (Haptic)", fontWeight = FontWeight.Bold)
                                Text("สั่นเบาๆ ตอนกด ตอบผิด และเสียหัวใจ", style = MaterialTheme.typography.labelSmall, color = accents.mutedText)
                            }
                            Switch(checked = save.hapticEnabled, onCheckedChange = { vm.toggleHaptic() })
                        }
                    }
                }
            }

            // Export / Import Save Code
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, accents.rightNeon.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("💾 สำรอง / กู้คืนเซฟในเครื่อง", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(
                            text = "คัดลอกโค้ดเซฟเก็บไว้หรือย้ายไปเครื่องอื่นได้ทันที ไม่ต้องใช้อินเทอร์เน็ต",
                            style = MaterialTheme.typography.bodyMedium,
                            color = accents.mutedText
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = {
                                val code = vm.exportSaveCode()
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("VRU61_SAVE", code))
                                Toast.makeText(context, "คัดลอกโค้ดเซฟเรียบร้อยแล้ว!", Toast.LENGTH_SHORT).show()
                                vm.sound.playCorrect()
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accents.rightNeon),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.ContentCopy, null, tint = Color(0xFF06202B))
                            Spacer(Modifier.width(8.dp))
                            Text("คัดลอกโค้ดเซฟ (Export)", color = Color(0xFF06202B), fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(14.dp))
                        OutlinedTextField(
                            value = importInput,
                            onValueChange = { importInput = it },
                            label = { Text("วางโค้ดเซฟ VRU61-...") },
                            maxLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                                val res = vm.importSaveCode(importInput)
                                importStatus = res.fold(
                                    onSuccess = { msg ->
                                        importInput = ""
                                        msg
                                    },
                                    onFailure = { e -> e.message ?: "โค้ดไม่ถูกต้อง" }
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Restore, null)
                            Spacer(Modifier.width(8.dp))
                            Text("กู้คืนเซฟจากโค้ด (Import)", fontWeight = FontWeight.Bold)
                        }
                        if (importStatus != null) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = importStatus.orEmpty(),
                                style = MaterialTheme.typography.labelLarge,
                                color = accents.rightNeon
                            )
                        }
                    }
                }
            }

            // Reset Save
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, Color(0xFFFF3B5C).copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("รีเซ็ตข้อมูล", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { showResetConfirm = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFF3B5C)),
                            border = BorderStroke(1.2.dp, Color(0xFFFF3B5C)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.DeleteForever, null)
                            Spacer(Modifier.width(8.dp))
                            Text("ล้างเซฟทั้งหมดและเริ่มใหม่", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("ยืนยันการรีเซ็ตเซฟ?") },
            text = { Text("สถิติ ตราประทับ เหรียญ และแรงก์ทั้งหมดจะถูกลบถาวร แนะนำให้คัดลอกโค้ดเซฟเก็บไว้ก่อนนะ") },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        vm.resetAllData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF3B5C))
                ) {
                    Text("ยืนยันลบ", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("ยกเลิก") }
            }
        )
    }
}
