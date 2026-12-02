package com.example.androiddashboardtest.miscellaneous

enum class CONDITION_STATE {
    EARLY,
    LATE,
    FINAL
}

class DynamicMusic(
    var musicID: Int,
    var MusicName: String,
    val earlyLoopClip: MusicLoop = MusicLoop.NONE,
    val lateLoopClip: MusicLoop = MusicLoop.NONE,
    val finalLoopClip: MusicLoop = MusicLoop.NONE
) {
    var currentMusic: MusicLoop = MusicLoop.NONE

    constructor(musicID: Int, MusicName: String, lateLoopClip: MusicLoop) : this(
        musicID, MusicName, MusicLoop.NONE, lateLoopClip, MusicLoop.NONE
    )

    constructor(musicID: Int, MusicName: String, lateLoopClip: MusicLoop, finalLoopClip: MusicLoop) : this(
        musicID, MusicName, MusicLoop.NONE, lateLoopClip, finalLoopClip
    )

    fun LoadMusic(musicClip: MusicLoop) {
        if (musicClip != MusicLoop.NONE && musicClip != currentMusic) {
            currentMusic = musicClip
        }
    }
}

var dynamicMusicList = mutableListOf<DynamicMusic>()

fun initDynamicMusicList() {
    if (dynamicMusicList.isNotEmpty()) return
    //initializeMusic()

    //region Cloud Lacus
//    dynamicMusicList.add(
//        DynamicMusic(
//            musicID = 1,
//            MusicName = "Cloud Lacus",
//            lateLoopClip = MusicLoop.CLOUD_LACUS_LATE,
//            finalLoopClip = MusicLoop.CLOUD_LACUS_FINAL
//        )
//    )
//    //endregion
//
//    //region Hawkland
//    dynamicMusicList.add(
//        DynamicMusic(
//            musicID = 2,
//            MusicName = "Hawkland",
//            earlyLoopClip = MusicLoop.HAWKLAND_EARLY,
//            lateLoopClip = MusicLoop.NONE,
//            finalLoopClip = MusicLoop.HAWKLAND_FINAL
//        )
//    )
//    //endregion
//
//    //region VS. Shiranui
//    dynamicMusicList.add(
//        DynamicMusic(
//            musicID = 3,
//            MusicName = "Final Stand",
//            lateLoopClip = MusicLoop.SHIRANUI_LAST_STAND
//        )
//    )
//    //endregion
//
//    //region Master Bank Theme
//    dynamicMusicList.add(
//        DynamicMusic(
//            musicID = 4,
//            MusicName = "Master Bank Theme",
//            earlyLoopClip = MusicLoop.MASTER_BANK_EARLY,
//            lateLoopClip = MusicLoop.MASTER_BANK_LATE,
//            finalLoopClip = MusicLoop.MASTER_BANK_FINAL
//        )
//    )
    //endregion
}
