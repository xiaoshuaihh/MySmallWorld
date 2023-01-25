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
import androidx.compose.runtime.internal.updateLiveLiteralValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mysmallworld.compositionLocal.LocalUserViewModel
import com.example.mysmallworld.ui.components.IndividuationMain
import com.example.mysmallworld.ui.theme.YellowGreen
import com.example.mysmallworld.ui.theme.grey61
import com.example.mysmallworld.viewmodel.IndividuationViewModel
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import kotlin.reflect.KSuspendFunction0

@Composable
fun IndividuationScreen(
    onClose: () -> Unit,
    userName: String
) {

    val individuationViewModel: IndividuationViewModel = viewModel()

    LaunchedEffect(userName) {
        individuationViewModel.updateUserName(userName)
        individuationViewModel.getHeadImage()
        individuationViewModel.getHeadImageMarginColor()
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        IndividuationTopAppBar(
            onClose = onClose
        )
        IndividuationMain(
            headImageUrl = individuationViewModel.headImageUrl,
            updatingHeadImageColor = individuationViewModel.updatingHeadImageColor,
            colors = individuationViewModel.colors,
            updateColorChosen = individuationViewModel::updateColorChosen,
            headImageMarginColor = individuationViewModel.headImageMarginColor,
            updateHeadImageMarginColor = individuationViewModel::updateHeadImageMarginColor
        )
    }

}

@Composable
fun IndividuationTopAppBar(
    onClose: () -> Unit
) {
    val systemUiController = rememberSystemUiController()

    LaunchedEffect(key1 = Unit) {
        systemUiController.setStatusBarColor(Color.Transparent)
    }

    Column(
        modifier = Modifier
            .background(YellowGreen)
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
                    text = "个性化",
                    color = Color.White,
                    fontSize = 18.sp
                )
            }
        }

    }
}