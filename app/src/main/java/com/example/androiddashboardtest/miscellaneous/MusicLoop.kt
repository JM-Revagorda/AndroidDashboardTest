package com.example.androiddashboardtest.miscellaneous

import androidx.annotation.RawRes
import com.example.androiddashboardtest.R

data class MusicLoop(val musicID: String,
                     @RawRes val filePath: Int, val fileTitle: String, val musicArtist: String,
                     val loopStart: Float = 0f, val loopEnd: Float = 1f){
    override fun toString(): String {
        return "MusicLoop(fileTitle='$fileTitle', musicArtist='$musicArtist', loopStart='$loopStart', loopEnd='$loopEnd')"
    }
}

val musicLoopList: MutableList<MusicLoop> = mutableListOf()
fun initializeMusic(){
    musicLoopList.add(MusicLoop(musicID = "1m123", filePath = R.raw.cloud_lacus_latephase, fileTitle = "Cloud Lacus I", musicArtist = "RRThiel", loopStart = 0.027206F))
    musicLoopList.add(MusicLoop(musicID = "1m124", filePath = R.raw.cloud_lacus_finalphase, fileTitle = "Cloud Lacus II", musicArtist = "RRThiel", loopStart = 0.01501F))
}

