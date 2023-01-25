package com.example.mysmallworld.viewmodel

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.mysmallworld.model.colorFromHex
import com.example.mysmallworld.model.entity.UserInfoEntity
import com.example.mysmallworld.model.entity.UserSignIn
import com.example.mysmallworld.model.service.IndividuationService
import com.example.mysmallworld.model.service.UserInfoManager
import com.example.mysmallworld.model.service.UserService
import com.example.mysmallworld.ui.theme.PaleVioletRed
import com.google.android.exoplayer2.util.Log
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.security.MessageDigest

class UserViewModelFactory(
    private val context: Context
): ViewModelProvider.NewInstanceFactory() {
    override fun <T: ViewModel> create(modelClass:Class<T>): T {
        return UserViewModel(context) as T
    }
}

class UserViewModel(
    context: Context
): ViewModel() {

    private val userInfoManager = UserInfoManager(context = context)
    private val userService = UserService.instance()
    private val individuationService = IndividuationService.instance()

    var userName by mutableStateOf("")

    var password by mutableStateOf("")

    var error by mutableStateOf("")
        private set

    init {
        viewModelScope.launch {
            val userNameGet = userInfoManager.userName.firstOrNull()
            Log.i("====","Manager GET userName: $userNameGet")
            userInfo = if (userNameGet?.isNotEmpty() == true) {
                logged = true
                UserInfoEntity(userNameGet)
            } else {
                null
            }
        }
    }

    var userInfo: UserInfoEntity? = null
        private set

    var showUserDialog by mutableStateOf(false)
        private set

    fun switchShowUserDialog() {
        showUserDialog = !showUserDialog
    }

    //头像url
    var userHeadImage by mutableStateOf("")
        private set

    fun updateUserHeadImage(new: String) {
        userHeadImage = new
    }

    suspend fun getHeadImage() {
        if (userInfo == null) {
            return
        }
        val res = userService.getHeadImage(userInfo!!.userName)
        if (res.code == 0) {
            userHeadImage = res.headImageUrl
        } else {
            Log.i("ERROR","getUserHeadImage Error: ${res.message}")
        }
    }

    var changeHeadImageFile by mutableStateOf<File?>(null)
        private set

    fun updateChangeHeadImageFile(new: File?) {
        Log.i("===File","before: $changeHeadImageFile ${changeHeadImageFile?.exists()}")
        changeHeadImageFile?.delete()
        Log.i("===File","after: $changeHeadImageFile ${changeHeadImageFile?.exists()}")
        changeHeadImageFile = new
    }

    suspend fun updateHeadImage(onClose: () -> Unit) {
        if (userInfo == null || changeHeadImageFile == null) {
            return
        }
        updatingHeadImage = true
        val name = MultipartBody.Part.createFormData("userName", userInfo!!.userName)
        val requestBody = changeHeadImageFile?.asRequestBody("multipart/form-data".toMediaTypeOrNull())
        val body = requestBody?.let {
            MultipartBody.Part.createFormData("image", changeHeadImageFile!!.name, it)
        }
        val res = userService.updateHeadImage(name, body!!)
        Log.i("====","上传新头像: ${res.message}")
        if (res.code != 0) {
            Log.i("ERROR","上传新头像 code: ${res.code} message: ${res.message}")
        }
        updatingHeadImage = false
        delay(500L)
        onClose()
        getHeadImage()
        updateChangeHeadImageFile(null)
    }

    var updatingHeadImage by mutableStateOf(false)
        private set

    //头像框颜色
    var headImageMarginColor by mutableStateOf(PaleVioletRed)
        private set

    suspend fun getHeadImageMarginColor() {
        if (userInfo == null) {
            return
        }
        val res = individuationService.getHeadImageMarginColor(userInfo!!.userName)
        Log.i("====","getHeadImageMarginColor finished: ${res.message}")
        if (res.code == 0) {
            if (res.color != "") {
                headImageMarginColor = colorFromHex(res.color)
            }
        } else {
            Log.i("ERROR","getHeadImageMarginColor ERROR ${res.code}: ${res.message}")
        }
    }

    //是否已登录
    var logged by mutableStateOf(false)
        private set

    //是否正在登录
    var loading by mutableStateOf(false)
        private set

    /**
     * 登录操作
     *
     */
    suspend fun login(onClose: () -> Unit) {
        if (userName == "" || password == "") {
            return
        }
        error = ""
        loading = true
        val userSignIn = UserSignIn(userName, md5(password))
        val res = userService.signIn(userSignIn)
        error = res.message
        delay(1000L)

        if (res.code == 0 && res.data != null) {
            logged = true
            userInfo = res.data
            userInfoManager.save(res.data.userName)
            error = ""
            onClose()
        } else {
            //失败
            when (res.code) {
                0 -> Log.i("====","服务器回传错误")
                -1 -> {
                    userName = ""
                    password = ""
                }
                1 -> {
                    password = ""
                }
                else -> Unit
            }
        }
        loading = false
    }

    fun md5(content: String): String {
        val hash = MessageDigest.getInstance("MD5").digest(content.toByteArray())
        val hex = StringBuilder(hash.size * 2)
        for (b in hash) {
            var str = Integer.toHexString(b.toInt())
            if (b < 0x10) {
                str = "0$str"
            }
            hex.append(str.substring(str.length -2))
        }
        return hex.toString()
    }

    /**
     * 退出登录
     *
     */
    fun logOut() {
        userName = ""
        password = ""
        logged = false
        clear()
    }

    private fun clear() {
        viewModelScope.launch {
            userInfoManager.clear()  //清除本地数据存储
            userInfo = null  //置空内存数据
        }
    }
}