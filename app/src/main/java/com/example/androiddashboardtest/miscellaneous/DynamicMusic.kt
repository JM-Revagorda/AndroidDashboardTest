package com.example.androiddashboardtest.miscellaneous

import android.content.Context
import android.media.MediaPlayer
import com.example.androiddashboardtest.R

enum class CONDITION_STATE{
    EARLY,
    LATE,
    FINAL
}

class DynamicMusic(var musicID: Int, var MusicName: String, val earlyLoopClip: MusicLoop, val lateLoopClip: MusicLoop, val finalLoopClip: MusicLoop) {

    var currentMusic: MusicLoop = MusicLoop("", 0, "", "")
    constructor(musicID: Int, MusicName: String, lateLoopClip: MusicLoop) : this(musicID, MusicName,
        MusicLoop("", 0, "", ""), lateLoopClip,
        MusicLoop("", 0, "", ""))
    constructor(musicID: Int, MusicName: String, lateLoopClip: MusicLoop, finalLoopClip: MusicLoop) : this(musicID, MusicName,
        MusicLoop("", 0, "", ""), lateLoopClip, finalLoopClip)

    fun LoadMusic(musicClip: MusicLoop){
        if(musicClip.musicID != "" && musicClip != currentMusic){
            currentMusic = musicClip
        }
    }


}