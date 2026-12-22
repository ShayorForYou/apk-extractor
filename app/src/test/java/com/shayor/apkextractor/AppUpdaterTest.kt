package com.shayor.apkextractor

import com.shayor.apkextractor.data.NoteLine
import com.shayor.apkextractor.data.compareVersions
import com.shayor.apkextractor.data.parseReleaseNotes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdaterTest {

    @Test
    fun `versions compare by number, not as text`() {
        assertTrue(compareVersions("2.10.0", "2.9.9") > 0)
        assertTrue(compareVersions("v2.0.1", "2.0.0") > 0)
        assertTrue(compareVersions("1.9", "2.0.0") < 0)
        assertEquals(0, compareVersions("2.1", "2.1.0"))
        assertEquals(0, compareVersions("v2.0.0", "2.0.0"))
    }

    @Test
    fun `a pre-release comes before its release`() {
        assertTrue(compareVersions("2.1.0-beta", "2.1.0") < 0)
        assertTrue(compareVersions("2.1.0-beta", "2.0.0") > 0)
    }

    @Test
    fun `notes keep headings, bullets and bold, and drop the download section`() {
        val lines = parseReleaseNotes(
            """
            Intro line.

            ## What's new

            - **Bold.** Then `code` and a [link](https://example.com).

            ## Download

            Get the APK.

            ## Fixes
            - One
            """.trimIndent(),
        )
        assertEquals(
            listOf(
                NoteLine(NoteLine.Kind.Text, listOf("Intro line." to false)),
                NoteLine(NoteLine.Kind.Heading, listOf("What's new" to false)),
                NoteLine(NoteLine.Kind.Bullet, listOf("Bold." to true, " Then code and a link." to false)),
                NoteLine(NoteLine.Kind.Heading, listOf("Fixes" to false)),
                NoteLine(NoteLine.Kind.Bullet, listOf("One" to false)),
            ),
            lines,
        )
    }
}
