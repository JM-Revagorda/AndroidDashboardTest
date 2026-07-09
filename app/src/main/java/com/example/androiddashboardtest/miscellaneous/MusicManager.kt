package com.example.androiddashboardtest.miscellaneous

import android.content.Context
import android.media.MediaPlayer
import android.util.Log
import kotlinx.coroutines.*

class MusicManager(private val context: Context, val playerMusic: DynamicMusic) {
    private var mediaPlayer: MediaPlayer? = null
    private var loopingJob: Job? = null
    
    // Create a scope for the music manager that lasts as long as this instance exists
    private val musicScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    /**
     * Starts playing the current music from playerMusic.
     * This is now a regular function (not @Composable) so it won't be disposed
     * when the calling frame ends.
     */
    fun playMusic() {
        val music = playerMusic.currentMusic

        // Stop any existing music and cancel the previous looping job
        stopMusic()

        if (music.filePath != 0) {
            try {
                mediaPlayer = MediaPlayer.create(context, music.filePath).apply {
                    isLooping = false // Hardware/Android level looping
                    setOnCompletionListener {
                        @Override
                        try {
                                //if (mp.isPlaying) {
                                val duration = duration
                                val startMs = (music.loopStart * duration).toInt()
                                seekTo(startMs)
                                start()
                                //}
                            } catch (e: Exception) {
                                // Player might have been stopped/released elsewhere
                            }
                    }
                    start()
                }
            // Start a new persistent looping job in the musicScope
//                loopingJob = musicScope.launch {
//                    while (isActive) {
//                        mediaPlayer?.let { player ->
//                            try {
//                                if (player.isPlaying) {
//                                    val duration = player.duration
//                                    val startMs = (music.loopStart * duration).toInt()
//                                    val endMs = (music.loopEnd * duration).toInt()
//                                    //Log.d("MusicManager", "Looping from $startMs to $endMs")
//                                    Log.d("MusicManager", "Current Position: ${player.currentPosition}")
//                                    // Custom loop point logic
//                                    if (player.currentPosition >= endMs) {
//                                        Log.d("MusicManager", "Looping!")
//                                        player.seekTo(startMs)
//                                    }
//                                }
//                            } catch (e: Exception) {
//                                // Player might have been stopped/released elsewhere
//                            }
//                        }
//                        delay(50) // High precision loop check
//                    }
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
}
