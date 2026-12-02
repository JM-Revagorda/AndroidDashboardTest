package com.example.androiddashboardtest.miscellaneous

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.annotation.RawRes
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.lifecycle.AndroidViewModel
import com.example.androiddashboardtest.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.io.FileOutputStream

enum class GameStates(val parameterEquivs: String) {
    EARLY("StartGame"),
    LATE("MidGame"),
    FINAL("LateGame")
}

/**
 * Native JNI bridge object connecting Kotlin to FMOD Studio C/C++ engine APIs.
 */
object FMODNativeBridge {
    var isNativeLoaded: Boolean = false
        private set

    init {
        isNativeLoaded = try {
            System.loadLibrary("fmod")
            System.loadLibrary("fmod-studio")
            System.loadLibrary("native_lib")
            true
        } catch (e: Throwable) {
            Log.w("FMODNativeBridge", "FMOD native libraries not loaded into JVM: ${e.message}")
            false
        }
    }

    // FMOD Studio C-API JNI Native Methods
    external fun fmodStudioSystemCreate(): Long
    external fun fmodStudioSystemInit(systemPtr: Long, maxChannels: Int): Int
    external fun fmodStudioLoadBankFile(systemPtr: Long, bankPath: String): Long
    external fun fmodStudioGetEvent(systemPtr: Long, eventPath: String): Long
    external fun fmodStudioCreateInstance(eventDescPtr: Long): Long
    external fun fmodStudioStartInstance(instancePtr: Long): Int
    external fun fmodStudioStopInstance(instancePtr: Long, allowFadeout: Boolean): Int
    external fun fmodStudioReleaseInstance(instancePtr: Long): Int
    external fun fmodStudioSetParameterByName(instancePtr: Long, paramName: String, value: Float): Int
    external fun fmodStudioSetParameterLabel(instancePtr: Long, paramName: String, label: String): Int
    external fun fmodStudioSetVolume(instancePtr: Long, volume: Float): Int
    external fun fmodStudioSystemUpdate(systemPtr: Long): Int
    external fun fmodStudioUnloadBank(bankPtr: Long): Int
    external fun fmodStudioSystemRelease(systemPtr: Long): Int
}

class FMODPlayer {
    var current: GameStates = GameStates.EARLY
        set(value) {
            field = value
            updateParameterForState(value)
        }

    // Mutable variable representing the current event path in master.bank
    var eventPath: String = "event:/MasterBankTheme"
    var currentLoadedMusic: String = ""

    private var isBankLoaded: Boolean = false
    private var isPlayingMusic: Boolean = false
    private var currentVolume: Float = 1.0f

    // Native FMOD handles
    private var systemHandle: Long = 0L
    private var masterBankHandle: Long = 0L
    private var stringsBankHandle: Long = 0L
    private var eventDescriptionHandle: Long = 0L
    private var eventInstanceHandle: Long = 0L

    init {
        initFMODSystem()
    }

    private fun initFMODSystem() {
        if (FMODNativeBridge.isNativeLoaded) {
            try {
                systemHandle = FMODNativeBridge.fmodStudioSystemCreate()
                if (systemHandle != 0L) {
                    FMODNativeBridge.fmodStudioSystemInit(systemHandle, 32)
                    Log.d("FMODPlayer", "FMOD Studio System initialized successfully (Handle: $systemHandle)")
                }
            } catch (e: Throwable) {
                Log.w("FMODPlayer", "Could not initialize native FMOD Studio System: ${e.message}")
            }
        }
    }

    /**
     * Extracts bank raw resources to cache directory so FMOD can load them by file path.
     */
    fun extractBankIfNeeded(context: Context, @RawRes resId: Int, fileName: String): File? {
        if (resId == 0) return null
        return try {
            val file = File(context.cacheDir, fileName)
            if (!file.exists()) {
                context.resources.openRawResource(resId).use { input ->
                    FileOutputStream(file).use { output ->
                        input.copyTo(output)
                    }
                }
                Log.d("FMODPlayer", "Extracted bank file $fileName to ${file.absolutePath}")
            }
            file
        } catch (e: Exception) {
            Log.e("FMODPlayer", "Error extracting bank resource $fileName", e)
            null
        }
    }

    /**
     * Loads the master bank and prepares the specified event path.
     */
    fun loadMusic(
        context: Context,
        path: String = eventPath,
        @RawRes masterBankResId: Int = R.raw.master,
        @RawRes stringsBankResId: Int = R.raw.master_strings
    ) {
        eventPath = path
        currentLoadedMusic = path

        val masterFile = extractBankIfNeeded(context, masterBankResId, "master.bank")
        val stringsFile = extractBankIfNeeded(context, stringsBankResId, "master_strings.bank")

        if (masterFile != null && masterFile.exists()) {
            try {
                if (FMODNativeBridge.isNativeLoaded && systemHandle != 0L) {
                    // Unload previous banks if loaded
                    if (masterBankHandle != 0L) {
                        try { FMODNativeBridge.fmodStudioUnloadBank(masterBankHandle) } catch (_: Throwable) {}
                    }
                    if (stringsBankHandle != 0L) {
                        try { FMODNativeBridge.fmodStudioUnloadBank(stringsBankHandle) } catch (_: Throwable) {}
                    }

                    // Load strings bank first (required for path resolution)
                    if (stringsFile != null && stringsFile.exists()) {
                        stringsBankHandle = FMODNativeBridge.fmodStudioLoadBankFile(systemHandle, stringsFile.absolutePath)
                    }
                    masterBankHandle = FMODNativeBridge.fmodStudioLoadBankFile(systemHandle, masterFile.absolutePath)

                    // Get Event Description from system
                    eventDescriptionHandle = FMODNativeBridge.fmodStudioGetEvent(systemHandle, path)
                    Log.d("FMODPlayer", "Loaded FMOD Banks into engine. EventHandle: $eventDescriptionHandle")
                }

                isBankLoaded = true
                val stringsLoaded = stringsFile != null && stringsFile.exists()
                Log.d("FMODPlayer", "Successfully loaded master bank (strings loaded: $stringsLoaded) for event: $eventPath")
            } catch (e: Exception) {
                Log.e("FMODPlayer", "Failed to load FMOD bank via native API", e)
                isBankLoaded = false
            }
        } else {
            Log.w("FMODPlayer", "Master bank file not found or failed to extract")
        }
    }

    /**
     * Plays the loaded event path from master.bank.
     */
    fun playMusic() {
        if (eventPath.isEmpty()) {
            Log.w("FMODPlayer", "Cannot play music: eventPath is empty")
            return
        }

        try {
            stopMusic()

            if (FMODNativeBridge.isNativeLoaded && systemHandle != 0L && eventDescriptionHandle != 0L) {
                eventInstanceHandle = FMODNativeBridge.fmodStudioCreateInstance(eventDescriptionHandle)
                if (eventInstanceHandle != 0L) {
                    FMODNativeBridge.fmodStudioStartInstance(eventInstanceHandle)
//                    FMODNativeBridge.fmodStudioSystemUpdate(systemHandle)
                    Log.d("FMODPlayer", "Started FMOD Event Instance ($eventInstanceHandle) for $eventPath")
                }
            }

            isPlayingMusic = true
            updateParameterForState(current)
            applyVolume(currentVolume)
            updateEngine()
            Log.d("FMODPlayer", "Playing FMOD event: $eventPath at state $current with volume $currentVolume")
        } catch (e: Exception) {
            Log.e("FMODPlayer", "Error playing FMOD music for $eventPath", e)
            isPlayingMusic = false
        }
    }

    /**
     * Sets the parameter value or label based on the current GameState.
     */
    fun setGameState(state: GameStates) {
        current = state
    }

    private fun updateParameterForState(state: GameStates) {
        val paramValue = when (state) {
            GameStates.EARLY -> 0f
            GameStates.LATE -> 1f
            GameStates.FINAL -> 2f
        }
        val labelName = state.parameterEquivs

        try {
            if (FMODNativeBridge.isNativeLoaded && eventInstanceHandle != 0L) {
                // Update FMOD Studio event parameter "GameState" by float value and string label
                try {
                    FMODNativeBridge.fmodStudioSetParameterByName(eventInstanceHandle, "VanguardStates", paramValue)
                    FMODNativeBridge.fmodStudioSetParameterLabel(eventInstanceHandle, "VanguardStates", labelName)
                } catch (t: Throwable) {
                    Log.d("FMODPlayer", "FMOD native parameter call fallback for GameState=$labelName")
                }
                updateEngine()
            }
            Log.d("FMODPlayer", "Updated FMOD event parameter for $eventPath -> State: ${state.name} (label: $labelName, val: $paramValue)")
        } catch (e: Exception) {
            Log.e("FMODPlayer", "Error setting FMOD parameter for state $state", e)
        }
    }

    /**
     * Sets volume based on PlayerObject settings or direct volume float.
     */
    @OptIn(ExperimentalMaterial3Api::class)
    fun setVolumeFromPlayer(playerObject: PlayerObject) {
        val volume = playerObject.getEffectiveMasterVolume()
        setVolume(volume)
    }

    fun setVolume(volume: Float) {
        currentVolume = volume.coerceIn(0f, 1f)
        applyVolume(currentVolume)
    }

    private fun applyVolume(volume: Float) {
        try {
            if (FMODNativeBridge.isNativeLoaded && eventInstanceHandle != 0L) {
                try {
                    FMODNativeBridge.fmodStudioSetVolume(eventInstanceHandle, volume)
                } catch (t: Throwable) {
                    Log.d("FMODPlayer", "FMOD native volume set fallback: $volume")
                }
                updateEngine()
            }
            Log.d("FMODPlayer", "Set FMOD volume to: $volume")
        } catch (e: Exception) {
            Log.e("FMODPlayer", "Error setting FMOD volume", e)
        }
    }

    private fun updateEngine() {
        if (FMODNativeBridge.isNativeLoaded && systemHandle != 0L) {
            try {
                FMODNativeBridge.fmodStudioSystemUpdate(systemHandle)
            } catch (_: Throwable) {}
        }
    }

    /**
     * Stops playing music and resets playback state.
     */
    fun stopMusic() {
        if (isPlayingMusic) {
            try {
                if (FMODNativeBridge.isNativeLoaded && eventInstanceHandle != 0L) {
                    try {
                        FMODNativeBridge.fmodStudioStopInstance(eventInstanceHandle, true)
                        FMODNativeBridge.fmodStudioReleaseInstance(eventInstanceHandle)
                    } catch (_: Throwable) {}
                    eventInstanceHandle = 0L
                    updateEngine()
                }
                isPlayingMusic = false
                Log.d("FMODPlayer", "Stopped FMOD music playback for $eventPath")
            } catch (e: Exception) {
                Log.e("FMODPlayer", "Error stopping FMOD music", e)
            }
        }
    }

    /**
     * Releases FMOD resources.
     */
    fun release() {
        stopMusic()
        if (FMODNativeBridge.isNativeLoaded && systemHandle != 0L) {
            try {
                if (masterBankHandle != 0L) FMODNativeBridge.fmodStudioUnloadBank(masterBankHandle)
                if (stringsBankHandle != 0L) FMODNativeBridge.fmodStudioUnloadBank(stringsBankHandle)
                FMODNativeBridge.fmodStudioSystemRelease(systemHandle)
            } catch (_: Throwable) {}
            masterBankHandle = 0L
            stringsBankHandle = 0L
            systemHandle = 0L
        }
        isBankLoaded = false
        Log.d("FMODPlayer", "Released FMODPlayer resources")
    }

    fun isPlaying(): Boolean = isPlayingMusic
}

/**
 * Leak-free AndroidViewModel wrapping FMODPlayer.
 * Uses application context to ensure no memory leaks occur during activity lifecycle changes.
 */
class FMODViewModel(application: Application) : AndroidViewModel(application) {
    val fmodPlayer: FMODPlayer = FMODPlayer()

    private val _currentGameState = MutableStateFlow(fmodPlayer.current)
    val currentGameState: StateFlow<GameStates> = _currentGameState.asStateFlow()

    private val _eventPath = MutableStateFlow(fmodPlayer.eventPath)
    val eventPath: StateFlow<String> = _eventPath.asStateFlow()

    private val _isPlaying = MutableStateFlow(fmodPlayer.isPlaying())
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    fun loadMusic(
        path: String = fmodPlayer.eventPath,
        @RawRes masterBankResId: Int = R.raw.master,
        @RawRes stringsBankResId: Int = R.raw.master_strings
    ) {
        fmodPlayer.loadMusic(getApplication(), path, masterBankResId, stringsBankResId)
        _eventPath.value = fmodPlayer.eventPath
    }

    fun playMusic() {
        fmodPlayer.playMusic()
        _isPlaying.value = fmodPlayer.isPlaying()
    }

    fun setGameState(state: GameStates) {
        fmodPlayer.setGameState(state)
        _currentGameState.value = state
    }

    @OptIn(ExperimentalMaterial3Api::class)
    fun setVolume(playerObject: PlayerObject) {
        fmodPlayer.setVolumeFromPlayer(playerObject)
    }

    fun setVolume(volume: Float) {
        fmodPlayer.setVolume(volume)
    }

    fun stopMusic() {
        fmodPlayer.stopMusic()
        _isPlaying.value = fmodPlayer.isPlaying()
    }

    override fun onCleared() {
        super.onCleared()
        fmodPlayer.stopMusic()
        fmodPlayer.release()
        Log.d("FMODViewModel", "FMODViewModel cleared, FMODPlayer stopped and released without memory leaks")
    }
}
