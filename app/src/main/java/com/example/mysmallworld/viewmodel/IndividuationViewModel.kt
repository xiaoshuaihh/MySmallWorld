package com.example.mysmallworld.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import com.example.mysmallworld.model.colorFromHex
import com.example.mysmallworld.model.entity.ColorChooseItem
import com.example.mysmallworld.model.entity.UpdateHeadImageMarginColor
import com.example.mysmallworld.model.service.IndividuationService
import com.example.mysmallworld.model.service.UserService
import com.example.mysmallworld.ui.theme.DodgerBlue
import com.example.mysmallworld.ui.theme.OrangeRed
import com.example.mysmallworld.ui.theme.PaleVioletRed
import com.example.mysmallworld.ui.theme.YellowGreen
import com.google.android.exoplayer2.util.Log

class IndividuationViewModel(): ViewModel() {

    private val userService = UserService.instance()
    private val individuationService = IndividuationService.instance()

    var userName by mutableStateOf("")
        private set

    fun updateUserName(new: String) {
        userName = new
    }

    var headImageUrl by mutableStateOf("")
        private set

    suspend fun getHeadImage() {
        if (userName == "") {
            return
        }
        val res = userService.getHeadImage(userName)
        if (res.code == 0) {
            headImageUrl = res.headImageUrl
        } else {
            Log.i("ERROR","getUserHeadImage Error: ${res.message}")
        }
    }

    //头像框颜色
    //=============================================================================================

    var headImageMarginColor by mutableStateOf(PaleVioletRed)
        private set

    var colors by mutableStateOf(
        listOf(
            ColorChooseItem(PaleVioletRed, "DB7093", true),
            ColorChooseItem(OrangeRed, "FF4500"),
            ColorChooseItem(DodgerBlue, "1E90FF"),
            ColorChooseItem(YellowGreen, "9ACD32"),
        )
    )
        private set

    fun updateColorChosen(chosenIndex: Int) {
        colors.forEachIndexed { index, colorChooseItem ->
            colorChooseItem.chosen = index == chosenIndex
        }
        colors.forEach {
            if (it.chosen) {
                headImageMarginColor = it.color
            }
        }
    }

    var updatingHeadImageColor by mutableStateOf(false)
        private set

    suspend fun getHeadImageMarginColor() {
        if (userName == "") {
            return
        }
        val res = individuationService.getHeadImageMarginColor(userName)
        Log.i("====","getHeadImageMarginColor finished: ${res.message}")
        if (res.code == 0) {
            if (res.color != "") {
                colors.forEachIndexed { index, colorChooseItem ->
                    if (colorChooseItem.colorHexString == res.color) {
                        updateColorChosen(index)
                    }
                }
            }
        } else {
            Log.i("ERROR","getHeadImageMarginColor ERROR ${res.code}: ${res.message}")
        }
    }

    suspend fun updateHeadImageMarginColor() {
        if (userName == "") {
            return
        }
        var updateColorString = ""
        colors.forEach {
            if (it.chosen) {
                updateColorString = it.colorHexString
            }
        }
        if (updateColorString == "") {
            Log.i("ERROR","updateColorString not found!!!")
            return
        }
        updatingHeadImageColor = true
        val body = UpdateHeadImageMarginColor(userName, updateColorString)
        val res = individuationService.updateHeadImageMarginColor(body)
        Log.i("====","updateHeadImageMarginColor finished: ${res.message}")
        if (res.code != 0) {
            Log.i("ERROR","updateHeadImageMarginColor ERROR ${res.code}: ${res.message}")
        }
        updatingHeadImageColor = false
    }

    //=============================================================================================

}