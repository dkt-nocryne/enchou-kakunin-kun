package com.bix.bixcalculator.util

/** 金額の最大桁数（9億9999万9999円まで） */
const val AMOUNT_MAX_DIGITS = 9

/**
 * 入力欄の文字列から数字以外を取り除き、桁数を制限する。
 * キーボードから「,」「.」「-」などが入っても金額として扱える文字列だけを残す。
 */
fun String.digitsOnly(maxDigits: Int = AMOUNT_MAX_DIGITS): String =
    filter { it in '0'..'9' }.take(maxDigits)
