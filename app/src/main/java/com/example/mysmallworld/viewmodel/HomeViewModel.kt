package com.example.mysmallworld.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.mysmallworld.model.entity.SwiperEntity
import com.example.mysmallworld.model.service.HomeService
import com.google.android.exoplayer2.util.Log

class HomeViewModel(): ViewModel() {

    private val homeService = HomeService.instance()

    var userName by mutableStateOf("")
        private set

    fun updateUserName(new: String) {
        userName = new
    }

    var openMenu by mutableStateOf(false)
        private set

    fun updateOpenMenu(new: Boolean) {
        openMenu = new
    }

    val menuList = listOf("更换相框照片", "写日记")

    var swiperData by mutableStateOf(
        listOf(
            SwiperEntity("https://www.hushuai.com/images/firstimg_spring01.jpg"),
            SwiperEntity("https://www.hushuai.com/images/firstimg_summer01.jpg"),
            SwiperEntity("https://www.hushuai.com/images/firstimg_autumn01.jpg"),
            SwiperEntity("https://www.hushuai.com/images/firstimg_winter01.jpg")
        )
    )
        private set

    fun initSwiperData() {
        swiperData = listOf(
            SwiperEntity("https://www.hushuai.com/images/firstimg_spring01.jpg"),
            SwiperEntity("https://www.hushuai.com/images/firstimg_summer01.jpg"),
            SwiperEntity("https://www.hushuai.com/images/firstimg_autumn01.jpg"),
            SwiperEntity("https://www.hushuai.com/images/firstimg_winter01.jpg")
        )
    }

    var swiperLoaded by mutableStateOf(false)
        private set

    suspend fun swiperData() {
        swiperLoaded = false
        if (userName == "") {
            swiperLoaded = true
            return
        }
        val swiperRes = homeService.getSwiperImages(userName)
        if (swiperRes.code == 0 && swiperRes.data != null) {
            swiperData = swiperRes.data
            swiperLoaded = true
        } else {
            val message = swiperRes.message
        }
    }

}