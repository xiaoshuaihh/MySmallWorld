package com.example.mysmallworld.ui.components


import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.mysmallworld.compositionLocal.LocalGobangBoardViewModel
import com.example.mysmallworld.compositionLocal.LocalMineGobangHistoryViewModel
import com.example.mysmallworld.compositionLocal.LocalUserViewModel
import com.example.mysmallworld.ui.navigation.Destinations
import com.example.mysmallworld.ui.screens.*
import com.example.mysmallworld.viewmodel.GobangBoardViewModelFactory
import com.example.mysmallworld.viewmodel.UserViewModelFactory
import com.google.accompanist.navigation.animation.AnimatedNavHost
import com.google.accompanist.navigation.animation.composable
import com.google.accompanist.navigation.animation.rememberAnimatedNavController

@RequiresApi(Build.VERSION_CODES.P)
@OptIn(ExperimentalAnimationApi::class)
@Composable
fun NavHostApp() {

    val navController = rememberAnimatedNavController()
    val screenWidth = LocalConfiguration.current.screenWidthDp

    CompositionLocalProvider(
        LocalUserViewModel provides viewModel(
            factory = UserViewModelFactory(LocalContext.current)
        ),
        LocalMineGobangHistoryViewModel provides viewModel(),
        LocalGobangBoardViewModel provides viewModel(
            factory = GobangBoardViewModelFactory(screenWidth)
        )
    ) {

        val userViewModel = LocalUserViewModel.current

        AnimatedNavHost(
            navController = navController,
            startDestination = Destinations.HomeFrame.route
        ) {

            //首页大框架
            composable(
                Destinations.HomeFrame.route,
                enterTransition = {
                    slideIntoContainer(AnimatedContentScope.SlideDirection.Right)
                },
                exitTransition = {
                    slideOutOfContainer(AnimatedContentScope.SlideDirection.Left)
                }
            ) {
                MainFrame(
                    navigateToGobang = {
                        navController.navigate(Destinations.GobangMain.route)
                    },
                    onNavigateToLogin = {
                        navController.navigate(Destinations.Login.route)
                    },
                    onNavigateToMineSetting = {
                        navController.navigate(Destinations.MineSetting.route)
                    },
                    onNavigateToMineGobangHistory = {
                        navController.navigate(Destinations.MineGobangHistory.route)
                    },
                    onNavigateToUpdateHomeImages = {
                        navController.navigate(Destinations.HomeUpdateImages.route)
                    },
                    onNavigateToKeepDiary = { date ->
                        navController.navigate(Destinations.KeepDiary.route + "/$date")
                    },
                    onNavigateToDiaryBook = {
                        navController.navigate(Destinations.DiaryBook.route)
                    }
                )
            }

            //登录页
            composable(
                Destinations.Login.route,
                enterTransition = {
                    when (initialState.destination.route) {
                        Destinations.Register.route -> {
                            slideIntoContainer(AnimatedContentScope.SlideDirection.Right)
                        }
                        else -> {
                            slideIntoContainer(AnimatedContentScope.SlideDirection.Left)
                        }
                    }
                },
                exitTransition = {
                    when (targetState.destination.route) {
                        Destinations.Register.route -> {
                            slideOutOfContainer(AnimatedContentScope.SlideDirection.Left)
                        }
                        else -> {
                            slideOutOfContainer(AnimatedContentScope.SlideDirection.Right)
                        }
                    }
                }
            ) {
                LoginScreen(
                    onClose = {
                        navController.popBackStack()
                    },
                    onNavigateToRegister = {
                        navController.navigate(Destinations.Register.route)
                    }
                )
            }

            //注册页
            composable(
                Destinations.Register.route,
                enterTransition = {
                    slideIntoContainer(AnimatedContentScope.SlideDirection.Left)
                },
                exitTransition = {
                    slideOutOfContainer(AnimatedContentScope.SlideDirection.Right)
                }
            ) {
                RegisterScreen(
                    onClose = {
                        navController.popBackStack()
                    }
                )
            }

            //我的小家 上传图片
            composable(
                Destinations.HomeUpdateImages.route,
                enterTransition = {
                    slideIntoContainer(AnimatedContentScope.SlideDirection.Left)
                },
                exitTransition = {
                    slideOutOfContainer(AnimatedContentScope.SlideDirection.Right)
                }
            ) {
                HomeUpdateImagesScreen(
                    onClose = {
                        navController.popBackStack()
                    },
                    userName = userViewModel.userInfo?.userName ?:""
                )
            }

            //写日记
            composable(
                route = Destinations.KeepDiary.route + "/{date}",
                arguments = listOf(navArgument("date") { type = NavType.StringType }),
                enterTransition = {
                    slideIntoContainer(AnimatedContentScope.SlideDirection.Left)
                },
                exitTransition = {
                    slideOutOfContainer(AnimatedContentScope.SlideDirection.Right)
                }
            ) {
                KeepDiaryScreen(
                    onClose = {
                        navController.popBackStack()
                    },
                    date = it.arguments?.getString("date") ?:"",
                    userName = userViewModel.userInfo?.userName ?:""
                )
            }

            //日记本
            composable(
                route = Destinations.DiaryBook.route,
                enterTransition = {
                    when (initialState.destination.route) {
                        Destinations.HomeFrame.route -> {
                            slideIntoContainer(AnimatedContentScope.SlideDirection.Left)
                        }
                        else -> {
                            slideIntoContainer(AnimatedContentScope.SlideDirection.Right)
                        }
                    }
                },
                exitTransition = {
                    when (targetState.destination.route) {
                        Destinations.HomeFrame.route -> {
                            slideOutOfContainer(AnimatedContentScope.SlideDirection.Right)
                        }
                        else -> {
                            slideOutOfContainer(AnimatedContentScope.SlideDirection.Left)
                        }
                    }
                }
            ) {
                DiaryBookScreen(
                    onClose = {
                        navController.popBackStack()
                    },
                    userName = userViewModel.userInfo?.userName ?:"",
                    onNavigateToKeepDiary = { date ->
                        navController.navigate(Destinations.KeepDiary.route + "/$date")
                    }
                )
            }

            //五子棋首页
            composable(
                Destinations.GobangMain.route,
                enterTransition = {
                    slideIntoContainer(AnimatedContentScope.SlideDirection.Left)
                },
                exitTransition = {
                    slideOutOfContainer(AnimatedContentScope.SlideDirection.Right)
                }
            ) {
                GobangMainScreen(
                    backToMain = {
                        navController.popBackStack()
                    },
                    logged = userViewModel.logged,
                    userName = userViewModel.userInfo?.userName ?:""
                )
            }
            
            //历史棋局 回放页
            composable(
                route = Destinations.GobangHistoryReplay.route + "/{index}",
                arguments = listOf(navArgument("index") { type = NavType.IntType }),
                enterTransition = {
                    slideIntoContainer(AnimatedContentScope.SlideDirection.Left)
                },
                exitTransition = {
                    slideOutOfContainer(AnimatedContentScope.SlideDirection.Right)
                }
            ) {
                GobangHistoryReplayScreen(
                    userName = userViewModel.userInfo?.userName ?:"",
                    index = it.arguments?.getInt("index") ?:0,
                    onClose = {
                        navController.popBackStack()
                    }
                )
            }

            //我的 历史棋局页
            composable(
                Destinations.MineGobangHistory.route,
                enterTransition = {
                    when (initialState.destination.route) {
                        Destinations.HomeFrame.route -> {
                            slideIntoContainer(AnimatedContentScope.SlideDirection.Left)
                        }
                        else -> {
                            slideIntoContainer(AnimatedContentScope.SlideDirection.Right)
                        }
                    }
                },
                exitTransition = {
                    when (targetState.destination.route) {
                        Destinations.HomeFrame.route -> {
                            slideOutOfContainer(AnimatedContentScope.SlideDirection.Right)
                        }
                        else -> {
                            slideOutOfContainer(AnimatedContentScope.SlideDirection.Left)
                        }
                    }
                }
            ) {
                MineGobangHistoryScreen(
                    onClose = {
                        navController.popBackStack()
                    },
                    userName = userViewModel.userInfo?.userName ?:"",
                    onNavigateToReplay = { index ->
                        navController.navigate(
                            route = Destinations.GobangHistoryReplay.route + "/$index"
                        )
                    }
                )
            }

            //我的 个人设置页
            composable(
                Destinations.MineSetting.route,
                enterTransition = {
                    when (initialState.destination.route) {
                        Destinations.HomeFrame.route -> {
                            slideIntoContainer(AnimatedContentScope.SlideDirection.Left)
                        }
                        else -> {
                            slideIntoContainer(AnimatedContentScope.SlideDirection.Right)
                        }
                    }
                },
                exitTransition = {
                    when (targetState.destination.route) {
                        Destinations.HomeFrame.route -> {
                            slideOutOfContainer(AnimatedContentScope.SlideDirection.Right)
                        }
                        else -> {
                            slideOutOfContainer(AnimatedContentScope.SlideDirection.Left)
                        }
                    }
                }
            ) {
                MineSettingScreen(
                    onClose = {
                        navController.popBackStack()
                    },
                    logOut = userViewModel::logOut,
                    onNavigateToIndividuation = {
                        navController.navigate(Destinations.Individuation.route)
                    }
                )
            }

            //个人设置 个性化
            composable(
                Destinations.Individuation.route,
                enterTransition = {
                    slideIntoContainer(AnimatedContentScope.SlideDirection.Left)
                },
                exitTransition = {
                    slideOutOfContainer(AnimatedContentScope.SlideDirection.Right)
                }
            ) {
                IndividuationScreen(
                    onClose = {
                        navController.popBackStack()
                    },
                    userName = userViewModel.userInfo?.userName ?:""
                )
            }

        }
    }



}

@RequiresApi(Build.VERSION_CODES.P)
@Preview
@Composable
fun NavHostAppPreview() {
    NavHostApp()
}

