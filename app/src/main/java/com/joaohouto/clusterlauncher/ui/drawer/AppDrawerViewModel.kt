package com.joaohouto.clusterlauncher.ui.drawer

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.joaohouto.clusterlauncher.data.model.AppItem
import com.joaohouto.clusterlauncher.data.model.DockSlot
import com.joaohouto.clusterlauncher.data.model.DockSlotType
import com.joaohouto.clusterlauncher.data.repository.AppDrawerRepository
import com.joaohouto.clusterlauncher.data.repository.DockPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppDrawerViewModel(application: Application) : AndroidViewModel(application) {

    private val appDrawerRepository = AppDrawerRepository(application)
    private val dockPreferences = DockPreferences(application)

    private val _apps = MutableStateFlow<List<AppItem>>(emptyList())
    val apps: StateFlow<List<AppItem>> = _apps.asStateFlow()

    val dockSlots: StateFlow<List<DockSlot>> = dockPreferences.getDockSlotsFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DockSlotType.entries.map { DockSlot(it) }
        )

    val carBrand: StateFlow<com.joaohouto.clusterlauncher.data.model.CarBrand> = dockPreferences.getCarBrandFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = com.joaohouto.clusterlauncher.data.model.CarBrand.ALL_BRANDS.first()
        )

    fun selectCarBrand(brand: com.joaohouto.clusterlauncher.data.model.CarBrand) {
        viewModelScope.launch {
            dockPreferences.setCarBrand(brand.id)
        }
    }

    val showMapOnHome: StateFlow<Boolean> = dockPreferences.getShowMapOnHomeFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = true
        )

    fun setShowMapOnHome(show: Boolean) {
        viewModelScope.launch {
            dockPreferences.setShowMapOnHome(show)
        }
    }

    val mapDarkMode: StateFlow<Boolean> = dockPreferences.getMapDarkModeFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = true
        )

    fun setMapDarkMode(isDark: Boolean) {
        viewModelScope.launch {
            dockPreferences.setMapDarkMode(isDark)
        }
    }

    val accentThemeId: StateFlow<String> = dockPreferences.getAccentThemeFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = "needle_red"
        )

    fun selectAccentTheme(themeId: String) {
        viewModelScope.launch {
            dockPreferences.setAccentTheme(themeId)
        }
    }

    val mapFollowHeading: StateFlow<Boolean> = dockPreferences.getMapFollowHeadingFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = true
        )

    fun setMapFollowHeading(follow: Boolean) {
        viewModelScope.launch {
            dockPreferences.setMapFollowHeading(follow)
        }
    }

    val fullScreenMode: StateFlow<Boolean> = dockPreferences.getFullScreenModeFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    fun setFullScreenMode(enabled: Boolean) {
        viewModelScope.launch {
            dockPreferences.setFullScreenMode(enabled)
        }
    }

    val bluetoothPackage: StateFlow<String?> = dockPreferences.getBluetoothPackageFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    fun setBluetoothPackage(packageName: String?) {
        viewModelScope.launch {
            dockPreferences.setBluetoothPackage(packageName)
        }
    }

    fun launchBluetooth(context: Context) {
        com.joaohouto.clusterlauncher.data.repository.AutomotivePackageResolver.launchBluetooth(
            context = context,
            preferredPackage = bluetoothPackage.value
        )
    }

    val mediaCardPosition: StateFlow<String> = dockPreferences.getMediaCardPositionFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = "right"
        )

    fun setMediaCardPosition(position: String) {
        viewModelScope.launch {
            dockPreferences.setMediaCardPosition(position)
        }
    }

    val swapCockpitColumns: StateFlow<Boolean> = dockPreferences.getSwapCockpitColumnsFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    fun setSwapCockpitColumns(swap: Boolean) {
        viewModelScope.launch {
            dockPreferences.setSwapCockpitColumns(swap)
        }
    }

    val hideMediaWhenNotPlaying: StateFlow<Boolean> = dockPreferences.getHideMediaWhenNotPlayingFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    fun setHideMediaWhenNotPlaying(hide: Boolean) {
        viewModelScope.launch {
            dockPreferences.setHideMediaWhenNotPlaying(hide)
        }
    }

    val map3dPerspective: StateFlow<Boolean> = dockPreferences.getMap3dPerspectiveFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = true
        )

    fun setMap3dPerspective(enabled: Boolean) {
        viewModelScope.launch {
            dockPreferences.setMap3dPerspective(enabled)
        }
    }

    val showStreetNameOnMap: StateFlow<Boolean> = dockPreferences.getShowStreetNameOnMapFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = true
        )

    fun setShowStreetNameOnMap(enabled: Boolean) {
        viewModelScope.launch {
            dockPreferences.setShowStreetNameOnMap(enabled)
        }
    }

    val uiScalePercent: StateFlow<Int> = dockPreferences.getUiScalePercentFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 120
        )

    fun setUiScalePercent(percent: Int) {
        viewModelScope.launch {
            dockPreferences.setUiScalePercent(percent)
        }
    }

    val homeMediaWeightPercent: StateFlow<Int> = dockPreferences.getHomeMediaWeightPercentFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 35
        )

    fun setHomeMediaWeightPercent(percent: Int) {
        viewModelScope.launch {
            dockPreferences.setHomeMediaWeightPercent(percent)
        }
    }

    val displayMode: StateFlow<com.joaohouto.clusterlauncher.data.model.DisplayMode> = dockPreferences.getDisplayModeFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = com.joaohouto.clusterlauncher.data.model.DisplayMode.AUTO
        )

    fun setDisplayMode(mode: com.joaohouto.clusterlauncher.data.model.DisplayMode) {
        viewModelScope.launch {
            dockPreferences.setDisplayMode(mode)
        }
    }

    init {
        loadApps()
    }

    fun loadApps(forceReload: Boolean = false) {
        viewModelScope.launch {
            val loaded = appDrawerRepository.getInstalledApps(forceReload)
            if (_apps.value != loaded) {
                _apps.value = loaded
            }
        }
    }

    fun assignAppToSlot(slotType: DockSlotType, packageName: String) {
        viewModelScope.launch {
            dockPreferences.setSlotPackage(slotType, packageName)
        }
    }

    fun launchApp(context: Context, packageName: String) {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launchIntent)
        }
    }
}
