package com.example.mysmallworld.ui.components


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mysmallworld.model.entity.GobangHistoryItem
import com.example.mysmallworld.ui.theme.Orange
import kotlin.reflect.KSuspendFunction0
import kotlin.reflect.KSuspendFunction1

@Composable
fun MineGobangHistoryMain(
    findHistoryAll: KSuspendFunction0<Unit>,
    findHistoryWinStatus: KSuspendFunction0<Unit>,
    findHistoryDate: KSuspendFunction0<Unit>,
    findHistoryOpponent: KSuspendFunction0<Unit>,
    foundHistory: Boolean,
    findingHistory: Boolean,
    historyGameList: List<GobangHistoryItem>,
    userName: String,
    goFind: Boolean,
    onNavigateToReplay: (Int) -> Unit,
    nowMode: String,
    findFactorWinStatusIndex: Int,
    findFactorDateList: List<Int>,
    opponent: String
) {

    val screenHeight = LocalConfiguration.current.screenHeightDp

    LaunchedEffect(userName) {
        when (nowMode) {
            "all" -> {
                findHistoryAll()
            }
            "date" -> {
                if (goFind) {
                    findHistoryDate()
                }
            }
            "winStatus" -> {
                if (goFind) {
                    findHistoryWinStatus()
                }
            }
            "opponent" -> {
                if (goFind) {
                    findHistoryOpponent()
                }
            }
            else -> Unit
        }
    }

    val middleText = when (nowMode) {
        "all" -> "可查询"
        else -> "符合条件"
    }

    val findModeText = when (nowMode) {
        "date" -> "于${findFactorDateList[0]}年${findFactorDateList[1]}月${findFactorDateList[2]}日保存的对局"
        "winStatus" -> when (findFactorWinStatusIndex) {
            0 -> "胜局"
            1 -> "败局"
            2 -> "平局"
            3 -> "其它局面"
            else -> ""
        }
        "opponent" -> "对手是${opponent}的对局"
        else -> ""
    }

    Column(modifier = Modifier.fillMaxSize()) {

        if (nowMode != "all") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .background(Orange),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "条件：$findModeText",
                    color = Color.White,
                    fontSize = 14.sp
                )
            }
        }

        LazyColumn() {
            //信息
            item {
                Box(modifier = Modifier.padding(top = 16.dp)) {
                    if (findingHistory) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "正在查询历史棋局",
                                color = Color.Red,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            CircularProgressIndicator(
                                modifier = Modifier.size((screenHeight / 27).dp)
                            )
                        }
                    }

                    if (!findingHistory && !foundHistory) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "您没有" + middleText + "的历史棋局",
                                color = Color.Red,
                                fontSize = 16.sp
                            )
                            if (nowMode == "all") {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = " 赶快去下一局吧！",
                                    color = Color.Red,
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }
                }
            }

            //历史棋局内容
            itemsIndexed(historyGameList) { index, item ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    GobangHistoryListItem(
                        index_ = index + 1,
                        item = item,
                        userName = userName,
                        onNavigateToReplay = onNavigateToReplay
                    )
                }
            }

        }
    }

}

