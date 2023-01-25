package com.example.mysmallworld.model.entity

import com.google.gson.annotations.SerializedName

data class UserInfoEntity(
    @SerializedName("userName")
    val userName: String
)

data class UserInfoResponse(@SerializedName("data") val data: UserInfoEntity?): BaseResponse()

data class UserGetHeadImage(
    @SerializedName("headImageUrl")
    val headImageUrl: String
): BaseResponse()