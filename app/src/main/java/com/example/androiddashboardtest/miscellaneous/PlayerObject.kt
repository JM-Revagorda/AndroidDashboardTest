package com.example.androiddashboardtest.miscellaneous

import android.content.Context
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import android.util.Log
import androidx.lifecycle.viewmodel.compose.viewModel

@ExperimentalMaterial3Api
class PlayerObject(
    var turnLimit: Int,
    var enableTurnLimit: Boolean = false,
    var timeLimit: Int,
    var enableTimeLimit: Boolean = true,
    var context: Context? = null,
    //var playerMusic: DynamicMusic,
    private var currentMasterVolume: Float = 1F,
    private var currentSFXVolume: Float = 1F,
    private var isMuted: Boolean = false
) {
    var currentMusic: MusicLoop = MusicLoop.NONE
    //var playerMusic by mutableStateOf<DynamicMusic?>(null)
//        val musicManager: MusicManager by lazy {
//            MusicManager(
//                context
//                    ?: error("Context must be provided to PlayerObject before accessing musicManager"),
//                playerMusic,
//                this
//            )
//        }

    //region Getters and Setters
    fun setMasterVolume(volume: Float){
        this.currentMasterVolume = volume
//        if (context != null) {
//            musicManager.updateVolume()
//        }
    }

    fun getMasterVolume(): Float{
        return this.currentMasterVolume
    }

    fun setSFXVolume(volume: Float){
        this.currentSFXVolume = volume
    }

    fun getSFXVolume(): Float{
        return this.currentSFXVolume
    }

    fun setMuted(muted: Boolean) {
        this.isMuted = muted
//        if (context != null) {
//            musicManager.updateVolume()
//        }
    }

    fun isMuted(): Boolean {
        return this.isMuted
    }

    fun getEffectiveMasterVolume(): Float {
        return if (isMuted) 0f else currentMasterVolume
    }
    //endregion

    fun loadUserLimits(context: Context): PlayerObject {
        this.context = context
        val sharedPreferences = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

        timeLimit = sharedPreferences.getInt("time_limit", 30)
        Log.d("PlayerObject", "timeLimit loaded: ${sharedPreferences.getInt("time_limit", 30).toString()}")
        turnLimit = sharedPreferences.getInt("turn_limit", 10)
        enableTurnLimit = sharedPreferences.getBoolean("enable_turn_limit", false)
        enableTimeLimit = sharedPreferences.getBoolean("enable_time_limit", true)

        Log.d("PlayerObject", "timeLimit loaded: $timeLimit")

        return this
    }

//    fun stopMusicManager(){
//        if (context != null) {
//            musicManager.stopMusic()
//        }
//    }
}