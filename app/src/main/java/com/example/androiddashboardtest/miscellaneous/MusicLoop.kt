package com.example.androiddashboardtest.miscellaneous

import androidx.annotation.RawRes
import com.example.androiddashboardtest.R

enum class MusicLoop(
    val musicID: String,
    val eventPath: String,
    val musicName: String,
    val artistName: String
) {
   NONE("1", "event:/MasterBankTheme", "None", "None"),
   CLOUDLACUS("2", "event:/MusicLoops/CloudLacus", "Cloud Lacus","RRThiel"),
    HAWKLAND("3", "event:/MusicLoops/Hawkland", "Hawkland", "Tempxa");

    override fun toString(): String {
        return "MusicLoop($musicID, $eventPath, $artistName)"
    }
}

//val musicLoopList: MutableList<MusicLoop> = mutableListOf()
//fun initializeMusic(){
//    if (musicLoopList.isNotEmpty()) return
//    musicLoopList.addAll(MusicLoop.entries.filter { it != MusicLoop.NONE })
//}
