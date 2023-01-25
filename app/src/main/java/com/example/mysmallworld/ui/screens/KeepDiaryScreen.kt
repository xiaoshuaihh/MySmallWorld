package com.example.mysmallworld.ui.screens


import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Help
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mysmallworld.ui.components.KeepDiaryMain
import com.example.mysmallworld.ui.theme.DodgerBlue
import com.example.mysmallworld.ui.theme.Purple500
import com.google.accompanist.systemuicontroller.rememberSystemUiController

@RequiresApi(Build.VERSION_CODES.P)
@Composable
fun KeepDiaryScreen(
    onClose: () -> Unit,
    date: String,
    userName: String
) {

    Column(modifier = Modifier.fillMaxSize()) {
        KeepDiaryTopAppBar(
            onClose = onClose
        )
        KeepDiaryMain(
            date = date,
            userName = userName
        )
    }

}

@Composable
fun KeepDiaryTopAppBar(
    onClose: () -> Unit
) {
    val systemUiController = rememberSystemUiController()

    LaunchedEffect(key1 = Unit) {
        systemUiController.setStatusBarColor(Color.Transparent)
    }

    Column(
        modifier = Modifier
            .background(DodgerBlue)
            .fillMaxWidth()
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            fun backHandler() {
                onClose()
            }

            //返回键
            IconButton(onClick = {
                backHandler()
            }) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = null,
                    tint = Color.White
                )
            }

            //按下系统后退键的效果
            BackHandler() {
                backHandler()
            }

            Text(
                text = "写日记",
                color = Color.White,
                fontSize = 18.sp
            )

            //加号键
            IconButton(onClick = {

            }) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = Color.White
                )
            }

        }
    }
}