package com.example.mysmallworld.ui.components


import androidx.compose.foundation.layout.*
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mysmallworld.ui.theme.grey21
import com.example.mysmallworld.ui.theme.grey31
import com.google.android.exoplayer2.util.Log
import kotlinx.coroutines.delay


@Composable
fun GobangReplayController(
    replayStep: Int,
    isReplaying: Boolean,
    upReplayStep: () -> Unit,
    downReplayStep: () -> Unit,
    notIsReplaying: () -> Unit,
    maxStep: Int
) {

    val screenWidth = LocalConfiguration.current.screenWidthDp

    LaunchedEffect(isReplaying, replayStep) {
        if (isReplaying) {
            delay(1000L)
            Log.i("====","replay step: $replayStep max: $maxStep")
            if (replayStep < maxStep) {
                upReplayStep()
            } else {
                notIsReplaying()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 36.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "当前最后一子是第${replayStep + 1}步",
                    fontSize = 14.sp,
                    color = grey31
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Column(
                    modifier = Modifier.width((screenWidth / 5).dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    IconButton(onClick = {
                        if (replayStep >= 0) {
                            downReplayStep()
                        }
                    }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBackIosNew,
                            contentDescription = null,
                            modifier = Modifier.width((screenWidth / 8).dp),
                            tint = grey21
                        )
                    }
                    Text(
                        text = "上一步",
                        color = Color.Black,
                        fontSize = 16.sp
                    )
                }

                Column(
                    modifier = Modifier.width((screenWidth / 5).dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    IconButton(onClick = notIsReplaying) {
                        if (isReplaying) {
                            Icon(
                                imageVector = Icons.Default.Pause,
                                contentDescription = null,
                                modifier = Modifier.size((screenWidth / 12).dp),
                                tint = grey21
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size((screenWidth / 12).dp),
                                tint = grey21
                            )
                        }
                    }
                    Text(
                        text = if (isReplaying) "暂停播放" else "自动播放",
                        color = Color.Black,
                        fontSize = 16.sp
                    )
                }

                Column(
                    modifier = Modifier.width((screenWidth / 5).dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    IconButton(onClick = {
                        if (replayStep < maxStep) {
                            upReplayStep()
                        }
                    }) {
                        Icon(
                            imageVector = Icons.Default.ArrowForwardIos,
                            contentDescription = null,
                            modifier = Modifier.width((screenWidth / 8).dp),
                            tint = grey21
                        )
                    }
                    Text(
                        text = "下一步",
                        color = Color.Black,
                        fontSize = 16.sp
                    )
                }

            }
        }

    }
}