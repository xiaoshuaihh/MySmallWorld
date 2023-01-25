package com.example.mysmallworld.compositionLocal

import androidx.compose.runtime.compositionLocalOf
import com.example.mysmallworld.viewmodel.GobangBoardViewModel
import com.example.mysmallworld.viewmodel.MineGobangHistoryViewModel
import com.example.mysmallworld.viewmodel.UserViewModel

val LocalUserViewModel =
    compositionLocalOf<UserViewModel> {
        error("User View Model Context Not Found")
    }

val LocalMineGobangHistoryViewModel =
    compositionLocalOf<MineGobangHistoryViewModel> {
        error("Gobang History View Model Context Not Found")
    }

val LocalGobangBoardViewModel =
    compositionLocalOf<GobangBoardViewModel> {
        error("No Gobang Board View Model Saved")
    }