package com.andrerinas.openheadunit.aap

/**
 * Where the two corner buttons go: in the strip a display cutout (notch) takes along one edge, on
 * either side of the notch itself. On the POCO F1 in landscape, notch on the left, that strip is
 * 86 px wide and the notch fills its middle, so the corners above and below it are free.
 *
 * Measured along the edge: [length] is the edge's length, the notch runs from [notchStart] to
 * [notchEnd], and [band] is the strip's depth. Pure: no Android, no logging.
 */
object NotchCornerPolicy {

    /** One button's place, along the edge ([start], [size]) and across it ([depth] from the edge). */
    data class Slot(val start: Int, val size: Int, val depth: Int)

    /**
     * The two slots, the one before the notch first, or null when the strip is too thin or either
     * corner too short for a button a finger can hit.
     */
    fun slots(length: Int, band: Int, notchStart: Int, notchEnd: Int, margin: Int, minBand: Int, minSize: Int, maxSize: Int): Pair<Slot, Slot>? {
        val depth = band - 2 * margin
        if (depth < minBand) return null
        val before = notchStart - 2 * margin
        val after = length - notchEnd - 2 * margin
        if (before < minSize || after < minSize) return null
        val sizeBefore = before.coerceAtMost(maxSize)
        val sizeAfter = after.coerceAtMost(maxSize)
        // Each button sits in the middle of its corner.
        val first = Slot(margin + (before - sizeBefore) / 2, sizeBefore, depth)
        val second = Slot(notchEnd + margin + (after - sizeAfter) / 2, sizeAfter, depth)
        return first to second
    }
}
