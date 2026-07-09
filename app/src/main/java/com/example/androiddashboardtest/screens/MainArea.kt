package com.example.androiddashboardtest.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.focus.focusModifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.androiddashboardtest.R
import com.example.androiddashboardtest.ui.theme.AndroidDashboardTestTheme

enum class SidebarContent(title: String){
    Settings(title = "Settings"),
    MusicArea(title = "Music"),
    About(title = "About")
}
@Composable
fun MainArea(
    modifier: Modifier = Modifier.fillMaxSize(),
    onStartTap: () -> Unit){
    var sidebarVisible by remember { mutableStateOf(false) }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier
            .clickable(onClick = onStartTap)
            .fillMaxHeight(0.5f)
            .fillMaxWidth()
            .background(colorResource(R.color.enemySide1))
            .testTag("Red_Side"),
            contentAlignment = Alignment.Center
        ){
            Text(
                text = "START!",
                modifier = Modifier.rotate(180f),
                fontSize = 50.sp
            )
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
    Button(
        onClick = {sidebarVisible = true},
        modifier = Modifier.offset(x = 30.dp, y = 30.dp)
                            .size(60.dp),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White,
            contentColor = Color.Gray,
            disabledContainerColor = Color.Gray,
            disabledContentColor = Color.LightGray
        )){}
    Sidebar(isVisible = sidebarVisible, onBoxClick = {sidebarVisible = false})
}

@Composable
fun Sidebar(modifier: Modifier = Modifier, isVisible: Boolean, onBoxClick: () -> Unit){
    var visible = isVisible
    AnimatedVisibility(
        visible = visible,
        enter = slideInHorizontally(initialOffsetX = {it}),
        exit = slideOutHorizontally(targetOffsetX = {it})
    ) {
        Box(modifier = Modifier.fillMaxSize()){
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
                                .width(300.dp)
                                .align(Alignment.CenterEnd),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 16.dp
                ){
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement =  Arrangement.spacedBy(16.dp)
                    ){
                        Text("CFCounter", style= MaterialTheme.typography.titleLarge)
                        HorizontalDivider(thickness = 2.dp)
                        for (el in SidebarContent.entries){
                            Text(text = el.name, style = MaterialTheme.typography.bodyMedium)
                            HorizontalDivider(thickness = 2.dp)
                        }
                    }
                }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PrevMainArea(){
    AndroidDashboardTestTheme() {
        MainArea(onStartTap = {})
    }
}