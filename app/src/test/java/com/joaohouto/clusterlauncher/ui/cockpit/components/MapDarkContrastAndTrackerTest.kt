package com.joaohouto.clusterlauncher.ui.cockpit.components

import com.joaohouto.clusterlauncher.data.map.LocalMBTilesServer
import org.junit.Assert.assertTrue
import org.junit.Test

class MapDarkContrastAndTrackerTest {

    @Test
    fun darkStyleUsesEnhancedContrastPaletteWithDarkBackground() {
        val styleJson = LocalMBTilesServer.buildCockpitStyle(serverPort = 8080, isDayHighContrast = false)

        assertTrue(styleJson.contains("\"background-color\": \"#0E1014\""))
        assertTrue(styleJson.contains("#3B475E")) // roadMinor
        assertTrue(styleJson.contains("#4E5E7B")) // roadSecondary
        assertTrue(styleJson.contains("#667A9E")) // roadPrimary
        assertTrue(styleJson.contains("#9BB2D9")) // roadMotorway
        assertTrue(styleJson.contains("#252E40")) // buildingFill
        assertTrue(styleJson.contains("#1A2D4F")) // water
        assertTrue(styleJson.contains("#F0F4FC")) // roadNameMajor
    }
}
