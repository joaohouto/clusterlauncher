package com.joaohouto.clusterlauncher.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.joaohouto.clusterlauncher.data.model.DockSlot
import com.joaohouto.clusterlauncher.data.model.DockSlotType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "dock_preferences")

class DockPreferences(private val context: Context) {

    fun getDockSlotsFlow(): Flow<List<DockSlot>> {
        return context.dataStore.data.map { preferences ->
            DockSlotType.entries.map { slotType ->
                val key = stringPreferencesKey("slot_package_${slotType.id}")
                val savedPackage = preferences[key]
                val resolvedPackage = if (!savedPackage.isNullOrEmpty() && AutomotivePackageResolver.isPackageInstalled(context.packageManager, savedPackage)) {
                    savedPackage
                } else {
                    AutomotivePackageResolver.resolveDefaultPackage(context, slotType)
                }
                DockSlot(type = slotType, targetPackage = resolvedPackage)
            }
        }
    }

    suspend fun setSlotPackage(slotType: DockSlotType, packageName: String) {
        val key = stringPreferencesKey("slot_package_${slotType.id}")
        context.dataStore.edit { preferences ->
            preferences[key] = packageName
        }
    }

    private val CAR_BRAND_KEY = stringPreferencesKey("car_brand_id")

    fun getCarBrandFlow(): Flow<com.joaohouto.clusterlauncher.data.model.CarBrand> {
        return context.dataStore.data.map { preferences ->
            val savedId = preferences[CAR_BRAND_KEY]
            com.joaohouto.clusterlauncher.data.model.CarBrand.getBrandById(savedId)
        }
    }

    suspend fun setCarBrand(brandId: String) {
        context.dataStore.edit { preferences ->
            preferences[CAR_BRAND_KEY] = brandId
        }
    }

    private val SHOW_MAP_ON_HOME_KEY = androidx.datastore.preferences.core.booleanPreferencesKey("show_map_on_home")

    fun getShowMapOnHomeFlow(): Flow<Boolean> {
        return context.dataStore.data.map { preferences ->
            preferences[SHOW_MAP_ON_HOME_KEY] ?: true
        }
    }

    suspend fun setShowMapOnHome(show: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[SHOW_MAP_ON_HOME_KEY] = show
        }
    }

    private val MAP_DARK_MODE_KEY = androidx.datastore.preferences.core.booleanPreferencesKey("map_dark_mode")

    fun getMapDarkModeFlow(): Flow<Boolean> {
        return context.dataStore.data.map { preferences ->
            preferences[MAP_DARK_MODE_KEY] ?: true
        }
    }

    suspend fun setMapDarkMode(isDark: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[MAP_DARK_MODE_KEY] = isDark
        }
    }

    private val ACCENT_THEME_KEY = stringPreferencesKey("accent_theme_id")

    fun getAccentThemeFlow(): Flow<String> {
        return context.dataStore.data.map { preferences ->
            preferences[ACCENT_THEME_KEY] ?: "needle_red"
        }
    }

    suspend fun setAccentTheme(themeId: String) {
        context.dataStore.edit { preferences ->
            preferences[ACCENT_THEME_KEY] = themeId
        }
    }

    private val MAP_FOLLOW_HEADING_KEY = androidx.datastore.preferences.core.booleanPreferencesKey("map_follow_heading")

    fun getMapFollowHeadingFlow(): Flow<Boolean> {
        return context.dataStore.data.map { preferences ->
            preferences[MAP_FOLLOW_HEADING_KEY] ?: true
        }
    }

    suspend fun setMapFollowHeading(follow: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[MAP_FOLLOW_HEADING_KEY] = follow
        }
    }

    private val FULL_SCREEN_MODE_KEY = androidx.datastore.preferences.core.booleanPreferencesKey("full_screen_mode")

    fun getFullScreenModeFlow(): Flow<Boolean> {
        return context.dataStore.data.map { preferences ->
            preferences[FULL_SCREEN_MODE_KEY] ?: false
        }
    }

    suspend fun setFullScreenMode(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[FULL_SCREEN_MODE_KEY] = enabled
        }
    }

    private val BLUETOOTH_PACKAGE_KEY = stringPreferencesKey("bluetooth_package")

    fun getBluetoothPackageFlow(): Flow<String?> {
        return context.dataStore.data.map { preferences ->
            preferences[BLUETOOTH_PACKAGE_KEY]
        }
    }

    suspend fun setBluetoothPackage(packageName: String?) {
        context.dataStore.edit { preferences ->
            if (packageName.isNullOrEmpty()) {
                preferences.remove(BLUETOOTH_PACKAGE_KEY)
            } else {
                preferences[BLUETOOTH_PACKAGE_KEY] = packageName
            }
        }
    }

    private val MEDIA_CARD_POSITION_KEY = stringPreferencesKey("media_card_position")

    fun getMediaCardPositionFlow(): Flow<String> {
        return context.dataStore.data.map { preferences ->
            preferences[MEDIA_CARD_POSITION_KEY] ?: "right"
        }
    }

    suspend fun setMediaCardPosition(position: String) {
        context.dataStore.edit { preferences ->
            preferences[MEDIA_CARD_POSITION_KEY] = position
        }
    }

    private val SWAP_COCKPIT_COLUMNS_KEY = androidx.datastore.preferences.core.booleanPreferencesKey("swap_cockpit_columns")

    fun getSwapCockpitColumnsFlow(): Flow<Boolean> {
        return context.dataStore.data.map { preferences ->
            preferences[SWAP_COCKPIT_COLUMNS_KEY] ?: false
        }
    }

    suspend fun setSwapCockpitColumns(swap: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[SWAP_COCKPIT_COLUMNS_KEY] = swap
        }
    }

    private val HIDE_MEDIA_WHEN_NOT_PLAYING_KEY = androidx.datastore.preferences.core.booleanPreferencesKey("hide_media_when_not_playing")

    fun getHideMediaWhenNotPlayingFlow(): Flow<Boolean> {
        return context.dataStore.data.map { preferences ->
            preferences[HIDE_MEDIA_WHEN_NOT_PLAYING_KEY] ?: false
        }
    }

    suspend fun setHideMediaWhenNotPlaying(hide: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[HIDE_MEDIA_WHEN_NOT_PLAYING_KEY] = hide
        }
    }

    private val MAP_3D_PERSPECTIVE_KEY = androidx.datastore.preferences.core.booleanPreferencesKey("map_3d_perspective")

    fun getMap3dPerspectiveFlow(): Flow<Boolean> {
        return context.dataStore.data.map { preferences ->
            preferences[MAP_3D_PERSPECTIVE_KEY] ?: true
        }
    }

    suspend fun setMap3dPerspective(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[MAP_3D_PERSPECTIVE_KEY] = enabled
        }
    }

    private val SHOW_STREET_NAME_ON_MAP_KEY = androidx.datastore.preferences.core.booleanPreferencesKey("show_street_name_on_map")

    fun getShowStreetNameOnMapFlow(): Flow<Boolean> {
        return context.dataStore.data.map { preferences ->
            preferences[SHOW_STREET_NAME_ON_MAP_KEY] ?: true
        }
    }

    suspend fun setShowStreetNameOnMap(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[SHOW_STREET_NAME_ON_MAP_KEY] = enabled
        }
    }

    private val UI_SCALE_PERCENT_KEY = androidx.datastore.preferences.core.intPreferencesKey("ui_scale_percent")

    fun getUiScalePercentFlow(): Flow<Int> {
        return context.dataStore.data.map { preferences ->
            (preferences[UI_SCALE_PERCENT_KEY] ?: 120).coerceIn(75, 130)
        }
    }

    suspend fun setUiScalePercent(percent: Int) {
        context.dataStore.edit { preferences ->
            preferences[UI_SCALE_PERCENT_KEY] = percent.coerceIn(75, 130)
        }
    }

    private val DISPLAY_MODE_KEY = stringPreferencesKey("display_mode")

    fun getDisplayModeFlow(): Flow<com.joaohouto.clusterlauncher.data.model.DisplayMode> {
        return context.dataStore.data.map { preferences ->
            com.joaohouto.clusterlauncher.data.model.DisplayMode.fromId(preferences[DISPLAY_MODE_KEY])
        }
    }

    suspend fun setDisplayMode(mode: com.joaohouto.clusterlauncher.data.model.DisplayMode) {
        context.dataStore.edit { preferences ->
            preferences[DISPLAY_MODE_KEY] = mode.id
        }
    }

    private val HOME_MEDIA_WEIGHT_PERCENT_KEY = androidx.datastore.preferences.core.intPreferencesKey("home_media_weight_percent")

    fun getHomeMediaWeightPercentFlow(): Flow<Int> {
        return context.dataStore.data.map { preferences ->
            (preferences[HOME_MEDIA_WEIGHT_PERCENT_KEY] ?: 35).coerceIn(30, 50)
        }
    }

    suspend fun setHomeMediaWeightPercent(percent: Int) {
        context.dataStore.edit { preferences ->
            preferences[HOME_MEDIA_WEIGHT_PERCENT_KEY] = percent.coerceIn(30, 50)
        }
    }
}

