package com.bix.bixcalculator.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.bix.bixcalculator.ui.theme.LuxuryBackground
import com.bix.bixcalculator.ui.theme.LuxuryBorder
import com.bix.bixcalculator.ui.theme.LuxuryGold
import com.bix.bixcalculator.ui.theme.LuxurySurface
import com.bix.bixcalculator.ui.theme.LuxuryText
import com.bix.bixcalculator.ui.theme.LuxuryControl
import com.bix.bixcalculator.CalculatorSettings
import com.bix.bixcalculator.ExtensionTier
import com.bix.bixcalculator.MAX_TIER_COUNT
import com.bix.bixcalculator.SettingsRepository
import com.bix.bixcalculator.util.digitsOnly
import com.bix.bixcalculator.util.replaced
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdvancedSettingsScreen(
    currentSettings: CalculatorSettings,
    settingsRepository: SettingsRepository,
    onBack: () -> Unit
) {
    // 編集中の値（文字列のまま持ち、保存時に数値へ戻す）
    var extensionTierCount by remember(currentSettings) { mutableIntStateOf(currentSettings.extensionTierCount) }
    var durations by remember(currentSettings) { mutableStateOf(currentSettings.tiers.map { it.duration.toString() }) }
    var prices by remember(currentSettings) {
        mutableStateOf(currentSettings.tiers.map { tier -> tier.prices.map { it.toString() } })
    }
    var priceLabels by remember(currentSettings) { mutableStateOf(currentSettings.priceLabels) }
    var cardFeePercentage by remember(currentSettings) { mutableStateOf(currentSettings.cardFeePercentage.toString()) }

    val newSettings = CalculatorSettings(
        extensionTierCount = extensionTierCount,
        tiers = currentSettings.tiers.mapIndexed { tier, current ->
            ExtensionTier(
                duration = durations[tier].toIntOrNull() ?: current.duration,
                prices = current.prices.mapIndexed { item, currentPrice ->
                    // 名前を空にした料金項目は使わないので単価を0にする
                    if (priceLabels[item].isBlank()) 0 else prices[tier][item].toIntOrNull() ?: currentPrice
                },
            )
        },
        priceLabels = priceLabels,
        cardFeePercentage = cardFeePercentage.toIntOrNull() ?: currentSettings.cardFeePercentage,
    )
    val settingsChanged = newSettings != currentSettings

    var showSaveConfirmDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun handleBackNavigation() {
        if (settingsChanged) {
            showSaveConfirmDialog = true
        } else {
            onBack()
        }
    }

    BackHandler {
        handleBackNavigation()
    }

    if (showSaveConfirmDialog) {
        SaveConfirmDialog(
            onConfirm = {
                scope.launch {
                    settingsRepository.saveCalculatorSettings(newSettings)
                    onBack()
                }
                showSaveConfirmDialog = false
            },
            onDismiss = {
                showSaveConfirmDialog = false
                onBack()
            },
            onDismissRequest = { showSaveConfirmDialog = false }
        )
    }

    Scaffold(
        modifier = Modifier.safeDrawingPadding().imePadding(),
        containerColor = LuxuryBackground,
        topBar = {
            TopAppBar(
                title = { Text("詳細設定", style = MaterialTheme.typography.titleMedium) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = LuxuryBackground, titleContentColor = LuxuryText, navigationIconContentColor = LuxuryGold),
                navigationIcon = {
                    IconButton(onClick = { handleBackNavigation() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .background(LuxurySurface, RoundedCornerShape(8.dp))
                .border(1.dp, LuxuryBorder, RoundedCornerShape(8.dp))
                .padding(18.dp)
        ) {
            CounterRow(
                label = "延長料金表示数",
                count = extensionTierCount,
                onIncrement = { if (extensionTierCount < MAX_TIER_COUNT) extensionTierCount++ },
                onDecrement = { if (extensionTierCount > 1) extensionTierCount-- }
            )

            HorizontalDivider(thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp), color = LuxuryBorder)
            SectionTitle("カード設定")
            SettingsTextField(
                label = "カード手数料 (%)",
                value = cardFeePercentage,
                onValueChange = { cardFeePercentage = it.digitsOnly(maxDigits = 3) }
            )

            HorizontalDivider(thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp), color = LuxuryBorder)
            SectionTitle("ラベル設定")
            priceLabels.forEachIndexed { item, label ->
                SettingsTextField(
                    label = "料金${item + 1}",
                    value = label,
                    onValueChange = { priceLabels = priceLabels.replaced(item, it) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                )
            }

            repeat(extensionTierCount.coerceIn(1, MAX_TIER_COUNT)) { tier ->
                HorizontalDivider(thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp), color = LuxuryBorder)
                SectionTitle("延長${tier + 1}")
                SettingsTextField(
                    label = "時間（分）",
                    value = durations[tier],
                    onValueChange = { durations = durations.replaced(tier, it.digitsOnly(maxDigits = 3)) }
                )
                priceLabels.forEachIndexed { item, label ->
                    if (label.isNotBlank()) {
                        SettingsTextField(
                            label = label,
                            value = prices[tier][item],
                            onValueChange = {
                                prices = prices.replaced(tier, prices[tier].replaced(item, it.digitsOnly()))
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        keyboardOptions = keyboardOptions,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        singleLine = true
    )
}

@Composable
fun CounterRow(label: String, count: Int, onIncrement: () -> Unit, onDecrement: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onDecrement,
                modifier = Modifier.size(44.dp),
                shape = CircleShape,
                contentPadding = PaddingValues(0.dp),
                colors = ButtonDefaults.buttonColors(containerColor = LuxuryControl, contentColor = LuxuryText)
            ) { Text("−") }
            Text(count.toString(), modifier = Modifier.width(30.dp), textAlign = TextAlign.Center)
            Button(
                onClick = onIncrement,
                modifier = Modifier.size(44.dp),
                shape = CircleShape,
                contentPadding = PaddingValues(0.dp),
                colors = ButtonDefaults.buttonColors(containerColor = LuxuryControl, contentColor = LuxuryText)
            ) { Text("+") }
        }
    }
}

@Composable
fun SaveConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    onDismissRequest: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text("変更を保存しますか？") },
        text = { Text("保存しない場合、変更は失われます。") },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("保存")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("破棄")
            }
        }
    )
}
