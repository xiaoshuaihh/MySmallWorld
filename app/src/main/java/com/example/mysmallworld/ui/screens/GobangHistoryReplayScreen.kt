package com.example.mysmallworld.ui.screens


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Help
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mysmallworld.compositionLocal.LocalMineGobangHistoryViewModel
import com.example.mysmallworld.model.entity.GobangHistoryItem
import com.example.mysmallworld.model.entity.GobangPointEntityPost
import com.example.mysmallworld.ui.components.GobangBoard
import com.example.mysmallworld.ui.components.GobangReplayBottomStatus
import com.example.mysmallworld.ui.components.GobangReplayController
import com.example.mysmallworld.ui.components.GobangTopStatus
import com.example.mysmallworld.ui.theme.Purple500
import com.example.mysmallworld.viewmodel.GobangBoardViewModel
import com.example.mysmallworld.viewmodel.GobangBoardViewModelFactory
import com.example.mysmallworld.viewmodel.GobangReplayViewModel
import com.google.accompanist.systemuicontroller.rememberSystemUiController

@Composable
fun GobangHistoryReplayScreen(
    userName: String,
    index: Int,
    onClose: () -> Unit
) {

    val screenWidth = LocalConfiguration.current.screenWidthDp

    val mineGobangHistoryViewModel = LocalMineGobangHistoryViewModel.current
    val gobangHistoryItem = mineGobangHistoryViewModel.historyGameList[index]

    val gobangBoardViewModel: GobangBoardViewModel = viewModel(
        factory = GobangBoardViewModelFactory(screenWidth)
    )
    val gobangReplayViewModel: GobangReplayViewModel = viewModel()

    LaunchedEffect(Unit) {
        val sortedByStepBoard = mutableListOf<GobangPointEntityPost>()

        //按step排序
        val sortedByStepBoardWithZero = gobangHistoryItem.board.sortedBy {
            it.step
        }
        val sortedByStepBoardDescending = gobangHistoryItem.board.sortedByDescending {
            it.step
        }

        for (point in sortedByStepBoardWithZero) {
            if (point.step != 0 && point.status != 0) {
                sortedByStepBoard.add(point)
            }
        }

        gobangReplayViewModel.updateSortedByStepBoard(sortedByStepBoard)
        gobangReplayViewModel.updateMaxStep(sortedByStepBoardDescending[0].step - 1)
    }

    Column {
        GobangHistoryReplayTopAppBar(onClose)

        Box(modifier = Modifier.fillMaxSize()) {

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                GobangTopStatus(
                    mode = "Replay",
                    playerSide = gobangHistoryItem.userSide,
                    winStatus = gobangBoardViewModel.winStatus,
                    whoseTurn = gobangBoardViewModel.whoseTurn,
                    userName = userName,
                    AIName = gobangHistoryItem.secondPlayer,
                    isReplaying = gobangReplayViewModel.isReplaying
                )

                GobangReplayController(
                    replayStep = gobangReplayViewModel.replayStep,
                    isReplaying = gobangReplayViewModel.isReplaying,
                    upReplayStep = gobangReplayViewModel::upReplayStep,
                    downReplayStep = gobangReplayViewModel::downReplayStep,
                    notIsReplaying = gobangReplayViewModel::notIsReplaying,
                    maxStep = gobangReplayViewModel.maxStep
                )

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
                        mode = "Replay",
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

                        sortedByStepBoard = gobangReplayViewModel.sortedByStepBoard,
                        replayStep = gobangReplayViewModel.replayStep
                    )
                }
            }


        }
    }

}

@Composable
fun GobangHistoryReplayTopAppBar(
    onClose: () -> Unit
) {

    val systemUiController = rememberSystemUiController()

    LaunchedEffect(key1 = Unit) {
        systemUiController.setStatusBarColor(Color.Transparent)
    }

    Column(
        modifier = Modifier
            .background(Color(0xFF6A5ACD))
            .fillMaxWidth()
            .statusBarsPadding()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    onClose()
                }) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "棋局详情",
                    color = Color.White,
                    fontSize = 18.sp
                )
            }
        }
    }

}