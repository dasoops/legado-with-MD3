package io.legado.app.feature.reader.core.model

object ReaderTipRowLayout {
    private const val ELLIPSIS = "…"
    private const val CENTER_SIDE_WEIGHT = 0.5f

    fun lineHeight(
        fontTopPx: Float,
        fontBottomPx: Float,
    ): Float = (fontBottomPx - fontTopPx).coerceAtLeast(0f)

    fun extent(
        paddingTopPx: Float,
        fontTopPx: Float,
        fontBottomPx: Float,
        paddingBottomPx: Float,
        dividerExtentPx: Float = 0f,
    ): Float = paddingTopPx +
        lineHeight(fontTopPx, fontBottomPx) +
        paddingBottomPx +
        dividerExtentPx

    fun headerBaseline(
        paddingTopPx: Float,
        fontTopPx: Float,
    ): Float = paddingTopPx - fontTopPx

    fun footerBaseline(
        heightPx: Float,
        paddingBottomPx: Float,
        fontBottomPx: Float,
    ): Float = heightPx - paddingBottomPx - fontBottomPx

    fun contentWidth(
        rowWidthPx: Float,
        paddingLeftPx: Float,
        paddingRightPx: Float,
    ): Float = (rowWidthPx - paddingLeftPx - paddingRightPx).coerceAtLeast(0f)

    fun tipLeft(
        rowWidthPx: Float,
        paddingLeftPx: Float,
        paddingRightPx: Float,
        alignment: ReaderTipAlignment,
        widthPx: Float,
    ): Float {
        val availableWidthPx = contentWidth(rowWidthPx, paddingLeftPx, paddingRightPx)
        return when (alignment) {
            ReaderTipAlignment.START -> paddingLeftPx
            ReaderTipAlignment.CENTER -> paddingLeftPx + (availableWidthPx - widthPx) / 2f
            ReaderTipAlignment.END -> rowWidthPx - paddingRightPx - widthPx
        }
    }

    /**
     * 计算每个 tip 的最大可用宽度，超长文本按剩余空间截断，避免页眉/页脚在翻页切换时
     * 冲出页面边界或与同排其他 tip 重叠。CENTER 固定居中，左右两侧各占一半可用宽度。
     */
    fun fitWidths(
        alignments: List<ReaderTipAlignment>,
        naturalWidthsPx: List<Float>,
        rowWidthPx: Float,
        paddingLeftPx: Float,
        paddingRightPx: Float,
        gapPx: Float,
    ): List<Float> {
        require(alignments.size == naturalWidthsPx.size)
        if (alignments.isEmpty()) return emptyList()
        val availableWidthPx = contentWidth(rowWidthPx, paddingLeftPx, paddingRightPx)
        if (availableWidthPx <= 0f) return List(alignments.size) { 0f }
        val natural = naturalWidthsPx.map { it.coerceIn(0f, availableWidthPx) }
        if (alignments.size == 1) return natural.map { availableWidthPx }
        val widths = MutableList(alignments.size) { 0f }
        val startIndex = alignments.indexOf(ReaderTipAlignment.START).takeIf { it >= 0 }
        val centerIndex = alignments.indexOf(ReaderTipAlignment.CENTER).takeIf { it >= 0 }
        val endIndex = alignments.indexOf(ReaderTipAlignment.END).takeIf { it >= 0 }
        if (centerIndex == null) {
            when {
                startIndex != null && endIndex != null -> {
                    val budget = (availableWidthPx - gapPx).coerceAtLeast(0f)
                    val (startWidth, endWidth) =
                        fitPair(natural[startIndex], natural[endIndex], weightOfSecond = 1f, budgetPx = budget)
                    widths[startIndex] = startWidth
                    widths[endIndex] = endWidth
                }
                startIndex != null -> widths[startIndex] = natural[startIndex]
                endIndex != null -> widths[endIndex] = natural[endIndex]
            }
            return widths
        }
        val sideBudget = (availableWidthPx / 2f - gapPx).coerceAtLeast(0f)
        val centerNatural = natural[centerIndex]
        var centerWidth = centerNatural
        if (startIndex != null) {
            val (startWidth, centerLimit) =
                fitPair(natural[startIndex], centerNatural, CENTER_SIDE_WEIGHT, sideBudget)
            widths[startIndex] = startWidth
            centerWidth = minOf(centerWidth, centerLimit)
        }
        if (endIndex != null) {
            val (endWidth, centerLimit) =
                fitPair(natural[endIndex], centerNatural, CENTER_SIDE_WEIGHT, sideBudget)
            widths[endIndex] = endWidth
            centerWidth = minOf(centerWidth, centerLimit)
        }
        widths[centerIndex] = centerWidth
        if (startIndex != null) {
            widths[startIndex] = minOf(
                natural[startIndex],
                (sideBudget - centerWidth / 2f).coerceAtLeast(0f),
            )
        }
        if (endIndex != null) {
            widths[endIndex] = minOf(
                natural[endIndex],
                (sideBudget - centerWidth / 2f).coerceAtLeast(0f),
            )
        }
        return widths
    }

    fun ellipsize(
        text: String,
        maxWidthPx: Float,
        measureText: (String) -> Float,
    ): String {
        if (text.isEmpty() || maxWidthPx <= 0f) return ""
        if (measureText(text) <= maxWidthPx) return text
        val ellipsisWidth = measureText(ELLIPSIS)
        if (ellipsisWidth > maxWidthPx) return ""
        var low = 0
        var high = text.length
        while (low < high) {
            val middle = (low + high + 1) ushr 1
            val width = measureText(text.substring(0, middle)) + ellipsisWidth
            if (width <= maxWidthPx) {
                low = middle
            } else {
                high = middle - 1
            }
        }
        var end = low
        if (end > 0 && Character.isHighSurrogate(text[end - 1])) end--
        val prefix = if (end > 0) text.substring(0, end).trimEnd() else ""
        return prefix + ELLIPSIS
    }

    /** 按权重分配预算，使用二分水位线让短 tip 保持完整，只压缩超长 tip。 */
    private fun fitPair(
        firstNaturalPx: Float,
        secondNaturalPx: Float,
        weightOfSecond: Float,
        budgetPx: Float,
    ): Pair<Float, Float> {
        if (budgetPx <= 0f) return 0f to 0f
        if (firstNaturalPx + weightOfSecond * secondNaturalPx <= budgetPx) {
            return firstNaturalPx to secondNaturalPx
        }
        var low = 0f
        var high = maxOf(firstNaturalPx, secondNaturalPx)
        repeat(24) {
            val middle = (low + high) / 2f
            val cost = minOf(firstNaturalPx, middle) + weightOfSecond * minOf(secondNaturalPx, middle)
            if (cost <= budgetPx) {
                low = middle
            } else {
                high = middle
            }
        }
        return minOf(firstNaturalPx, low) to minOf(secondNaturalPx, low)
    }
}
