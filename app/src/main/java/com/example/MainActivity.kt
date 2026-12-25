package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.AppScreen
import com.example.game.GameViewModel
import com.example.game.screens.GameHostScreen
import com.example.ui.components.ConsoleBootSplash
import com.example.ui.components.UnlockPopupBanner
import com.example.ui.screens.CharacterSelectScreen
import com.example.ui.screens.CollectionShopScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PassPlaySetupDialog
import com.example.ui.screens.PracticePickerDialog
import com.example.ui.screens.ProfileSetupDialog
import com.example.ui.screens.RankMissionsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    private val vm: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Vru61App(vm = vm)
        }
    }
}

@Composable
fun Vru61App(vm: GameViewModel) {
    val save by vm.save.collectAsStateWithLifecycle()
    val screen by vm.screen.collectAsStateWithLifecycle()
    val isBooting by vm.isBooting.collectAsStateWithLifecycle()
    val showProfileDialog by vm.showProfileDialog.collectAsStateWithLifecycle()
    val showPracticePicker by vm.showPracticePicker.collectAsStateWithLifecycle()
    val showPassPlayDialog by vm.showPassPlayDialog.collectAsStateWithLifecycle()
    val lastResult by vm.lastResult.collectAsStateWithLifecycle()
    val activePopup by vm.activePopup.collectAsStateWithLifecycle()

    MyApplicationTheme(
        themeId = save.equippedThemeId,
        skinId = save.equippedSkinId,
        frameId = save.equippedFrameId
    ) {
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                AnimatedContent(
                    targetState = screen,
                    transitionSpec = {
                        fadeIn(tween(180)) togetherWith fadeOut(tween(150))
                    },
                    label = "screen_transition"
                ) { current ->
                    when (current) {
                        is AppScreen.Home -> HomeScreen(vm = vm, save = save)
                        is AppScreen.Characters -> CharacterSelectScreen(vm = vm, save = save)
                        is AppScreen.RankMissions -> RankMissionsScreen(vm = vm, save = save)
                        is AppScreen.CollectionShop -> CollectionShopScreen(vm = vm, save = save)
                        is AppScreen.Settings -> SettingsScreen(vm = vm, save = save)
                        is AppScreen.Playing -> GameHostScreen(
                            vm = vm,
                            mode = current.mode,
                            isPractice = current.isPractice,
                            sessionId = current.sessionId,
                            character = vm.activeCharacter(),
                            p1Name = current.p1Name,
                            p2Name = current.p2Name,
                            result = lastResult
                        )
                    }
                }

                // Non-blocking top unlock notification banner
                UnlockPopupBanner(
                    popup = activePopup,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 10.dp)
                )

                // Dialogs
                if (showProfileDialog && !isBooting) {
                    ProfileSetupDialog(
                        save = save,
                        onDismiss = { vm.dismissProfileEditor() },
                        onSave = { name, emoji, charId -> vm.saveProfile(name, emoji, charId) }
                    )
                }
                if (showPracticePicker) {
                    PracticePickerDialog(
                        onDismiss = { vm.dismissPracticePicker() },
                        onPickMode = { target -> vm.startPractice(target) }
                    )
                }
                if (showPassPlayDialog) {
                    PassPlaySetupDialog(
                        defaultP1 = save.nickname,
                        onDismiss = { vm.dismissPassPlayDialog() },
                        onStart = { p1, p2 -> vm.startPassAndPlay(p1, p2) }
                    )
                }
            }
        }

        // Boot splash overlay
        AnimatedVisibility(
            visible = isBooting,
            enter = fadeIn(),
            exit = fadeOut(tween(350))
        ) {
            ConsoleBootSplash(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            )
        }
    }
}
