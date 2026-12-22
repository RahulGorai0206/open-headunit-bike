package com.andrerinas.openheadunit.aap

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Rect
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.os.Build
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.Toast
import com.andrerinas.openheadunit.App
import com.andrerinas.openheadunit.R
import com.andrerinas.openheadunit.utils.ScreenOrientationPolicy
import com.andrerinas.openheadunit.utils.Settings
import com.andrerinas.openheadunit.utils.AppLog
import com.andrerinas.openheadunit.utils.ToastUtils
import com.andrerinas.openheadunit.utils.VolumeLock

/**
 * Two buttons in the corners beside the notch, a strip Android Auto leaves empty: the first locks
 * the volume ([VolumeLock]), the second swaps the screen between portrait and landscape
 * ([OrientationTogglePolicy]).
 *
 * Placed from the window's display cutout ([NotchCornerPolicy]) on whichever edge the notch is, and
 * hidden when there is no notch or its corners are too small for a finger.
 */
class NotchCornerButtons(private val context: Context) {

    /** Each button's background shape, so [render] can recolour its outline. */
    private val shapes = HashMap<View, GradientDrawable>()

    private val volumeButton = button(R.drawable.ic_volume_white) { toggleVolumeLock() }
    private val rotateButton = button(R.drawable.ic_screen_rotation_white) { toggleOrientation() }
        .apply { contentDescription = context.getString(R.string.projection_rotate_button) }

    private var container: FrameLayout? = null

    fun attachTo(container: FrameLayout) {
        this.container = container
        listOf(volumeButton, rotateButton).forEach { b ->
            (b.parent as? FrameLayout)?.removeView(b)
            b.visibility = View.GONE
            container.addView(b, FrameLayout.LayoutParams(0, 0, Gravity.TOP or Gravity.START))
        }
        container.addOnLayoutChangeListener { _, l, t, r, b, ol, ot, or_, ob ->
            if (r - l != or_ - ol || b - t != ob - ot) container.post { place() }
        }
        container.post { place() }
        render()
    }

    /** Keeps both above a rebuilt video view. */
    fun bringToFront() {
        volumeButton.bringToFront()
        rotateButton.bringToFront()
    }

    /** Called when the screen comes back, in case a new session cleared the lock meanwhile. */
    fun refresh() = render()

    private fun place() {
        val parent = container ?: return
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P || parent.width == 0) return hide()
        val cutout = parent.rootWindowInsets?.displayCutout ?: return hide()
        val origin = IntArray(2).also { parent.getLocationInWindow(it) }
        val w = parent.width
        val h = parent.height
        // The notch in this view's own coordinates.
        val rects = cutout.boundingRects.map { Rect(it).apply { offset(-origin[0], -origin[1]) } }
        // Thin: the POCO F1's strip is only 86 px (31 dp) deep.
        val margin = dp(3)
        fun slots(length: Int, band: Int, start: Int, end: Int) =
            NotchCornerPolicy.slots(length, band, start, end, margin, minBand = dp(20), minSize = dp(40), maxSize = dp(88))

        val left = cutout.safeInsetLeft
        val right = cutout.safeInsetRight
        val top = cutout.safeInsetTop
        val bottom = cutout.safeInsetBottom
        when {
            left > 0 -> {
                val notch = rects.firstOrNull { it.left <= 0 } ?: return hide()
                val pair = slots(h, left, notch.top, notch.bottom) ?: return hide()
                put(volumeButton, margin, pair.first.start, pair.first.depth, pair.first.size)
                put(rotateButton, margin, pair.second.start, pair.second.depth, pair.second.size)
            }
            right > 0 -> {
                val notch = rects.firstOrNull { it.right >= w } ?: return hide()
                val pair = slots(h, right, notch.top, notch.bottom) ?: return hide()
                val x = w - margin - pair.first.depth
                put(volumeButton, x, pair.first.start, pair.first.depth, pair.first.size)
                put(rotateButton, x, pair.second.start, pair.second.depth, pair.second.size)
            }
            top > 0 -> {
                val notch = rects.firstOrNull { it.top <= 0 } ?: return hide()
                val pair = slots(w, top, notch.left, notch.right) ?: return hide()
                put(volumeButton, pair.first.start, margin, pair.first.size, pair.first.depth)
                put(rotateButton, pair.second.start, margin, pair.second.size, pair.second.depth)
            }
            bottom > 0 -> {
                val notch = rects.firstOrNull { it.bottom >= h } ?: return hide()
                val pair = slots(w, bottom, notch.left, notch.right) ?: return hide()
                val y = h - margin - pair.first.depth
                put(volumeButton, pair.first.start, y, pair.first.size, pair.first.depth)
                put(rotateButton, pair.second.start, y, pair.second.size, pair.second.depth)
            }
            else -> hide()
        }
    }

    private fun put(button: View, x: Int, y: Int, width: Int, height: Int) {
        val lp = button.layoutParams as FrameLayout.LayoutParams
        if (lp.width != width || lp.height != height || lp.leftMargin != x || lp.topMargin != y) {
            lp.width = width
            lp.height = height
            lp.leftMargin = x
            lp.topMargin = y
            button.layoutParams = lp
        }
        button.visibility = View.VISIBLE
    }

    private fun hide() {
        volumeButton.visibility = View.GONE
        rotateButton.visibility = View.GONE
    }

    /**
     * Saves the other orientation and tells the screen, the way Quick Settings does. The projection
     * turns, and the session reconnects in the new shape ([ScreenOrientationPolicy.redrawsSession]),
     * since a running stream cannot change its resolution.
     */
    private fun toggleOrientation() {
        val settings = App.provide(context).settings
        val shownLandscape = context.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        val next = OrientationTogglePolicy.next(settings.screenOrientation, shownLandscape)
        AppLog.i("NotchCornerButtons: orientation ${settings.screenOrientation} -> $next")
        settings.screenOrientation = next
        settings.commit()
        context.sendBroadcast(Intent(AapService.ACTION_ORIENTATION_CHANGED).setPackage(context.packageName))
        ToastUtils.showToast(
            context,
            context.getString(if (next == Settings.ScreenOrientation.PORTRAIT) R.string.projection_rotated_portrait else R.string.projection_rotated_landscape),
            Toast.LENGTH_SHORT, force = true
        )
    }

    private fun toggleVolumeLock() {
        if (VolumeLock.isLocked) VolumeLock.unlock() else VolumeLock.lock(context)
        render()
        ToastUtils.showToast(
            context,
            context.getString(if (VolumeLock.isLocked) R.string.projection_volume_locked_toast else R.string.projection_volume_unlocked_toast),
            Toast.LENGTH_SHORT, force = true
        )
    }

    private fun render() {
        val locked = VolumeLock.isLocked
        volumeButton.setColorFilter(if (locked) LOCKED else Color.WHITE)
        shapes[volumeButton]?.setStroke(dp(if (locked) 2 else 1), if (locked) LOCKED else STROKE)
        volumeButton.contentDescription =
            context.getString(if (locked) R.string.projection_volume_unlock else R.string.projection_volume_lock)
    }

    private fun button(icon: Int, onClick: () -> Unit): ImageView {
        val shape = GradientDrawable().apply {
            cornerRadius = dp(14).toFloat()
            setColor(BACKGROUND)
            setStroke(dp(1), STROKE)
        }
        return ImageView(context).apply {
            setImageResource(icon)
            scaleType = ImageView.ScaleType.CENTER
            setColorFilter(Color.WHITE)
            background = RippleDrawable(ColorStateList.valueOf(Color.argb(0x55, 255, 255, 255)), shape, null)
            isClickable = true
            isFocusable = true
            elevation = dp(4).toFloat()
            setOnClickListener {
                AppLog.i("NotchCornerButtons: ${contentDescription} pressed")
                onClick()
            }
        }.also { shapes[it] = shape }
    }

    private fun dp(value: Int): Int = (value * context.resources.displayMetrics.density + 0.5f).toInt()

    private companion object {
        val BACKGROUND = Color.argb(0xB3, 0x12, 0x14, 0x18)
        val STROKE = Color.argb(0x40, 0xFF, 0xFF, 0xFF)
        val LOCKED = Color.rgb(0xFD, 0xD6, 0x63)
    }
}
