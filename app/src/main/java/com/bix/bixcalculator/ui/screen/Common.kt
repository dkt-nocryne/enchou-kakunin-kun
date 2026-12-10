package com.bix.bixcalculator.ui.screen

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bix.bixcalculator.ui.theme.LuxuryGold

@Composable
fun SectionTitle(title: String) {
    Text(
        text = title,
        color = LuxuryGold,
        style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
        modifier = Modifier.padding(top = 20.dp, bottom = 12.dp)
    )
}
