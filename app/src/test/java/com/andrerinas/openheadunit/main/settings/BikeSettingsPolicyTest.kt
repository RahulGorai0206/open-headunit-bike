package com.andrerinas.openheadunit.main.settings

import org.junit.Assert.assertEquals
import org.junit.Test

/** Bike fork: the car-only settings rows go, and so does a section left empty. */
class BikeSettingsPolicyTest {

    private data class Row(val id: String, val header: Boolean = false)

    private fun visible(vararg rows: Row) =
        BikeSettingsPolicy.visible(rows.toList(), { it.id }, { it.header }).map { it.id }

    @Test
    fun `car stereo rows go and bike rows stay`() {
        assertEquals(
            listOf("general", "connectionMode", "speedVolumeMode"),
            visible(Row("general", true), Row("connectionMode"), Row("enableRotary"),
                Row("attachHwDspEqualizer"), Row("speedVolumeMode"), Row("deviceSpecificSettings"))
        )
    }

    @Test
    fun `the CarPlay section goes whole, header included`() {
        assertEquals(
            listOf("general", "appLanguage", "wirelessConnection", "wifiConnectionMode"),
            visible(Row("general", true), Row("appLanguage"), Row("projectionPlatform"),
                Row("carPlay", true), Row("carPlayBoxEnabled"), Row("carPlayNative", true),
                Row("carPlayNativeEnabled"), Row("carPlayNetworkSsid"),
                Row("wirelessConnection", true), Row("wifiConnectionMode"))
        )
    }

    @Test
    fun `a section emptied by the removal loses its header`() {
        assertEquals(listOf("info", "version"),
            visible(Row("moreFeatures", true), Row("oemAppManagement"), Row("info", true), Row("version")))
    }

    @Test
    fun `the home screen launcher stays`() {
        assertEquals(listOf("moreFeatures", "enableCarLauncher"), visible(Row("moreFeatures", true), Row("enableCarLauncher")))
    }
}
