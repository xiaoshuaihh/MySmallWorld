package com.example.mysmallworld.ui.components


import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import com.example.mysmallworld.ui.theme.Wheat1

@Composable
fun OutdoorItemGobang(navigateToGobang: () -> Unit) {

    val screenWidth = LocalConfiguration.current.screenWidthDp
    
    val constraintSet = ConstraintSet {
        val title = createRefFor("title")
        val cover = createRefFor("cover")
        val mode = createRefFor("mode")
        val detail = createRefFor("detail")

        constrain(cover) {
            start.linkTo(parent.start)
            centerVerticallyTo(parent)
            width = Dimension.value((screenWidth / 4).dp)
        }

        constrain(title) {
            start.linkTo(cover.end, margin = 12.dp)
            end.linkTo(parent.end)
            top.linkTo(cover.top, margin = 4.dp)
            width = Dimension.fillToConstraints
        }

        constrain(mode) {
            start.linkTo(title.start)
            bottom.linkTo(cover.bottom, margin = 4.dp)
        }

        constrain(detail) {
            end.linkTo(parent.end, margin = 16.dp)
            bottom.linkTo(mode.bottom)
        }

    }
    
    ConstraintLayout(
        constraintSet = constraintSet,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { navigateToGobang() }
            .background(Wheat1)
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 16.dp)
    ) {

        Box(modifier = Modifier.layoutId("cover")) {
            Image(
                painter = painterResource(id = R.drawable.outdooritem_gobang),
                contentDescription = null
            )
        }

        Text(
            text = "五子棋",
            modifier = Modifier.layoutId("title"),
            fontSize = 28.sp,
            color = Color(0xFF8B0000)
        )

        Text(
            text = "模式：AI对战",
            modifier = Modifier.layoutId("mode"),
            fontSize = 16.sp,
            color = Color.Gray
        )

        Text(
            text = "无禁手",
            modifier = Modifier.layoutId("detail"),
            fontSize = 16.sp,
            color = Color.Gray
        )
        
    }
    
}