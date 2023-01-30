package com.example.mysmallworld.ui.navigation

sealed class Destinations(val route: String) {

    //首页大框架
    object HomeFrame: Destinations("HomeFrame")

    //五子棋首页
    object GobangMain: Destinations("GobangMain")

    //登录页
    object Login: Destinations("Login")

    //注册页
    object Register: Destinations("Register")

    //我的 个人设置页
    //===
    object MineSetting: Destinations("MineSetting")
    //个人设置 个性化
    object Individuation: Destinations("MineSetting/Individuation")
    //===

    //我的 历史棋局页
    object MineGobangHistory: Destinations("MineGobangHistory")

    //历史棋局 回放页
    object GobangHistoryReplay: Destinations("GobangHistoryReplay")

    //我的小家 上传图片
    object HomeUpdateImages: Destinations("HomeUpdateImages")

    //写日记
    object KeepDiary: Destinations("KeepDiary")

    //日记本
    object DiaryBook: Destinations("DiaryBook")

}