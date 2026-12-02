package com.example.androiddashboardtest

import android.content.Context
import android.os.Build
import android.util.Log
import androidx.annotation.StringRes
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
//import com.example.androiddashboardtest.dataStores.SettingsRepository
import com.example.androiddashboardtest.miscellaneous.DynamicMusic
import com.example.androiddashboardtest.miscellaneous.FMODViewModel
import com.example.androiddashboardtest.miscellaneous.MusicManager
import com.example.androiddashboardtest.miscellaneous.PlayerObject
import com.example.androiddashboardtest.miscellaneous.addMatchHistory
import com.example.androiddashboardtest.miscellaneous.matchHistoryList
import com.example.androiddashboardtest.screens.MainArea
import com.example.androiddashboardtest.screens.MusicUI
import com.example.androiddashboardtest.screens.PrototypeGameArea
import com.example.androiddashboardtest.screens.PrototypeGameAreaV14
import com.example.androiddashboardtest.screens.SettingsUI

enum class MainScreenRoutes(@StringRes title: Int){
    MainArea(title = R.string.app_name),
    Game(title = R.string.game_area),
    MusicArea(title = R.string.musicArea),
    Settings(title = R.string.settings),
    About(title = R.string.about)
}

@ExperimentalMaterial3Api
@Composable
fun MainScreen(
    navControl: NavHostController = rememberNavController(),
    fmodViewModel: FMODViewModel = viewModel(),
//    playerMusic: DynamicMusic,
    playerVar: PlayerObject,
    //repository: SettingsRepository,
    context: Context){
    Scaffold(){ innerPadding ->
        var navControl = rememberNavController()

        NavHost(
            navController = navControl,
            startDestination = MainScreenRoutes.MainArea.name
        ){
            composable(route = MainScreenRoutes.MainArea.name){
                MainArea(
                    onStartTap = {navControl.navigate(MainScreenRoutes.Game.name)},
                    context = context,
                    onOptionChoice = {
                        el-> navControl.navigate(el.route.name)
                    }
                )
            }
            composable(route = MainScreenRoutes.Game.name){
                // The innerPadding can be applied to the game area if needed
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    //For android 14 and higher (API 34+)
                    PrototypeGameAreaV14(playerVar,
                        fmodViewModel = fmodViewModel,
                        playerVar.timeLimit,
                        playerVar.turnLimit,
                        playerVar.enableTimeLimit,
                        playerVar.enableTurnLimit,
                        onGameEnd = {
                            currentUser, gameResult ->
                            //playerVar.stopMusicManager()
                            fmodViewModel.stopMusic()
                            Log.d("GameEnd", "Game Result: $gameResult, Player: $currentUser")
                            navControl.navigate(MainScreenRoutes.MainArea.name)
                        })
                } else {
                    //For android 13 and lower
                    PrototypeGameArea(playerObj = playerVar,
                        fmodViewModel = fmodViewModel,
                        playerVar.timeLimit,
                        playerVar.turnLimit,
                        playerVar.enableTimeLimit,
                        playerVar.enableTurnLimit,
                        onGameEnd = {
                                newMatch ->
                                fmodViewModel.stopMusic()
                                addMatchHistory(newMatch)
                                Log.d("GameEnd", "Game Result: ${matchHistoryList[0].Result.name}, Going First:${
                                    if(matchHistoryList[0].GoingFirst) "Yes" else "No"}")
                                navControl.navigate(MainScreenRoutes.MainArea.name)
                        })
                }
            }
            composable(route = MainScreenRoutes.MusicArea.name){
                MusicUI(
                    currentSelectedMusic = playerVar.currentMusic,
                    playerSettings = playerVar,
                    //On Cancel
                    onCancel = {navControl.navigate(MainScreenRoutes.MainArea.name)
                    }
                ){
                    //On Confirm
                    music ->
                    playerVar.currentMusic = music
                    fmodViewModel.loadMusic(music.eventPath)
                    Log.d("MusicDebug", "Music Selected: ${playerVar.currentMusic.musicName}")
                    navControl.navigate(MainScreenRoutes.MainArea.name)
            }
            }
            composable(route = MainScreenRoutes.Settings.name){
                SettingsUI(
                    //repository = repository,
                    playerVar = playerVar)
            }
            composable(route = MainScreenRoutes.About.name){}
        }
    }
}