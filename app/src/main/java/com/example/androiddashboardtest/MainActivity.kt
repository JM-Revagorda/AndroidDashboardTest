package com.example.androiddashboardtest

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.androiddashboardtest.miscellaneous.DynamicMusic
import com.example.androiddashboardtest.miscellaneous.MusicManager
import com.example.androiddashboardtest.miscellaneous.initializeMusic
import com.example.androiddashboardtest.miscellaneous.musicLoopList
import com.example.androiddashboardtest.screens.PrototypeGameArea
import com.example.androiddashboardtest.screens.PrototypeGameAreaV14
import com.example.androiddashboardtest.ui.theme.AndroidDashboardTestTheme

class MainActivity : ComponentActivity() {

    //Initializes Music
    init{
        initializeMusic()
    }

    //Sets Music Clip
    val playerMusic = DynamicMusic(1, "Cloud Lacus",
        lateLoopClip = musicLoopList[0],
        finalLoopClip = musicLoopList[1])
    private val musicManager by lazy { MusicManager(this, playerMusic) }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AndroidDashboardTestTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                        //For android 14 and higher
                        PrototypeGameAreaV14(musicManager, playerMusic)
                    }else{
                        //For android 13 and lower
                        PrototypeGameArea(musicManager, playerMusic)
                    }
                }
            }
        }
    }

    override fun onDestroy(){
        super.onDestroy()
        musicManager.stopMusic()
    }
}

@Preview(showBackground = true)
@Composable
fun PrevApp() {
    AndroidDashboardTestTheme {
        MainScreen()
    }
}