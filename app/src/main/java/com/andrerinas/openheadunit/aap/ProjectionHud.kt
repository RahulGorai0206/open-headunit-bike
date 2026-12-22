package com.andrerinas.openheadunit.aap

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.content.res.ColorStateList
import android.os.BatteryManager
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.andrerinas.openheadunit.R
import com.andrerinas.openheadunit.utils.AppLog

/**
 * A small pill in the top corner of the projection screen: this unit's battery, and a lock button.
 *
 * Android Auto's status bar shows the phone's battery, never the head unit's, so on a unit that
 * runs on its own battery (an old phone on a bike) nothing else says when it is running low.
 *
 * The lock button blocks every touch on the screen but its own while it is on ([isLocked]); the
 * projection screen asks [isOnLockButton] at each new touch and drops the rest ([HudLockPolicy]).
 *
 * It starts at the top centre, clear of Android Auto's rail, which can be on either side. Dragging
 * the battery half moves it; where it was left is kept as a share of the screen
 * ([HudPlacementPolicy]), so a rotation or another resolution keeps it on the same spot.
 */
class ProjectionHud(private val context: Context) {

    val view: LinearLayout
    private val batteryIcon: ImageView
    private val batteryText: TextView
    private val lockButton: ImageView
    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private var registered = false

    /** Off at every new session ([ProjectionLocks.newSession]); kept while the screen is rebuilt. */
    val isLocked: Boolean get() = ProjectionLocks.touchLocked

    /** Called after every press of the lock button with the new state. */
    var onLockChanged: ((Boolean) -> Unit)? = null

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(c: Context?, intent: Intent?) {
            intent?.let(::renderBattery)
        }
    }

    init {
        // A lock saved by an earlier build is dropped, so nothing starts a session locked.
        prefs.edit().remove("locked").apply()
        val pad = dp(9)
        view = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(2), dp(2), dp(2))
            background = GradientDrawable().apply {
                cornerRadius = dp(28).toFloat()
                setColor(BACKGROUND)
                setStroke(dp(1), STROKE)
            }
            elevation = dp(4).toFloat()
        }
        batteryIcon = ImageView(context).apply {
            setImageResource(R.drawable.ic_battery_white)
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }
        view.addView(batteryIcon, LinearLayout.LayoutParams(dp(18), dp(18)))
        batteryText = TextView(context).apply {
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            maxLines = 1
            text = "--%"
        }
        view.addView(batteryText, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { marginStart = dp(4); marginEnd = dp(10) })
        view.addView(View(context).apply { setBackgroundColor(STROKE) },
            LinearLayout.LayoutParams(dp(1), dp(22)))
        lockButton = ImageView(context).apply {
            setPadding(pad, pad, pad, pad)
            isClickable = true
            isFocusable = true
            background = RippleDrawable(
                ColorStateList.valueOf(Color.argb(0x55, 255, 255, 255)),
                null,
                GradientDrawable().apply { shape = GradientDrawable.OVAL; setColor(Color.WHITE) }
            )
            setOnClickListener { toggleLock() }
        }
        view.addView(lockButton, LinearLayout.LayoutParams(dp(40), dp(40)).apply { marginStart = dp(2) })
        renderLock()
        enableDrag()
    }

    /** Puts the pill on [container], above what is already there, where it was last left. */
    fun attachTo(container: FrameLayout) {
        (view.parent as? FrameLayout)?.removeView(view)
        container.addView(view, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT,
            FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.TOP or Gravity.START
        ))
        container.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> place() }
        view.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> place() }
    }

    /** Applies the saved share (or the top-centre default) to the container's current size. */
    private fun place() {
        val parent = view.parent as? View ?: return
        if (dragging || parent.width == 0 || view.width == 0) return
        val freeX = parent.width - view.width
        val freeY = parent.height - view.height
        view.x = HudPlacementPolicy.offset(
            prefs.getFloat(KEY_X, HudPlacementPolicy.DEFAULT_X), freeX)
        view.y = if (prefs.contains(KEY_Y)) HudPlacementPolicy.offset(prefs.getFloat(KEY_Y, 0f), freeY)
            else dp(MARGIN_DP).toFloat().coerceAtMost(freeY.coerceAtLeast(0).toFloat())
    }

    private var dragging = false

    /** A drag on the pill (the lock button keeps its own touches) moves it and remembers where. */
    private fun enableDrag() {
        val slop = ViewConfiguration.get(context).scaledTouchSlop
        var downX = 0f
        var downY = 0f
        var startX = 0f
        var startY = 0f
        view.setOnTouchListener { v, e ->
            val parent = v.parent as? View ?: return@setOnTouchListener false
            when (e.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    downX = e.rawX; downY = e.rawY; startX = v.x; startY = v.y
                    dragging = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = e.rawX - downX
                    val dy = e.rawY - downY
                    if (!dragging && (Math.abs(dx) > slop || Math.abs(dy) > slop)) dragging = true
                    if (dragging) {
                        v.x = (startX + dx).coerceIn(0f, (parent.width - v.width).coerceAtLeast(0).toFloat())
                        v.y = (startY + dy).coerceIn(0f, (parent.height - v.height).coerceAtLeast(0).toFloat())
                    }
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    if (dragging) {
                        prefs.edit()
                            .putFloat(KEY_X, HudPlacementPolicy.share(v.x, parent.width - v.width))
                            .putFloat(KEY_Y, HudPlacementPolicy.share(v.y, parent.height - v.height))
                            .apply()
                        dragging = false
                    }
                    true
                }
                else -> false
            }
        }
    }

    /** Starts following the battery. ACTION_BATTERY_CHANGED is sticky, so the first value is immediate. */
    fun start() {
        if (registered) return
        val sticky = try {
            ContextCompat.registerReceiver(
                context, batteryReceiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED),
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
        } catch (e: Exception) {
            AppLog.w("ProjectionHud: battery receiver not registered: ${e.message}")
            return
        }
        registered = true
        sticky?.let(::renderBattery)
    }

    fun stop() {
        if (!registered) return
        registered = false
        try { context.unregisterReceiver(batteryReceiver) } catch (_: Exception) { }
    }

    private fun renderBattery(intent: Intent) {
        val percent = BatteryBadgePolicy.percent(
            intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1),
            intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        ) ?: return
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val tone = BatteryBadgePolicy.tone(percent, charging)
        val color = when (tone) {
            BatteryBadgePolicy.Tone.CHARGING -> CHARGING
            BatteryBadgePolicy.Tone.LOW -> LOW
            BatteryBadgePolicy.Tone.NORMAL -> Color.WHITE
        }
        batteryIcon.setImageResource(if (charging) R.drawable.ic_battery_charging_white else R.drawable.ic_battery_white)
        batteryIcon.setColorFilter(color)
        batteryText.setTextColor(color)
        batteryText.text = "$percent%"
        view.contentDescription = context.getString(
            if (charging) R.string.projection_battery_charging_label else R.string.projection_battery_label, percent
        )
    }

    /** Whether a touch at these screen coordinates lands on the lock button. */
    fun isOnLockButton(rawX: Float, rawY: Float): Boolean {
        if (!lockButton.isShown) return false
        val at = IntArray(2)
        lockButton.getLocationOnScreen(at)
        return rawX >= at[0] && rawX < at[0] + lockButton.width &&
            rawY >= at[1] && rawY < at[1] + lockButton.height
    }

    /** A short pulse of the pill, so a touch dropped by the lock shows why nothing happened. */
    fun nudge() {
        view.animate().cancel()
        view.scaleX = 1f
        view.scaleY = 1f
        view.animate().scaleX(1.15f).scaleY(1.15f).setDuration(110).withEndAction {
            view.animate().scaleX(1f).scaleY(1f).setDuration(140).start()
        }.start()
    }

    private fun toggleLock() {
        ProjectionLocks.touchLocked = !ProjectionLocks.touchLocked
        AppLog.i("ProjectionHud: ${if (isLocked) "locked" else "unlocked"}")
        renderLock()
        onLockChanged?.invoke(isLocked)
    }

    private fun renderLock() {
        lockButton.setImageResource(if (isLocked) R.drawable.ic_lock_white else R.drawable.ic_lock_open_white)
        lockButton.setColorFilter(if (isLocked) LOCKED else Color.WHITE)
        // Says what a press does, the way a toggle button is read out.
        lockButton.contentDescription = context.getString(if (isLocked) R.string.projection_unlock else R.string.projection_lock)
    }

    private fun dp(value: Int): Int =
        (value * context.resources.displayMetrics.density + 0.5f).toInt()

    companion object {
        private const val PREFS = "projection_hud"
        private const val KEY_X = "x_share"
        private const val KEY_Y = "y_share"
        private const val MARGIN_DP = 10
        private val BACKGROUND = Color.argb(0xB3, 0x12, 0x14, 0x18)
        private val STROKE = Color.argb(0x40, 0xFF, 0xFF, 0xFF)
        private val LOW = Color.rgb(0xF2, 0x8B, 0x82)
        private val CHARGING = Color.rgb(0x81, 0xC9, 0x95)
        private val LOCKED = Color.rgb(0xFD, 0xD6, 0x63)
    }
}
