package com.bix.bixcalculator

/**
 * 延長後のお会計 = 現在のお会計 + Σ(人数 × その段の単価) − その段の割引額
 */
fun extensionTotal(currentCharge: Long, counts: List<Int>, prices: List<Int>, discount: Long): Long =
    currentCharge + counts.indices.sumOf { item -> counts[item].toLong() * prices[item] } - discount

/**
 * カード手数料を上乗せし、100円単位で切り上げる。
 * ceil(amount × (100 + percentage) / 100 / 100) × 100 と同じ。
 */
fun withCardFee(amount: Long, percentage: Int): Long =
    (amount * (100L + percentage) + 9999) / 10000 * 100

/** 現在のお会計と、表示する各段の延長後のお会計（カード手数料の適用前） */
data class ExtensionQuote(val currentCharge: Long, val totals: List<Long>)

fun quoteExtensions(settings: CalculatorSettings, state: CalculationState): ExtensionQuote {
    val currentCharge = state.currentCharge.toLongOrNull() ?: 0L
    val totals = settings.visibleTiers.mapIndexed { tier, extension ->
        val discount = state.discounts.getOrNull(tier)?.toLongOrNull() ?: 0L
        extensionTotal(currentCharge, state.counts, extension.prices, discount)
    }
    return ExtensionQuote(currentCharge, totals)
}
