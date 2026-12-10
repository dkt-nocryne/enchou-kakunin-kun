package com.bix.bixcalculator.update

/**
 * "v1.2.3" / "1.2" 形式のバージョン。足りない桁は0として比較する。
 */
data class AppVersion(private val parts: List<Int>) : Comparable<AppVersion> {

    override fun compareTo(other: AppVersion): Int {
        val size = maxOf(parts.size, other.parts.size)
        for (i in 0 until size) {
            val diff = parts.getOrElse(i) { 0 }.compareTo(other.parts.getOrElse(i) { 0 })
            if (diff != 0) return diff
        }
        return 0
    }

    companion object {
        private val PATTERN = Regex("""^[vV]?(\d+(?:\.\d+)*)$""")

        fun parse(text: String): AppVersion? {
            val match = PATTERN.matchEntire(text.trim()) ?: return null
            val parts = match.groupValues[1].split('.').map { it.toIntOrNull() ?: return null }
            return AppVersion(parts)
        }
    }
}
