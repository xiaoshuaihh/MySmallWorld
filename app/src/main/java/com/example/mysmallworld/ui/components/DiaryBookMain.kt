package com.example.mysmallworld.ui.components


import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.mysmallworld.model.getNowTime
import com.example.mysmallworld.ui.theme.*
import com.himanshoe.kalendar.Kalendar
import com.himanshoe.kalendar.component.header.config.KalendarHeaderConfig
import com.himanshoe.kalendar.component.text.config.KalendarTextColor
import com.himanshoe.kalendar.component.text.config.KalendarTextConfig
import com.himanshoe.kalendar.component.text.config.KalendarTextSize
import com.himanshoe.kalendar.model.KalendarType
import kotlin.reflect.KSuspendFunction1

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun DiaryBookMain(
    updateKeepingDate: (String) -> Unit,
    keepingDate: String,
    keepingWeather: String,
    keepingMood: String,
    keepingDiary: String,
    keepingDiaryImageUrl: String,
    onNavigateToKeepDiary: (String) -> Unit,
    getDiary: KSuspendFunction1<String, Unit>,
    keepingDayOfWeek: String,
    updateKeepingDayOfWeek: (String) -> Unit
) {

    LaunchedEffect(keepingDate) {
        if (keepingDate == "") {
            updateKeepingDate(getNowTime().substring(0,10))
        } else {
            updateKeepingDayOfWeek(keepingDate)
            getDiary(keepingDate)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        val maxHeight = this.maxHeight.value

        Column(modifier = Modifier.fillMaxSize()) {
            Kalendar(
                kalendarType = KalendarType.Oceanic(showWeekDays = false),
                modifier = Modifier.padding(8.dp),
                kalendarHeaderConfig = KalendarHeaderConfig(
                    KalendarTextConfig(
                        kalendarTextColor = KalendarTextColor(textColor = grey21),
                        kalendarTextSize = KalendarTextSize.SubTitle
                    )
                ),
                onCurrentDayClick = { kalendarDay, kalendarEvents ->
                    updateKeepingDate(kalendarDay.localDate.toString())
                }
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height((maxHeight * 0.7).dp)
                    .padding(16.dp)
            ) {
                item {
                    Column(modifier = Modifier
                        .fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "日期：$keepingDate $keepingDayOfWeek", fontSize = 16.sp)
                            Text(text = "天气：$keepingWeather", fontSize = 16.sp)
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text(text = "整体心情：$keepingMood", fontSize = 16.sp)
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Divider(color = DodgerBlue)
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }

                item {
                    OutlinedTextField(
                        value = keepingDiary,
                        onValueChange = {  },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height((maxHeight * 0.5).dp)
                            .padding(8.dp),
                        textStyle = TextStyle(
                            color = Color.Black,
                            fontSize = 16.sp,
                            lineHeight = 22.sp
                        ),
                        placeholder = {
                            Text(
                                text = "您在这一天没有写日记...",
                                color = grey31
                            )
                        },
                        colors = TextFieldDefaults.outlinedTextFieldColors(
                            backgroundColor = Color(0xFF98F5FF),
                            cursorColor = DodgerBlue,
                            focusedBorderColor = DodgerBlue,
                            unfocusedBorderColor = DodgerBlue
                        ),
                        enabled = false
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    if (keepingDiaryImageUrl != "") {
                        AsyncImage(
                            model = keepingDiaryImageUrl,
                            contentDescription = null,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Inside
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize(),
                verticalArrangement = Arrangement.Center
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Button(
                        onClick = {
                            onNavigateToKeepDiary(keepingDate)
                        },
                        elevation = null,
                        colors = ButtonDefaults.buttonColors(
                            backgroundColor = YellowGreen
                        )
                    ) {
                        Text(
                            text = "去编辑日记",
                            fontSize = 16.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }




}



