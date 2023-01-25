package com.example.mysmallworld.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.mysmallworld.model.entity.GobangHistoryItem
import com.example.mysmallworld.model.entity.GobangPointEntityPost
import com.example.mysmallworld.model.service.GobangService
import com.google.android.exoplayer2.util.Log

class MineGobangHistoryViewModel(): ViewModel() {

    private val server = GobangService.instance()

    var goFind by mutableStateOf(false)
        private set

    fun updateGoFind(new: Boolean) {
        goFind = new
    }

    var findMode by mutableStateOf("all")
        private set

    fun updateFindMode(mode: String) {
        findMode = mode
    }

    var nowMode by mutableStateOf("all")
        private set

    var showFindFactor by mutableStateOf(false)
        private set

    var findFactorWinStatusIndex by mutableStateOf(-1)
        private set

    fun updateFindFactorWinStatusIndex(new: Int) {
        findFactorWinStatusIndex = new
    }

    var findFactorDateList by mutableStateOf(listOf<Int>())
        private set

    fun updateFindFactorDateList(year: Int, month: Int, day: Int) {
        findFactorDateList = listOf(year, month, day)
    }

    var findFactorOpponent by mutableStateOf("")
        private set

    fun updateFindFactorOpponent(new: String) {
        findFactorOpponent = new
    }

    fun notShowFindFactor() {
        showFindFactor = !showFindFactor
    }

    var userName by mutableStateOf("")
        private set

    fun updateUserName(newName: String) {
        userName = newName
    }

    var foundHistory by mutableStateOf(false)
        private set

    var findingHistory by mutableStateOf(false)
        private set

    var historyGameList by mutableStateOf(
        listOf<GobangHistoryItem>()
    )
        private set

    /**
     * 查询历史记录 全部
     *
     */
    suspend fun findHistoryAll() {
        findingHistory = true
        if (userName == "") {
            findingHistory = false
            Log.i("====","未登录 无法查询历史棋局")
            return
        }
        val res = server.findHistoryAll(userName)
        when (res.code) {
            0 -> {
                //成功
                foundHistory = res.found
                nowMode = "all"
                Log.i("====","found: ${res.found}")
                if (res.found) {
                    historyGameList = res.list!!
                }
            }
            else -> {
                //失败
                Log.i("====","ERROR FOUND")
            }
        }
        findingHistory = false
    }

    /**
     * 查询历史记录 胜负
     *
     */
    suspend fun findHistoryWinStatus() {
        findingHistory = true
        if (userName == "") {
            findingHistory = false
            Log.i("====","未登录 无法查询历史棋局")
            return
        }
        if (findFactorWinStatusIndex == -1) {
            findingHistory = false
            return
        }
        val res = server.findHistoryWinStatus(userName, findFactorWinStatusIndex)
        when (res.code) {
            0 -> {
                //成功
                foundHistory = res.found
                nowMode = "winStatus"
                Log.i("====","found: ${res.found}")
                historyGameList = if (res.found) {
                    res.list!!
                } else {
                    listOf()
                }
            }
            else -> {
                //失败
                Log.i("====","ERROR FOUND")
            }
        }
        findingHistory = false
    }

    /**
     * 查询历史记录 日期
     *
     */
    suspend fun findHistoryDate() {
        findingHistory = true
        if (userName == "") {
            findingHistory = false
            Log.i("====","未登录 无法查询历史棋局")
            return
        }
        val res = server.findHistoryDate(
            userName,
            findFactorDateList[0],
            findFactorDateList[1],
            findFactorDateList[2]
        )
        when (res.code) {
            0 -> {
                //成功
                foundHistory = res.found
                nowMode = "date"
                Log.i("====","found: ${res.found}")
                historyGameList = if (res.found) {
                    res.list!!
                } else {
                    listOf()
                }
            }
            else -> {
                //失败
                Log.i("====","ERROR FOUND")
            }
        }
        findingHistory = false
    }

    /**
     * 得到所有对手
     *
     */
    suspend fun getOpponent(): List<String> {
        if (userName == "") {
            Log.i("====","未登录")
            return listOf("您未登录")
        }
        val res = server.getOpponent(userName)
        when (res.code) {
            0 -> {
                //成功
                return res.opponents
            }
            1 -> {
                //没有对局记录
                return listOf("您没有任何对局记录")
            }
            else -> {
                //失败
                Log.i("====","ERROR FOUND")
            }
        }
        return listOf("error")
    }

    /**
     * 查询历史记录 日期
     *
     */
    suspend fun findHistoryOpponent() {
        findingHistory = true
        if (userName == "") {
            findingHistory = false
            Log.i("====","未登录 无法查询历史棋局")
            return
        }
        val res = server.findHistoryOpponent(userName, findFactorOpponent)
        when (res.code) {
            0 -> {
                //成功
                foundHistory = res.found
                nowMode = "opponent"
                Log.i("====","found: ${res.found}")
                historyGameList = if (res.found) {
                    res.list!!
                } else {
                    listOf()
                }
            }
            else -> {
                //失败
                Log.i("====","ERROR FOUND")
            }
        }
        findingHistory = false
    }

}