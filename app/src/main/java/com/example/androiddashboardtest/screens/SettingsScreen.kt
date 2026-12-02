package com.example.androiddashboardtest.screens


import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.androiddashboardtest.MainActivity
import com.example.androiddashboardtest.R
//import com.example.androiddashboardtest.dataStores.SettingsRepository
import com.example.androiddashboardtest.miscellaneous.PlayerObject
import com.example.androiddashboardtest.ui.theme.AndroidDashboardTestTheme
import kotlinx.coroutines.launch

@ExperimentalMaterial3Api
@Composable
fun SettingsUI(
    //repository: SettingsRepository,
    playerVar: PlayerObject){
    val context = LocalContext.current
    val storer = rememberCoroutineScope()
    var gameTimeLimit by remember { mutableIntStateOf(playerVar.timeLimit)}
    var gameTurnLimit by remember { mutableIntStateOf(playerVar.turnLimit)}
    var gameEnableTurnLimit by remember { mutableIntStateOf(if(playerVar.enableTurnLimit) 1 else 0)}
    var gameEnableTimeLimit by remember { mutableIntStateOf(if(playerVar.enableTimeLimit) 1 else 0)}


    var isMuted by remember { mutableStateOf(playerVar.isMuted()) }

    Column(modifier = Modifier.padding(top=20.dp)) {
        Text(text = "Settings", fontSize = 30.sp, modifier = Modifier.padding(16.dp))
        HorizontalDivider(
            modifier = Modifier.padding(16.dp),
            thickness = 2.dp)
        SoundSettings(
            modifier = Modifier.padding(20.dp),
            volumeValue = playerVar.getMasterVolume(),
            sfxValue = playerVar.getSFXVolume(),
            isMuted = isMuted,
            onMusicVolumeChange = {
                value ->
                playerVar.setMasterVolume(value)
            },
            onSFXVolumeChange = {
                value ->
                playerVar.setSFXVolume(value)
            },
            onMuteChange = {
                muted ->
                isMuted = muted
                playerVar.setMuted(muted)
            }
            )
        HorizontalDivider(
            modifier = Modifier.padding(16.dp),
            thickness = 2.dp)
        CustomLimits(timeValue = gameTimeLimit,
            turnValue = gameTurnLimit,
            onTimeEdit = {
                value ->
                Log.d("TimeLimit", value)
                gameTimeLimit = value.toInt()
            },
            onTurnEnable = {
                gameEnableTurnLimit = if(it) 1 else 0
            },
            enableTimeLimit = gameEnableTimeLimit == 1,
            enableTurnLimit = gameEnableTurnLimit == 1,
            onTurnEdit = {
                value ->
                Log.d("TurnLimit", value)
                gameTurnLimit = value.toInt()
            },
            onTimeEnable = {
                gameEnableTimeLimit = if(it) 1 else 0
            },
            onTimeLimitSave = {
                //TODO Save Settings to device storage
                playerVar.timeLimit = gameTimeLimit
                playerVar.turnLimit = gameTurnLimit
                playerVar.enableTurnLimit = gameEnableTurnLimit == 1
                playerVar.enableTimeLimit = gameEnableTimeLimit == 1
//                Log.d("SettingsDebug", "Time Limit: $gameTimeLimit")
//                storer.launch {
//                    try {
//                        repository.saveTimeLimit(gameTimeLimit)
//                        repository.saveTurnLimit(gameTurnLimit)
//                        repository.saveEnabledLimits(
//                            gameEnableTurnLimit == 1,
//                            gameEnableTimeLimit == 1
//                        )
//                        playerVar.loadUserLimits(context)
//                    } catch (e: Exception){
//                        Log.d("SettingsDebug", "Error Saving Settings: $e")
//                    }
//                }
            })

    }
}

//Sound Settings
@ExperimentalMaterial3Api
@Composable
fun SoundSettings(
    modifier: Modifier = Modifier,
    volumeValue: Float,
    sfxValue: Float,
    isMuted: Boolean,
    onMusicVolumeChange: (Float) -> Unit,
    onSFXVolumeChange: (Float) -> Unit,
    onMuteChange: (Boolean) -> Unit
): Unit{
    Box(modifier = modifier){
    Column(horizontalAlignment = Alignment.CenterHorizontally){
        //region Music Area
        Row(verticalAlignment = Alignment.CenterVertically){
            Image(
                painter = painterResource(R.drawable.music_icon),
                contentDescription = null,
                modifier = Modifier.size(30.dp)
            )
            Slider(
                value = volumeValue,
                onValueChange = { value -> onMusicVolumeChange(value)},
                thumb = {
                    Box(modifier = Modifier
                        .size(10.dp)
                        .shadow(5.dp, shape = CircleShape)
                        .background(color = Color.White)
                        .clip(CircleShape)
                        .align(Alignment.CenterVertically)
                        )
                },
                modifier = Modifier.height(15.dp).fillMaxWidth()
            )
        }
        //endregion
        Spacer(modifier = Modifier.height(10.dp))
        //region Mute Music Row
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
        ) {
            Text(text = "Mute Music", fontSize = 16.sp)
            Switch(
                checked = isMuted,
                onCheckedChange = onMuteChange
            )
        }
        //endregion
        Spacer(modifier = Modifier.height(10.dp))
        //region Sound Area
        Row(verticalAlignment = Alignment.CenterVertically){
            Image(
                painter = painterResource(R.drawable.volume_icon),
                contentDescription = null,
                modifier = Modifier.size(30.dp)
            )
            Slider(
                value = sfxValue,
                onValueChange = { value -> onSFXVolumeChange(value)},
                thumb = {
                    Box(modifier = Modifier
                        .size(10.dp)
                        .shadow(5.dp, shape = CircleShape)
                        .background(color = Color.White, shape = CircleShape)
                    )
                },
                modifier = Modifier.height(15.dp)
            )
        }
        //endregion
    }
    }
}

@Composable
fun CustomLimits(modifier: Modifier = Modifier,
                 timeValue:Int,
                 enableTimeLimit: Boolean,
                 turnValue:Int,
                 enableTurnLimit: Boolean,
                 onTimeEdit: (String) -> Unit,
                 onTimeEnable:(Boolean) -> Unit,
                 onTurnEdit: (String) -> Unit,
                 onTurnEnable:(Boolean) -> Unit,
                 onTimeLimitSave: () -> Unit){
    val defaultValue: Int = 0
    Box(modifier = modifier) {
        Column(horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(15.dp),
            modifier = Modifier.padding(15.dp)) {
            Text(text = "Customize Time/Turn Limits", fontSize = 20.sp, modifier = Modifier.padding(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Time Limit", fontSize = 15.sp)
                Spacer(modifier = Modifier.width(30.dp))
                TextField(
                    value = timeValue.toString(),
                    modifier = Modifier.width(55.dp),
                    onValueChange = {value -> if(value.isNotEmpty())
                        onTimeEdit(value)
                    else onTimeEdit(defaultValue.toString())},
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Text(text = "mins", fontSize = 15.sp, modifier = Modifier.padding(start = 5.dp))
                Spacer(modifier = Modifier.weight(1f))
                Row(horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "Enable?",
                            fontSize = 15.sp,
                            modifier = Modifier.padding(end =16.dp))
                        Switch(checked = enableTimeLimit, onCheckedChange = onTimeEnable)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Turn Limit", fontSize = 15.sp)
                Spacer(modifier = Modifier.width(32.dp))
                TextField(
                    value = turnValue.toString(),
                    modifier = Modifier.width(55.dp),
                    onValueChange = {
                        value ->
                        if(value.isNotEmpty())
                        onTurnEdit(value)
                                    else onTurnEdit(defaultValue.toString())},
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Spacer(modifier = Modifier.weight(1f))
                Row(horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Enable?",
                        fontSize = 15.sp,
                        modifier = Modifier.padding(end =16.dp))
                    Switch(checked = enableTurnLimit, onCheckedChange = onTurnEnable)
                }
            }
            Button(
                enabled = true,
                onClick = onTimeLimitSave
            ){
                Text(text="Save Limits")
            }
        }
    }
}

/*
@Preview(showBackground = true)
@ExperimentalMaterial3Api
@Composable
fun PrevSettings() {
    AndroidDashboardTestTheme {
        SettingsUI(SettingsRepository(LocalContext.current), PlayerObject(timeLimit = 30, turnLimit = 10))
    }
}
*/