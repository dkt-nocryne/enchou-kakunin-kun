package com.bix.bixcalculator.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.bix.bixcalculator.ui.theme.LuxuryBackground
import com.bix.bixcalculator.ui.theme.LuxuryBorder
import com.bix.bixcalculator.ui.theme.LuxuryGold
import com.bix.bixcalculator.ui.theme.LuxurySurface
import com.bix.bixcalculator.ui.theme.LuxuryText
import com.bix.bixcalculator.ui.theme.LuxuryControl
import com.bix.bixcalculator.CalculationState
import com.bix.bixcalculator.CalculatorSettings
import com.bix.bixcalculator.util.digitsOnly
import com.bix.bixcalculator.util.replaced

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    calculatorSettings: CalculatorSettings,
    calculationState: CalculationState,
    onCalculationStateChange: (CalculationState) -> Unit,
    onGoToAdvancedSettings: () -> Unit,
    onBack: () -> Unit,
) {
    fun update(transform: CalculationState.() -> CalculationState) =
        onCalculationStateChange(calculationState.transform())

    Scaffold(
        modifier = Modifier.safeDrawingPadding().imePadding(),
        containerColor = LuxuryBackground,
        topBar = {
            TopAppBar(
                title = { Text("設定", style = MaterialTheme.typography.titleMedium) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = LuxuryBackground, titleContentColor = LuxuryText, navigationIconContentColor = LuxuryGold),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "戻る")
                    }
                },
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
            SectionTitle("現在の料金")
            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = calculationState.currentCharge,
                    onValueChange = { update { copy(currentCharge = it.digitsOnly()) } },
                    label = { Text("現在の料金") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.headlineMedium.copy(textAlign = TextAlign.End),
                )
                Button(
                    onClick = { update { copy(currentCharge = "") } },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LuxuryControl, contentColor = LuxuryText)
                ) {
                    Text("リセット")
                }
            }

            calculatorSettings.priceLabels.forEachIndexed { item, label ->
                if (label.isNotEmpty()) {
                    val count = calculationState.counts[item]
                    SettingsCounter(
                        label = label,
                        count = count,
                        onIncrement = { update { copy(counts = counts.replaced(item, count + 1)) } },
                        onDecrement = { if (count > 0) update { copy(counts = counts.replaced(item, count - 1)) } },
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "割引額",
                    style = MaterialTheme.typography.titleMedium,
                )
                Button(onClick = { update { copy(discounts = discounts.map { "" }) } }) {
                    Text("リセット")
                }
            }

            calculatorSettings.visibleTiers.forEachIndexed { tier, extension ->
                OutlinedTextField(
                    value = calculationState.discounts[tier],
                    onValueChange = { update { copy(discounts = discounts.replaced(tier, it.digitsOnly())) } },
                    label = { Text("${extension.duration}分延長の割引額") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(textAlign = TextAlign.End),
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onGoToAdvancedSettings,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("詳細設定")
            }
        }
    }
}

@Composable
fun SettingsCounter(label: String, count: Int, onIncrement: () -> Unit, onDecrement: () -> Unit) {
    CounterRow(label, count, onIncrement, onDecrement)
}
