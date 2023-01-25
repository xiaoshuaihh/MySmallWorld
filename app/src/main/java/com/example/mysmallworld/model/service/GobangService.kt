package com.example.mysmallworld.model.service

import com.example.mysmallworld.model.Network
import com.example.mysmallworld.model.entity.BaseResponse
import com.example.mysmallworld.model.entity.FindGobangHistoryResponse
import com.example.mysmallworld.model.entity.GetOpponentResponse
import com.example.mysmallworld.model.entity.GobangSaveToHistory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface GobangService {

    @POST("gobang/saveToHistory")
    suspend fun saveToHistory(
        @Body request: GobangSaveToHistory
    ): BaseResponse

    @GET("gobang/findHistory/all")
    suspend fun findHistoryAll(
        @Query("userName") userName: String
    ): FindGobangHistoryResponse

    @GET("gobang/findHistory/winStatus")
    suspend fun findHistoryWinStatus(
        @Query("userName") userName: String,
        @Query("winStatusIndex") winStatusIndex: Int
    ): FindGobangHistoryResponse

    @GET("gobang/findHistory/date")
    suspend fun findHistoryDate(
        @Query("userName") userName: String,
        @Query("year") year: Int,
        @Query("month") month: Int,
        @Query("day") day: Int
    ): FindGobangHistoryResponse

    @GET("gobang/getOpponent")
    suspend fun getOpponent(
        @Query("userName") userName: String
    ): GetOpponentResponse

    @GET("gobang/findHistory/opponent")
    suspend fun findHistoryOpponent(
        @Query("userName") userName: String,
        @Query("opponent") opponent: String
    ): FindGobangHistoryResponse

    companion object {
        fun instance(): GobangService {
            return Network.createService(GobangService::class.java)
        }
    }

}