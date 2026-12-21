package com.andrerinas.openheadunit.utils

import android.bluetooth.BluetoothManager
import android.content.Context
import android.net.wifi.WifiManager
import com.topjohnwu.superuser.Shell
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** The Android half of [RadioShutdownPolicy]. */
object RadioShutdown {

    /** How long the radios get to report off before they are read. */
    private const val SETTLE_MS = 1500L

    suspend fun switchOff(context: Context): RadioShutdownPolicy.Outcome = withContext(Dispatchers.IO) {
        val app = context.applicationContext
        // The user just pressed the button, so this is the moment a superuser prompt may appear.
        if (LibsuAvailability.usable() && Shell.isAppGrantedRoot() != true) {
            WifiStackRecovery.requestRoot()
        }
        val route = OemAppManager.checkAvailableBackend()
        if (route == OemAppManager.ExecutionBackend.NONE) {
            AppLog.w("RadioShutdown: no root and no local ADB, so WiFi and Bluetooth stay as they are")
            return@withContext RadioShutdownPolicy.outcome(false, wifiOn(app), bluetoothOn(app))
        }
        val (code, out) = try {
            OemAppManager.executeCommand(app, RadioShutdownPolicy.COMMAND)
        } catch (e: Exception) {
            -1 to (e.message ?: e.javaClass.simpleName)
        }
        AppLog.i("RadioShutdown: ran over $route, exit $code ${out.take(200)}")
        delay(SETTLE_MS)
        val outcome = RadioShutdownPolicy.outcome(true, wifiOn(app), bluetoothOn(app))
        AppLog.i("RadioShutdown: $outcome")
        outcome
    }

    private fun wifiOn(context: Context): Boolean = try {
        (context.getSystemService(Context.WIFI_SERVICE) as? WifiManager)?.isWifiEnabled == true
    } catch (_: Exception) { false }

    private fun bluetoothOn(context: Context): Boolean = try {
        (context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter?.isEnabled == true
    } catch (_: Exception) { false }
}
