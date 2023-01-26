package com.example.mysmallworld.model.entity

import com.google.gson.annotations.SerializedName

data class DiaryEntity(
    val userName: String,
    val date: String,
    val weather: String,
    val mood: String,
    val diaryText: String
)

data class GetDiaryResponse(
    @SerializedName("weather")
    val weather: String,
    @SerializedName("mood")
    val mood: String,
    @SerializedName("diaryText")
    val diaryText: String,
    @SerializedName("diaryImage")
    val diaryImage: String
): BaseResponse()
