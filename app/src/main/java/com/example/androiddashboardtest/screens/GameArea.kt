package com.example.androiddashboardtest.screens

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.androiddashboardtest.MainActivity
import com.example.androiddashboardtest.R
import com.example.androiddashboardtest.miscellaneous.DynamicMusic
import com.example.androiddashboardtest.miscellaneous.MusicManager
import com.example.androiddashboardtest.ui.theme.AndroidDashboardTestTheme
import kotlinx.coroutines.delay

enum class PlayerType{
    PLAYER,
    ENEMY
}

//region Android 13 Area
@Composable
fun PrototypeGameArea(musicManager: MusicManager, playerMusic: DynamicMusic){
    var currentUser by remember{mutableStateOf(PlayerType.PLAYER)}
    var turnNumber by remember { mutableStateOf(1) }
    var isFinalTurn by remember{ mutableStateOf(false)}
    //Timers
    var playerElapsedTime by remember { mutableStateOf(0) }
    var enemyElapsedTime by remember { mutableStateOf(0) }

    LaunchedEffect(currentUser) {
        while(true) {
            delay(1000)
            if (currentUser == PlayerType.PLAYER) {
                playerElapsedTime++
            } else {
                enemyElapsedTime++
            }
        }
    }
    if(turnNumber >= 3 && playerMusic.currentMusic != playerMusic.lateLoopClip && !isFinalTurn) {
        playerMusic.LoadMusic(playerMusic.lateLoopClip)
        musicManager.playMusic()
    } else if(isFinalTurn && playerMusic.currentMusic != playerMusic.finalLoopClip) {
        playerMusic.LoadMusic(playerMusic.finalLoopClip)
        musicManager.playMusic()
    }
    val context = LocalContext.current
    GameArea(
        onRedSideClick = {
            if (currentUser == PlayerType.ENEMY){
                currentUser = PlayerType.PLAYER
                turnNumber++
            }
        },
        onBlueSideClick = {
            if(currentUser == PlayerType.PLAYER){
                currentUser = PlayerType.ENEMY
            }},
        onWinClick = {
            //This is temporary for now
            (context as? Activity)?.finish()
        },
        onFinalPhaseClick = {
            if(!isFinalTurn){
                isFinalTurn = true
            }
        },
        currentUser, turnNumber, playerElapsedTime, enemyElapsedTime
    )
}

@Composable
fun GameArea(
    onRedSideClick: () -> Unit, onBlueSideClick: () -> Unit, onWinClick: () -> Unit, onFinalPhaseClick: () -> Unit,
    currentPlayer: PlayerType, turnNumber: Int,
    currentPlayerTime: Int = 0, currentEnemyTime: Int = 0){
    //region Main Game Area
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        val playerMinutes = (currentPlayerTime / 60).toString().padStart(2, '0')
        val playerSeconds = (currentPlayerTime % 60).toString().padStart(2, '0')
        val enemyMinutes = (currentEnemyTime / 60).toString().padStart(2, '0')
        val enemySeconds = (currentEnemyTime % 60).toString().padStart(2, '0')


        //region RedSide
        Box(modifier = Modifier
            .clickable(
                onClick = onRedSideClick,
                enabled = currentPlayer == PlayerType.ENEMY
            )
            .fillMaxHeight(0.5f)
            .fillMaxWidth()
            .background(color = if(currentPlayer == PlayerType.PLAYER)
                                    colorResource(R.color.disabledSide)
                                else
                                    colorResource(R.color.enemySide1)
            )
            .testTag("Red_Side"),
            contentAlignment = Alignment.Center
        ){
            Column(modifier = Modifier.rotate(180f),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$enemyMinutes:$enemySeconds",
                    fontSize = 52.sp
                )
                Text(
                    text = "END",
                    fontSize = 120.sp
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    modifier = Modifier.width(290.dp)
                                        .padding(30.dp),
                    onClick = onFinalPhaseClick
                ){
                    Text(text = "Final Turn!!",
                        fontSize = 33.sp,
                        lineHeight = 30.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        //endregion
        HorizontalDivider(
            thickness = 7.dp,
            color = Color.DarkGray
        )
        //region Blue Side
        Box(modifier = Modifier
            .fillMaxHeight()
            .fillMaxWidth()
            .testTag("Blue_Side")
            .clickable(
                onClick = onBlueSideClick,
                enabled = currentPlayer == PlayerType.PLAYER
            )
            .background(color = if(currentPlayer == PlayerType.ENEMY)
                colorResource(R.color.disabledSide)
            else
                colorResource(R.color.playerSide1)
            ),
            contentAlignment = Alignment.Center
        ){
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$playerMinutes:$playerSeconds",
                    fontSize = 52.sp
                )
                Text(
                    text = "END",
                    fontSize = 120.sp
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    modifier = Modifier.width(290.dp)
                        .padding(30.dp)
                        .testTag("FinalTurnBtn"),
                    onClick = onFinalPhaseClick
                ){
                    Text(text = "Final Turn!!",
                        fontSize = 33.sp,
                        lineHeight = 30.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        //endregion
        }
    }
    //endregion
    //region Middle UI
    Column(
        modifier = Modifier.fillMaxHeight(),
        verticalArrangement = Arrangement.Center){
        CircleUI(
            onWinClick = onWinClick,
            turnNumber = turnNumber
        )
    }
    //endregion
}
//endregion

//region Android 14 Area
@Composable
fun PrototypeGameAreaV14(musicManager: MusicManager, playerMusic: DynamicMusic){
    var currentUser by remember{mutableStateOf(PlayerType.PLAYER)}
    var turnNumber by remember { mutableStateOf(1) }
    var isFinalTurn by remember{ mutableStateOf(false)}
    //Timer
    var playerElapsedTime by remember { mutableStateOf(0) }
    var enemyElapsedTime by remember { mutableStateOf(0) }

    LaunchedEffect(currentUser) {
        while(true) {
            delay(1000)
            if (currentUser == PlayerType.PLAYER) {
                playerElapsedTime++
            } else {
                enemyElapsedTime++
            }
        }
    }
    if(turnNumber >= 3 && playerMusic.currentMusic != playerMusic.lateLoopClip && !isFinalTurn) {
        playerMusic.LoadMusic(playerMusic.lateLoopClip)
        musicManager.playMusic()
    } else if(isFinalTurn && playerMusic.currentMusic != playerMusic.finalLoopClip) {
        playerMusic.LoadMusic(playerMusic.finalLoopClip)
        musicManager.playMusic()
    }

    val context = LocalContext.current
    GameAreaV14(
        onRedSideClick = {
            if (currentUser == PlayerType.ENEMY){
                currentUser = PlayerType.PLAYER
                turnNumber++
            }
        },
        onBlueSideClick = {
            if(currentUser == PlayerType.PLAYER){
                currentUser = PlayerType.ENEMY
            }},
        onWinClick = {
            //This is temporary for now
            (context as? Activity)?.finish()
        },
        onFinalPhaseClick = {
            if(!isFinalTurn){
                isFinalTurn = true
            }
        },
        currentUser, turnNumber, isFinalTurn
    )
}

@Composable
fun GameAreaV14(
    onRedSideClick: () -> Unit, onBlueSideClick: () -> Unit, onWinClick: () -> Unit, onFinalPhaseClick: () -> Unit,
    currentPlayer: PlayerType, turnNumber: Int, isFinalTurn: Boolean,
    currentPlayerTime: Int = 0, currentEnemyTime: Int = 0){
    Box(modifier = Modifier.fillMaxSize()) {
        val playerMinutes = (currentPlayerTime / 60).toString().padStart(2, '0')
        val playerSeconds = (currentPlayerTime % 60).toString().padStart(2, '0')
        val enemyMinutes = (currentEnemyTime / 60).toString().padStart(2, '0')
        val enemySeconds = (currentEnemyTime % 60).toString().padStart(2, '0')

        //region Main Game Area
        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier
                .clickable(
                    onClick = onRedSideClick,
                    enabled = currentPlayer == PlayerType.ENEMY
                )
                .weight(1f)
                .fillMaxWidth()
                .background(color = if (currentPlayer == PlayerType.PLAYER)
                    colorResource(R.color.disabledSide)
                else
                    colorResource(R.color.enemySide1)
                )
                .testTag("Red_Side"),
                contentAlignment = Alignment.Center
            ) {
                Column(modifier = Modifier.rotate(180f),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$enemyMinutes:$enemySeconds",
                        fontSize = 52.sp
                    )
                    Text(
                        text = "END",
                        //modifier = Modifier.rotate(180f),
                        fontSize = 120.sp
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        modifier = Modifier.width(290.dp)
                            .padding(30.dp),
                        onClick = onFinalPhaseClick,
                        enabled = !isFinalTurn
                    ) {
                        Text(text = if (isFinalTurn) "Final Phase!" else "Final Turn!!",
                            fontSize = 33.sp,
                            lineHeight = 30.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            HorizontalDivider(
                thickness = 7.dp,
                color = Color.DarkGray
            )
            Box(modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("Blue_Side")
                .clickable(
                    onClick = onBlueSideClick,
                    enabled = currentPlayer == PlayerType.PLAYER
                )
                .background(color = if (currentPlayer == PlayerType.ENEMY)
                    colorResource(R.color.disabledSide)
                else
                    colorResource(R.color.playerSide1)
                ),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$playerMinutes:$playerSeconds",
                        fontSize = 52.sp
                    )
                    Text(
                        text = "END",
                        //modifier = Modifier.rotate(180f),
                        fontSize = 120.sp
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        modifier = Modifier.width(290.dp)
                            .padding(30.dp)
                            .testTag("FinalTurnBtn"),
                        onClick = onFinalPhaseClick,
                        enabled = !isFinalTurn
                    ) {
                        Text(text = if (isFinalTurn) "Final Phase!" else "Final Turn!!",
                            fontSize = 33.sp,
                            lineHeight = 30.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
        //endregion
        //region Middle UI
        Column(
            modifier = Modifier.fillMaxHeight(),
            verticalArrangement = Arrangement.Center
        ) {
            CircleUI(
                onWinClick = onWinClick,
                turnNumber = turnNumber
            )
        }
        //endregion
    }
}
//endregion
@Composable
fun CircleUI(onWinClick: () -> Unit, turnNumber: Int){
    Row{
        Box(
            modifier = Modifier
                .background(
                    color = Color.White,
                    shape = CircleShape
                )
                .size(80.dp)
                .border(
                    width = 4.dp,
                    shape = CircleShape,
                    color = Color.Black
                ),
            contentAlignment = Alignment.Center
        ){
            Text(text = stringResource(R.string.turnNumber, turnNumber),
                fontSize = 56.sp,
                modifier = Modifier.rotate(90f)
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        Box(
            modifier = Modifier
                .background(
                    color = Color.White,
                    shape = CircleShape
                )
                .size(80.dp)
                .border(
                    width = 4.dp,
                    shape = CircleShape,
                    color = Color.Black
                ).clickable(onClick = onWinClick),
            contentAlignment = Alignment.Center
        ){
            Text(text = "W", fontSize = 56.sp)
        }
    }
}

@Preview
@Composable
fun PrevGameAreaTest(){
    AndroidDashboardTestTheme() {
        CircleUI({}, 9)
    }
}