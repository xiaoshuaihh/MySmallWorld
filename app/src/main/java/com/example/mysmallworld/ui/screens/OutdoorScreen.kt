package com.example.mysmallworld.ui.screens


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mysmallworld.compositionLocal.LocalUserViewModel
import com.example.mysmallworld.ui.components.OutdoorItemGobang
import com.example.mysmallworld.ui.theme.Orange
import com.example.mysmallworld.viewmodel.UserViewModel
import com.google.accompanist.systemuicontroller.rememberSystemUiController

@Composable
fun OutdoorScreen(
    navigateToGobang: () -> Unit
) {

    val userViewModel = LocalUserViewModel.current

    Column {
        OutdoorTopAppBar()

        Column(
            modifier = Modifier
                .background(Orange)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            OutdoorItemGobang(navigateToGobang)
        }

    }

}

@Composable
fun OutdoorTopAppBar() {

    val systemUiController = rememberSystemUiController()

    LaunchedEffect(key1 = Unit) {
        systemUiController.setStatusBarColor(Color.Transparent)
    }

    Column(
        modifier = Modifier
            .background(Orange)
            .fillMaxWidth()
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "外出活动",
                color = Color.White,
                fontSize = 18.sp
            )
        }
    }

}
