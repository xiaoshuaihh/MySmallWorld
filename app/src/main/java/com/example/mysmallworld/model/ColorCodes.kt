package com.example.mysmallworld.model

import androidx.compose.ui.graphics.Color

fun colorFromHex(color: String) = Color(android.graphics.Color.parseColor("#$color"))