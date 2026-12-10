package com.bix.bixcalculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.bix.bixcalculator.navigation.Screen
import com.bix.bixcalculator.ui.screen.AdvancedSettingsScreen
import com.bix.bixcalculator.ui.screen.BixCalculatorScreen
import com.bix.bixcalculator.ui.screen.SettingsScreen
import com.bix.bixcalculator.ui.screen.UpdatePrompt
import com.bix.bixcalculator.ui.theme.BIXCalculatorTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BIXCalculatorTheme {
                BixCalculatorApp()
                UpdatePrompt()
            }
        }
    }
}

@Composable
fun BixCalculatorApp() {
    val context = LocalContext.current
    val settingsRepository = remember { SettingsRepository(context) }
    val calculatorSettings by settingsRepository.calculatorSettings.collectAsState(initial = CalculatorSettings())
    val scope = rememberCoroutineScope()

    var currentScreen by remember { mutableStateOf(Screen.Calculator) }

    // 入力中の値は画面側で持ち、変わるたびに保存する。保存値は起動時に1回だけ読み込む
    var loadedState by remember { mutableStateOf<CalculationState?>(null) }
    LaunchedEffect(settingsRepository) {
        loadedState = settingsRepository.calculationState.first()
    }
    // 割引は保存せず、アプリを閉じると消える。画面回転では消えないよう rememberSaveable で持つ
    var discounts by rememberSaveable(stateSaver = listSaver(save = { it }, restore = { it })) {
        mutableStateOf(List(MAX_TIER_COUNT) { "" })
    }
    val calculationState = (loadedState ?: CalculationState()).copy(discounts = discounts)

    fun updateCalculationState(newState: CalculationState) {
        loadedState = newState
        discounts = newState.discounts
        scope.launch { settingsRepository.saveCalculationState(newState) }
    }

    BackHandler {
        when (currentScreen) {
            Screen.Settings -> currentScreen = Screen.Calculator
            Screen.AdvancedSettings -> currentScreen = Screen.Settings
            Screen.Calculator -> {
                // Calculator画面では何もしない（アプリを終了させない）
            }
        }
    }

    when (currentScreen) {
        Screen.Calculator -> BixCalculatorScreen(
            modifier = Modifier.fillMaxSize(),
            calculatorSettings = calculatorSettings,
            calculationState = calculationState,
            onGoToSettings = { currentScreen = Screen.Settings },
        )
        Screen.Settings -> SettingsScreen(
            calculatorSettings = calculatorSettings,
            calculationState = calculationState,
            onCalculationStateChange = ::updateCalculationState,
            onGoToAdvancedSettings = { currentScreen = Screen.AdvancedSettings },
            onBack = { currentScreen = Screen.Calculator },
        )
        Screen.AdvancedSettings -> AdvancedSettingsScreen(
            currentSettings = calculatorSettings,
            settingsRepository = settingsRepository,
            onBack = { currentScreen = Screen.Settings },
        )
    }
}
