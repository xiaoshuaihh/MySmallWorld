package com.example.mysmallworld.ui.screens


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mysmallworld.ui.components.MineSettingMain
import com.example.mysmallworld.ui.theme.PaleVioletRed
import com.example.mysmallworld.ui.theme.grey51
import com.example.mysmallworld.ui.theme.grey61
import com.google.accompanist.systemuicontroller.rememberSystemUiController

@Composable
fun MineSettingScreen(
    onClose: () -> Unit,
    logOut: () -> Unit,
    onNavigateToIndividuation: () -> Unit
) {

    Column {
        MineSettingTopAppBar(onClose)
        MineSettingMain(
            logOut = logOut,
            onClose = onClose,
            onNavigateToIndividuation = onNavigateToIndividuation
        )
    }

}

@Composable
fun MineSettingTopAppBar(
    onClose: () -> Unit
) {

    val systemUiController = rememberSystemUiController()

    LaunchedEffect(key1 = Unit) {
        systemUiController.setStatusBarColor(Color.Transparent)
    }

    Column(
        modifier = Modifier
            .background(grey61)
            .fillMaxWidth()
            .statusBarsPadding()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    onClose()
                }) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "个人设置",
                    color = Color.White,
                    fontSize = 18.sp
                )
            }
        }

    }

}
