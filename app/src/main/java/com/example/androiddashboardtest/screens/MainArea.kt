package com.example.androiddashboardtest.screens

import android.content.Context
import android.os.BatteryManager
import android.util.Log
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.androiddashboardtest.MainActivity
import com.example.androiddashboardtest.MainScreenRoutes
import com.example.androiddashboardtest.R
import com.example.androiddashboardtest.ui.theme.AndroidDashboardTestTheme
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

enum class SidebarContent(@StringRes val title: Int, val route: MainScreenRoutes){
    Settings(title = R.string.settings, route = MainScreenRoutes.Settings),
    MusicArea(title = R.string.musicArea, route = MainScreenRoutes.MusicArea),
    About(title = R.string.about, route = MainScreenRoutes.About)
}
@ExperimentalMaterial3Api
@Composable
fun MainArea(
    modifier: Modifier = Modifier.fillMaxSize(),
    context: Context,
    onStartTap: () -> Unit,
    onOptionChoice: (SidebarContent) -> Unit){

    val currentTime = LocalDateTime.now()

    val timeFormatter = DateTimeFormatter.ofPattern("hh:mm a")

    var sidebarVisible by remember { mutableStateOf(false) }
    //var choice by remember {mutableStateOf<MainScreenRoutes?>(null)}
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier
            .fillMaxHeight(0.5f)
            .fillMaxWidth()
            .background(colorResource(R.color.disabledSide))
            .testTag("Red_Side"),
            contentAlignment = Alignment.Center
        ) {
            Column() {
                Row {
                    Image(
                        painter = painterResource(id = R.drawable.battery),
                        contentDescription = "batteryLevel",
                        modifier = Modifier.size(30.dp)
                    )
                    Text(
                        text = "${getBatterPercent(context)}%",
                        fontSize = 30.sp
                    )
                }
                Text(
                    text = "${currentTime.format(timeFormatter)}",
                    fontSize = 50.sp
                )
//            Text(
//                text = "START!",
//                modifier = Modifier.rotate(180f),
//                fontSize = 50.sp
//            )
            }
        }
        HorizontalDivider(
            thickness = 2.dp,
            color = Color.Gray
        )
        Box(modifier = Modifier
            .fillMaxHeight()
            .fillMaxWidth()
            .clickable(onClick = onStartTap)
            .background(colorResource(R.color.playerSide1)),
            contentAlignment = Alignment.Center
        ){
            Text(
                text = "START!",
                fontSize = 50.sp
            )
        }
    }
//    Button(
//        onClick = {sidebarVisible = true},
//        modifier = Modifier.offset(x = 30.dp, y = 30.dp)
//                            .size(60.dp),
//        shape = CircleShape,
//        colors = ButtonDefaults.buttonColors(
//            containerColor = Color.White,
//            contentColor = Color.Gray,
//            disabledContainerColor = Color.Gray,
//            disabledContentColor = Color.LightGray
//        )){}
    Column(
        modifier = Modifier.fillMaxHeight(),
        verticalArrangement = Arrangement.Center
    ) {
        MainAreaCircleUI(
            onSettingsButtonClick = {sidebarVisible = true},
            onExitButtonClick = { (context as? MainActivity)?.finish() }
        )
    }
    Sidebar(
        isVisible = sidebarVisible,
        onBoxClick = {sidebarVisible = false},
        onOptionTap = {el -> onOptionChoice(el); Log.d("Sidebar", "Selected Content: ${el.route.name}")})
}

@Composable
fun MainAreaCircleUI(onSettingsButtonClick: () -> Unit, onExitButtonClick: () -> Unit){
    val iconSize: Dp = 65.dp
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
                ).clickable(onClick = onSettingsButtonClick),
            contentAlignment = Alignment.Center
        ){
            //Settings
            Image(
                painter = painterResource(R.drawable.settingsicon),
                contentDescription = null,
                modifier = Modifier.size(iconSize)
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
                ).clickable(onClick = onExitButtonClick),
            contentAlignment = Alignment.Center
        ){
            //Exit
            Image(
                painter = painterResource(R.drawable.exitapp),
                contentDescription = null,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

@Composable
fun Sidebar(modifier: Modifier = Modifier, isVisible: Boolean, onBoxClick: () -> Unit, onOptionTap: (SidebarContent) -> Unit) {
    val visible = isVisible
    //var selectedOption by remember { mutableStateOf<MainScreenRoutes?>(null) }
    AnimatedVisibility(
        visible = visible,
        enter = slideInHorizontally(),
        exit = slideOutHorizontally(targetOffsetX = { fullWidth -> -fullWidth })
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            //Dim Background
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(0.4f))
                    .clickable(onClick = onBoxClick)
            )
            Surface(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(200.dp)
                    .align(Alignment.CenterStart),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 16.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    //verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "CFCounter",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(top = 25.dp, bottom = 16.dp)
                    )
                    for (el in SidebarContent.entries) {
                        HorizontalDivider(thickness = 2.dp)
                        Box(
                            modifier = Modifier.height(64.dp)
                                .fillMaxWidth()
                                .clickable(onClick = {val choice = el; onOptionTap(choice)}),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = stringResource(el.title),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

fun getBatterPercent(context: Context): Int{
    val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
    return batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
}

@Preview(showBackground = true)
@Composable
fun PrevMainArea(){
    AndroidDashboardTestTheme {
        //Sidebar(isVisible = true, onBoxClick = {})
        //MainArea(onStartTap = {}, context = LocalContext.current)
    }
}