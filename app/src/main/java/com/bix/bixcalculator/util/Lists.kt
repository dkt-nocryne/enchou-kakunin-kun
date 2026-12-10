package com.bix.bixcalculator.util

/** index 番目だけを value に置き換えた新しいリストを返す */
fun <T> List<T>.replaced(index: Int, value: T): List<T> =
    toMutableList().also { it[index] = value }
