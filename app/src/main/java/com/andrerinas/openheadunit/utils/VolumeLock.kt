package com.andrerinas.openheadunit.utils

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import androidx.core.content.ContextCompat

/**
 * The Android half of [VolumeLockPolicy]: remembers each stream's level when locked, and puts a
 * level back whenever the system reports that it moved.
 */
object VolumeLock {

    /** The streams a ride can hear: media and navigation, calls, and the system's own sounds. */
    private val STREAMS = intArrayOf(
        AudioManager.STREAM_MUSIC,
        AudioManager.STREAM_VOICE_CALL,
        AudioManager.STREAM_RING,
        AudioManager.STREAM_NOTIFICATION,
        AudioManager.STREAM_ALARM,
        AudioManager.STREAM_SYSTEM
    )

    private const val VOLUME_CHANGED_ACTION = "android.media.VOLUME_CHANGED_ACTION"
    private const val EXTRA_STREAM_TYPE = "android.media.EXTRA_VOLUME_STREAM_TYPE"

    @Volatile
    var isLocked: Boolean = false
        private set

    private val held = mutableMapOf<Int, Int>()
    private var appContext: Context? = null

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (!isLocked) return
            val stream = intent.getIntExtra(EXTRA_STREAM_TYPE, -1)
            if (stream == -1) STREAMS.forEach { restore(context, it) } else restore(context, stream)
        }
    }

    fun lock(context: Context) {
        if (isLocked) return
        val app = context.applicationContext
        val audio = app.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        held.clear()
        STREAMS.forEach { stream ->
            try { held[stream] = audio.getStreamVolume(stream) } catch (_: Exception) { }
        }
        try {
            // A system broadcast, sent from outside this app: it has to be exported to arrive.
            ContextCompat.registerReceiver(app, receiver, IntentFilter(VOLUME_CHANGED_ACTION), ContextCompat.RECEIVER_EXPORTED)
        } catch (e: Exception) {
            AppLog.w("VolumeLock: no volume receiver: ${e.message}")
        }
        appContext = app
        isLocked = true
        AppLog.i("VolumeLock: locked at $held")
    }

    fun unlock() {
        if (!isLocked) return
        isLocked = false
        try { appContext?.unregisterReceiver(receiver) } catch (_: Exception) { }
        appContext = null
        held.clear()
        AppLog.i("VolumeLock: unlocked")
    }

    private fun restore(context: Context, stream: Int) {
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        val current = try { audio.getStreamVolume(stream) } catch (_: Exception) { return }
        val target = VolumeLockPolicy.restoreTo(held[stream], current) ?: return
        try {
            audio.setStreamVolume(stream, target, 0)
            AppLog.i("VolumeLock: stream $stream moved to $current, back to $target")
        } catch (e: SecurityException) {
            // Ring and notification refuse under Do Not Disturb without its access.
            AppLog.w("VolumeLock: stream $stream could not be put back: ${e.message}")
        }
    }
}
