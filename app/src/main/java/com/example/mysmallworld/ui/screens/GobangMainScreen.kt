package com.example.mysmallworld.ui.screens


import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Help
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.modifier.modifierLocalConsumer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mysmallworld.compositionLocal.LocalGobangBoardViewModel
import com.example.mysmallworld.ui.components.*
import com.example.mysmallworld.ui.theme.Purple500
import com.example.mysmallworld.viewmodel.GobangBoardViewModel
import com.example.mysmallworld.viewmodel.GobangBoardViewModelFactory
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import com.google.android.exoplayer2.util.Log

@Composable
fun GobangMainScreen(
    backToMain: () -> Unit,
    logged: Boolean,
    userName: String
) {

    //屏幕宽度
    val screenWidth = LocalConfiguration.current.screenWidthDp

    val localGobangBoardViewModel = LocalGobangBoardViewModel.current

    val gobangBoardViewModel: GobangBoardViewModel = viewModel(
        factory = GobangBoardViewModelFactory(screenWidth)
    )

    LaunchedEffect(Unit) {
        if (localGobangBoardViewModel.localSaved) {
            Log.i("====","${localGobangBoardViewModel.boardStatus[0].status}")
            gobangBoardViewModel.updateAllInfo(localGobangBoardViewModel)
        }
        gobangBoardViewModel.updateLogged(logged)
        if (logged) {
            gobangBoardViewModel.updateUserName(userName)
        } else {
            gobangBoardViewModel.updateUserName("游客")
        }
    }

    Column {
        GobangMainTopAppBar(
            backToMain = backToMain,
            gameStart = gobangBoardViewModel.gameStart,
            notShow = gobangBoardViewModel::notShowOutDialog,
            winStatus = gobangBoardViewModel.winStatus,
            updateLocalSaved = localGobangBoardViewModel::updateLocalSaved
        )

        Box(modifier = Modifier.fillMaxSize()) {

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                GobangTopStatus(
                    mode = "AI",
                    playerSide = gobangBoardViewModel.playerSide,
                    gameStart = gobangBoardViewModel.gameStart,
                    winStatus = gobangBoardViewModel.winStatus,
                    replaying = gobangBoardViewModel.replaying,
                    whoseTurn = gobangBoardViewModel.whoseTurn,
                    userName = gobangBoardViewModel.userName,
                    AIName = gobangBoardViewModel.AIName
                )

                Box(modifier = Modifier.fillMaxWidth()) {
                    GobangReplayBottomStatus(
                        replaying = gobangBoardViewModel.replaying,
                        reset = gobangBoardViewModel::reset,
                        save = gobangBoardViewModel::save,
                        saved = gobangBoardViewModel.saved,
                        saving = gobangBoardViewModel.saving,
                        logged = gobangBoardViewModel.logged
                    )
                }

            }

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    GobangBoard(
                        mode = "AI",
                        lines = gobangBoardViewModel.lines,
                        lineStrokeWidth = gobangBoardViewModel.lineStrokeWidth,
                        boardColor = gobangBoardViewModel.boardColor,
                        paddingToSide = gobangBoardViewModel.paddingToSide,
                        cellSideLength = gobangBoardViewModel.cellSideLength,
                        boardStatus = gobangBoardViewModel.boardStatus,
                        winStatus = gobangBoardViewModel.winStatus,
                        checkGobangWin = gobangBoardViewModel::checkGobangWin,
                        gameStart = gobangBoardViewModel.gameStart,
                        playerSide = gobangBoardViewModel.playerSide,
                        dropPosition = gobangBoardViewModel::dropPosition,
                        whoseTurn = gobangBoardViewModel.whoseTurn,
                        nextTurn = gobangBoardViewModel::nextTurn,
                        AIside = gobangBoardViewModel.AIside,
                        winChess = gobangBoardViewModel.winChess,
                        lastChess = gobangBoardViewModel.lastChess,
                        updateLastChess = gobangBoardViewModel::updateLastChess,
                        updateWhoseTurn = gobangBoardViewModel::updateWhoseTurn,
                        updateWinStatus = gobangBoardViewModel::updateWinStatus,
                        updateWinChess = gobangBoardViewModel::updateWinChess,
                        updateLocalSaved = localGobangBoardViewModel::updateLocalSaved
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box {
                    GobangWinStatus(
                        winStatus = gobangBoardViewModel.winStatus,
                        replaying = gobangBoardViewModel.replaying,
                        replay = gobangBoardViewModel::replay,
                        reset = gobangBoardViewModel::reset,
                        playerSide = gobangBoardViewModel.playerSide,
                        userName = gobangBoardViewModel.userName,
                        AIName = gobangBoardViewModel.AIName,
                        save = gobangBoardViewModel::save,
                        saved = gobangBoardViewModel.saved,
                        saving = gobangBoardViewModel.saving,
                        logged = gobangBoardViewModel.logged
                    )
                    GobangChooseSide(
                        gameStart = gobangBoardViewModel.gameStart,
                        start = gobangBoardViewModel::start
                    )
                }
            }

        }
    }

    GobangBackDialog(
        vm = gobangBoardViewModel,
        show = gobangBoardViewModel.showOutDialog,
        notShow = gobangBoardViewModel::notShowOutDialog,
        backToMain = backToMain,
        save = localGobangBoardViewModel::updateAllInfo,
        updateLocalSaved = localGobangBoardViewModel::updateLocalSaved
    )

}

@Composable
fun GobangMainTopAppBar(
    backToMain: () -> Unit,
    gameStart: Boolean,
    notShow: () -> Unit,
    winStatus: Int,
    updateLocalSaved: (Boolean) -> Unit
) {

    val systemUiController = rememberSystemUiController()

    LaunchedEffect(key1 = Unit) {
        systemUiController.setStatusBarColor(Color.Transparent)
    }

    Column(
        modifier = Modifier
            .background(Purple500)
            .fillMaxWidth()
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(onClick = {
                if (gameStart && winStatus == 0) {
                    notShow()
                } else {
                    updateLocalSaved(false)
                    backToMain()
                }
            }) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = null,
                    tint = Color.White
                )
            }

            BackHandler() {
                if (gameStart && winStatus == 0) {
                    notShow()
                } else {
                    updateLocalSaved(false)
                    backToMain()
                }
            }

            Text(
                text = "五子棋",
                color = Color.White,
                fontSize = 18.sp
            )

            IconButton(onClick = { 
                
            }) {
                Icon(
                    imageVector = Icons.Default.Help,
                    contentDescription = null,
                    tint = Color.White
                )
            }

        }
    }

}

@Composable
fun GobangBackDialog(
    vm: GobangBoardViewModel,
    show: Boolean,
    notShow: () -> Unit,
    backToMain: () -> Unit,
    save: (GobangBoardViewModel) -> Unit,
    updateLocalSaved: (Boolean) -> Unit
) {

    val screenWidth = LocalConfiguration.current.screenWidthDp
    val screenHeight = LocalConfiguration.current.screenHeightDp

    if (show) {
        Dialog(onDismissRequest = notShow) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .height((screenHeight / 4).dp)
                    .width((screenWidth * 0.75).dp)
                    .background(Color(0xFFF5F5F5))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp)
                ) {
                    IconButton(onClick = notShow) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = null,
                            modifier = Modifier
                                .size(24.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceAround,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "退出对局",
                        color = Color.Black,
                        fontSize = 20.sp
                    )
                    Text(
                        text = " 是否暂时保存这场对局？",
                        color = Color.Black,
                        fontSize = 18.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        TextButton(onClick = {
                            updateLocalSaved(true)
                            save(vm)
                            backToMain()
                        }) {
                            Text(
                                text = "保存并退出",
                                color = Color.Blue,
                                fontSize = 18.sp
                            )
                        }
                        TextButton(onClick = {
                            updateLocalSaved(false)
                            backToMain()
                        }) {
                            Text(
                                text = "直接退出",
                                color = Color.Red,
                                fontSize = 18.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
