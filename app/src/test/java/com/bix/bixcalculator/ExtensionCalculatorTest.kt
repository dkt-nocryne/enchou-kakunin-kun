package com.bix.bixcalculator

import com.bix.bixcalculator.util.digitsOnly
import org.junit.Assert.assertEquals
import org.junit.Test

class ExtensionCalculatorTest {

    private val settings = CalculatorSettings(extensionTierCount = 3)

    private fun state(charge: String, counts: List<Int>, discounts: List<String> = listOf("", "", "")) =
        CalculationState(currentCharge = charge, counts = counts, discounts = discounts)

    @Test
    fun `延長後のお会計は 現在 + 人数×単価 − 割引`() {
        val quote = quoteExtensions(settings, state("10000", listOf(2, 1, 0, 0), listOf("500", "1000", "")))

        assertEquals(10000L, quote.currentCharge)
        // 30分: 10000 + 2×3600 + 1×2400 − 500
        // 60分: 10000 + 2×7200 + 1×2400 − 1000
        // 90分: 10000 + 2×10800 + 1×4800
        assertEquals(listOf(19100L, 25800L, 36400L), quote.totals)
    }

    @Test
    fun `表示する段数だけ計算する`() {
        val quote = quoteExtensions(settings.copy(extensionTierCount = 2), state("5000", listOf(1, 0, 0, 0)))
        assertEquals(listOf(8600L, 12200L), quote.totals)

        // 範囲外の段数は1〜3段に丸める（従来どおり）
        assertEquals(1, quoteExtensions(settings.copy(extensionTierCount = 0), state("", listOf(0, 0, 0, 0))).totals.size)
        assertEquals(3, quoteExtensions(settings.copy(extensionTierCount = 5), state("", listOf(0, 0, 0, 0))).totals.size)
    }

    @Test
    fun `未入力は0円として扱う`() {
        val quote = quoteExtensions(settings, state("", listOf(0, 0, 0, 0)))
        assertEquals(0L, quote.currentCharge)
        assertEquals(listOf(0L, 0L, 0L), quote.totals)
    }

    @Test
    fun `カード手数料は上乗せ後に100円単位で切り上げる`() {
        assertEquals(21100L, withCardFee(19100, 10)) // 21010 → 21100
        assertEquals(11000L, withCardFee(10000, 10)) // ちょうど
        assertEquals(100L, withCardFee(1, 10))
        assertEquals(0L, withCardFee(0, 10))
        assertEquals(19100L, withCardFee(19100, 0))
    }

    @Test
    fun `従来の計算式と同じ結果になる`() {
        val cases = listOf(
            Triple("0", listOf(0, 0, 0, 0), listOf("", "", "")),
            Triple("12345", listOf(3, 2, 1, 4), listOf("100", "", "99999")),
            Triple("987654", listOf(10, 0, 5, 0), listOf("", "3000", "")),
            Triple("1000", listOf(0, 0, 0, 0), listOf("5000", "5000", "5000")), // 割引が会計を上回る
        )
        val custom = settings.copy(
            tiers = listOf(
                ExtensionTier(40, listOf(3000, 2000, 1500, 500)),
                ExtensionTier(80, listOf(6000, 2000, 3000, 1000)),
                ExtensionTier(120, listOf(9000, 4000, 4500, 1500)),
            ),
        )
        for (s in listOf(settings, custom)) {
            for ((charge, counts, discounts) in cases) {
                val quote = quoteExtensions(s, state(charge, counts, discounts))
                s.tiers.forEachIndexed { tier, extension ->
                    val expected = legacyTotal(charge, counts, extension.prices, discounts[tier])
                    assertEquals(expected, quote.totals[tier])
                    for (fee in listOf(0, 8, 10, 15)) {
                        assertEquals(legacyPercentageUp(expected, fee), withCardFee(quote.totals[tier], fee))
                    }
                }
            }
        }
    }

    @Test
    fun `入力欄は数字だけを残す`() {
        assertEquals("12000", "12,000".digitsOnly())
        assertEquals("1500", "-1.500".digitsOnly())
        assertEquals("", "abc".digitsOnly())
        assertEquals("123456789", "1234567890".digitsOnly())
        assertEquals("100", "1000".digitsOnly(maxDigits = 3))
    }

    /** 変更前の BixCalculatorScreen にあった計算式 */
    private fun legacyTotal(charge: String, counts: List<Int>, prices: List<Int>, discount: String): Long =
        (charge.toLongOrNull() ?: 0L) +
            (counts[0] * prices[0] + counts[1] * prices[1] + counts[2] * prices[2] + counts[3] * prices[3]) -
            (discount.toLongOrNull() ?: 0L)

    /** 変更前の calculatePercentageUp */
    private fun legacyPercentageUp(amount: Long, percentage: Int): Long {
        val multiplier = 100L + percentage
        val increasedAmount = amount * multiplier
        val temp = (increasedAmount + 9999) / 10000
        return temp * 100
    }
}
