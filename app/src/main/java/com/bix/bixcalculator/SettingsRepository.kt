package com.bix.bixcalculator

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** 料金項目（お客様・指名など）の数 */
const val PRICE_ITEM_COUNT = 4

/** 延長の段数の上限 */
const val MAX_TIER_COUNT = 3

/** 延長1段分の設定。prices は料金項目ごとの単価（PRICE_ITEM_COUNT 個） */
data class ExtensionTier(
    val duration: Int,
    val prices: List<Int>,
)

data class CalculatorSettings(
    val extensionTierCount: Int = 2,
    val tiers: List<ExtensionTier> = listOf(
        ExtensionTier(duration = 30, prices = listOf(3600, 2400, 0, 0)),
        ExtensionTier(duration = 60, prices = listOf(7200, 2400, 0, 0)),
        ExtensionTier(duration = 90, prices = listOf(10800, 4800, 0, 0)),
    ),
    /** 料金項目の名前。空の項目は使わない */
    val priceLabels: List<String> = listOf("お客様", "指名", "", ""),
    val cardFeePercentage: Int = 10,
) {
    /** 画面に表示する延長の段（1〜MAX_TIER_COUNT 段） */
    val visibleTiers: List<ExtensionTier>
        get() = tiers.take(extensionTierCount.coerceIn(1, MAX_TIER_COUNT))
}

data class CalculationState(
    val currentCharge: String = "",
    /** 料金項目ごとの人数（PRICE_ITEM_COUNT 個） */
    val counts: List<Int> = List(PRICE_ITEM_COUNT) { 0 },
    /** 延長の段ごとの割引額（MAX_TIER_COUNT 個）。アプリを閉じると消えるよう、保存しない */
    val discounts: List<String> = List(MAX_TIER_COUNT) { "" },
)

// DataStore は同じファイルに対して1つだけ作る必要がある。クラスのメンバーにすると、
// 画面回転などで Activity が作り直されたときに2つ目ができて例外になるため、ファイル直下に置く。
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsRepository(context: Context) {
    private val dataStore = context.applicationContext.dataStore

    // キー名は既存の保存データと互換のため変更しない
    private object Keys {
        val EXTENSION_TIER_COUNT = intPreferencesKey("card_count")
        val CARD_FEE_PERCENTAGE = intPreferencesKey("discount_percentage")
        val CURRENT_CHARGE = stringPreferencesKey("current_charge")

        private val priceKeyNames = listOf("price", "in_venue_nomination_price", "regular_nomination_price", "female_price")
        fun duration(tier: Int) = intPreferencesKey("duration_${tier + 1}")
        fun price(tier: Int, item: Int) = intPreferencesKey("${priceKeyNames[item]}_${tier + 1}")
        fun discount(tier: Int) = stringPreferencesKey("discount_${tier + 1}")

        val labels = listOf("male_label", "in_venue_nomination_label", "regular_nomination_label", "female_label")
            .map(::stringPreferencesKey)
        val counts = listOf("customer_count", "in_venue_nomination_count", "regular_nomination_count", "female_customer_count")
            .map(::intPreferencesKey)
    }

    val calculatorSettings: Flow<CalculatorSettings> = dataStore.data.map { preferences ->
        val defaults = CalculatorSettings()
        CalculatorSettings(
            extensionTierCount = preferences[Keys.EXTENSION_TIER_COUNT] ?: defaults.extensionTierCount,
            tiers = defaults.tiers.mapIndexed { tier, default ->
                ExtensionTier(
                    duration = preferences[Keys.duration(tier)] ?: default.duration,
                    prices = default.prices.mapIndexed { item, price -> preferences[Keys.price(tier, item)] ?: price },
                )
            },
            priceLabels = defaults.priceLabels.mapIndexed { item, label -> preferences[Keys.labels[item]] ?: label },
            cardFeePercentage = preferences[Keys.CARD_FEE_PERCENTAGE] ?: defaults.cardFeePercentage,
        )
    }

    val calculationState: Flow<CalculationState> = dataStore.data.map { preferences ->
        CalculationState(
            currentCharge = preferences[Keys.CURRENT_CHARGE] ?: "",
            counts = Keys.counts.map { preferences[it] ?: 0 },
        )
    }

    suspend fun saveCalculatorSettings(settings: CalculatorSettings) {
        dataStore.edit { preferences ->
            preferences[Keys.EXTENSION_TIER_COUNT] = settings.extensionTierCount
            settings.tiers.forEachIndexed { tier, extension ->
                preferences[Keys.duration(tier)] = extension.duration
                extension.prices.forEachIndexed { item, price -> preferences[Keys.price(tier, item)] = price }
            }
            settings.priceLabels.forEachIndexed { item, label -> preferences[Keys.labels[item]] = label }
            preferences[Keys.CARD_FEE_PERCENTAGE] = settings.cardFeePercentage
        }
    }

    suspend fun saveCalculationState(state: CalculationState) {
        dataStore.edit { preferences ->
            preferences[Keys.CURRENT_CHARGE] = state.currentCharge
            state.counts.forEachIndexed { item, count -> preferences[Keys.counts[item]] = count }
            // 割引は保存しない。以前のバージョンで保存された値が残っていれば消しておく
            repeat(MAX_TIER_COUNT) { tier -> preferences.remove(Keys.discount(tier)) }
        }
    }
}
