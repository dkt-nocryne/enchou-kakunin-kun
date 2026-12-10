package com.bix.bixcalculator.ui.screen

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bix.bixcalculator.CalculationState
import com.bix.bixcalculator.CalculatorSettings
import com.bix.bixcalculator.quoteExtensions
import com.bix.bixcalculator.withCardFee
import com.bix.bixcalculator.ui.theme.BIXCalculatorTheme
import com.bix.bixcalculator.ui.theme.LuxuryBackground
import com.bix.bixcalculator.ui.theme.LuxuryBorder
import com.bix.bixcalculator.ui.theme.LuxuryGold
import com.bix.bixcalculator.ui.theme.LuxuryMuted
import com.bix.bixcalculator.ui.theme.LuxuryText
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun BixCalculatorScreen(
    modifier: Modifier = Modifier,
    calculatorSettings: CalculatorSettings,
    calculationState: CalculationState,
    onGoToSettings: () -> Unit,
) {
    var isTenPercentUp by remember { mutableStateOf(false) }

    val quote = quoteExtensions(calculatorSettings, calculationState)
    fun display(amount: Long) =
        if (isTenPercentUp) withCardFee(amount, calculatorSettings.cardFeePercentage) else amount
    val visibleTiers = calculatorSettings.visibleTiers

    Scaffold(
        modifier = modifier.safeDrawingPadding(),
        containerColor = LuxuryBackground,
        bottomBar = {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp).padding(top = 12.dp, bottom = 12.dp)
            ) {
                HorizontalDivider(color = LuxuryBorder)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 17.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        if (isTenPercentUp) "カード手数料 ${calculatorSettings.cardFeePercentage}% 適用" else "カード手数料なし",
                        color = LuxuryMuted, fontSize = 10.sp
                    )
                    Text("延長確認", color = LuxuryMuted, fontSize = 10.sp)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onGoToSettings,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f).height(50.dp)
                    ) {
                        Text("設定", fontSize = 16.sp)
                    }
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("カード", color = LuxuryMuted, fontSize = 12.sp)
                        Switch(checked = isTenPercentUp, onCheckedChange = { isTenPercentUp = it })
                    }
                }
            }
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = 22.dp)
        ) {
            // Measure the footer first, then share only the available content height.
            // No minimum card height: all three cards must fit without scrolling.
            val compact = maxHeight < 400.dp
            val cardGap = if (compact) 8.dp else 22.dp
            // 現在料金のスポットライト（タップで点灯、もう一度タップで消灯）
            var spotlight by rememberSaveable { mutableStateOf(false) }
            val spot by animateFloatAsState(if (spotlight) 1f else 0f, tween(300), label = "spotlight")
            val othersAlpha = 1f - 0.65f * spot
            Column(
                modifier = Modifier.fillMaxSize().padding(top = if (compact) 8.dp else 24.dp, bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CurrentChargeCard(
                    amount = display(quote.currentCharge),
                    modifier = Modifier.weight(1.12f),
                    compact = compact,
                    spot = spot,
                    onClick = { spotlight = !spotlight }
                )
                Spacer(Modifier.height(cardGap))
                Text(
                    "延長後のお会計", color = LuxuryGold, fontSize = 12.sp, textAlign = TextAlign.Center,
                    modifier = Modifier.graphicsLayer { alpha = othersAlpha }
                )
                Spacer(Modifier.height(if (compact) 8.dp else 18.dp))
                visibleTiers.forEachIndexed { tier, extension ->
                    if (tier > 0) Spacer(Modifier.height(cardGap))
                    ExtensionCard(
                        duration = extension.duration,
                        amount = display(quote.totals[tier]),
                        modifier = Modifier.weight(1f).graphicsLayer { alpha = othersAlpha },
                        compact = compact
                    )
                }
            }
        }
    }
}

@Composable
private fun CurrentChargeCard(
    amount: Long,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    spot: Float = 0f,
    onClick: () -> Unit = {}
) {
    val shape = RoundedCornerShape(5.dp)
    Box(
        modifier = modifier.fillMaxWidth()
            .spotlightHalo(spot)
            .clip(shape)
            .background(Brush.linearGradient(listOf(Color(0xFF2C2A21), Color(0xFF1D1E18), Color(0xFF25231D))))
            .border((1f + spot).dp, lerp(LuxuryBorder, LuxuryGold, spot), shape)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)
    ) {
        Box(Modifier.fillMaxSize().padding(7.dp).border(1.dp, LuxuryGold.copy(alpha = 0.19f + 0.36f * spot)))
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = if (compact) 8.dp else 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AmountText(
                amount = amount, maximumFontSize = 80f,
                modifier = Modifier.fillMaxWidth().weight(1f),
                color = lerp(LuxuryText, SpotlightText, spot)
            )
            Spacer(Modifier.height(if (compact) 4.dp else 10.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                Box(Modifier.width(19.dp).height(1.dp).background(LuxuryGold))
                Text("現在のお会計", color = LuxuryMuted, fontSize = 11.sp)
                Box(Modifier.width(19.dp).height(1.dp).background(LuxuryGold))
            }
        }
    }
}

@Composable
private fun ExtensionCard(duration: Int, amount: Long, modifier: Modifier = Modifier, compact: Boolean = false) {
    val shape = RoundedCornerShape(5.dp)
    val impact = rememberImpactFlash()
    Box(
        modifier = modifier.fillMaxWidth()
            .impactFlash(impact)
            .clip(shape)
            .background(Brush.horizontalGradient(listOf(Color(0xFF26251F), Color(0xFF1C1D18))))
            .border(1.dp, lerp(LuxuryBorder, ImpactEdge, impact.glow.value), shape)
            .impactFlashOverlay(impact)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { impact.fire() }
    ) {
        Box(Modifier.align(Alignment.CenterStart).width(2.dp).fillMaxHeight().background(LuxuryGold))
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = if (compact) 6.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.fillMaxHeight(), verticalArrangement = Arrangement.Center) {
                BoxWithConstraints(Modifier.weight(1f, fill = false)) {
                    val durationSize = with(LocalDensity.current) { maxHeight.toSp().value / 1.3f }.coerceIn(1f, 38f)
                    Text(duration.toString(), color = LuxuryGold, fontFamily = FontFamily.Serif, fontSize = durationSize.sp, maxLines = 1)
                }
                Text("分延長", color = LuxuryMuted, fontSize = 11.sp)
            }
            AmountText(amount, 80f, Modifier.weight(1f).fillMaxHeight())
        }
    }
}

// 現在料金のスポットライト：金色の縁と外側の柔らかい光
private val SpotlightText = Color(0xFFF3DFA9)

private fun Modifier.spotlightHalo(spot: Float): Modifier = drawBehind {
    if (spot <= 0f) return@drawBehind
    val radius = 5.dp.toPx()
    val step = 3.dp.toPx()
    for (i in 1..7) {
        val spread = step * i
        drawRoundRect(
            color = LuxuryGold.copy(alpha = 0.16f * spot * (1f - i / 8f)),
            topLeft = Offset(-spread, -spread),
            size = Size(size.width + spread * 2, size.height + spread * 2),
            cornerRadius = CornerRadius(radius + spread),
            style = Stroke(width = step)
        )
    }
}

// タップしたカードが「ズドン」と沈み、赤い閃光が走るエフェクト（1回タップで1回だけ光る）
private val ImpactEdge = Color(0xFFFF6B5E)
private val ImpactHalo = Color(0xFFFF3C32)
private val ImpactFlashCenter = Color(0xFFFF786E)
private val ImpactFlashEdge = Color(0xFFDC2828)
private val ImpactSweep = Color(0xFFFFBEB4)

private class ImpactFlashState(private val scope: CoroutineScope) {
    /** 縦方向のずれ（dp） */
    val drop = Animatable(0f)
    val scale = Animatable(1f)
    /** 縁と外側の光（1 → 0） */
    val glow = Animatable(0f)
    /** 閃光が横切る位置（0 → 1） */
    val sweep = Animatable(1f)

    fun fire() {
        scope.launch {
            drop.snapTo(-6f)
            drop.animateTo(0f, keyframes {
                durationMillis = 450
                5f at 160 using LinearOutSlowInEasing
                -2f at 270
            })
        }
        scope.launch {
            scale.snapTo(1.02f)
            scale.animateTo(1f, keyframes {
                durationMillis = 450
                0.985f at 160 using LinearOutSlowInEasing
            })
        }
        scope.launch {
            glow.snapTo(1f)
            glow.animateTo(0f, tween(850, easing = FastOutSlowInEasing))
        }
        scope.launch {
            sweep.snapTo(0f)
            sweep.animateTo(1f, tween(380, easing = LinearOutSlowInEasing))
        }
    }
}

@Composable
private fun rememberImpactFlash(): ImpactFlashState {
    val scope = rememberCoroutineScope()
    return remember { ImpactFlashState(scope) }
}

/** 沈み込みの動きと、カードの外側ににじむ赤い光 */
private fun Modifier.impactFlash(state: ImpactFlashState): Modifier = this
    .graphicsLayer {
        translationY = state.drop.value * density
        scaleX = state.scale.value
        scaleY = state.scale.value
    }
    .drawBehind {
        val glow = state.glow.value
        if (glow <= 0f) return@drawBehind
        val step = 2.dp.toPx()
        val radius = 5.dp.toPx()
        for (i in 1..7) {
            val spread = step * i
            drawRoundRect(
                color = ImpactHalo.copy(alpha = glow * 0.16f * (1f - i / 8f)),
                topLeft = Offset(-spread, -spread),
                size = Size(size.width + spread * 2, size.height + spread * 2),
                cornerRadius = CornerRadius(radius + spread),
                style = Stroke(width = step)
            )
        }
    }

/** カード全体を赤く照らす光と、横切る閃光 */
private fun Modifier.impactFlashOverlay(state: ImpactFlashState): Modifier = drawWithContent {
    drawContent()
    val glow = state.glow.value
    if (glow > 0f) {
        // 全体の光は縁の光より早く消す
        val flash = (glow - 0.4f).coerceAtLeast(0f) / 0.6f
        if (flash > 0f) {
            drawRect(
                Brush.radialGradient(
                    0f to ImpactFlashCenter.copy(alpha = 0.5f * flash),
                    0.7f to ImpactFlashEdge.copy(alpha = 0.15f * flash),
                    1f to Color.Transparent,
                    center = center,
                    radius = maxOf(size.width, size.height) * 0.75f
                )
            )
        }
        drawRoundRect(
            color = ImpactEdge.copy(alpha = glow),
            cornerRadius = CornerRadius(5.dp.toPx()),
            style = Stroke(width = 1.5.dp.toPx())
        )
    }
    val sweep = state.sweep.value
    if (sweep < 1f) {
        val band = size.width * 0.45f
        val x = -band + (size.width + band * 2) * sweep
        val alpha = 1f - sweep
        drawRect(
            Brush.linearGradient(
                0f to Color.Transparent,
                0.45f to ImpactSweep.copy(alpha = 0.8f * alpha),
                0.6f to ImpactFlashEdge.copy(alpha = 0.3f * alpha),
                1f to Color.Transparent,
                start = Offset(x - band / 2, 0f),
                end = Offset(x + band / 2, size.height * 0.35f)
            )
        )
    }
}

private fun amountStyle(fontSize: Float) = TextStyle(
    fontFamily = FontFamily.Serif,
    fontWeight = FontWeight.Normal,
    fontSize = fontSize.sp,
    lineHeight = (fontSize * 1.15f).sp,
    letterSpacing = (-fontSize * 0.035f).sp
)

private fun amountText(amount: Long, fontSize: Float) = buildAnnotatedString {
    withStyle(SpanStyle(fontSize = (fontSize * 0.5f).sp, letterSpacing = 0.sp)) { append("¥") }
    append(" ")
    append(String.format(Locale.JAPAN, "%,d", amount))
}

@Composable
private fun AmountText(
    amount: Long,
    maximumFontSize: Float,
    modifier: Modifier = Modifier,
    color: Color = LuxuryText
) {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.Center) {
        val fontSize = remember(amount, maximumFontSize, maxWidth, maxHeight, density) {
            val constraints = with(density) {
                Constraints(maxWidth = maxWidth.roundToPx().coerceAtLeast(1), maxHeight = maxHeight.roundToPx().coerceAtLeast(1))
            }
            var candidate = maximumFontSize
            while (candidate > 1f) {
                val layout = measurer.measure(
                    text = amountText(amount, candidate),
                    style = amountStyle(candidate),
                    softWrap = false,
                    maxLines = 1,
                    constraints = constraints
                )
                if (!layout.hasVisualOverflow) break
                candidate *= 0.95f
            }
            candidate
        }
        Text(
            text = amountText(amount, fontSize),
            style = amountStyle(fontSize),
            color = color,
            maxLines = 1,
            softWrap = false,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true)
@Composable
fun BixCalculatorScreenPreview() {
    BIXCalculatorTheme {
        BixCalculatorScreen(
            calculatorSettings = CalculatorSettings(),
            calculationState = CalculationState(
                currentCharge = "10000",
                counts = listOf(2, 1, 1, 1),
                discounts = listOf("500", "1000", "1500"),
            ),
            onGoToSettings = {},
        )
    }
}
