@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.androiddashboardtest.screens

import android.util.Log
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.androiddashboardtest.R
import com.example.androiddashboardtest.miscellaneous.AlertLimit
import com.example.androiddashboardtest.miscellaneous.DynamicMusic
import com.example.androiddashboardtest.miscellaneous.FMODViewModel
import com.example.androiddashboardtest.miscellaneous.GameResult
import com.example.androiddashboardtest.miscellaneous.GameStates
import com.example.androiddashboardtest.miscellaneous.MatchHistory
import com.example.androiddashboardtest.miscellaneous.MusicLoop
import com.example.androiddashboardtest.miscellaneous.MusicManager
import com.example.androiddashboardtest.miscellaneous.PlayerObject
import com.example.androiddashboardtest.ui.theme.AndroidDashboardTestTheme
import kotlinx.coroutines.delay
import java.time.LocalDateTime

enum class PlayerType{
    PLAYER,
    ENEMY,
    NULL
}

//region Android 13 and below Area
@Composable
fun PrototypeGameArea(
    playerObj: PlayerObject,
    fmodViewModel: FMODViewModel = viewModel(),
//    musicManager: MusicManager,
//    playerMusic: DynamicMusic,
    timeLimit: Int,
    turnLimit: Int,
    timeLimitEnabled: Boolean,
    turnLimitEnabled: Boolean,
    onGameEnd: (MatchHistory) -> Unit
) {
    var currentUser by remember { mutableStateOf(PlayerType.NULL) }
    var turnNumber by remember { mutableStateOf(1) }
    var isFinalTurn by remember { mutableStateOf(false) }
    var goingFirst by remember { mutableStateOf(PlayerType.PLAYER) }
    var showChooserDialog by remember { mutableStateOf(true) }
    var canShowTimeWarningDialog by remember {mutableStateOf(true)}
    var canShowTurnWarningDialog by remember {mutableStateOf(true)}
    //var currentMusic by remember {mutableStateOf(playerObj.currentMusic)}
    val currentGameState by fmodViewModel.currentGameState.collectAsState()
    //val possiblePlayerChoice = listOf(PlayerType.PLAYER, PlayerType.ENEMY)

    //Energy Counter
    var playerEnergy by remember { mutableStateOf(0) }
    var enemyEnergy by remember { mutableStateOf(0) }
    //Timers
    var playerElapsedTime by remember { mutableStateOf(0) }
    var enemyElapsedTime by remember { mutableStateOf(0) }
    var totalElapsedTime by remember { mutableStateOf(0) }
//    var startPlaying by remember{mutableStateOf(true)}
    val combinedTimeLimit: Int = timeLimit //In minutes. This is an integer

    //Other Variables
    var isPaused by remember { mutableStateOf(true) }
    val context = LocalContext.current

    LaunchedEffect(currentUser, isPaused) {
        while (!isPaused) {
            delay(1000)
            if (currentUser == PlayerType.PLAYER) {
                playerElapsedTime++
            } else {
                enemyElapsedTime++
            }
            totalElapsedTime++
        }
        if(playerObj.currentMusic != MusicLoop.NONE){
            val targetState = when{
                isFinalTurn -> GameStates.FINAL
                turnNumber >= 1 -> GameStates.LATE
                else -> GameStates.EARLY
            }
            if(currentGameState != targetState){
                fmodViewModel.setGameState(targetState)
                fmodViewModel.playMusic()
            }
        }
    }

    if(enemyEnergy >= 10) enemyEnergy = 10
    if(playerEnergy >= 10) playerEnergy = 10

    DisposableEffect(Unit) {
        onDispose {
            fmodViewModel.stopMusic()
            //playerObj.stopMusicManager()
        }
    }

//    if(!showChooserDialog && playerObj.currentMusic != MusicLoop.NONE) {
//        //For Loading Music In
//        if (turnNumber < 3) {
//            fmodViewModel.setGameState(GameStates.EARLY)
//            fmodViewModel.playMusic()
//        }
//        else if (!fmodViewModel.currentGameState.equals(GameStates.LATE) && !isFinalTurn) {
//            fmodViewModel.setGameState(GameStates.LATE)
//            fmodViewModel.playMusic()
//        } else if (isFinalTurn && !fmodViewModel.currentGameState.equals(GameStates.FINAL)) {
//            fmodViewModel.setGameState(GameStates.FINAL)
//            fmodViewModel.playMusic()
//        }
//    }
    //For Game Alerts
    if(timeLimitEnabled) {
        if (totalElapsedTime == (combinedTimeLimit * 60) - (5 * 60) && canShowTimeWarningDialog) {
            isPaused = true
            AlertLimit(
                context,
                title = "Nearing Limit!!!",
                message = "You have ${totalElapsedTime / 60} minutes and ${totalElapsedTime % 60} left",
                {
                    isPaused = false
                    canShowTimeWarningDialog = false
                })
        } else if (totalElapsedTime >= (combinedTimeLimit * 60)) {
            isPaused = true
            AlertLimit(
                context, title = "Time Limit Reached",
                message = "Game Over!", {
                    //playerObj.musicManager.stopMusic()
                    fmodViewModel.stopMusic()
                    onGameEnd(MatchHistory.createHistory(
                        histDate = LocalDateTime.now().toString(),
                        timeTaken = "${totalElapsedTime / 60} : ${totalElapsedTime % 60}",
                        turnsTaken = turnNumber,
                        gameResult = GameResult.DRAW,
                        goingFirst = goingFirst == PlayerType.PLAYER,
                        playerEnergyGained = playerEnergy,
                        playerEnergyUsed = enemyEnergy,
                        enemyEnergyGained = enemyEnergy,
                        enemyEnergyUsed = playerEnergy
                    ))
                })
        }
    }

    if(turnLimitEnabled){
        if(turnNumber == turnLimit - 2 && canShowTurnWarningDialog){
            isPaused = true
            AlertLimit(
                context, title = "Nearing Limit!!!",
                message="2 more turns left!",
                onDismiss = {
                    isPaused = false
                    canShowTurnWarningDialog = false
                }
            )
        }
        else if(turnNumber >= turnLimit){
            isPaused = true
            AlertLimit(
                context, title = "Turn Limit Reached",
                message="Game Over",
                onDismiss = {
                    fmodViewModel.stopMusic()
                    //playerObj.musicManager.stopMusic()
                    onGameEnd(MatchHistory.createHistory(
                        histDate = LocalDateTime.now().toString(),
                        timeTaken = "${totalElapsedTime / 60} : ${totalElapsedTime % 60}",
                        turnsTaken = turnNumber,
                        gameResult = GameResult.DRAW,
                        goingFirst = goingFirst == PlayerType.PLAYER,
                        playerEnergyGained = playerEnergy,
                        playerEnergyUsed = enemyEnergy,
                        enemyEnergyGained = enemyEnergy,
                        enemyEnergyUsed = playerEnergy
                    ))
                }
            )
        }
    }
    GameArea(
        onRedSideClick = {
            if (currentUser == PlayerType.ENEMY) {
                currentUser = PlayerType.PLAYER
                if(goingFirst == PlayerType.PLAYER) turnNumber++
                if(turnNumber > 1 || goingFirst == PlayerType.ENEMY) playerEnergy += 3
//                Log.d("GameDebug", "TurnLimitEnabled: $turnLimitEnabled, TurnLimit: $turnLimit")
//                Log.d("GameDebug", "TimeLimitEnabled: $timeLimitEnabled, TimeLimit: $timeLimit")
                Log.d("GameDebug", "NewTurnNum: $turnNumber")

            } },
        onBlueSideClick = {
            if (currentUser == PlayerType.PLAYER) {
                currentUser = PlayerType.ENEMY
                if(goingFirst == PlayerType.ENEMY) turnNumber++
                if(turnNumber > 1 || goingFirst == PlayerType.PLAYER) enemyEnergy += 3
                Log.d("GameDebug", "TurnLimitEnabled: $turnLimitEnabled, TurnLimit: $turnLimit")
                Log.d("GameDebug", "TimeLimitEnabled: $timeLimitEnabled, TimeLimit: $timeLimit")
            } },
        onWinClick = {
                fmodViewModel.stopMusic()
                //playerObj.musicManager.stopMusic()
                onGameEnd(MatchHistory.createHistory(
                    histDate = LocalDateTime.now().toString(),
                    timeTaken = "${totalElapsedTime / 60} : ${totalElapsedTime % 60}",
                    turnsTaken = turnNumber,
                    gameResult = if(currentUser == PlayerType.PLAYER) GameResult.WIN else GameResult.LOSS,
                    goingFirst = goingFirst == PlayerType.PLAYER,
                    playerEnergyGained = playerEnergy,
                    playerEnergyUsed = enemyEnergy,
                    enemyEnergyGained = enemyEnergy,
                    enemyEnergyUsed = playerEnergy
                ))
                     },
        onFinalPhaseClick = {
            if (!isFinalTurn) {
                isFinalTurn = true
                } },
        currentUser, turnNumber, playerElapsedTime, enemyElapsedTime,
        playerEnergy = playerEnergy, enemyEnergy = enemyEnergy,
        onPlayerEnergyChange = {
            newEnergy -> playerEnergy = newEnergy.toInt()
        }, onEnemyEnergyChange = {
            newEnergy -> enemyEnergy = newEnergy.toInt()
        }
    )
    if(showChooserDialog) {
        PlayerChooser(
            onDismiss = {
                isPaused = false
                showChooserDialog = false
                fmodViewModel.setGameState(GameStates.EARLY)
                fmodViewModel.playMusic()
            },
            goingFirst = { playerStart ->
                goingFirst = playerStart
                currentUser = goingFirst },
            chosenPlayer = listOf(PlayerType.PLAYER, PlayerType.ENEMY).random()
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameArea(
    onRedSideClick: () -> Unit, onBlueSideClick: () -> Unit, onWinClick: () -> Unit, onFinalPhaseClick: () -> Unit,
    currentPlayer: PlayerType, turnNumber: Int,
    currentPlayerTime: Int = 0, currentEnemyTime: Int = 0,
    playerEnergy: Int = 0, enemyEnergy: Int = 0,
    onPlayerEnergyChange: (Float) -> Unit, onEnemyEnergyChange: (Float) -> Unit){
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
            .padding(16.dp)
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
                    text = enemyEnergy.toString(),
                    fontSize = 120.sp
                )
                Slider(
                    value = enemyEnergy * 1.0f,
                    onValueChange = onEnemyEnergyChange,
                    valueRange = 0f..10f,
                    steps = 9,
                    thumb = {
                        Box(
                            Modifier
                                .size(40.dp)
                                .background(Color.White, CircleShape)
                        )
                    }
                )
                //Spacer(modifier = Modifier.height(20.dp))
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
            )
            .padding(16.dp),
            contentAlignment = Alignment.Center
        ){
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$playerMinutes:$playerSeconds",
                    fontSize = 52.sp
                )
                Text(
                    text = playerEnergy.toString(),
                    fontSize = 120.sp
                )
                Slider(
                    value = playerEnergy * 1.0f,
                    onValueChange = onPlayerEnergyChange,
                    valueRange = 0f..10f,
                    steps = 9,
                    thumb = {
                        Box(
                            Modifier
                                .size(40.dp)
                                .background(Color.White, CircleShape)
                        )
                    }
                )
                //Spacer(modifier = Modifier.height(20.dp))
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
fun PrototypeGameAreaV14(
    playerObj: PlayerObject,
    fmodViewModel: FMODViewModel = viewModel(),
//    musicManager: MusicManager,
//    playerMusic: DynamicMusic,
    timeLimit: Int,
    turnLimit: Int,
    timeLimitEnabled: Boolean,
    turnLimitEnabled: Boolean,
    onGameEnd: (PlayerType, String) -> Unit){

    //Variables
    var currentUser by remember { mutableStateOf(PlayerType.NULL) }
    var turnNumber by remember { mutableStateOf(1) }
    var isFinalTurn by remember { mutableStateOf(false) }
    var goingFirst by remember { mutableStateOf(PlayerType.PLAYER) }
    var showChooserDialog by remember { mutableStateOf(true) }
    var canShowWarningDialog by remember { mutableStateOf(true) }
    val currentGameState by fmodViewModel.currentGameState.collectAsState()
    var currentMusic by remember {mutableStateOf(playerObj.currentMusic)}

    //Energy Counter
    var playerEnergy by remember { mutableStateOf(0) }
    var enemyEnergy by remember { mutableStateOf(0) }

    //Timers
    var playerElapsedTime by remember { mutableStateOf(0) }
    var enemyElapsedTime by remember { mutableStateOf(0) }
    var totalElapsedTime by remember { mutableStateOf(0) }
    val combinedTimeLimit: Int = timeLimit //In minutes. This is an integer

    //Other Variables
    var isPaused by remember { mutableStateOf(true) }

    LaunchedEffect(currentUser, isPaused) {
        while (!isPaused) {
            delay(1000)
            if (currentUser == PlayerType.PLAYER) {
                playerElapsedTime++
            } else {
                enemyElapsedTime++
            }
            totalElapsedTime++
        }
        if(playerObj.currentMusic != MusicLoop.NONE){
            val targetState = when{
                isFinalTurn -> GameStates.FINAL
                turnNumber >= 1 -> GameStates.LATE
                else -> GameStates.EARLY
            }
            if(currentGameState != targetState){
                fmodViewModel.setGameState(targetState)
                fmodViewModel.playMusic()
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            fmodViewModel.stopMusic()
            //playerObj.stopMusicManager()
        }
    }

    //For Loading Music In
//    if(!showChooserDialog && playerObj.currentMusic != MusicLoop.NONE) {
//        //For Loading Music In
//        if (turnNumber < 3) {
//            fmodViewModel.setGameState(GameStates.EARLY)
//            fmodViewModel.playMusic()
//        }
//        else if (!fmodViewModel.currentGameState.equals(GameStates.LATE) && !isFinalTurn) {
//            fmodViewModel.setGameState(GameStates.LATE)
//            fmodViewModel.playMusic()
//        } else if (isFinalTurn && !fmodViewModel.currentGameState.equals(GameStates.FINAL)) {
//            fmodViewModel.setGameState(GameStates.FINAL)
//            fmodViewModel.playMusic()
//        }
//    }
    val context = LocalContext.current

    //For Game Alerts
    if(timeLimitEnabled) {
        if (totalElapsedTime == (combinedTimeLimit * 60) - (5 * 60) && canShowWarningDialog) {
            isPaused = true
            AlertLimit(
                context,
                title = "Nearing Limit!!!",
                message = "You have ${totalElapsedTime / 60} minutes and ${totalElapsedTime % 60} left",
                {
                    isPaused = false
                    canShowWarningDialog = false
                })
        } else if (totalElapsedTime >= (combinedTimeLimit * 60)) {
            isPaused = true
            AlertLimit(
                context, title = "Time Limit Reached",
                message = "Game Over!", {
                    onGameEnd(currentUser, "LOSE")
                })
        }
    }
    if(turnLimitEnabled){
        if(turnNumber >= turnLimit - 2 && canShowWarningDialog){
            isPaused = true
            AlertLimit(
                context, title = "Nearing Limit!!!",
                message="2 more turns left!",
                onDismiss = {
                    isPaused = false
                    canShowWarningDialog = false
                }
            )
        }
        if(turnNumber >= turnLimit){
            isPaused = true
            AlertLimit(
                context, title = "Turn Limit Reached",
                message="Game Over",
                onDismiss = {
                    onGameEnd(currentUser, "LOSE")
                }
            )
        }
    }

    GameAreaV14(
        onRedSideClick = {
            if (currentUser == PlayerType.ENEMY){
                currentUser = PlayerType.PLAYER
            }
            if(goingFirst == PlayerType.PLAYER) turnNumber++
            if(turnNumber > 1 || goingFirst == PlayerType.ENEMY) playerEnergy += 3
        },
        onBlueSideClick = {
            if(currentUser == PlayerType.PLAYER) currentUser = PlayerType.ENEMY
            if(goingFirst == PlayerType.ENEMY) turnNumber++
            if(turnNumber > 1 || goingFirst == PlayerType.PLAYER) enemyEnergy += 3
                          },
        onWinClick = {
            onGameEnd(currentUser, "WIN")
        },
        onFinalPhaseClick = {
            if(!isFinalTurn){
                isFinalTurn = true
            }
        },
        currentUser, turnNumber, isFinalTurn, playerElapsedTime, enemyElapsedTime,
        onPlayerEnergyChange = {
            newEnergyNum -> playerEnergy = newEnergyNum.toInt()
        }, onEnemyEnergyChange = {
            newEnergyNum -> enemyEnergy = newEnergyNum.toInt()
        }
    )
    if(showChooserDialog) {
        PlayerChooser(
            onDismiss = {
                isPaused = false
                showChooserDialog = false
            },
            goingFirst = { playerStart ->
                goingFirst = playerStart
                currentUser = goingFirst },
            chosenPlayer = listOf(PlayerType.PLAYER, PlayerType.ENEMY).random()
        )
    }
}

@Composable
fun GameAreaV14(
    onRedSideClick: () -> Unit, onBlueSideClick: () -> Unit, onWinClick: () -> Unit, onFinalPhaseClick: () -> Unit,
    currentPlayer: PlayerType, turnNumber: Int, isFinalTurn: Boolean,
    currentPlayerTime: Int = 0, currentEnemyTime: Int = 0,
    playerEnergy: Int = 0, enemyEnergy: Int = 0,
    onPlayerEnergyChange: (Float) -> Unit, onEnemyEnergyChange: (Float) -> Unit){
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
                .padding(16.dp)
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
                        text = enemyEnergy.toString(),
                        fontSize = 120.sp
                    )
                    Slider(
                        value = enemyEnergy * 1.0f,
                        onValueChange = onEnemyEnergyChange,
                        valueRange = 0f..10f,
                        steps = 9,
                        thumb = {
                            Box(
                                Modifier
                                    .size(40.dp)
                                    .background(Color.Blue, CircleShape)
                            )
                        }
                    )
                    //Spacer(modifier = Modifier.height(20.dp))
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
                )
                .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$playerMinutes:$playerSeconds",
                        fontSize = 52.sp
                    )
                    Text(
                        text = playerEnergy.toString(),
                        fontSize = 120.sp
                    )
                    Slider(
                        value = playerEnergy * 1.0f,
                        onValueChange = onPlayerEnergyChange,
                        valueRange = 0f..10f,
                        steps = 9,
                        thumb = {
                            Box(
                                Modifier
                                    .size(40.dp)
                                    .background(Color.Blue, CircleShape)
                            )
                        }
                    )
                    //Spacer(modifier = Modifier.height(20.dp))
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

@Composable
fun PlayerChooser(onDismiss: () -> Unit, goingFirst: (PlayerType) -> Unit, chosenPlayer: PlayerType){
    Dialog(onDismissRequest = {}) {
        Surface(){
            Column(modifier = Modifier
                .padding(16.dp)
                .rotate(degrees = if (chosenPlayer == PlayerType.PLAYER) 0f else 180f),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Button(modifier = Modifier.height(60.dp),
                    onClick= {
                    goingFirst(chosenPlayer)
                    onDismiss()
                } ) {
                    Text(text = "Go First")
                }
                Spacer(modifier = Modifier.height(16.dp))
                Button(modifier = Modifier.height(60.dp),
                    onClick= {
                        if(chosenPlayer == PlayerType.PLAYER){
                            goingFirst(PlayerType.ENEMY)
                        }
                        else {
                            goingFirst(PlayerType.PLAYER)
                        }
                        onDismiss()
                    }) {
                    Text(text = "Go Second")
                }
            }
        }
    }
}

//@Composable
//fun PreviewablePlayerChooser(onDismiss: () -> Unit, goingFirst: (PlayerType) -> Unit, chosenPlayer: PlayerType){
//    Surface(modifier = Modifier) {
//        Column(
//            modifier = Modifier
//                .padding(16.dp)
//                .rotate(degrees = if (chosenPlayer == PlayerType.PLAYER) 0f else 180f),
//            horizontalAlignment = Alignment.CenterHorizontally
//        ) {
//            Button(onClick = {
//                goingFirst(chosenPlayer)
//                onDismiss()
//            }) {
//                Text(text = "Go First")
//            }
//            Spacer(modifier = Modifier.height(16.dp))
//            Button(onClick = {
//                if (chosenPlayer == PlayerType.PLAYER) {
//                    goingFirst(PlayerType.ENEMY)
//                } else {
//                    goingFirst(PlayerType.PLAYER)
//                }
//                onDismiss()
//            }) {
//                Text(text = "Go Second")
//            }
//        }
//    }
//}
@Preview(showBackground = true)
@Composable
fun PrevGameAreaTest(){
    AndroidDashboardTestTheme() {
//        var showChooserDialog by remember{ mutableStateOf(true)}
        GameArea(
            onRedSideClick = {
            },
            onBlueSideClick = {
            },
            onWinClick = {
            },
            onFinalPhaseClick = {
            },
            PlayerType.PLAYER, 3, 0, 0,0, 0, {}, {}
        )
//        if(showChooserDialog) {
//            PlayerChooser(
//                onDismiss = {
//                    showChooserDialog = false
//                },
//                goingFirst = { },
//                chosenPlayer = PlayerType.PLAYER
//            )
//        }
    }
}