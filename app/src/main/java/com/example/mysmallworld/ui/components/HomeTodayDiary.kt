package com.example.mysmallworld.ui.components


import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mysmallworld.ui.theme.Wheat1
import com.example.mysmallworld.viewmodel.DiaryViewModel
import com.example.mysmallworld.R
import com.example.mysmallworld.model.getNowTime
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HomeTodayDiary(
    userName: String,
    onNavigateToKeepDiary: (String) -> Unit
) {

    val screenHeight = LocalConfiguration.current.screenHeightDp

    val diaryViewModel: DiaryViewModel = viewModel()

    LaunchedEffect(userName) {
        diaryViewModel.updateUserName(userName)

        val date = getNowTime().substring(0, 10)
        diaryViewModel.updateTodayDateFormatted(date)
        diaryViewModel.getTodayDiary()
    }

    DisposableEffect(userName) {

        val timer = Timer()

        timer.schedule(object : TimerTask() {
            override fun run() {
                val formatted = getNowTime()
                val formattedDate = "${formatted.substring(0,4)}年${formatted.substring(5,7)}月${formatted.substring(8,10)}日"
                diaryViewModel.updateTodayDate(formattedDate)
            }
        }, 0 ,3000)

        onDispose {
            timer.cancel()
        }
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable {
                if (userName != "") {
                    val date = getNowTime().substring(0, 10)
                    onNavigateToKeepDiary(date)
                }
            }
            .background(Wheat1)
            .fillMaxWidth()
            .height((screenHeight * 0.2).dp)
            .padding(horizontal = 8.dp, vertical = 16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    painter = painterResource(id = R.drawable.book_diary_icon),
                    contentDescription = null,
                    modifier = Modifier.width(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "日记", color = Color.Black, fontSize = 20.sp)
                Spacer(modifier = Modifier.width(16.dp))
                Text(text = diaryViewModel.todayDate, color = Color.Black, fontSize = 20.sp)
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (diaryViewModel.todayDiary == "") "今天还没有写日记..." else diaryViewModel.todayDiary,
                    color = Color.Black,
                    fontSize = 18.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }

}

