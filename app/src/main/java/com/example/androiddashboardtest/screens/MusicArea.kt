package com.example.androiddashboardtest.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.androiddashboardtest.R
import com.example.androiddashboardtest.miscellaneous.DynamicMusic
import com.example.androiddashboardtest.miscellaneous.MusicLoop
import com.example.androiddashboardtest.miscellaneous.PlayerObject
import com.example.androiddashboardtest.miscellaneous.dynamicMusicList
import com.example.androiddashboardtest.miscellaneous.initDynamicMusicList
//import com.example.androiddashboardtest.miscellaneous.musicLoopList

@ExperimentalMaterial3Api
@Composable
fun MusicUI(currentSelectedMusic: MusicLoop, playerSettings: PlayerObject, onCancel: () -> Unit, onConfirm: (MusicLoop) -> Unit){
    var selectedMusic by remember { mutableStateOf(currentSelectedMusic) }
    Column(modifier = Modifier
        .fillMaxSize()
        .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        MusicList(
            modifier = Modifier
                .fillMaxHeight(0.5f)
                .fillMaxWidth(1f)
                .padding(vertical = 10.dp, horizontal = 15.dp)
        ){
            music -> selectedMusic = music
        }
        ConfirmMusicSelect(
            modifier = Modifier.padding(15.dp),
            selectedMusic = selectedMusic,
            onCancel = {
                onCancel()
            }) {
                music ->
                    onConfirm(music)
            }
    }
}

//region Music Element
@Composable
fun MusicElementBox(title: String, artist: String) {
    Box(modifier = Modifier
        .padding(16.dp)
        .fillMaxWidth(1f)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start) {
            Image(
                painter = painterResource(R.drawable.music_icon),
                contentDescription = null,
                modifier = Modifier
                    .padding(5.dp)
                    .size(30.dp)
            )
            Column(horizontalAlignment = Alignment.Start) {
                Text(text = title, fontSize = 20.sp)
                Text(text = "by $artist", fontSize = 12.sp)
//                if(startMusic != MusicLoop.NONE)
//                    Text(text = "Start Loop by: ${startMusic.musicArtist}", fontSize = 12.sp)
//
//                if(lateMusic != MusicLoop.NONE)
//                    Text(text = "Late Loop by: ${lateMusic.musicArtist}", fontSize = 12.sp)
//
//                if(finalMusic != MusicLoop.NONE)
//                    Text(text = "Final Loop by: ${finalMusic.musicArtist}", fontSize = 12.sp)
            }
        }
    }
}
//endregion

//region Music List
@Composable
fun MusicList(
    modifier: Modifier,
    onMusicSelect: (MusicLoop) -> Unit) {
    Box(modifier = modifier) {
        Column(modifier = Modifier
            .fillMaxWidth(1f)
            .verticalScroll(rememberScrollState())
        ) {
            MusicLoop.entries.forEach { music ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth(1f)
                        .clickable(onClick = { onMusicSelect(music) })
                ) {
                    MusicElementBox(
                        title = music.musicName,
                        artist = music.artistName
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(10.dp),
                        thickness = 3.dp
                    )
                }
            }
        }
    }
}
//endregion

//region ConfirmMusic
@Composable
fun ConfirmMusicSelect(
    modifier: Modifier,
    selectedMusic: MusicLoop,
    onCancel: () -> Unit,
    onConfirm: (MusicLoop) -> Unit){
    Box(modifier = modifier){
        Column(horizontalAlignment = Alignment.CenterHorizontally){
            Text(text = "Set Music?", fontSize = 20.sp)
            Box(modifier = Modifier.padding(10.dp)){
                MusicElementBox(
                    selectedMusic.musicName,
                    selectedMusic.artistName
                )
            }
            Row(
                modifier = Modifier.padding(top = 3.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Button(modifier=Modifier.padding(5.dp),
                    colors = ButtonColors(
                        containerColor = Color.Gray,
                        contentColor = Color.White,
                        disabledContainerColor = Color.Black,
                        disabledContentColor = Color.Gray
                    ),
                    onClick = onCancel) {
                    Text(text = "Cancel")
                }
                Button(
                    modifier=Modifier.padding(5.dp),
                    colors = ButtonColors(
                        containerColor = Color.Green,
                        contentColor = Color.White,
                        disabledContainerColor = Color.Gray,
                        disabledContentColor = Color.White
                    ),
                    onClick = { onConfirm(selectedMusic) }) {
                    Text(text = "Confirm")
                }
            }
        }
    }
}
//endregion

//@ExperimentalMaterial3Api
//@Preview(showBackground = true)
//@Composable
//fun MusicListPreview(){
//    initDynamicMusic()
//    val playerObject: PlayerObject = PlayerObject(turnLimit = 3, timeLimit = 10)
//    MusicUI(playerObject.playerMusic, playerObject, onCancel = {})
////    MusicElementBox(title="Title", startMusic = musicLoopList[0], lateMusic = musicLoopList[1], finalMusic = musicLoopList[2])
//}