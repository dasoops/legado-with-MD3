package io.legado.app.feature.reader.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ReaderTipRowLayoutTest {
    @Test
    fun `row extent includes full font padding instead of nominal text size`() {
        assertEquals(
            34f,
            ReaderTipRowLayout.extent(
                paddingTopPx = 4f,
                fontTopPx = -20f,
                fontBottomPx = 6f,
                paddingBottomPx = 3f,
                dividerExtentPx = 1f,
            ),
            0f,
        )
    }

    @Test
    fun `header and footer baselines keep font top and bottom inside padding`() {
        assertEquals(24f, ReaderTipRowLayout.headerBaseline(4f, -20f), 0f)
        assertEquals(91f, ReaderTipRowLayout.footerBaseline(100f, 3f, 6f), 0f)
    }

    @Test
    fun `single long tip is limited to padded row width`() {
        val widths = ReaderTipRowLayout.fitWidths(
            alignments = listOf(ReaderTipAlignment.START),
            naturalWidthsPx = listOf(900f),
            rowWidthPx = 400f,
            paddingLeftPx = 20f,
            paddingRightPx = 30f,
            gapPx = 8f,
        )

        assertEquals(listOf(350f), widths)
    }

    @Test
    fun `short end tip stays intact while long start tip takes remaining width`() {
        val widths = ReaderTipRowLayout.fitWidths(
            alignments = listOf(ReaderTipAlignment.START, ReaderTipAlignment.END),
            naturalWidthsPx = listOf(900f, 80f),
            rowWidthPx = 400f,
            paddingLeftPx = 20f,
            paddingRightPx = 20f,
            gapPx = 10f,
        )

        assertEquals(270f, widths[0], 0.01f)
        assertEquals(80f, widths[1], 0.01f)
    }

    @Test
    fun `center tip shares available side budget without overlapping edge tips`() {
        val widths = ReaderTipRowLayout.fitWidths(
            alignments = listOf(ReaderTipAlignment.START, ReaderTipAlignment.CENTER, ReaderTipAlignment.END),
            naturalWidthsPx = listOf(900f, 900f, 40f),
            rowWidthPx = 400f,
            paddingLeftPx = 20f,
            paddingRightPx = 20f,
            gapPx = 10f,
        )

        assertEquals(40f, widths[2], 0.01f)
        assertEquals(113.33f, widths[0], 0.01f)
        assertEquals(113.33f, widths[1], 0.01f)
        val sideBudget = 360f / 2f - 10f
        assertEquals(sideBudget, widths[0] + widths[1] / 2f, 0.01f)
        assert(widths[2] + widths[1] / 2f <= sideBudget + 0.01f)
    }

    @Test
    fun `tip positions stay inside padded content bounds`() {
        assertEquals(
            20f,
            ReaderTipRowLayout.tipLeft(400f, 20f, 20f, ReaderTipAlignment.START, 100f),
            0f,
        )
        assertEquals(
            150f,
            ReaderTipRowLayout.tipLeft(400f, 20f, 20f, ReaderTipAlignment.CENTER, 100f),
            0f,
        )
        assertEquals(
            280f,
            ReaderTipRowLayout.tipLeft(400f, 20f, 20f, ReaderTipAlignment.END, 100f),
            0f,
        )
    }

    @Test
    fun `ellipsize keeps prefix and ellipsis within max width`() {
        val text = "自己打飞机？！清纯家庭教师"

        val result = ReaderTipRowLayout.ellipsize(text, maxWidthPx = 60f) { it.length * 10f }

        assertEquals("自己打飞机…", result)
        assertEquals(60f, result.length * 10f, 0f)
    }

    @Test
    fun `ellipsize does not split surrogate pair`() {
        val text = "😀😀😀"

        val result = ReaderTipRowLayout.ellipsize(text, maxWidthPx = 25f) { candidate ->
            candidate.codePoints().count().toFloat() * 10f
        }

        assertEquals("😀…", result)
    }

    @Test
    fun `ellipsize returns empty when even ellipsis does not fit`() {
        assertEquals("", ReaderTipRowLayout.ellipsize("abc", maxWidthPx = 5f) { it.length * 10f })
        assertEquals("", ReaderTipRowLayout.ellipsize("abc", maxWidthPx = 0f) { it.length * 10f })
    }
}
