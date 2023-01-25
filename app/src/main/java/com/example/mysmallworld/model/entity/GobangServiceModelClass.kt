package com.example.mysmallworld.model.entity

import com.google.gson.annotations.SerializedName

data class GobangSaveToHistory(
    val userName: String,
    val playerSide: String,
    val secondPlayer: String,
    val blackPlayer: String,
    val whitePlayer: String,
    val winStatus: Int,
    val board: List<GobangPointEntityPost>
)

data class GobangHistoryItem(
    @SerializedName("time") val time: String,
    @SerializedName("winStatus") val winStatus: Int,
    @SerializedName("winnerSide") val winnerSide: String,
    @SerializedName("board") val board: List<GobangPointEntityPost>,
    @SerializedName("blackPlayer") val blackPlayer: String,
    @SerializedName("whitePlayer") val whitePlayer: String,
    @SerializedName("secondPlayer") val secondPlayer: String,
    @SerializedName("userWin") val userWin: Boolean?,
    @SerializedName("userSide") val userSide: String
)

data class FindGobangHistoryResponse(
    @SerializedName("found")
    val found: Boolean,
    @SerializedName("list")
    val list: List<GobangHistoryItem>?
): BaseResponse()

data class GetOpponentResponse(
    @SerializedName("opponents")
    val opponents: List<String>
): BaseResponse()