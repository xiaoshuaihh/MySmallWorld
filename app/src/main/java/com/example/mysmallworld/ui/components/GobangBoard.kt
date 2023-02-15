package com.example.mysmallworld.ui.components


import android.util.Log
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.mysmallworld.R
import com.example.mysmallworld.model.entity.GobangPointEntity
import com.example.mysmallworld.model.entity.GobangPointEntityPost
import com.example.mysmallworld.model.entity.GobangQuintuple
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.reflect.KFunction1

@Composable
fun GobangBoard(
    //mode: AI / Replay / PVP
    mode: String,
    //棋盘大小：15*15
    lines: Int,
    lineStrokeWidth: Float,
    boardColor: Color,
    //棋盘与手机边缘的绝对padding(dp)
    paddingToSide: Int,
    //单位格正方形边长(dp),
    cellSideLength: Int,

    boardStatus: List<GobangPointEntity>,
    winStatus: Int,
    checkGobangWin: (List<GobangPointEntity>) -> Unit,
    gameStart: Boolean,
    playerSide: String,
    AIside: String,
    dropPosition: (List<GobangPointEntity>, String) -> List<Int>,
    whoseTurn: String,
    nextTurn: () -> Unit,
    winChess: GobangQuintuple,
    lastChess: GobangPointEntity,
    updateLastChess: (GobangPointEntity) -> Unit,

    sortedByStepBoard: List<GobangPointEntityPost>? = null,
    replayStep: Int = -1,
    updateWhoseTurn: (String) -> Unit,
    updateWinStatus: (Int) -> Unit,
    updateWinChess: (GobangQuintuple) -> Unit,

    updateLocalSaved: (Boolean) -> Unit = {}
) {
    //TODO 目前只有AI对战模式 和 回放

    var blackChessBitmap: ImageBitmap
    var whiteChessBitmap: ImageBitmap
    with(LocalContext.current) {
        blackChessBitmap = ImageBitmap.imageResource(id = R.drawable.black_chess)
        whiteChessBitmap = ImageBitmap.imageResource(id = R.drawable.white_chess)
    }

    val coroutineScope = rememberCoroutineScope()

    //屏幕宽度(dp)
    val screenWidth = LocalConfiguration.current.screenWidthDp

    with(LocalDensity.current) {
        LaunchedEffect(gameStart) {
            Log.d("====","update offset!")
            //格点
            for (x in 1..lines) {
                val xPx = (paddingToSide + (x - 1) * cellSideLength).dp.toPx()
                for (y in 1..lines) {
                    val yPx = (paddingToSide + (y - 1) * cellSideLength).dp.toPx()
                    boardStatus[(x-1)*lines+y-1].offset = Offset(xPx,yPx)
                }
            }
        }
    }

    var clickTimes by remember {
        mutableStateOf(0)
    }

    LaunchedEffect(Unit) {
        val sortedByStepBoardDescending = boardStatus.sortedByDescending {
            it.step
        }

        clickTimes = sortedByStepBoardDescending[0].step
    }

    LaunchedEffect(winStatus) {
        Log.d("=====", "winStatus: $winStatus")

        when (winStatus) {
            1 -> {
                Log.d("====", "Black Win!")
                clickTimes = 0
            }
            2 -> {
                Log.d("====", "White Win!")
                clickTimes = 0
            }
            else -> Unit
        }

        if (mode == "AI" && winStatus != 0) {
            updateLocalSaved(false)
        }
    }

    fun AIDropPoint() {
        val position = dropPosition(boardStatus, playerSide)
        for (item in boardStatus) {
            if (item.x == position[0] && item.y == position[1]) {
                clickTimes ++
                item.status = when (whoseTurn) {
                    "black" -> 1
                    "white" -> 2
                    else -> 0
                }
                item.step = clickTimes
                Log.d("====", "AI 棋子已放置: x:${item.x} y:${item.y}")

                nextTurn()
                updateLastChess(item)

                checkGobangWin(boardStatus)
            }
        }
    }

    LaunchedEffect(whoseTurn) {
        if (whoseTurn != "") {
            Log.d("====","It's $whoseTurn's turn")
            if (whoseTurn == AIside && mode == "AI") {
                AIDropPoint()
            }
        }
    }

    //Replay
    //==============================================================================================

    fun replayStepDown(replayStep: Int) {
        val replayPoint = sortedByStepBoard?.get(replayStep)
        for (point in boardStatus) {
            if (replayPoint != null) {
                if ((point.x == replayPoint.x) && (point.y == replayPoint.y)) {
                    point.status = 0
                    point.step = 0

                    updateWinStatus(0)
                    updateWinChess(GobangQuintuple())
                }
            }
        }
    }

    LaunchedEffect(replayStep) {
        if (mode == "Replay") {
            val nextValue = (replayStep + 1) % 2
            val nextChess = if (nextValue == 0) "black" else "white"
            if (replayStep >= 0) {
                val replayPoint = sortedByStepBoard?.get(replayStep)
                for (point in boardStatus) {
                    if (replayPoint != null) {
                        if ((point.x == replayPoint.x) && (point.y == replayPoint.y)) {
                            if (point.step != replayPoint.step) {
                                point.status = replayPoint.status
                                point.step = replayPoint.step

                                checkGobangWin(boardStatus)
                            } else {
                                replayStepDown(replayStep+1)
                            }
                            updateLastChess(point)
                        }
                    }
                }
            }
            if (replayStep == -1) {
                for (point in boardStatus) {
                    point.status = 0
                    point.step = 0
                }
                updateLastChess(GobangPointEntity(0,0))
            }
            updateWhoseTurn(nextChess)
        }

    }

    LaunchedEffect(winStatus) {
        if (mode == "Replay" && winStatus != 0) {
            updateLastChess(GobangPointEntity(0,0))
            updateWhoseTurn("")
        }
    }

    //==============================================================================================

    Canvas(
        modifier = Modifier
            .size(screenWidth.dp)
            .pointerInput(keys = arrayOf(winStatus, gameStart, whoseTurn)) {
                coroutineScope.launch {
                    detectTapGestures(
                        onTap = {
                            Log.i("====", "onTap: $it")
                            //放置棋子
                            if (winStatus == 0 && gameStart && whoseTurn == playerSide && mode == "AI") {
                                for (item in boardStatus) {
                                    val left = item.offset.x
                                    val right = left + cellSideLength.dp.toPx()
                                    val top = item.offset.y
                                    val bottom = top + cellSideLength.dp.toPx()
                                    val clicked: Boolean =
                                        it.x in left..right && it.y in top..bottom
                                    if (item.status == 0 && clicked) {
                                        clickTimes++
                                        item.status = when (whoseTurn) {
                                            "black" -> 1
                                            "white" -> 2
                                            else -> 0
                                        }
                                        item.step = clickTimes
                                        Log.d("====", "玩家 棋子已放置: x:${item.x} y:${item.y}")

                                        nextTurn()
                                        updateLastChess(item)

                                        checkGobangWin(boardStatus)
                                    }
                                }
                            }
                        }
                    )
                }
            }
    ) {

        //棋盘横线
        for (i in 1..lines) {
            drawLine(
                color = boardColor,
                start = Offset(
                    x = (paddingToSide + cellSideLength / 2).dp.toPx(),
                    y = (paddingToSide + i * cellSideLength - cellSideLength / 2).dp.toPx()
                ),
                end = Offset(
                    x = (paddingToSide + lines * cellSideLength - cellSideLength / 2).dp.toPx(),
                    y = (paddingToSide + i * cellSideLength - cellSideLength / 2).dp.toPx()
                ),
                strokeWidth = lineStrokeWidth
            )
        }

        //棋盘竖线
        for (i in 1..lines) {
            drawLine(
                color = boardColor,
                start = Offset(
                    x = (paddingToSide + i * cellSideLength - cellSideLength / 2).dp.toPx(),
                    y = (paddingToSide + cellSideLength / 2).dp.toPx()
                ),
                end = Offset(
                    x = (paddingToSide + i * cellSideLength - cellSideLength / 2).dp.toPx(),
                    y = (paddingToSide + lines * cellSideLength - cellSideLength / 2).dp.toPx()
                ),
                strokeWidth = lineStrokeWidth
            )
        }

        //格点
        val pointsList = mutableListOf<Offset>()

        for (x in 1..lines) {
            val xPx = (paddingToSide + (x - 0.5) * cellSideLength).dp.toPx()
            for (y in 1..lines) {
                val yPx = (paddingToSide + (y - 0.5) * cellSideLength).dp.toPx()
                val condition1 = x == 4 && y == 4
                val condition2 = x == 4 && y == 12
                val condition3 = x == 12 && y == 4
                val condition4 = x == 12 && y == 12
                val condition5 = x == 8 && y == 8
                val condition = condition1 || condition2 || condition3 || condition4 || condition5
                if (condition) {
                    pointsList.add(Offset(xPx,yPx))
                }
            }
        }
        pointsList.forEach {
            drawCircle(
                color = Color.Black,
                radius = 7.5f,
                center = it
            )
        }


        //绘制棋子
        drawChess(
            boardStatus,
            blackChessBitmap,
            whiteChessBitmap,
            cellSideLength,
            lines
        )

        //获胜棋子提示
        drawWinChess(
            winStatus,
            winChess,
            cellSideLength,
            padding = 0.5f
        )

        //上一步棋子提示
        drawLastChess(
            lastChess,
            cellSideLength,
            padding = 0.5f
        )

    }

}

private fun DrawScope.drawChess(
    boardStatus: List<GobangPointEntity>,
    blackChessBitmap: ImageBitmap,
    whiteChessBitmap: ImageBitmap,
    chessSize: Int,
    lines: Int = 15
) {
    drawIntoCanvas { canvas ->
        canvas.withSave {
            for (x in 1..lines) {
                for (y in 1..lines) {
                    val offset = IntOffset(
                        x = boardStatus[(x-1)*lines+y-1].offset.x.roundToInt(),
                        y = boardStatus[(x-1)*lines+y-1].offset.y.roundToInt()
                    )
                    val chessImage = when (boardStatus[(x-1)*lines+y-1].status) {
                        1 -> blackChessBitmap
                        2 -> whiteChessBitmap
                        else -> null
                    }
                    chessImage?.let {
                        canvas.drawImageRect(
                            it,
                            dstOffset = offset,
                            dstSize = IntSize(
                                chessSize.dp.toPx().roundToInt(),
                                chessSize.dp.toPx().roundToInt()
                            ),
                            paint = Paint()
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawWinChess(
    winStatus: Int,
    winChess: GobangQuintuple,
    chessSize: Int,
    padding: Float
) {

    val paint = Paint()
    paint.color = Color.Red
    paint.style = PaintingStyle.Stroke
    paint.strokeWidth = 5f

    val chessSizePx = chessSize.dp.toPx()

    val paddingPx = padding.dp.toPx()

    val radius = (chessSizePx - (paddingPx * 2)) / 2

    drawIntoCanvas { canvas ->
        canvas.withSave {
            if (winStatus != 0) {
                val winChesses = winChess.quintuple
                if (winChesses != null) {
                    for (point in winChesses) {
                        val offset = Offset(
                            x = point.offset.x + chessSizePx / 2,
                            y = point.offset.y + chessSizePx / 2
                        )

                        canvas.drawCircle(
                            center = offset,
                            radius = radius,
                            paint = paint
                        )
                    }
                }
            }
        }
    }

}

private fun DrawScope.drawLastChess(
    lastChess: GobangPointEntity,
    chessSize: Int,
    padding: Float
) {

    val paint = Paint()
    paint.color = Color.Yellow
    paint.style = PaintingStyle.Stroke
    paint.strokeWidth = 5f

    val chessSizePx = chessSize.dp.toPx()

    val paddingPx = padding.dp.toPx()

    val radius = (chessSizePx - (paddingPx * 2)) / 2

    drawIntoCanvas { canvas ->
        canvas.withSave {
            if (lastChess.status != 0 && lastChess.step != 0) {
                val offset = Offset(
                    x = lastChess.offset.x + chessSizePx / 2,
                    y = lastChess.offset.y + chessSizePx / 2
                )

                canvas.drawCircle(
                    center = offset,
                    radius = radius,
                    paint = paint
                )
            }
        }
    }
}
