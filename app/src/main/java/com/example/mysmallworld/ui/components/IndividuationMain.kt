package com.example.mysmallworld.ui.components


import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.MaterialTheme.colors
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.mysmallworld.R
import com.example.mysmallworld.compositionLocal.LocalUserViewModel
import com.example.mysmallworld.model.entity.ColorChooseItem
import com.example.mysmallworld.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.reflect.KFunction
import kotlin.reflect.KSuspendFunction0

@Composable
fun IndividuationMain(
    headImageUrl: String,
    updatingHeadImageColor: Boolean,
    colors: List<ColorChooseItem>,
    updateColorChosen: (Int) -> Unit,
    headImageMarginColor: Color,
    updateHeadImageMarginColor: KSuspendFunction0<Unit>
) {

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        //头像框颜色
        item {
            IndividuationItemHeadImageColorChoose(
                headImageUrl = headImageUrl,
                updating = updatingHeadImageColor,
                colors = colors,
                updateColorChosen = updateColorChosen,
                headImageMarginColor = headImageMarginColor,
                updateHeadImageMarginColor = updateHeadImageMarginColor
            )
        }

    }

}

@Composable
fun IndividuationItemHeadImageColorChoose(
    headImageUrl: String,
    updating: Boolean,
    colors: List<ColorChooseItem>,
    updateColorChosen: (Int) -> Unit,
    headImageMarginColor: Color,
    updateHeadImageMarginColor: KSuspendFunction0<Unit>
) {

    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Wheat1)
            .fillMaxSize()
            .padding(start = 12.dp, end = 12.dp, top = 16.dp, bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "头像框设置",
            color = Color.Black,
            fontSize = 20.sp
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 8.dp, top = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            //头像预览
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (headImageUrl == "") {
                    Image(
                        painter = painterResource(id = R.drawable.default_head_image),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .border(
                                width = 1.5.dp,
                                color = headImageMarginColor,
                                shape = CircleShape
                            )
                    )
                } else {
                    AsyncImage(
                        model = headImageUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .border(
                                width = 1.5.dp,
                                color = headImageMarginColor,
                                shape = CircleShape
                            )
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "预览",
                    color = grey21,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.width(24.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "颜色：",
                            color = Color.Black,
                            fontSize = 18.sp
                        )
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                colors.forEachIndexed { index, it ->
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .background(color = it.color)
                                            .clickable(
                                                onClick = {
                                                    updateColorChosen(index)
                                                },
                                                enabled = !updating
                                            )
                                    ) {
                                        if (it.chosen) {
                                            Icon(
                                                imageVector = Icons.Default.Done,
                                                contentDescription = null,
                                                tint = Color(0xFFFFFAFA)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            //保存更改
                            coroutineScope.launch {
                                updateHeadImageMarginColor()
                            }
                        },
                        elevation = null,
                        colors = ButtonDefaults.buttonColors(
                            backgroundColor = Orange
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        enabled = !updating
                    ) {
                        Text(
                            text = "保存更改",
                            fontSize = 14.sp,
                            color = Color.White
                        )
                    }

                    if (updating) {
                        Spacer(modifier = Modifier.width(16.dp))

                        Text(
                            text = "正在保存更改",
                            fontSize = 14.sp,
                            color = Color.Red
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        CircularProgressIndicator(
                            modifier = Modifier.height(24.dp),
                            color = Color.Red
                        )
                    }

                }

            }
        }
    }

}

