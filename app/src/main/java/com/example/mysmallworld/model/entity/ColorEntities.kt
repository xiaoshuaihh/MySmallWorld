package com.example.mysmallworld.model.entity

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.google.gson.annotations.SerializedName

class ColorChooseItem(
    val color: Color,
    val colorHexString: String,
    initChosen: Boolean = false
) {
    var chosen by mutableStateOf(initChosen)
}

data class ColorResponse(
    @SerializedName("color")
    val color: String
): BaseResponse()

data class UpdateHeadImageMarginColor(
    val userName: String,
    val color: String
)