package com.example.mysmallworld.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.mysmallworld.model.entity.DiaryEntity
import com.example.mysmallworld.model.service.DiaryService
import com.google.android.exoplayer2.util.Log
import kotlinx.coroutines.delay
import kotlinx.datetime.toLocalDate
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

    private var todayDateFormatted by mutableStateOf("")

    fun updateTodayDate(new: String) {
        todayDate = new
    }

    fun updateTodayDateFormatted(new: String) {
        todayDateFormatted = new
    }

    var keepingDate by mutableStateOf("")
        private set

    var keepingDayOfWeek by mutableStateOf("")
        private set

    fun updateKeepingDayOfWeek(date: String) {
        val keepingDayOfWeekEnglish = date.toLocalDate().dayOfWeek.name
        keepingDayOfWeek = when (keepingDayOfWeekEnglish) {
            "MONDAY" -> "星期一"
            "TUESDAY" -> "星期二"
            "WEDNESDAY" -> "星期三"
            "THURSDAY" -> "星期四"
            "FRIDAY" -> "星期五"
            "SATURDAY" -> "星期六"
            "SUNDAY" -> "星期日"
            else -> ""
        }
    }

    fun updateKeepingDate(new: String) {
        keepingDate = new
    }

    var weatherList = listOf(
        "晴☀","多云\uD83C\uDF25","阴☁","雨\uD83C\uDF27","雷阵雨⛈","雪\uD83C\uDF28"
    )

    var keepingWeather by mutableStateOf("晴☀")
        private set

    var changingWeather by mutableStateOf(false)
        private set

    fun updateChangingWeather(new: Boolean) {
        changingWeather = new
    }

    fun updateKeepingWeather(new: String) {
        keepingWeather = new
    }

    var moodList = listOf(
        "开心\uD83D\uDE03","冷漠\uD83D\uDE10","伤心\uD83D\uDE12","沮丧\uD83D\uDE2D","生气\uD83D\uDE20"
    )

    var keepingMood by mutableStateOf("开心\uD83D\uDE03")
        private set

    var changingMood by mutableStateOf(false)
        private set

    fun updateChangingMood(new: Boolean) {
        changingMood = new
    }

    fun updateKeepingMood(new: String) {
        keepingMood = new
    }

    //日记内容
    var keepingDiary by mutableStateOf("")
        private set

    fun updateKeepingDiary(new: String) {
        keepingDiary = new
    }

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

    suspend fun getDiary(date: String) {
        if (userName == "") {
            return
        }
        keepingDiary = "加载中..."
        val res = diaryService.getDiary(userName, date)
        if (res.code != 0) {
            Log.i("ERROR","get diary error ${res.code}: ${res.message}")
            keepingDiary = ""
        } else {
            if (res.diaryText == "") {
                keepingDiary = ""
                keepingMood = "开心\uD83D\uDE03"
                keepingWeather = "晴☀"
                keepingDiaryImageUrl = ""
            } else {
                keepingDiary = res.diaryText
                keepingMood = res.mood
                keepingWeather = res.weather
                keepingDiaryImageUrl = res.diaryImage
            }
        }
    }

    suspend fun getTodayDiary() {
        if (userName == "") {
            todayDiary = "请登录后再查看日记哦！"
            return
        }
        getDiary(todayDateFormatted)
        todayDiary = keepingDiary
    }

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




