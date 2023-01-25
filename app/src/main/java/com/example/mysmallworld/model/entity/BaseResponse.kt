package com.example.mysmallworld.model.entity

import com.google.gson.annotations.SerializedName

open class BaseResponse {
    @SerializedName("code")
    var code: Int = -1
    @SerializedName("message")
    var message: String = ""
}