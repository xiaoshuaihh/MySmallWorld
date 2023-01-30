package com.example.mysmallworld.ui.components


import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.mysmallworld.R
import com.example.mysmallworld.model.entity.MenuItem
import com.example.mysmallworld.ui.theme.PaleVioletRed
import kotlin.reflect.KSuspendFunction0

@Composable
fun MineMain(
    userName: String,
    days: Int = 0,
    logged: Boolean,
    onNavigateToLogin: () -> Unit,
    onNavigateToMineSetting: () -> Unit,
    onNavigateToMineGobangHistory: () -> Unit,
    switchShowUserDialog: () -> Unit,
    headImageUrl: String,
    updateHeadImage: (String) -> Unit,
    getHeadImage: KSuspendFunction0<Unit>,
    headImageMarginColor: Color,
    getHeadImageMarginColor: KSuspendFunction0<Unit>,
    onNavigateToDiaryBook: () -> Unit
) {

    LaunchedEffect(userName) {
        if (userName == "") {
            updateHeadImage("")
        } else {
            //得到头像
            getHeadImage()
            //得到头像框颜色
            getHeadImageMarginColor()
        }
    }

    var showingDialog by remember {
        mutableStateOf(false)
    }

    val menus = listOf(
        MenuItem(R.drawable.history_icon, "历史棋局"),
        MenuItem(R.drawable.book_diary_icon, "日记本"),

        MenuItem(R.drawable.setting_icon, "个人设置"),
        MenuItem(R.drawable.question_icon, "常见问题"),
        MenuItem(R.drawable.information_icon, "版本信息"),
        MenuItem(R.drawable.connect_us_icon, "联系我们")
    )

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn() {
            //个人信息部分
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 32.dp, bottom = 24.dp)
                        .clickable(
                            //去除点击效果
                            indication = null,
                            interactionSource = remember {
                                MutableInteractionSource()
                            }
                        ) {
                            if (!logged) {
                                onNavigateToLogin()
                            }
                        }
                ) {
                    //头像部分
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
                                .clickable(
                                    //去除点击效果
                                    indication = null,
                                    interactionSource = remember {
                                        MutableInteractionSource()
                                    }
                                ) {
                                    if (logged) {
                                        switchShowUserDialog()
                                    }
                                }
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
                                .clickable(
                                    //去除点击效果
                                    indication = null,
                                    interactionSource = remember {
                                        MutableInteractionSource()
                                    }
                                ) {
                                    if (logged) {
                                        switchShowUserDialog()
                                    }
                                }
                        )
                    }

                    Column(
                        verticalArrangement = Arrangement.SpaceAround,
                        modifier = Modifier
                            .padding(start = 16.dp)
                            .height(64.dp)
                    ) {
                        Text(
                            text = if (userName == "") "未登录" else userName,
                            color = Color(0xFF333333),
                            fontSize = 20.sp
                        )
                        Text(
                            text = "你的小小世界已建立${days}天",
                            color = Color(0xFF999999),
                            fontSize = 14.sp
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier
                    .fillMaxWidth()
                    .height(16.dp)
                    .background(Color(0xFFF5F5F5)))
            }

            //菜单部分
            itemsIndexed(menus) { index, menu ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clickable {
                            if (logged) {
                                when (index) {
                                    0 -> {
                                        //历史棋局
                                        onNavigateToMineGobangHistory()
                                    }
                                    1 -> {
                                        //日记本
                                        onNavigateToDiaryBook()
                                    }
                                    2 -> {
                                        //个人设置
                                        onNavigateToMineSetting()
                                    }
                                    else -> Unit
                                }
                            } else {
                                showingDialog = true
                            }
                        }
                        .fillMaxWidth()
                        .padding(
                            top = 8.dp,
                            start = 16.dp,
                            end = 8.dp
                        )
                ) {
                    Icon(
                        painter = painterResource(id = menu.icon),
                        contentDescription = null,
                        tint = PaleVioletRed,
                        modifier = Modifier
                            .size(24.dp)
                    )

                    Column(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        ) {
                            Text(
                                text = menu.title,
                                color = Color(0xFF333333),
                                fontSize = 18.sp,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(bottom = 4.dp)
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowForwardIos,
                                contentDescription = null,
                                tint = Color.Gray,
                                modifier = Modifier.width(16.dp)
                            )
                        }

                        if (index != 1 ) {
                            Divider(color = Color(0xFFF5F5F5))
                        }
                    }
                }
                if (index == 1) {
                    Spacer(modifier = Modifier
                        .fillMaxWidth()
                        .height(16.dp)
                        .background(Color(0xFFF5F5F5)))
                }
            }
        }

        if (showingDialog) {
            AlertDialog(
                onDismissRequest = {
                    showingDialog = false
                },
                title = {
                    Text(text = "提示")
                },
                text = {
                    Text(text = "您还没有登录您的小小世界！")
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showingDialog = false
                        },
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                    ) {
                        Text(text = "我只是逛逛")
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showingDialog = false
                            onNavigateToLogin()
                        },
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                    ) {
                        Text(text = "去登录")
                    }
                }
            )
        }

    }


}