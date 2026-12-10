package com.bix.bixcalculator.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FindUpdateTest {

    private val apk = ReleaseAsset("enchou-kakunin-kun-v1.1.0.apk", "https://example.com/app.apk")

    @Test
    fun `新しいリリースがあればAPKのURLを返す`() {
        val release = Release("v1.1.0", "変更点", listOf(ReleaseAsset("notes.txt", "https://example.com/n"), apk))
        assertEquals(
            UpdateInfo("v1.1.0", "変更点", "https://example.com/app.apk"),
            findUpdate("v1.0", release)
        )
    }

    @Test
    fun `同じか古いバージョンならnull`() {
        assertNull(findUpdate("v1.1.0", Release("v1.1.0", "", listOf(apk))))
        assertNull(findUpdate("v1.2.0", Release("v1.1.0", "", listOf(apk))))
    }

    @Test
    fun `APKが添付されていなければnull`() {
        assertNull(findUpdate("v1.0", Release("v1.1.0", "", emptyList())))
    }

    @Test
    fun `バージョンが解析できなければnull`() {
        assertNull(findUpdate("v1.0", Release("nightly", "", listOf(apk))))
        assertNull(findUpdate("dev", Release("v1.1.0", "", listOf(apk))))
    }
}
