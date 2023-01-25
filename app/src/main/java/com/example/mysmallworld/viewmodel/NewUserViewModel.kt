package com.example.mysmallworld.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.mysmallworld.model.entity.UserRegister
import com.example.mysmallworld.model.service.UserService
import com.google.android.exoplayer2.util.Log
import kotlinx.coroutines.delay

class NewUserViewModel(): ViewModel() {

    private val userService = UserService.instance()

    var userName by mutableStateOf("")

    var setPassword by mutableStateOf("")

    var confirmPassword by mutableStateOf("")

    var error by mutableStateOf("")
        private set

    //是否正在注册
    var loading by mutableStateOf(false)
        private set

    /**
     * 注册操作
     *
     */
    suspend fun register(onClose: () -> Unit) {
        if (userName == "" || setPassword == "" || confirmPassword == "") {
            return
        }
        error = ""
        loading = true
        val userRegister = UserRegister(userName, setPassword, confirmPassword)
        val res = userService.register(userRegister)
        error = res.message
        delay(1000L)

        if (res.code == 0 && res.data != null) {
            error = ""
            onClose()
        } else {
            when (res.code) {
                0 -> Log.i("====","服务器回传错误")
                -1 -> {
                    userName = ""
                    setPassword = ""
                    confirmPassword = ""
                }
                1, 2 -> {
                    setPassword = ""
                    confirmPassword = ""
                }
                else -> Unit
            }
        }
        loading = false
    }

}