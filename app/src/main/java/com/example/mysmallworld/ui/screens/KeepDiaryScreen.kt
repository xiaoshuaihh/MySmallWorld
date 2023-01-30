package com.example.mysmallworld.ui.screens


import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mysmallworld.ui.components.KeepDiaryMain
import com.example.mysmallworld.ui.theme.DodgerBlue
import com.example.mysmallworld.ui.theme.grey31
import com.example.mysmallworld.viewmodel.DiaryViewModel
import com.google.accompanist.systemuicontroller.rememberSystemUiController

@RequiresApi(Build.VERSION_CODES.P)
@Composable
fun KeepDiaryScreen(
    onClose: () -> Unit,
    date: String,
    userName: String
) {

    val diaryViewModel: DiaryViewModel = viewModel()

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            KeepDiaryTopAppBar(
                onClose = onClose
            )
            KeepDiaryMain(
                date = date,
                userName = userName,
                keepingDate = diaryViewModel.keepingDate,
                keepingMood = diaryViewModel.keepingMood,
                keepingWeather = diaryViewModel.keepingWeather,
                keepingDiary = diaryViewModel.keepingDiary,
                keepingDiaryImageUrl = diaryViewModel.keepingDiaryImageUrl,
                updateKeepingDate = diaryViewModel::updateKeepingDate,
                updateDiary = diaryViewModel::updateDiary,
                updateImage = diaryViewModel.updateImage,
                updateKeepingDiary = diaryViewModel::updateKeepingDiary,
                updatingDiary = diaryViewModel.updatingDiary,
                updateUserName = diaryViewModel::updateUserName,
                changeUpdateImage = diaryViewModel::changeUpdateImage,
                getDiary = diaryViewModel::getDiary,
                updateChangingMood = diaryViewModel::updateChangingMood,
                updateChangingWeather = diaryViewModel::updateChangingWeather,
                keepingDayOfWeek = diaryViewModel.keepingDayOfWeek,
                updateKeepingDayOfWeek = diaryViewModel::updateKeepingDayOfWeek
            )
        }
        KeepingDiaryChangeWeatherAndMood(
            changingWeather = diaryViewModel.changingWeather,
            changingMood = diaryViewModel.changingMood,
            updateChangingWeather = diaryViewModel::updateChangingWeather,
            updateChangingMood = diaryViewModel::updateChangingMood,
            keepingWeather = diaryViewModel.keepingWeather,
            updateKeepingWeather = diaryViewModel::updateKeepingWeather,
            keepingMood = diaryViewModel.keepingMood,
            updateKeepingMood = diaryViewModel::updateKeepingMood,
            weatherList = diaryViewModel.weatherList,
            moodList = diaryViewModel.moodList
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

@Composable
fun KeepingDiaryChangeWeatherAndMood(
    changingWeather: Boolean,
    changingMood: Boolean,
    updateChangingWeather: (Boolean) -> Unit,
    updateChangingMood: (Boolean) -> Unit,
    keepingWeather: String,
    updateKeepingWeather: (String) -> Unit,
    keepingMood: String,
    updateKeepingMood: (String) -> Unit,
    weatherList: List<String>,
    moodList: List<String>
) {

    var weatherNow by remember {
        mutableStateOf("晴☀")
    }

    var moodNow by remember {
        mutableStateOf("开心\uD83D\uDE03")
    }

    var selectWeatherOpen by remember {
        mutableStateOf(false)
    }

    var selectMoodOpen by remember {
        mutableStateOf(false)
    }

    fun close() {
        updateChangingMood(false)
        updateChangingWeather(false)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .statusBarsPadding(),
        contentAlignment = Alignment.Center
    ) {

        val maxHeight = this.maxHeight.value
        val maxWidth = this.maxWidth.value

        if (changingWeather || changingMood) {
            Dialog(onDismissRequest = { close() }) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .height((maxHeight / 3).dp)
                        .width((maxWidth * 0.75).dp)
                        .background(Color(0xFFF5F5F5))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp)
                    ) {
                        IconButton(onClick = { close() }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(24.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = if (changingWeather) "选择天气" else "选择心情",
                                color = Color.Black,
                                fontSize = 22.sp
                            )
                        }

                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                if (changingWeather) {
                                    //选择天气
                                    Row(
                                        modifier = Modifier
                                            .border(1.dp, grey31)
                                            .padding(start = 16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "选择天气: $weatherNow",
                                            color = Color.Black,
                                            fontSize = 18.sp
                                        )
                                        IconButton(onClick = {
                                            selectWeatherOpen = !selectWeatherOpen
                                        }, modifier = Modifier.padding(2.dp)) {
                                            Icon(
                                                imageVector = Icons.Default.ExpandMore,
                                                contentDescription = null,
                                                modifier = Modifier.size(28.dp)
                                            )
                                        }
                                    }
                                } else {
                                    //选择心情
                                    Row(
                                        modifier = Modifier
                                            .border(1.dp, grey31)
                                            .padding(start = 16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "选择心情: $moodNow",
                                            color = Color.Black,
                                            fontSize = 18.sp
                                        )
                                        IconButton(onClick = {
                                            selectMoodOpen = !selectMoodOpen
                                        }, modifier = Modifier.padding(2.dp)) {
                                            Icon(
                                                imageVector = Icons.Default.ExpandMore,
                                                contentDescription = null,
                                                modifier = Modifier.size(28.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            
                            DropdownMenu(
                                expanded = selectWeatherOpen,
                                onDismissRequest = { selectWeatherOpen = false },
                                modifier = Modifier.width(120.dp),
                                offset = DpOffset(x = (maxWidth * 0.75 - 150).dp, y = 4.dp)
                            ) {
                                weatherList.forEachIndexed { index, item ->
                                    DropdownMenuItem(onClick = {
                                        weatherNow = weatherList[index]
                                        selectWeatherOpen = false
                                    }) {
                                        Text(
                                            text = item,
                                            color = Color.Black,
                                            fontSize = 18.sp
                                        )
                                    }
                                }
                            }

                            DropdownMenu(
                                expanded = selectMoodOpen,
                                onDismissRequest = { selectMoodOpen = false },
                                modifier = Modifier.width(100.dp),
                                offset = DpOffset(x = (maxWidth * 0.75 - 150).dp, y = 4.dp)
                            ) {
                                moodList.forEachIndexed { index, item ->
                                    DropdownMenuItem(onClick = {
                                        moodNow = moodList[index]
                                        selectMoodOpen = false
                                    }) {
                                        Text(
                                            text = item,
                                            color = Color.Black,
                                            fontSize = 18.sp
                                        )
                                    }
                                }
                            }
                            
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            TextButton(onClick = {
                                if (changingWeather) {
                                    updateKeepingWeather(weatherNow)
                                } else {
                                    updateKeepingMood(moodNow)
                                }
                                close()
                            }) {
                                Text(text = "确定")
                            }
                        }

                    }

                }
            }
        }
    }

}












