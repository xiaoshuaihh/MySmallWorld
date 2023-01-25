package com.example.mysmallworld.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.mysmallworld.model.entity.DiaryEntity
import com.example.mysmallworld.model.service.DiaryService
import com.google.android.exoplayer2.util.Log
import kotlinx.coroutines.delay
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

class DiaryViewModel(): ViewModel() {

    private val diaryService = DiaryService.instance()

    var userName by mutableStateOf("")
        private set

    fun updateUserName(new: String) {
        userName = new
    }

    var todayDiary by mutableStateOf("")
        private set

    var todayDate by mutableStateOf("")
        private set

    fun updateTodayDate(new: String) {
        todayDate = new
    }

    var keepingDate by mutableStateOf("")
        private set

    fun updateKeepingDate(new: String) {
        keepingDate = new
    }

    var keepingWeather by mutableStateOf("晴")
        private set

    fun updateKeepingWeather(new: String) {
        keepingWeather = new
    }

    var keepingMood by mutableStateOf("开心\uD83D\uDE03")
        private set

    fun updateKeepingMood(new: String) {
        keepingMood = new
    }

    //日记内容
    var keepingDiary by mutableStateOf("")

    var keepingDiaryImageUrl by mutableStateOf("")
        private set

    var updateImage by mutableStateOf<File?>(null)
        private set

    fun changeUpdateImage(new: File?) {
        updateImage?.delete()
        updateImage = new
    }

    var updatingDiary by mutableStateOf(false)
        private set

    suspend fun updateDiary() {
        if (keepingDiary == "") {
            Log.d("====","正文不能为空")
            return
        }
        if (userName == "") {
            Log.d("====","未登录不能保存日记")
            return
        }
        updatingDiary = true
        val updateDiaryEntity = DiaryEntity(userName, keepingDate, keepingWeather, keepingMood, keepingDiary)
        val res1 = diaryService.updateDiary(updateDiaryEntity)
        if (res1.code == 0 && updateImage != null) {
            val name = MultipartBody.Part.createFormData("userName", userName)
            val date = MultipartBody.Part.createFormData("date", keepingDate)
            val requestBody = updateImage!!.asRequestBody("multipart/form-data".toMediaTypeOrNull())
            val body = requestBody.let {
                MultipartBody.Part.createFormData("diaryImage", updateImage!!.name, it)
            }
            val res2 = diaryService.updateDiaryImage(name, date, body)
            if (res2.code != 0) {
                Log.i("ERROR","diary image update error ${res2.code}: ${res2.message}")
            }
        } else if (res1.code != 0) {
            Log.i("ERROR","diary update error ${res1.code}: ${res1.message}")
        }
        updatingDiary = false

    }

}




