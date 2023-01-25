package com.example.mysmallworld.ui.components


import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Logout
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mysmallworld.R
import com.example.mysmallworld.model.entity.MenuItem
import com.example.mysmallworld.ui.theme.PaleVioletRed
import com.example.mysmallworld.ui.theme.grey21
import com.example.mysmallworld.ui.theme.grey51
import com.example.mysmallworld.ui.theme.grey61

@Composable
fun MineSettingMain(
    logOut: () -> Unit,
    onClose: () -> Unit,
    onNavigateToIndividuation: () -> Unit
) {

    var showingDialog by remember {
        mutableStateOf(false)
    }

    val menus = listOf(
        MenuItem(R.drawable.security_icon, "账号与安全"),

        MenuItem(R.drawable.art1_icon, "个性化"),

        MenuItem(R.drawable.logout_icon, "退出登录")
    )

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn() {
            itemsIndexed(menus) { index, menu ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clickable {
                            when (index) {
                                0 -> {
                                    //TODO 账号与安全
                                }
                                1 -> {
                                    //个性化
                                    onNavigateToIndividuation()
                                }
                                2 -> {
                                    //退出登录
                                    showingDialog = true
                                }
                                else -> Unit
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
                        tint =
                        when (index) {
                            1 -> Color.Unspecified
                            else -> grey21
                        },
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

                        if (index !in 0..2) {
                            Divider(color = Color(0xFFF5F5F5))
                        }
                    }
                }
                if (index in 0..1) {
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
                    Text(text = "退出登录")
                },
                text = {
                    Text(text = "确定要退出你的小小世界吗？")
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showingDialog = false
                        },
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                    ) {
                        Text(text = "取消")
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showingDialog = false
                            logOut()
                            onClose()
                        },
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                    ) {
                        Text(text = "确定")
                    }
                }
            )
        }
    }

}
