package com.bix.bixcalculator.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppVersionTest {

    private fun v(text: String) = requireNotNull(AppVersion.parse(text))

    @Test
    fun `vプレフィックスの有無に関わらず解析できる`() {
        assertEquals(0, v("v1.2.3").compareTo(v("1.2.3")))
        assertEquals(0, v("V1.0").compareTo(v("1.0.0")))
    }

    @Test
    fun `数値として比較する`() {
        assertTrue(v("v1.10.0") > v("v1.9.9"))
        assertTrue(v("v2.0.0") > v("v1.99.99"))
        assertTrue(v("v1.0.1") > v("v1.0"))
    }

    @Test
    fun `不正な文字列はnull`() {
        assertNull(AppVersion.parse(""))
        assertNull(AppVersion.parse("latest"))
        assertNull(AppVersion.parse("v1.2.3-beta"))
        assertNull(AppVersion.parse("v1..2"))
    }
}
