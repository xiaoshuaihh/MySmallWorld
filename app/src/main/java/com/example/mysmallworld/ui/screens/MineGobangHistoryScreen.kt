package com.example.mysmallworld.ui.screens


import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Menu
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.modifier.modifierLocalConsumer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.mysmallworld.compositionLocal.LocalMineGobangHistoryViewModel
import com.example.mysmallworld.ui.components.MineGobangHistoryMain
import com.example.mysmallworld.ui.theme.Orange
import com.example.mysmallworld.ui.theme.OrangeRed
import com.example.mysmallworld.ui.theme.grey31
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import com.google.android.exoplayer2.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.reflect.KSuspendFunction0

@Composable
fun MineGobangHistoryScreen(
    onClose: () -> Unit,
    userName: String,
    onNavigateToReplay: (Int) -> Unit
) {

    val coroutineScope = rememberCoroutineScope()

    val mineGobangHistoryViewModel = LocalMineGobangHistoryViewModel.current

    LaunchedEffect(userName) {
        mineGobangHistoryViewModel.updateUserName(userName)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column {
            MineGobangHistoryScreenTopAppBar(
                onClose = onClose,
                coroutineScope = coroutineScope,
                updateFindMode = mineGobangHistoryViewModel::updateFindMode,
                nowMode = mineGobangHistoryViewModel.nowMode,
                notShowFindFactor = mineGobangHistoryViewModel::notShowFindFactor,
                updateGoFind = mineGobangHistoryViewModel::updateGoFind,
                findHistoryAll = mineGobangHistoryViewModel::findHistoryAll
            )
            MineGobangHistoryMain(
                findHistoryAll = mineGobangHistoryViewModel::findHistoryAll,
                findHistoryWinStatus = mineGobangHistoryViewModel::findHistoryWinStatus,
                foundHistory = mineGobangHistoryViewModel.foundHistory,
                findingHistory = mineGobangHistoryViewModel.findingHistory,
                userName = userName,
                historyGameList = mineGobangHistoryViewModel.historyGameList,
                onNavigateToReplay = onNavigateToReplay,
                nowMode = mineGobangHistoryViewModel.nowMode,
                goFind = mineGobangHistoryViewModel.goFind,
                findFactorWinStatusIndex = mineGobangHistoryViewModel.findFactorWinStatusIndex,
                findHistoryDate = mineGobangHistoryViewModel::findHistoryDate,
                findFactorDateList = mineGobangHistoryViewModel.findFactorDateList,
                findHistoryOpponent = mineGobangHistoryViewModel::findHistoryOpponent,
                opponent = mineGobangHistoryViewModel.findFactorOpponent
            )
        }

        MineGobangHistoryChooseFindFactor(
            coroutineScope = coroutineScope,
            findMode = mineGobangHistoryViewModel.findMode,
            show = mineGobangHistoryViewModel.showFindFactor,
            notShowFindFactor = mineGobangHistoryViewModel::notShowFindFactor,
            findHistoryWinStatus = mineGobangHistoryViewModel::findHistoryWinStatus,
            updateFindFactorWinStatusIndex = mineGobangHistoryViewModel::updateFindFactorWinStatusIndex,
            updateGoFind = mineGobangHistoryViewModel::updateGoFind,
            updateFindFactorDateList = mineGobangHistoryViewModel::updateFindFactorDateList,
            findHistoryDate = mineGobangHistoryViewModel::findHistoryDate,
            getOpponent = mineGobangHistoryViewModel::getOpponent,
            updateFindFactorOpponent = mineGobangHistoryViewModel::updateFindFactorOpponent,
            findHistoryOpponent = mineGobangHistoryViewModel::findHistoryOpponent
        )
    }

}

@Composable
fun MineGobangHistoryScreenTopAppBar(
    onClose: () -> Unit,
    updateFindMode: (String) -> Unit,
    notShowFindFactor: () -> Unit,
    updateGoFind: (Boolean) -> Unit,
    findHistoryAll: KSuspendFunction0<Unit>,
    coroutineScope: CoroutineScope,
    nowMode: String
) {

    val screenWidth = LocalConfiguration.current.screenWidthDp

    val systemUiController = rememberSystemUiController()

    var expanded by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(key1 = Unit) {
        systemUiController.setStatusBarColor(Color.Transparent)
    }

    Column(
        modifier = Modifier
            .background(Orange)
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
                    text = "我的历史棋局",
                    color = Color.White,
                    fontSize = 18.sp
                )
            }


            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = {
                    expanded = !expanded
                    updateGoFind(false)
                }) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            },
            offset = DpOffset(x = (screenWidth - 148).dp, y = 12.dp),
            modifier = Modifier.padding(horizontal = 8.dp)
        ) {
            DropdownMenuItem(
                onClick = {
                    expanded = false
                    updateFindMode("all")
                    coroutineScope.launch {
                        findHistoryAll()
                    }
                },
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (nowMode == "all") OrangeRed else Orange)
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "查询全部",
                        color = Color.White,
                        fontSize = 18.sp
                    )
                }
            }

            Divider(color = Color.White, thickness = 8.dp)

            DropdownMenuItem(
                onClick = {
                    expanded = false
                    updateFindMode("date")
                    notShowFindFactor()
                },
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (nowMode == "date") OrangeRed else Orange)
            ) {
                Text(
                    text = "按日期查询",
                    color = Color.White,
                    fontSize = 18.sp
                )
            }

            Divider(color = Color.White, thickness = 8.dp)

            DropdownMenuItem(
                onClick = {
                    expanded = false
                    updateFindMode("winStatus")
                    notShowFindFactor()
                },
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (nowMode == "winStatus") OrangeRed else Orange)
            ) {
                Text(
                    text = "按胜负查询",
                    color = Color.White,
                    fontSize = 18.sp
                )
            }

            Divider(color = Color.White, thickness = 8.dp)

            DropdownMenuItem(
                onClick = {
                    expanded = false
                    updateFindMode("opponent")
                    notShowFindFactor()
                },
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (nowMode == "opponent") OrangeRed else Orange)
            ) {
                Text(
                    text = "按对手查询",
                    color = Color.White,
                    fontSize = 18.sp
                )
            }
        }

    }

}

@Composable
fun MineGobangHistoryChooseFindFactor(
    findMode: String,
    show: Boolean,
    notShowFindFactor: () -> Unit,
    updateGoFind: (Boolean) -> Unit,
    findHistoryWinStatus: KSuspendFunction0<Unit>,
    updateFindFactorWinStatusIndex: (Int) -> Unit,
    coroutineScope: CoroutineScope,
    updateFindFactorDateList: (Int, Int, Int) -> Unit,
    findHistoryDate: KSuspendFunction0<Unit>,
    getOpponent: KSuspendFunction0<List<String>>,
    updateFindFactorOpponent: (String) -> Unit,
    findHistoryOpponent: KSuspendFunction0<Unit>
) {

    val screenWidth = LocalConfiguration.current.screenWidthDp
    val screenHeight = LocalConfiguration.current.screenHeightDp

    val winStatusValues = listOf("胜局", "败局", "平局", "其它")
    var winStatusIndex by remember {
        mutableStateOf(0)
    }

    var select1open by remember {
        mutableStateOf(false)
    }

    var select2open by remember {
        mutableStateOf(false)
    }

    var year by remember {
        mutableStateOf("")
    }

    var month by remember {
        mutableStateOf("")
    }

    var day by remember {
        mutableStateOf("")
    }
    
    var notNumber by remember {
        mutableStateOf(false)
    }

    var opponentList by remember {
        mutableStateOf(listOf<String>())
    }

    var opponentName by remember {
        mutableStateOf("----")
    }

    LaunchedEffect(findMode) {
        if (findMode == "opponent") {
            opponentList = getOpponent()
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        if (show) {
            Dialog(onDismissRequest = notShowFindFactor) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .height((screenHeight / 3).dp)
                        .width((screenWidth * 0.75).dp)
                        .background(Color(0xFFF5F5F5))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp)
                    ) {
                        IconButton(onClick = notShowFindFactor) {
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
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = when (findMode) {
                                    "date" -> "按日期查询"
                                    "winStatus" -> "按胜负查询"
                                    "opponent" -> "按对手查询"
                                    else -> ""
                                },
                                color = Color.Black,
                                fontSize = 22.sp
                            )
                        }

                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                when (findMode) {
                                    "date" -> {
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceEvenly
                                            ) {
                                                TextField(
                                                    value = year,
                                                    onValueChange = {
                                                        year = it
                                                    },
                                                    label = {
                                                        Text("年")
                                                    },
                                                    singleLine = true,
                                                    modifier = Modifier
                                                        .width((screenWidth * 0.75 / 4).dp)
                                                )

                                                TextField(
                                                    value = month,
                                                    onValueChange = {
                                                        month = it
                                                    },
                                                    label = {
                                                        Text("月")
                                                    },
                                                    singleLine = true,
                                                    modifier = Modifier
                                                        .width((screenWidth * 0.75 / 4).dp)
                                                )

                                                TextField(
                                                    value = day,
                                                    onValueChange = {
                                                        day = it
                                                    },
                                                    label = {
                                                        Text("日")
                                                    },
                                                    singleLine = true,
                                                    modifier = Modifier
                                                        .width((screenWidth * 0.75 / 4).dp)
                                                )
                                            }

                                            if (notNumber) {
                                                Spacer(modifier = Modifier.height(16.dp))

                                                Text(
                                                    text = "请以数字形式正确输入年、月、日",
                                                    color = Color.Red,
                                                    fontSize = 14.sp
                                                )
                                            }

                                        }
                                    }
                                    "winStatus" -> {
                                        //select1
                                        Row(
                                            modifier = Modifier
                                                .border(1.dp, grey31)
                                                .padding(start = 16.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "查询对局类型: ${winStatusValues[winStatusIndex]}",
                                                color = Color.Black,
                                                fontSize = 18.sp
                                            )
                                            IconButton(onClick = {
                                                select1open = !select1open
                                            }, modifier = Modifier.padding(2.dp)) {
                                                Icon(
                                                    imageVector = Icons.Default.ExpandMore,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(28.dp)
                                                )
                                            }
                                        }
                                    }
                                    "opponent" -> {
                                        //select2
                                        Row(
                                            modifier = Modifier
                                                .width((screenWidth * 0.6).dp)
                                                .padding(vertical = 16.dp)
                                                .border(1.dp, grey31)
                                                .padding(start = 16.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row {
                                                Text(
                                                    text = "查询对手：",
                                                    color = Color.Black,
                                                    fontSize = 18.sp
                                                )

                                                Text(
                                                    text = opponentName,
                                                    color = Color.Red,
                                                    fontSize = 18.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }

                                            IconButton(onClick = {
                                                select2open = !select2open
                                            }, modifier = Modifier.padding(2.dp)) {
                                                Icon(
                                                    imageVector = Icons.Default.ExpandMore,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(28.dp)
                                                )
                                            }
                                        }
                                    }
                                    else -> {
                                        Text(
                                            text = "ERROR",
                                            fontSize = 24.sp,
                                            color = Color.Red
                                        )
                                    }
                                }
                            }
                            DropdownMenu(
                                expanded = select1open,
                                onDismissRequest = { select1open = false },
                                modifier = Modifier.width(100.dp),
                                offset = DpOffset(x = (screenWidth * 0.75 - 150).dp, y = 4.dp)
                            ) {
                                winStatusValues.forEachIndexed { index, item ->
                                    DropdownMenuItem(onClick = {
                                        winStatusIndex = index
                                        select1open = false
                                    }) {
                                        Text(
                                            text = item,
                                            color = Color.Black,
                                            fontSize = 18.sp
                                        )
                                    }
                                }
                            }

                            DropdownMenu(
                                expanded = select2open,
                                onDismissRequest = { select2open = false },
                                modifier = Modifier.width((screenWidth * 0.6).dp),
                                offset = DpOffset(x = (screenWidth * 0.075).dp, y = 2.dp)
                            ) {
                                opponentList.forEach {
                                    DropdownMenuItem(
                                        onClick = {
                                            opponentName = it
                                            select2open = false
                                        },
                                        enabled = it != "error" && it != "您没有任何对局记录"
                                    ) {
                                        Text(
                                            text = it,
                                            color = Color.Black,
                                            fontSize = 18.sp
                                        )
                                    }
                                }
                            }

                        }


                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            TextButton(onClick = {
                                //查询事件
                                when (findMode) {
                                    "date" -> {
                                        val yearIsNum = year.matches("[0-9]+".toRegex())
                                        val monthIsNum = month.matches("[0-9]+".toRegex())
                                        val dayIsNum = day.matches("[0-9]+".toRegex())
                                        notNumber = !(yearIsNum && monthIsNum && dayIsNum)
                                        if (!notNumber) {
                                            updateGoFind(true)
                                            updateFindFactorDateList(
                                                year.toInt(),
                                                month.toInt(),
                                                day.toInt()
                                            )
                                            notShowFindFactor()
                                            coroutineScope.launch {
                                                findHistoryDate()
                                            }
                                        }
                                    }
                                    "winStatus" -> {
                                        updateGoFind(true)
                                        updateFindFactorWinStatusIndex(winStatusIndex)
                                        notShowFindFactor()
                                        coroutineScope.launch {
                                            findHistoryWinStatus()
                                        }
                                    }
                                    "opponent" -> {
                                        if (opponentName != "----") {
                                            updateGoFind(true)
                                            updateFindFactorOpponent(opponentName)
                                            notShowFindFactor()
                                            coroutineScope.launch {
                                                findHistoryOpponent()
                                            }
                                        }
                                    }
                                    else -> Unit
                                }
                                select1open = false
                                select2open = false
                            }) {
                                Text(
                                    text = "查询",
                                    color = Color.Blue,
                                    fontSize = 18.sp
                                )
                            }
                        }
                    }
                }
            }
        }

    }
}