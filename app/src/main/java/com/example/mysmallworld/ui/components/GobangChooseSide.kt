package com.example.mysmallworld.ui.components


import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import com.example.mysmallworld.R
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mysmallworld.ui.theme.Purple200
import com.example.mysmallworld.ui.theme.Purple500
import com.example.mysmallworld.ui.theme.Wheat1

@Composable
fun GobangChooseSide(
    gameStart: Boolean,
    start: (String) -> Unit
) {

    val screenWidth = LocalConfiguration.current.screenWidthDp
    val screenHeight = LocalConfiguration.current.screenHeightDp

    if (!gameStart) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(Wheat1)
                .width((screenWidth * 0.75).dp)
                .height((screenHeight / 3).dp)
                .padding(horizontal = 8.dp, vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceAround,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "请选择你的持方",
                    color = Color.Red,
                    fontSize = 24.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.black_chess),
                            contentDescription = null,
                            modifier = Modifier.size((screenHeight / 9).dp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = {
                                //选择黑色方
                                start("black")
                            },
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp)),
                            colors = ButtonDefaults.buttonColors(
                                backgroundColor = Purple200
                            ),
                            elevation = null
                        ) {
                            Text(
                                text = "黑色方",
                                fontSize = 18.sp,
                                color = Color.Black
                            )
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.white_chess),
                            contentDescription = null,
                            modifier = Modifier.size((screenHeight / 9).dp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = {
                                //选择白色方
                                start("white")
                            },
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp)),
                            colors = ButtonDefaults.buttonColors(
                                backgroundColor = Purple500
                            ),
                            elevation = null
                        ) {
                            Text(
                                text = "白色方",
                                fontSize = 18.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }

}

@Preview
@Composable
fun GobangChooseSidePreview() {
    GobangChooseSide(false) {}
}

