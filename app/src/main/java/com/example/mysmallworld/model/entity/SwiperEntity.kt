package com.example.mysmallworld.model.entity

import com.google.gson.annotations.SerializedName

data class SwiperEntity(
    @SerializedName("imageUrl")
    val imageUrl: String,
    @SerializedName("title")
    val title: String? = ""
)

data class SwiperEntityResponse(
    @SerializedName("data") val data: List<SwiperEntity>? = null
): BaseResponse()
