package com.example.androiddashboardtest

import androidx.annotation.StringRes
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.androiddashboardtest.screens.MainArea

enum class MainScreenRoutes(@StringRes title: Int){
    MainArea(title = R.string.app_name),
    GameArea(title = R.string.game_area),
    MusicArea(title = R.string.musicArea),
    Settings(title = R.string.settings)
}

@Composable
fun MainScreen(navControl: NavHostController = rememberNavController()){
    Scaffold(){ innerPadding ->
        //var navControl = rememberNavController()

        NavHost(
            navController = navControl,
            startDestination = MainScreenRoutes.MainArea.name
        ){
            composable(route = MainScreenRoutes.MainArea.name){
                MainArea(onStartTap = {navControl.navigate(MainScreenRoutes.GameArea.name)})
            }
            composable(route = MainScreenRoutes.MusicArea.name){}
            composable(route = MainScreenRoutes.Settings.name){}
        }
    }
}