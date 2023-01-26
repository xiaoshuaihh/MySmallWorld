package com.example.mysmallworld.model.service

import com.example.mysmallworld.model.Network
import com.example.mysmallworld.model.entity.BaseResponse
import com.example.mysmallworld.model.entity.DiaryEntity
import com.example.mysmallworld.model.entity.GetDiaryResponse
import okhttp3.MultipartBody
import retrofit2.http.*

interface DiaryService {

    @GET("diary/getDiary")
    suspend fun getDiary(
        @Query("userName") userName: String,
        @Query("date") date: String
    ): GetDiaryResponse

    @POST("diary/updateDiary")
    suspend fun updateDiary(
        @Body request: DiaryEntity
    ): BaseResponse

    @Multipart
    @POST("diary/updateDiaryImage")
    suspend fun updateDiaryImage(
        @Part userName: MultipartBody.Part,
        @Part date: MultipartBody.Part,
        @Part diaryImage: MultipartBody.Part
    ): BaseResponse

    companion object {
        fun instance(): DiaryService {
            return Network.createService(DiaryService::class.java)
        }
    }
}