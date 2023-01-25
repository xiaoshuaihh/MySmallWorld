package com.example.mysmallworld.viewmodel

import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.mysmallworld.model.entity.*
import com.example.mysmallworld.model.service.GobangService
import com.google.android.exoplayer2.util.Log
import com.google.gson.Gson

class GobangBoardViewModelFactory(
    private val screenWidth: Int
): ViewModelProvider.NewInstanceFactory() {
    override fun <T: ViewModel> create(modelClass:Class<T>): T {
        return GobangBoardViewModel(screenWidth) as T
    }
}

class GobangBoardViewModel(
    screenWidth: Int
): ViewModel() {

    private val gobangService = GobangService.instance()

    //棋盘大小
    var lines by mutableStateOf(15)
        private set

    val lineStrokeWidth = 5f

    val boardColor: Color = Color.Gray

    //棋盘与手机边缘的绝对padding
    val paddingToSide = 4

    //单位格正方形边长
    val cellSideLength = (screenWidth - paddingToSide * 2) / lines

    var boardStatus by mutableStateOf(
        listOf(GobangPointEntity(0,0))
    )
        private set

    var gameStart by mutableStateOf(false)
        private set

    var localSaved by mutableStateOf(false)
        private set

    fun updateLocalSaved(new: Boolean) {
        localSaved = new
    }

    var showOutDialog by mutableStateOf(false)
        private set

    fun notShowOutDialog() {
        showOutDialog = !showOutDialog
    }

    var playerSide by mutableStateOf("")
        private set

    var AIside by mutableStateOf("")
        private set

    var logged by mutableStateOf(false)
        private set

    fun updateLogged(new: Boolean) {
        logged = new
    }

    var userName by mutableStateOf("")
        private set

    fun updateUserName(name: String) {
        userName = name
    }

    var AIName by mutableStateOf("初级AI")
        private set

    var blackPlayer by mutableStateOf("")
        private set

    var whitePlayer by mutableStateOf("")
        private set

    var whoseTurn by mutableStateOf("")
        private set

    fun updateWhoseTurn(new: String) {
        whoseTurn = new
    }

    fun updateAllInfo(vm: GobangBoardViewModel) {
        gameStart = vm.gameStart
        playerSide = vm.playerSide
        AIside = vm.AIside
        AIName = vm.AIName
        blackPlayer = vm.blackPlayer
        whitePlayer = vm.whitePlayer
        whoseTurn = vm.whoseTurn
        lastChess = vm.lastChess
        for (i in 0 until lines * lines) {
            boardStatus[i].status = vm.boardStatus[i].status
            boardStatus[i].step = vm.boardStatus[i].step
        }
    }

    /**
     * 游戏开始
     *
     */
    fun start(_playerSide: String) {
        playerSide = _playerSide
        when (_playerSide) {
            "black" -> {
                AIside = "white"
                blackPlayer = userName
                whitePlayer = AIName
            }
            "white" -> {
                AIside = "black"
                whitePlayer = userName
                blackPlayer = AIName
            }
            else -> Unit
        }

        whoseTurn = "black"
        gameStart = true
    }

    /**
     * 一方落子后轮到另一方
     *
     */
    fun nextTurn() {
        when (whoseTurn) {
            "black" -> {
                whoseTurn = "white"
            }
            "white" -> {
                whoseTurn = "black"
            }
            else -> {
                Log.d("ERROR","error turn color")
            }
        }
    }

    /**
     * 更新棋盘状态
     *
     */
    fun updateBoardStatus(newBoardStatus: List<GobangPointEntity>) {
        boardStatus = newBoardStatus
    }

    var lastChess by mutableStateOf(GobangPointEntity(0,0))
        private set

    /**
     * 更新上一子状态
     *
     */
    fun updateLastChess(newLastChess: GobangPointEntity) {
        lastChess = newLastChess
    }

    var winStatus by mutableStateOf(0)
        private set

    /**
     * 更新获胜状态
     *
     */
    fun updateWinStatus(newStatus: Int) {
        winStatus = newStatus
    }

    var winChess by mutableStateOf(
        GobangQuintuple()
    )
        private set

    /**
     * 更新获胜棋子
     *
     */
    fun updateWinChess(winQuintuple: GobangQuintuple) {
        winChess = winQuintuple
    }

    var replaying by mutableStateOf(false)
        private set

    /**
     * 复盘棋局
     *
     */
    fun replay() {
        replaying = true
    }

    /**
     * 初始化
     *
     */
    private fun init() {
        val boardStatus = mutableListOf<GobangPointEntity>()

        for (x in 1..lines) {
            for (y in 1..lines) {
                boardStatus.add(GobangPointEntity(x, y))
            }
        }

        updateBoardStatus(boardStatus)
    }

    /**
     * 再来一局
     *
     */
    fun reset() {
        init()
        updateWinStatus(0)
        updateWinChess(GobangQuintuple())
        saved = false
        replaying = false
        gameStart = false
    }

    init {
        //棋盘状态初始化
        init()
    }

    //以下是储存历史棋局
    //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++

    //将棋盘的Offset删去
    private fun boardSavable(
        board: List<GobangPointEntity>
    ): List<GobangPointEntityPost> {
        val postBoard = mutableListOf<GobangPointEntityPost>()
        for (item in board) {
            val postItem = GobangPointEntityPost(
                item.x,
                item.y,
                item.status,
                item.step
            )
            postBoard.add(postItem)
        }
        return postBoard
    }

    var saved by mutableStateOf(false)
        private set

    var saving by mutableStateOf(false)
        private set

    /**
     * 保存棋局
     *
     */
    suspend fun save() {
        if (!logged) {
            return
        }
        saving = true
        val gobangSaveToHistory = GobangSaveToHistory(
            userName = userName,
            playerSide = playerSide,
            secondPlayer = AIName,
            blackPlayer = blackPlayer,
            whitePlayer = whitePlayer,
            winStatus = winStatus,
            board = boardSavable(boardStatus)
        )
        val res = gobangService.saveToHistory(gobangSaveToHistory)
        if (res.code == 0) {
            Log.i("====","保存成功")
            saving = false
            saved = true
        } else {
            Log.i("====","保存失败")
            saving = false
        }
    }

    //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++

    //以下是五元组算法
    //==================================================================

    //将一维数组转变成二维数组
    private fun changeToTwoDimensional(
        board: List<GobangPointEntity>
    ): List<List<GobangPointEntity>> {
        val TwoDimensionalBoard: MutableList<MutableList<GobangPointEntity>> = mutableListOf()

        for (x in 1..lines) {
            val SecondDimensionalBoard: MutableList<GobangPointEntity> = mutableListOf()
            for (y in 1..lines) {
                val item = board[(x-1)*lines+y-1]
                SecondDimensionalBoard.add(item)
            }
            TwoDimensionalBoard.add(SecondDimensionalBoard)
        }

        return TwoDimensionalBoard
    }

    //将棋盘横纵颠倒
    private fun transposeVertical(
        board: List<List<GobangPointEntity>>
    ): List<List<GobangPointEntity>> {
        val newBoard: MutableList<MutableList<GobangPointEntity>> = mutableListOf()
        for (x in 0 until lines) {
            val SecondBoard = mutableListOf<GobangPointEntity>()
            for (y in 0 until lines) {
                SecondBoard.add(board[y][x])
            }
            newBoard.add(SecondBoard)
        }

        return newBoard
    }

    //将棋盘镜像对称
    private fun symmetry(
        board: List<List<GobangPointEntity>>
    ): List<List<GobangPointEntity>> {
        val newBoard: MutableList<MutableList<GobangPointEntity>> = mutableListOf()
        for (x in 0 until lines) {
            val SecondBoard = mutableListOf<GobangPointEntity>()
            for (y in 0 until lines) {
                SecondBoard.add(board[x][lines - y - 1])
            }
            newBoard.add(SecondBoard)
        }

        return newBoard
    }

    //将棋盘转化为y=x向
    private fun transposeOrthorhombic(
        board: List<List<GobangPointEntity>>
    ): List<List<GobangPointEntity>> {
        val newBoard: MutableList<MutableList<GobangPointEntity>> = mutableListOf()
        for (i in 0 until lines) {
            val SecondBoard = mutableListOf<GobangPointEntity>()
            for (j in 0..i) {
                SecondBoard.add(board[i-j][j])
            }
            newBoard.add(SecondBoard)
        }
        for (i in lines until 2*lines-1) {
            val SecondBoard = mutableListOf<GobangPointEntity>()
            for (j in 0 until 2*lines-i-1) {
                SecondBoard.add(board[lines-j-1][i-lines+j+1])
            }
            newBoard.add(SecondBoard)
        }

        return newBoard
    }

    //将棋盘转化为y=-x向
    private fun transposeInverseSkew(
        board: List<List<GobangPointEntity>>
    ): List<List<GobangPointEntity>> {
        return transposeOrthorhombic(symmetry(board))
    }


    //竖列五元组
    private fun verticalQuintuple(
        board: List<List<GobangPointEntity>>
    ): MutableList<GobangQuintuple> {
        var orderNumber = 0
        val Quintuple = mutableListOf<GobangQuintuple>()
        for (x in 1..lines) {
            for (i in 1..lines - 4) {
                val newTuple = GobangQuintuple(
                    region = "vertical",
                    id = orderNumber,
                    quintuple = board[x-1].subList(i-1,i+4)
                )
                Quintuple.add(newTuple)
                orderNumber ++
            }
        }

        return Quintuple
    }

    //横行五元组
    private fun horizontalQuintuple(
        b: List<List<GobangPointEntity>>
    ): MutableList<GobangQuintuple> {
        val board = transposeVertical(b)
        var orderNumber = 0
        val Quintuple = mutableListOf<GobangQuintuple>()
        for (x in 1..lines) {
            for (i in 1..lines - 4) {
                val newTuple = GobangQuintuple(
                    region = "horizontal",
                    id = orderNumber,
                    quintuple = board[x-1].subList(i-1,i+4)
                )
                Quintuple.add(newTuple)
                orderNumber ++
            }
        }

        return Quintuple
    }

    //y=x五元组
    private fun orthorhombicQuintuple(
        b: List<List<GobangPointEntity>>
    ): MutableList<GobangQuintuple> {
        val board = transposeOrthorhombic(b)
        var orderNumber = 0
        val Quintuple = mutableListOf<GobangQuintuple>()
        for (line in board) {
            val l = line.size
            if (l >= 5) {
                for (i in 0 until l-4) {
                    val newTuple = GobangQuintuple(
                        region = "orthorhombic",
                        id = orderNumber,
                        quintuple = line.subList(i,i+5)
                    )
                    Quintuple.add(newTuple)
                    orderNumber ++
                }
            }
        }

        return Quintuple
    }

    //y=-x五元组
    private fun inverseSkewQuintuple(
        b: List<List<GobangPointEntity>>
    ): MutableList<GobangQuintuple> {
        val board = transposeInverseSkew(b)
        var orderNumber = 0
        val Quintuple = mutableListOf<GobangQuintuple>()
        for (line in board) {
            val l = line.size
            if (l >= 5) {
                for (i in 0 until l-4) {
                    val newTuple = GobangQuintuple(
                        region = "inverseSkew",
                        id = orderNumber,
                        quintuple = line.subList(i,i+5)
                    )
                    Quintuple.add(newTuple)
                    orderNumber ++
                }
            }
        }

        return Quintuple
    }

    //得到五元组列表 -> 传入一维数组
    private fun quintupleList(
        b: List<GobangPointEntity>
    ): List<GobangQuintuple> {
        val board = changeToTwoDimensional(b)
        val Quintuple = mutableListOf<GobangQuintuple>()
        Quintuple.addAll(horizontalQuintuple(board))
        Quintuple.addAll(verticalQuintuple(board))
        Quintuple.addAll(orthorhombicQuintuple(board))
        Quintuple.addAll(inverseSkewQuintuple(board))

        return Quintuple
    }

    //==================================================================

    //输赢检测 -> 传入一维数组
    fun checkGobangWin(
        board: List<GobangPointEntity>
    ) {
        val quintupleList = quintupleList(board)
        for (quintuple in quintupleList) {
            val statusList = mutableListOf<Int>()
            for (item in quintuple.quintuple!!) {
                statusList.add(item.status)
            }
            when (statusList) {
                mutableListOf(1,1,1,1,1) -> {
                    whoseTurn = ""
                    updateWinChess(quintuple)
                    updateWinStatus(1)
                    updateLastChess(GobangPointEntity(0,0))
                }
                mutableListOf(2,2,2,2,2) -> {
                    whoseTurn = ""
                    updateWinChess(quintuple)
                    updateWinStatus(2)
                    updateLastChess(GobangPointEntity(0,0))
                }
                else -> Unit
            }
        }
    }

    //初级贪心算法 均传入一维数组
    //-----------------------------------------------------------------

    //数据
    //+++++++++++++++++++++++++++++++++++++++++++++++++++++++
    private data class defense(
        //活1
        val live_1: Int = 40,
        //眠2
        val sleep_2: Int = 60,
        //活2
        val live_2: Int = 200,
        //眠3
        val sleep_3: Int = 240,
        //活3
        val live_3: Int = 1000,
        val live_3_high: Int = 1500,
        //眠4、活4
        val sleep_live_4: Int = 4000
    )

    private data class attack(
        //活1
        val live_1: Int = 20,
        //眠2
        val sleep_2: Int = 30,
        //活2
        val live_2: Int = 100,
        //眠3
        val sleep_3: Int = 120,
        //活3
        val live_3: Int = 500,
        //眠4、活4
        val sleep_live_4: Int = 1000,
        //5
        val sleep_live_5: Int = 10000
    )
    //+++++++++++++++++++++++++++++++++++++++++++++++++++++++

    //找出一个点相关的所有五元组
    private fun findRelativeQuintuple(
        board: List<GobangPointEntity>,
        //二元列表: 0 -> x ; 1 -> y
        position: List<Int>
    ): List<GobangQuintuple> {
        val relativeQuintuple: MutableList<GobangQuintuple> = mutableListOf()
        val quintupleList = quintupleList(board)
        for (quintuple in quintupleList) {
            for (point in quintuple.quintuple!!) {
                if (point.x == position[0] && point.y == position[1]) {
                    relativeQuintuple.add(quintuple)
                }
            }
        }
        return relativeQuintuple
    }

    //对五元组进行威胁检测（防守）
    private fun quintupleThreatDetectionDefense(
        quintuple: GobangQuintuple,
        playerSide: String
    ): Int {
        var threatPoint = 1
        val valueList = mutableListOf<String>()
        for (point in quintuple.quintuple!!) {
            val value = point.status.toString()
            valueList.add(value)
        }
        val valueString = valueList.joinToString("")
        when (playerSide) {
            "black" -> {
                threatPoint = when {
                    //眠4、活4
                    Regex("01111|11110|11101|10111|11011").containsMatchIn(valueString) -> {
                        defense().sleep_live_4
                    }
                    //活3
                    Regex("01110").containsMatchIn(valueString) -> {
                        defense().live_3_high
                    }
                    Regex("01011|01101|10110|11010").containsMatchIn(valueString) -> {
                        defense().live_3
                    }
                    //眠3
                    Regex("1110|0111|1011|1101").containsMatchIn(valueString) -> {
                        defense().sleep_3
                    }
                    //活2
                    Regex("0110|01010").containsMatchIn(valueString) -> {
                        defense().live_2
                    }
                    //眠2
                    Regex("2110|0112|0101|1010").containsMatchIn(valueString) -> {
                        defense().sleep_2
                    }
                    //活1
                    Regex("010").containsMatchIn(valueString) -> {
                        defense().live_1
                    }
                    else -> 1
                }
            }
            "white" -> {
                threatPoint = when {
                    //眠4、活4
                    Regex("02222|22220|22202|20222|22022").containsMatchIn(valueString) -> {
                        defense().sleep_live_4
                    }
                    //活3
                    Regex("02220").containsMatchIn(valueString) -> {
                        defense().live_3_high
                    }
                    Regex("02022|02202|20220|22020").containsMatchIn(valueString) -> {
                        defense().live_3
                    }
                    //眠3
                    Regex("2220|0222|2022|2202").containsMatchIn(valueString) -> {
                        defense().sleep_3
                    }
                    //活2
                    Regex("0220|02020").containsMatchIn(valueString) -> {
                        defense().live_2
                    }
                    //眠2
                    Regex("1220|0221|0202|2020").containsMatchIn(valueString) -> {
                        defense().sleep_2
                    }
                    //活1
                    Regex("020").containsMatchIn(valueString) -> {
                        defense().live_1
                    }
                    else -> 1
                }
            }
            else -> {
                Log.d("ERROR","error color!")
            }
        }

        return threatPoint
    }


    //对五元组进行威胁检测（进攻）
    private fun quintupleThreatDetectionAttack(
        quintuple: GobangQuintuple,
        playerSide: String
    ): Int {
        var threatPoint = 1
        val valueList = mutableListOf<String>()
        for (point in quintuple.quintuple!!) {
            val value = point.status.toString()
            valueList.add(value)
        }
        val valueString = valueList.joinToString("")
        when (playerSide) {
            "white" -> {
                threatPoint = when {
                    //5
                    valueString == "11111" -> {
                        attack().sleep_live_5
                    }
                    //眠4、活4
                    Regex("01111|11110|11101|10111|11011").containsMatchIn(valueString) -> {
                        attack().sleep_live_4
                    }
                    //活3
                    Regex("01110").containsMatchIn(valueString) -> {
                        attack().live_3
                    }
                    //眠3
                    Regex("1110|0111|1011|1101").containsMatchIn(valueString) -> {
                        attack().sleep_3
                    }
                    //活2
                    Regex("0110|01010").containsMatchIn(valueString) -> {
                        attack().live_2
                    }
                    //眠2
                    Regex("2110|0112|0101|1010").containsMatchIn(valueString) -> {
                        attack().sleep_2
                    }
                    //活1
                    Regex("010").containsMatchIn(valueString) -> {
                        attack().live_1
                    }
                    else -> 1
                }
            }
            "black" -> {
                threatPoint = when {
                    //5
                    valueString == "22222" -> {
                        attack().sleep_live_5
                    }
                    //眠4、活4
                    Regex("02222|22220|22202|20222|22022").containsMatchIn(valueString) -> {
                        attack().sleep_live_4
                    }
                    //活3
                    Regex("02220").containsMatchIn(valueString) -> {
                        500
                    }
                    //眠3
                    Regex("2220|0222|2022|2202").containsMatchIn(valueString) -> {
                        attack().sleep_3
                    }
                    //活2
                    Regex("0220|02020").containsMatchIn(valueString) -> {
                        attack().live_2
                    }
                    //眠2
                    Regex("1220|0221|0202|2020").containsMatchIn(valueString) -> {
                        attack().sleep_2
                    }
                    //活1
                    Regex("020").containsMatchIn(valueString) -> {
                        attack().live_1
                    }
                    else -> 1
                }
            }
            else -> {
                Log.d("ERROR","error color!")
            }
        }

        return threatPoint
    }

    //对目前局面每个空点进行威胁检测（防守）
    private fun chessboardThreatDetectionDefense(
        b: List<GobangPointEntity>,
        playerSide: String
    ): List<GobangPointThreat> {
        val threatBoard = mutableListOf<GobangPointThreat>()
        val board = changeToTwoDimensional(b)
        for (x in 1..lines) {
            for (y in 1..lines) {
                if (board[x-1][y-1].status == 0) {
                    var threat = 0
                    val relativeQuintuple = findRelativeQuintuple(b, listOf(x, y))
                    for (quintuple in relativeQuintuple) {
                        threat += quintupleThreatDetectionDefense(quintuple, playerSide)
                    }
                    val pointThreat = GobangPointThreat(
                        x = x,
                        y = y,
                        threatDefense = threat
                    )
                    threatBoard.add(pointThreat)
                }
            }
        }

        return threatBoard
    }

    //对目前局面每个空点进行假设性威胁检测（进攻）
    private fun chessboardThreatDetectionAttack(
        b: List<GobangPointEntity>,
        playerSide: String,
        threatBoard: List<GobangPointThreat>
    ): List<GobangPointThreat> {
        val mySide = when (playerSide) {
            "black" -> 2
            "white" -> 1
            else -> 0
        }

        for (x in 1..lines) {
            for (y in 1..lines) {
                val clone_b = mutableListOf<GobangPointEntity>()
                b.forEach {
                    clone_b.add(it.clone())
                }
                val board = changeToTwoDimensional(clone_b)
                if (board[x-1][y-1].status == 0) {
                    board[x-1][y-1].status = mySide
                    var threatAttack = 0
                    val relativeQuintuple = findRelativeQuintuple(clone_b, listOf(x, y))
                    for (quintuple in relativeQuintuple) {
                        threatAttack += quintupleThreatDetectionAttack(quintuple, playerSide)
                    }
                    for (point in threatBoard) {
                        if (point.x == x && point.y == y) {
                            point.threatAttack = threatAttack
                            point.score = point.threatAttack + point.threatDefense
                        }
                    }
                }
            }
        }

        return threatBoard
    }

    //判断落子位置
    fun dropPosition(
        board: List<GobangPointEntity>,
        playerSide: String
    ): List<Int> {
        val threatBoard = chessboardThreatDetectionAttack(
            b = board,
            playerSide = playerSide,
            threatBoard = chessboardThreatDetectionDefense(board, playerSide)
        )
        val sortedThreatBoard = threatBoard.sortedByDescending { pointThreat ->
            pointThreat.score
        }
        val bestPosition = sortedThreatBoard[0]
        Log.d("====","bestPosition: $bestPosition")

        return listOf(bestPosition.x, bestPosition.y)
    }

    //-----------------------------------------------------------------
}

