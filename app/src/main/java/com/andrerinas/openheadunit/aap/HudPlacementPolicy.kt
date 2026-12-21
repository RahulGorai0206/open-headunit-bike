package com.andrerinas.openheadunit.aap

/**
 * Where the projection pill sits, kept as a share of the free space (0 = left or top edge,
 * 1 = right or bottom edge), so it lands on the same spot after a rotation or a resize.
 *
 * Pure: no Android, no logging.
 */
object HudPlacementPolicy {

    /** Centred horizontally: Android Auto's rail can be on either side, never in the middle. */
    const val DEFAULT_X = 0.5f

    /** The share of [free] pixels that [offset] is, kept inside 0..1. */
    fun share(offset: Float, free: Int): Float =
        if (free <= 0) 0f else (offset / free).coerceIn(0f, 1f)

    /** The pixel offset for [share] of [free] pixels; never off the edge. */
    fun offset(share: Float, free: Int): Float =
        if (free <= 0) 0f else (share.coerceIn(0f, 1f) * free)
}
