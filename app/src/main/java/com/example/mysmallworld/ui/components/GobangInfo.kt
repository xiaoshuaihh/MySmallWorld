package com.example.mysmallworld.ui.components


import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import com.example.mysmallworld.R
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mysmallworld.ui.theme.*
import kotlinx.coroutines.launch
import kotlin.reflect.KSuspendFunction0

@Composable
fun GobangWinStatus(
    winStatus: Int,
    replaying: Boolean,
    replay: () -> Unit,
    reset: () -> Unit,
    playerSide: String,
    userName: String,
    AIName: String,
    saved: Boolean,
    saving: Boolean,
    save: KSuspendFunction0<Unit>,
    logged: Boolean
) {

    val coroutineScope = rememberCoroutineScope()

    val screenWidth = LocalConfiguration.current.screenWidthDp
    val screenHeight = LocalConfiguration.current.screenHeightDp

    val winner = when (winStatus) {
        1 -> "黑色方"
        2 -> "白色方"
        else -> ""
    }

    val winnerImage = when (winStatus) {
        1 -> R.drawable.black_chess
        2 -> R.drawable.white_chess
        else -> 0
    }

    val playerSideInt = when (playerSide) {
        "black" -> 1
        "white" -> 2
        else -> 0
    }

    val playerWin = playerSideInt == winStatus

    val winnerName = if (playerWin) {
        userName
    } else {
        AIName
    }

    if (winStatus != 0 && !replaying) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(Wheat1)
                .width((screenWidth * 0.75).dp)
                .height(310.dp)
                .padding(horizontal = 8.dp, vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceAround,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "游戏结束",
                    color = Color.Red,
                    fontSize = 24.sp
                )

                Text(
                    text = if (playerWin) " 你赢了AI ！" else " 你败给了AI ！",
                    color = Color.Red,
                    fontSize = 20.sp
                )

                Image(
                    painter = painterResource(id = winnerImage),
                    contentDescription = null,
                    modifier = Modifier.size((screenHeight / 9).dp)
                )

                Text(
                    text = "由${winner}-${winnerName}获胜",
                    color = Color.Black,
                    fontSize = 18.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Button(
                        onClick = {
                            //复盘棋局
                            replay()
                        },
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp)),
                        colors = ButtonDefaults.buttonColors(
                            backgroundColor = Purple200
                        ),
                        elevation = null
                    ) {
                        Text(
                            text = "复盘棋局",
                            fontSize = 18.sp,
                            color = Color.White
                        )
                    }

                    Button(
                        onClick = {
                            //清空棋盘，重新开始游戏
                            reset()
                        },
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp)),
                        colors = ButtonDefaults.buttonColors(
                            backgroundColor = Purple500
                        ),
                        elevation = null
                    ) {
                        Text(
                            text = "再来一局",
                            fontSize = 18.sp,
                            color = Color.White
                        )
                    }

                }

                if (logged) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!saved) {
                            Button(
                                onClick = {
                                    //保存对局
                                    coroutineScope.launch {
                                        save()
                                    }
                                },
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp)),
                                colors = ButtonDefaults.buttonColors(
                                    backgroundColor = OrangeRed
                                ),
                                elevation = null,
                                enabled = !saving
                            ) {
                                Text(
                                    text = "保存到历史棋局",
                                    fontSize = 18.sp,
                                    color = Color.White
                                )
                            }
                        } else {
                            Text(
                                text = "对局已保存",
                                color = Color.Red,
                                fontSize = 16.sp
                            )
                        }
                    }
                }


                if (saving) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "保存中",
                            color = Color.Red,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        CircularProgressIndicator(
                            modifier = Modifier.size((screenHeight / 27).dp)
                        )
                    }
                }


            }
        }
    }

}

@Composable
fun GobangTopStatus(
    playerSide: String,
    gameStart: Boolean = true,
    winStatus: Int,
    replaying: Boolean = false,
    whoseTurn: String,
    userName: String,
    AIName: String,

    mode: String,
    isReplaying: Boolean = false
) {

    val screenWidth = LocalConfiguration.current.screenWidthDp
    val screenHeight = LocalConfiguration.current.screenHeightDp

    val centerText: String = when {
        mode == "Replay" && isReplaying -> "自动播放中"
        mode == "Replay" && !isReplaying -> "自动播放暂停"
        replaying -> "对局复盘中"
        winStatus != 0 -> "对局已结束"
        else -> "对局进行中"
    }

    val blackPlayer = if (playerSide == "black") {
        "您"
    } else {
        "AI"
    }

    val blackPlayerName = if (playerSide == "black") {
        userName
    } else {
        AIName
    }

    val whitePlayer = if (playerSide == "white") {
        "您"
    } else {
        "AI"
    }

    val whitePlayerName = if (playerSide == "white") {
        userName
    } else {
        AIName
    }

    if (gameStart) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                
                //黑色方
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Wheat1)
                        .width(92.dp)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.black_chess),
                            contentDescription = null,
                            modifier = Modifier.size((screenHeight / 20).dp)
                        )
                        if (whoseTurn == "black") {
                            Spacer(modifier = Modifier.width(4.dp))

                            Icon(
                                imageVector = Icons.Default.ArrowBackIosNew,
                                contentDescription = null,
                                tint = Color.Red,
                                modifier = Modifier.height((screenHeight / 20).dp)
                            )
                        }
                    }
                    

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement =
                            if (whoseTurn == "black") {
                                Arrangement.SpaceBetween
                            } else {
                                Arrangement.Start
                            }
                    ) {
                        Text(
                            text = blackPlayer,
                            fontSize = 18.sp,
                            color = Color.Black
                        )
                        if (whoseTurn == "black") {
                            Text(
                                text = "轮到",
                                fontSize = 18.sp,
                                color = Color.Red
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Text(
                            text = blackPlayerName,
                            fontSize = 16.sp,
                            color = Color.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = centerText,
                        fontSize = 24.sp,
                        color = Color.Red
                    )
                }


                //白色方
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Wheat3)
                        .width(92.dp)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.End
                ) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        if (whoseTurn == "white") {
                            Icon(
                                imageVector = Icons.Default.ArrowForwardIos,
                                contentDescription = null,
                                tint = Color.Red,
                                modifier = Modifier.height((screenHeight / 20).dp)
                            )

                            Spacer(modifier = Modifier.width(4.dp))
                        }

                        Image(
                            painter = painterResource(id = R.drawable.white_chess),
                            contentDescription = null,
                            modifier = Modifier.size((screenHeight / 20).dp)
                        )
                    }


                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement =
                            if (whoseTurn == "white") {
                                Arrangement.SpaceBetween
                            } else {
                                Arrangement.End
                            }
                    ) {
                        if (whoseTurn == "white") {
                            Text(
                                text = "轮到",
                                fontSize = 18.sp,
                                color = Color.Red
                            )
                        }
                        Text(
                            text = whitePlayer,
                            fontSize = 18.sp,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = whitePlayerName,
                            fontSize = 16.sp,
                            color = Color.White
                        )
                    }

                }
                
            }
        }
    }
}

@Composable
fun GobangReplayBottomStatus(
    replaying: Boolean,
    reset: () -> Unit,
    saved: Boolean,
    saving: Boolean,
    save: KSuspendFunction0<Unit>,
    logged: Boolean
) {

    val coroutineScope = rememberCoroutineScope()

    val screenHeight = LocalConfiguration.current.screenHeightDp

    if (replaying) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            if (saving) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "保存中",
                        color = Color.Red,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    CircularProgressIndicator(
                        modifier = Modifier.size((screenHeight / 27).dp)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
            }

            if (logged) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!saved) {
                        Button(
                            onClick = {
                                //保存对局
                                coroutineScope.launch {
                                    save()
                                }
                            },
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp)),
                            colors = ButtonDefaults.buttonColors(
                                backgroundColor = OrangeRed
                            ),
                            elevation = null,
                            enabled = !saving
                        ) {
                            Text(
                                text = "保存到历史棋局",
                                fontSize = 18.sp,
                                color = Color.White
                            )
                        }
                    } else {
                        Text(
                            text = "对局已保存",
                            color = Color.Red,
                            fontSize = 16.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
            }

            Button(
                onClick = {
                    //清空棋盘，重新开始游戏
                    reset()
                },
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp)),
                colors = ButtonDefaults.buttonColors(
                    backgroundColor = Wheat1
                ),
                elevation = null
            ) {
                Text(
                    text = "完成复盘，再来一局",
                    fontSize = 18.sp,
                    color = Color.Black
                )
            }
        }

    }
}

@Preview
@Composable
fun Preview() {
    GobangTopStatus(
        "black",
        true,
        0,
        false,
        "black",
        "游客",
        "初级AI",
        "AI",
        false
    )
//    GobangWinStatus(1,false,{},{})
}




