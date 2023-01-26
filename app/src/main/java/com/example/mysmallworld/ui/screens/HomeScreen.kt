package com.example.mysmallworld.ui.screens


import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.modifier.modifierLocalConsumer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mysmallworld.compositionLocal.LocalUserViewModel
import com.example.mysmallworld.model.getNowTime
import com.example.mysmallworld.ui.components.HomeTodayDiary
import com.example.mysmallworld.ui.components.SwiperContent
import com.example.mysmallworld.ui.theme.Orange
import com.example.mysmallworld.ui.theme.OrangeRed
import com.example.mysmallworld.ui.theme.Purple200
import com.example.mysmallworld.viewmodel.HomeViewModel
import com.example.mysmallworld.viewmodel.UserViewModel
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import kotlinx.coroutines.launch

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HomeScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToUpdateHomeImages: () -> Unit,
    homeViewModel: HomeViewModel = viewModel(),
    onNavigateToKeepDiary: (String) -> Unit
) {

    val userViewModel = LocalUserViewModel.current

    Column {
        HomeTopAppBar(
            onNavigateToLogin = onNavigateToLogin,
            logged = userViewModel.logged,
            openMenu = homeViewModel.openMenu,
            updateOpenMenu = homeViewModel::updateOpenMenu,
            menuList = homeViewModel.menuList,
            onNavigateToUpdateHomeImages = onNavigateToUpdateHomeImages,
            onNavigateToKeepDiary = onNavigateToKeepDiary
        )

        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                SwiperContent(
                    vm = homeViewModel,
                    userName = userViewModel.userInfo?.userName ?:""
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp, horizontal = 12.dp)
            ) {
                HomeTodayDiary(
                    userName = userViewModel.userInfo?.userName ?:"",
                    onNavigateToKeepDiary = onNavigateToKeepDiary
                )
            }

        }
    }



}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HomeTopAppBar(
    onNavigateToLogin: () -> Unit,
    logged: Boolean,
    openMenu: Boolean,
    updateOpenMenu: (Boolean) -> Unit,
    menuList: List<String>,
    onNavigateToUpdateHomeImages: () -> Unit,
    onNavigateToKeepDiary: (String) -> Unit
) {

    val systemUiController = rememberSystemUiController()

    LaunchedEffect(key1 = Unit) {
        systemUiController.setStatusBarColor(Color.Transparent)
    }

    Column(
        modifier = Modifier
            .background(OrangeRed)
            .fillMaxWidth()
            .statusBarsPadding()
    ) {
        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "我的小家",
                    color = Color.White,
                    fontSize = 18.sp
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (logged) {
                    IconButton(
                        onClick = { updateOpenMenu(!openMenu) },
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = null,
                            tint = Color.White
                        )
                    }

                    DropdownMenu(
                        expanded = openMenu,
                        onDismissRequest = { updateOpenMenu(false) },
                        modifier = Modifier.padding(horizontal = 8.dp),
                        offset = DpOffset(x = (-4).dp, y = 4.dp)
                    ) {
                        menuList.forEach { menuItem ->
                            DropdownMenuItem(
                                onClick = {
                                    updateOpenMenu(false)
                                    when (menuItem) {
                                        "更换相框照片" -> {
                                            onNavigateToUpdateHomeImages()
                                        }
                                        "写日记" -> {
                                            val date = getNowTime().substring(0, 10)
                                            onNavigateToKeepDiary(date)
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(OrangeRed)
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = menuItem,
                                        color = Color.White,
                                        fontSize = 18.sp
                                    )
                                }
                            }
                            if (menuItem != menuList[menuList.lastIndex]) {
                                Divider(color = Color.White, thickness = 8.dp)
                            }
                        }
                    }
                } else {
                    TextButton(onClick = {
                        onNavigateToLogin()
                    }) {
                        Text(
                            text = "点击去登录",
                            color = Purple200,
                            fontSize = 18.sp
                        )
                    }
                }
            }

        }

    }

}

