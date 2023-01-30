package com.example.mysmallworld.ui.screens


import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.NaturePeople
import androidx.compose.material.icons.filled.Person
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.example.mysmallworld.model.entity.NavigationItem
import com.example.mysmallworld.ui.theme.OrangeRed
import com.example.mysmallworld.viewmodel.UserViewModel

@RequiresApi(Build.VERSION_CODES.P)
@Composable
fun MainFrame(
    navigateToGobang: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateToMineSetting: () -> Unit,
    onNavigateToMineGobangHistory: () -> Unit,
    onNavigateToUpdateHomeImages: () -> Unit,
    onNavigateToKeepDiary: (String) -> Unit,
    onNavigateToDiaryBook: () -> Unit
) {

    val navigationItems = listOf(
        NavigationItem(title = "家", icon = Icons.Filled.Home),
        NavigationItem(title = "外出", icon = Icons.Filled.NaturePeople),
        NavigationItem(title = "我", icon = Icons.Filled.Person)
    )

    var currentNavigationIndex by rememberSaveable {
        mutableStateOf(0)
    }

    Scaffold(
        bottomBar = {
            BottomNavigation(
                backgroundColor = MaterialTheme.colors.surface,
                modifier = Modifier.navigationBarsPadding()
            ) {
                navigationItems.forEachIndexed { index, navigationItem ->
                    BottomNavigationItem(
                        selected = currentNavigationIndex == index,
                        selectedContentColor = OrangeRed,
                        unselectedContentColor = Color(0xFF999999),
                        onClick = {
                            currentNavigationIndex = index
                        },
                        icon = {
                            Icon(
                                imageVector = navigationItem.icon,
                                contentDescription = null
                            )
                        },
                        label = {
                            Text(text = navigationItem.title)
                        }
                    )
                }
            }
        }
    ) {
        Box(modifier = Modifier.padding(it)) {
            when(currentNavigationIndex) {
                0 -> HomeScreen(
                    onNavigateToLogin = onNavigateToLogin,
                    onNavigateToUpdateHomeImages = onNavigateToUpdateHomeImages,
                    onNavigateToKeepDiary = onNavigateToKeepDiary
                )
                1 -> OutdoorScreen(
                    navigateToGobang = navigateToGobang
                )
                2 -> MineScreen(
                    onNavigateToLogin = onNavigateToLogin,
                    onNavigateToMineSetting = onNavigateToMineSetting,
                    onNavigateToMineGobangHistory = onNavigateToMineGobangHistory,
                    onNavigateToDiaryBook = onNavigateToDiaryBook
                )
            }
        }
    }

}

