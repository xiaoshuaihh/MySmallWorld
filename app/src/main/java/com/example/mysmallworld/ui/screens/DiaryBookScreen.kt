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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mysmallworld.model.getNowTime
import com.example.mysmallworld.ui.components.DiaryBookMain
import com.example.mysmallworld.ui.theme.YellowGreen
import com.example.mysmallworld.viewmodel.DiaryViewModel
import com.google.accompanist.systemuicontroller.rememberSystemUiController

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun DiaryBookScreen(
    onClose: () -> Unit,
    userName: String,
    onNavigateToKeepDiary: (String) -> Unit
) {

    val diaryViewModel: DiaryViewModel = viewModel()

    LaunchedEffect(userName) {
        diaryViewModel.updateUserName(userName)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        DiaryBookScreenTopAppBar(
            onClose = onClose
        )
        DiaryBookMain(
            updateKeepingDate = diaryViewModel::updateKeepingDate,
            keepingDate = diaryViewModel.keepingDate,
            keepingWeather = diaryViewModel.keepingWeather,
            keepingMood = diaryViewModel.keepingMood,
            keepingDiary = diaryViewModel.keepingDiary,
            keepingDiaryImageUrl = diaryViewModel.keepingDiaryImageUrl,
            onNavigateToKeepDiary = onNavigateToKeepDiary,
            getDiary = diaryViewModel::getDiary,
            keepingDayOfWeek = diaryViewModel.keepingDayOfWeek,
            updateKeepingDayOfWeek = diaryViewModel::updateKeepingDayOfWeek
        )
    }

}

@Composable
fun DiaryBookScreenTopAppBar(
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
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                horizontalArrangement = Arrangement.Start,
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

            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "日记本",
                    color = Color.White,
                    fontSize = 18.sp
                )
            }
        }

    }
}
