package com.example.mysmallworld.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.mysmallworld.model.entity.SwiperEntity
import com.example.mysmallworld.model.service.HomeService
import com.google.android.exoplayer2.util.Log
import kotlinx.coroutines.delay
import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

class HomeUpdateImagesViewModel(): ViewModel() {

    private val homeService = HomeService.instance()

    var userName by mutableStateOf("")
        private set

    fun updateUserName(new: String) {
        userName = new
    }

    var oldImageList by mutableStateOf(
        listOf<SwiperEntity>()
    )
        private set

    var updating by mutableStateOf(false)
        private set

    var oldLoaded by mutableStateOf(false)
        private set

    suspend fun getOldImageList() {
        if (userName == "") {
            return
        }
        val res = homeService.getSwiperImages(userName)
        if (res.code == 0 && res.data != null) {
            oldImageList = res.data
            oldLoaded = true
        } else {
            val message = res.message
        }
    }

    var newImageList by mutableStateOf(
        listOf<File?>(null, null, null, null)
    )

    fun updateNewImageList(index: Int, new: File?) {
        val newList = mutableListOf(
            newImageList[0],newImageList[1],newImageList[2],newImageList[3]
        )
        newList[index] = new
        Log.i("===File","before: ${newImageList[index]} ${newImageList[index]?.exists()}")
        newImageList[index]?.delete()
        Log.i("===File","after: ${newImageList[index]} ${newImageList[index]?.exists()}")
        newImageList = newList
    }

    suspend fun updateSwiperImages(onClose: () -> Unit) {
        if (userName == "") {
            return
        }
        updating = true
        val name = MultipartBody.Part.createFormData("userName", userName)
        for (index in 0 until 4) {
            val imageIndex = MultipartBody.Part.createFormData("index", index.toString())
            val file = newImageList[index]
            val requestBody = file?.asRequestBody("multipart/form-data".toMediaTypeOrNull())
            val body = requestBody?.let {
                MultipartBody.Part.createFormData("image", file.name, it)
            }
            if (body != null) {
                val res = homeService.updateSwiperImage(name, imageIndex, body)
                Log.i("====","index: $index ; message: ${res.message}")
            }
        }
        updating = false
        for (i in 0 until 4) {
            updateNewImageList(i, null)
        }
        delay(500L)
        onClose()
    }

}