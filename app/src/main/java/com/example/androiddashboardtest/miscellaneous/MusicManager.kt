package com.example.androiddashboardtest.miscellaneous

import android.content.Context
import android.media.MediaPlayer
import android.util.Log
import androidx.compose.material3.ExperimentalMaterial3Api
import com.example.androiddashboardtest.R
import kotlinx.coroutines.*
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
class MusicManager(
    private val context: Context,
    val playerMusic: DynamicMusic?,
    var playerObject: PlayerObject? = null
) {
    /*
    private var mediaPlayer: MediaPlayer? = null
    private var loopingJob: Job? = null

    // Create a scope for the music manager that lasts as long as this instance exists
    private val musicScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    private fun ensureBankExtracted(resId: Int, fileName: String) {
        if (resId == 0) return
        try {
            val file = File(context.cacheDir, fileName)
            if (!file.exists()) {
                context.resources.openRawResource(resId).use { input ->
                    FileOutputStream(file).use { output ->
                        input.copyTo(output)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("MusicManager", "Error extracting bank resource $fileName", e)
        }
    }

    fun updateVolume() {
        val volume = playerObject?.getEffectiveMasterVolume() ?: 1.0f
        mediaPlayer?.let { player ->
            try {
                player.setVolume(volume, volume)
            } catch (e: Exception) {
                Log.e("MusicManager", "Error updating volume", e)
            }
        }
    }

    fun playMusic() {
        val music = playerMusic?.currentMusic ?: return

        // Stop any existing music and cancel the previous looping job
        stopMusic()

        if (music.filePath != 0) {
            try {
                // Check if the current music is an FMOD master bank track
                val resName = try { context.resources.getResourceEntryName(music.filePath) } catch (e: Exception) { "" }
                if (resName.contains("master", ignoreCase = true)) {
                    ensureBankExtracted(music.filePath, "master.bank")
                    val stringsResId = context.resources.getIdentifier("master_strings", "raw", context.packageName)
                    if (stringsResId != 0) {
                        ensureBankExtracted(stringsResId, "master_strings.bank")
                    }
                }

                mediaPlayer = MediaPlayer.create(context, music.filePath).apply {
                    isLooping = false // Disable Android fallback looping to use custom point looping
                    val volume = playerObject?.getEffectiveMasterVolume() ?: 1.0f
                    setVolume(volume, volume)
                    start()
                }

                // Start a new persistent looping job in the musicScope
                loopingJob = musicScope.launch {
                    while (isActive) {
                        mediaPlayer?.let { player ->
                            try {
                                if (player.isPlaying) {
                                    val duration = player.duration
                                    val startMs = (music.loopStart * duration).toInt()
                                    val endMs = if (music.loopEnd < 1f) {
                                        (music.loopEnd * duration).toInt()
                                    } else {
                                        duration - 60
                                    }

                                    // Custom loop point logic: check if song passed the custom end point
                                    if (player.currentPosition >= endMs) {
                                        Log.d(
                                            "MusicManager",
                                            "Loop point reached (${player.currentPosition}ms >= ${endMs}ms). Seeking to ${startMs}ms"
                                        )
                                        player.seekTo(startMs)
                                    }
                                }
                            } catch (e: Exception) {
                                // Player might have been stopped/released elsewhere
                            }
                        }
                        delay(50) // High precision loop check every 50ms
                    }
                }
            } catch (e: Exception) {
                Log.e("MusicManager", "Error creating MediaPlayer for ${music.fileTitle}", e)
            }
        }
    }

    fun stopMusic() {
        // Cancel the looping coroutine first
        loopingJob?.cancel()
        loopingJob = null

        mediaPlayer?.let {
            try {
                if (it.isPlaying) {
                    it.stop()
                }
            } catch (e: Exception) {
                // Ignore errors during stop
            }
            it.release() // Release resources back to the system
            mediaPlayer = null
        }
    }

    /**
     * Call this when the MusicManager is no longer needed (e.g., in a ViewModel onCleared)
     */
    fun release() {
        stopMusic()
        musicScope.cancel()
    }
    */
}
