package com.example.androiddashboardtest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.example.androiddashboardtest.miscellaneous.FMODViewModel
//import com.example.androiddashboardtest.dataStores.SettingsRepository
import com.example.androiddashboardtest.miscellaneous.PlayerObject
//import com.example.androiddashboardtest.miscellaneous.initializeMusic
//import com.example.androiddashboardtest.miscellaneous.musicLoopList
import com.example.androiddashboardtest.miscellaneous.dynamicMusicList
import com.example.androiddashboardtest.miscellaneous.initDynamicMusicList
import com.example.androiddashboardtest.ui.theme.AndroidDashboardTestTheme
import org.fmod.FMOD

@ExperimentalMaterial3Api
class MainActivity : ComponentActivity() {
    init{
//        initializeMusic()
//        initDynamicMusicList()
    }

    //Initial default music object
    private val playerObject by lazy {
        PlayerObject(
            turnLimit = 10,
            timeLimit = 30,
            context = this
            //playerMusic = dynamicMusicList[0]
        )
    }
    private val fmodViewModel: FMODViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
        windowInsetsController.hide(WindowInsetsCompat.Type.navigationBars())
        super.onCreate(savedInstanceState)
        FMOD.init(this)
        enableEdgeToEdge()
        setContent {
            AndroidDashboardTestTheme {
                //playerObject.loadUserLimits(this)
                MainScreen(playerVar = playerObject,
                    context = LocalContext.current, fmodViewModel = fmodViewModel
                    //repository = playerSettings
                )
            }
        }
    }

    override fun onDestroy(){
        super.onDestroy()
        dynamicMusicList.clear()
        //musicLoopList.clear()
        fmodViewModel.stopMusic()
        FMOD.close()
        //playerObject.stopMusicManager()
    }

    companion object{
        init{
            System.loadLibrary("fmod")
            System.loadLibrary("fmod-studio")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PrevApp() {
    AndroidDashboardTestTheme {
        // Since PrevApp is for previewing, we can show a mock version
        Text(text = "Main Screen Preview")
    }
}
