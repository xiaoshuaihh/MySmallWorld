package com.example.mysmallworld.ui.components


import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.ConstraintSet
import androidx.constraintlayout.compose.Dimension
import com.example.mysmallworld.R
import com.example.mysmallworld.model.entity.GobangHistoryItem
import com.example.mysmallworld.ui.theme.*

@Composable
fun GobangHistoryListItem(
    index_: Int,
    item: GobangHistoryItem,
    userName: String,
    onNavigateToReplay: (Int) -> Unit
) {

    val screenWidth = LocalConfiguration.current.screenWidthDp
    val screenHeight = LocalConfiguration.current.screenHeightDp

    val constraintSet = ConstraintSet {
        val index = createRefFor("index")
        val time = createRefFor("time")
        val vsImage = createRefFor("vsImage")
        val blackChess = createRefFor("blackChess")
        val blackSideText = createRefFor("blackSideText")
        val whiteChess = createRefFor("whiteChess")
        val whiteSideText = createRefFor("whiteSideText")
        val userPlayer = createRefFor("userPlayer")
        val secondPlayer = createRefFor("secondPlayer")
        val winStatus = createRefFor("winStatus")

        constrain(index) {
            start.linkTo(parent.start, margin = 6.dp)
            top.linkTo(parent.top)
        }

        constrain(time) {
            start.linkTo(parent.start, margin = 6.dp)
            top.linkTo(index.bottom, margin = 6.dp)
        }

        constrain(blackChess) {
            start.linkTo(parent.start, margin = (screenWidth / 10).dp)
            top.linkTo(time.bottom, margin = 8.dp)
        }

        constrain(whiteChess) {
            end.linkTo(parent.end, margin = (screenWidth / 10).dp)
            top.linkTo(blackChess.top)
        }

        constrain(userPlayer) {
            top.linkTo(blackChess.bottom, margin = 4.dp)
            if (item.userSide == "black") {
                //黑色方
                centerHorizontallyTo(blackChess)
            } else {
                //白色方
                centerHorizontallyTo(whiteChess)
            }
        }

        constrain(secondPlayer) {
            top.linkTo(userPlayer.top)
            if (item.userSide == "black") {
                //白色方
                centerHorizontallyTo(whiteChess)
            } else {
                //黑色方
                centerHorizontallyTo(blackChess)
            }
        }

        constrain(blackSideText) {
            centerHorizontallyTo(blackChess)
            top.linkTo(userPlayer.bottom, margin = 4.dp)
        }

        constrain(whiteSideText) {
            centerHorizontallyTo(whiteChess)
            top.linkTo(blackSideText.top)
        }

        constrain(vsImage) {
            centerHorizontallyTo(parent)
            top.linkTo(blackChess.top)
            bottom.linkTo(blackSideText.bottom)
        }

        constrain(winStatus) {
            top.linkTo(blackSideText.bottom, margin = 6.dp)
            centerHorizontallyTo(parent)
        }

    }

    ConstraintLayout(
        constraintSet = constraintSet,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable {
                //查看棋局回放
                onNavigateToReplay(index_ - 1)
            }
            .background(Wheat1)
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 16.dp)
    ) {

        Text(
            text = "序号：${index_}",
            modifier = Modifier.layoutId("index"),
            fontSize = 18.sp,
            color = grey21
        )

        Text(
            text = "保存时间：${item.time}",
            modifier = Modifier.layoutId("time"),
            fontSize = 16.sp,
            color = grey21
        )

        Image(
            painter = painterResource(id = R.drawable.vs_image1),
            contentDescription = null,
            modifier = Modifier
                .layoutId("vsImage")
                .size((screenWidth / 5).dp)
        )

        Image(
            painter = painterResource(id = R.drawable.black_chess),
            contentDescription = null,
            modifier = Modifier
                .layoutId("blackChess")
                .size((screenWidth / 5).dp)
        )

        Text(
            text = "持方：黑色",
            modifier = Modifier.layoutId("blackSideText"),
            fontSize = 16.sp,
            color = Color.Black
        )

        Image(
            painter = painterResource(id = R.drawable.white_chess),
            contentDescription = null,
            modifier = Modifier
                .layoutId("whiteChess")
                .size((screenWidth / 5).dp)
        )

        Text(
            text = "持方：白色",
            modifier = Modifier.layoutId("whiteSideText"),
            fontSize = 16.sp,
            color = Color.White
        )

        Text(
            text = "你：${userName}",
            modifier = Modifier.layoutId("userPlayer"),
            fontSize = 16.sp,
            color = Red3
        )

        Text(
            text = "对手：${item.secondPlayer}",
            modifier = Modifier.layoutId("secondPlayer"),
            fontSize = 16.sp,
            color = OrangeRed
        )

        Text(
            text = when (item.userWin) {
                true -> "大获全胜"
                false -> "遗憾落败"
                else -> "平局"
            },
            modifier = Modifier.layoutId("winStatus"),
            fontSize = 20.sp,
            color = if (item.userWin == true) Color.Blue else DodgerBlue
        )

    }
}

@Preview
@Composable
fun GobangHistoryItemPreview() {
    GobangHistoryListItem(
        index_ = 1,
        item = GobangHistoryItem(
            time = "2022-12-04 18:00:00",
            winStatus = 1,
            winnerSide = "black",
            board = listOf(),
            blackPlayer = "user",
            whitePlayer = "初级AI",
            secondPlayer = "初级AI",
            userWin = true,
            userSide = "black"
        ),
        userName = "user"
    ) {}
}

